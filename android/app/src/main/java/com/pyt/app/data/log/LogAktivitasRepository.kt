package com.pyt.app.data.log

import android.util.Log
import com.pyt.app.data.local.LogAktivitasDao
import com.pyt.app.data.local.LogLokal
import com.pyt.app.data.local.SesiDataStore
import com.pyt.app.domain.log.JenisLog
import com.pyt.app.domain.log.LogKonstanta
import com.pyt.app.domain.log.PencatatLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.util.UUID

/** Penerus kejadian yang menunggu diproses berurutan oleh satu konsumen, agar `urutan` tidak berebut. */
private sealed interface Masuk {
    val waktuMs: Long

    data class Kejadian(val jenis: String, val data: Map<String, Any?>, override val waktuMs: Long) : Masuk
    data class Layar(val nama: String, val kembali: Boolean, override val waktuMs: Long) : Masuk
    data class Depan(val dingin: Boolean, val sumber: String, val pertamaKali: Boolean, val crash: CrashTersimpan?, override val waktuMs: Long) : Masuk
    data class Latar(override val waktuMs: Long) : Masuk
    data class AkhiriSesi(val alasan: String, val idSesi: String?, override val waktuMs: Long) : Masuk
}

/**
 * Pencatat tunggal log aktivitas. Menambahkan kolom umum (id_klien, id_sesi, urutan, waktu_klien, versi_app,
 * versi_skema), menyimpan ke Room, lalu meminta [penjadwal] mengirimnya lewat WorkManager.
 *
 * Panggilan [catat] hanya memasukkan ke saluran (tidak memblokir, tidak melempar). Satu konsumen memprosesnya
 * berurutan: sesi baru bila aplikasi dibuka atau di latar lebih dari [LogKonstanta.BATAS_IDLE_SESI_MS].
 * Kejadian tanpa pengguna yang masuk dibuang (log hanya milik akun).
 */
class LogAktivitasRepository(
    private val dao: LogAktivitasDao,
    private val sesi: SesiDataStore,
    private val penjadwal: PenjadwalKirimLog,
    private val scope: CoroutineScope,
    private val versiApp: String,
    private val konteks: () -> Map<String, Any?> = { emptyMap() },
    private val jam: () -> Long = System::currentTimeMillis,
    private val idBaru: () -> String = { UUID.randomUUID().toString() },
    private val batasIdleMs: Long = LogKonstanta.BATAS_IDLE_SESI_MS,
    private val intervalDetakMs: Long = LogKonstanta.INTERVAL_HEARTBEAT_MS,
) : PencatatLog {

    private val saluran = Channel<Masuk>(capacity = KAPASITAS, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    // Keadaan di bawah ini hanya disentuh konsumen tunggal, kecuali [layarSaatIni] yang dibaca penangkap crash.
    private var idSesi: String? = null
    private var urutan = 0
    private var didepan = false
    private var layar: String? = null
    private var layarDepanSejakMs: Long? = null
    private var layarAkumulasiMs = 0L
    private var detak: Job? = null
    private var idle: Job? = null
    private var penggunaTerakhir: String? = null
    private var sejakKirim = 0
    private var sejakPeriksaBatas = 0

    @Volatile
    override var layarSaatIni: String = LAYAR_BELUM_ADA
        private set

    @Volatile
    var idSesiSaatIni: String? = null
        private set

    init {
        scope.launch {
            for (m in saluran) {
                try {
                    proses(m)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Kejadian log gagal diproses: ${e.javaClass.simpleName}")
                }
            }
        }
    }

    override fun catat(jenis: String, data: Map<String, Any?>) {
        saluran.trySend(Masuk.Kejadian(jenis, data, jam()))
    }

    override fun layarBerubah(layar: String, kembali: Boolean) {
        saluran.trySend(Masuk.Layar(layar, kembali, jam()))
    }

    /** Aplikasi tampil di depan. [dingin] = proses baru (selalu sesi baru). */
    fun aplikasiDepan(dingin: Boolean, sumber: String, pertamaKali: Boolean = false, crash: CrashTersimpan? = null) {
        saluran.trySend(Masuk.Depan(dingin, sumber, pertamaKali, crash, jam()))
    }

    fun aplikasiLatar() {
        saluran.trySend(Masuk.Latar(jam()))
    }

    /** Akhiri sesi sekarang, mis. saat pengguna keluar akun. */
    override fun akhiriSesi(alasan: String) {
        // idSesi null = sesi yang berjalan saat diproses. idSesiSaatIni bisa belum terisi bila aplikasiDepan masih antre.
        saluran.trySend(Masuk.AkhiriSesi(alasan, null, jam()))
    }

    private suspend fun proses(m: Masuk) {
        when (m) {
            is Masuk.Depan -> depan(m)
            is Masuk.Latar -> latar(m)
            // Penghitung diam membawa idSesi-nya: abaikan bila sesi itu sudah diganti sesi baru.
            is Masuk.AkhiriSesi -> if (m.idSesi == null || m.idSesi == idSesi) akhiri(m.alasan, m.waktuMs)
            is Masuk.Layar -> layarBaru(m)
            is Masuk.Kejadian -> simpan(m.jenis, m.data, m.waktuMs)
        }
    }

    private suspend fun depan(m: Masuk.Depan) {
        idle?.cancel()
        if (idSesi == null) mulaiSesi(m.sumber, m.waktuMs)
        didepan = true
        layarDepanSejakMs = m.waktuMs
        if (m.dingin) {
            simpan(
                JenisLog.APP_DIBUKA,
                mapOf("sumber" to m.sumber, "pertama_kali" to m.pertamaKali),
                m.waktuMs,
            )
            m.crash?.let {
                simpan(
                    JenisLog.CRASH_TERDETEKSI,
                    mapOf("layar_terakhir" to it.layarTerakhir, "pesan_singkat" to it.pesanSingkat, "id_sesi_sebelumnya" to it.idSesi),
                    m.waktuMs,
                )
            }
        } else {
            simpan(JenisLog.APP_KEMBALI, mapOf("layar" to layar), m.waktuMs)
        }
        mulaiDetak()
    }

    private suspend fun latar(m: Masuk.Latar) {
        if (!didepan) return
        didepan = false
        detak?.cancel()
        layarDepanSejakMs?.let { layarAkumulasiMs += m.waktuMs - it }
        layarDepanSejakMs = null
        simpan(JenisLog.APP_KE_LATAR, mapOf("layar" to layar), m.waktuMs)
        idle?.cancel()
        val sesiIni = idSesi ?: return
        idle = scope.launch {
            delay(batasIdleMs)
            saluran.trySend(Masuk.AkhiriSesi("tidak_aktif", sesiIni, m.waktuMs))
        }
    }

    private suspend fun layarBaru(m: Masuk.Layar) {
        if (m.nama == layar) return
        val lama = layar
        if (lama != null) {
            val durasi = layarAkumulasiMs + (layarDepanSejakMs?.let { m.waktuMs - it } ?: 0L)
            simpan(JenisLog.LAYAR_DITUTUP, mapOf("layar" to lama, "durasi_ms" to durasi), m.waktuMs)
            if (m.kembali && durasi < LogKonstanta.KEMBALI_CEPAT_MS) {
                simpan(JenisLog.KEMBALI_CEPAT, mapOf("dari_layar" to lama, "durasi_ms" to durasi), m.waktuMs)
            }
        }
        layar = m.nama
        layarSaatIni = m.nama
        layarAkumulasiMs = 0L
        layarDepanSejakMs = if (didepan) m.waktuMs else null
        simpan(JenisLog.LAYAR_DIBUKA, mapOf("layar" to m.nama, "dari_layar" to lama), m.waktuMs)
    }

    private suspend fun mulaiSesi(sumber: String, waktuMs: Long) {
        idSesi = idBaru()
        idSesiSaatIni = idSesi
        urutan = 0
        simpan(JenisLog.SESI_MULAI, mapOf("sumber" to sumber), waktuMs)
        simpan(JenisLog.KONTEKS_PERANGKAT, konteks(), waktuMs)
        // Layar yang sedang terbuka ikut dihitung di sesi baru agar jalur navigasi per sesi utuh.
        layar?.let {
            layarAkumulasiMs = 0L
            simpan(JenisLog.LAYAR_DIBUKA, mapOf("layar" to it, "dari_layar" to null), waktuMs)
        }
    }

    private suspend fun akhiri(alasan: String, waktuMs: Long) {
        if (idSesi == null) return
        detak?.cancel()
        simpan(JenisLog.SESI_SELESAI, mapOf("alasan" to alasan), waktuMs)
        penjadwal.jadwalkan(segera = !didepan)
        idSesi = null
        idSesiSaatIni = null
    }

    private fun mulaiDetak() {
        detak?.cancel()
        detak = scope.launch {
            while (isActive) {
                delay(intervalDetakMs)
                catat(JenisLog.HEARTBEAT, mapOf("layar" to layarSaatIni))
            }
        }
    }

    private suspend fun simpan(jenis: String, data: Map<String, Any?>, waktuMs: Long) {
        // sesi_selesai karena keluar akun diproses setelah sesi terhapus: pakai pengguna terakhir yang dikenal.
        val penggunaId = sesi.sesiSekarang()?.penggunaId ?: penggunaTerakhir.takeIf { jenis == JenisLog.SESI_SELESAI } ?: return
        penggunaTerakhir = penggunaId
        // Kejadian di luar sesi (mis. sebelum aplikasi dilaporkan di depan) memulai sesi diam-diam.
        if (idSesi == null) mulaiSesi("tanpa_sumber", waktuMs)
        val id = idBaru()
        val kejadian = JsonObject(
            mapOf(
                "idKlien" to JsonPrimitive(id),
                "idSesi" to JsonPrimitive(idSesi),
                "urutan" to JsonPrimitive(++urutan),
                "jenis" to JsonPrimitive(jenis),
                "waktuKlien" to JsonPrimitive(waktuMs),
                "versiApp" to JsonPrimitive(versiApp),
                "versiSkema" to JsonPrimitive(LogKonstanta.VERSI_SKEMA),
                "data" to data.keJson(),
            ),
        )
        dao.tambah(LogLokal(id, penggunaId, kejadian.toString(), waktuMs))
        if (++sejakPeriksaBatas >= PERIKSA_BATAS_TIAP) {
            sejakPeriksaBatas = 0
            if (dao.jumlahSemua() > LogKonstanta.MAKS_ANTREAN) dao.hapusTerlama(LogKonstanta.JUMLAH_DIBUANG)
        }
        if (++sejakKirim >= LogKonstanta.PICU_KIRIM || jenis == JenisLog.APP_KE_LATAR) {
            sejakKirim = 0
            // Di latar (termasuk app_ke_latar itu sendiri) kiriman biasa bisa tertahan sampai aplikasi dibuka lagi.
            penjadwal.jadwalkan(segera = !didepan)
        }
    }

    private companion object {
        const val TAG = "LogAktivitas"
        const val KAPASITAS = 2_000
        const val PERIKSA_BATAS_TIAP = 200
        const val LAYAR_BELUM_ADA = "belum_ada"
    }
}
