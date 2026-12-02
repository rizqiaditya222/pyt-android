package com.pyt.app.domain.peragaan

/**
 * Panggung tempat Pyt beraksi (docs/04 §Implementasi di Compose).
 * Diimplementasikan `PanggungRive` di M3. Di test diganti versi palsu yang langsung selesai.
 */
interface PanggungPeragaan {
    suspend fun setEkspresi(ekspresi: String)
    suspend fun bicara(aktif: Boolean)

    /** Menunggu event selesai dari Rive, dengan batas waktu. */
    suspend fun aksi(perintah: String)
}

/**
 * Durasi cadangan bila Rive tidak mengirim event (docs/05).
 * [tentukan] setelah dicoba di perangkat. Nilai sementara dari docs.
 */
data class DurasiPeragaan(
    val sorotMs: Long = 500,
    val balonMs: Long = 1200,
    val jedaHasilMs: Long = 600,
    /** Lama satu gerak Pyt (jalan, belok, lompat). Berkas Rive tidak mengirim event selesai (docs/04). */
    val aksiMs: Long = 1500,
)
