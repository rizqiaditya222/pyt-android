# Uji coba kering log aktivitas

Skema log versi 1 (`LogKonstanta.VERSI_SKEMA`, `backend/src/aturan/logAktivitas.js`). Jalankan dengan 2 sampai 3 orang di luar responden, akun bertanda `is_uji`
(`UPDATE pengguna SET is_uji = true WHERE email = '...'`). Kode responden: `UPDATE pengguna SET kode_responden = 'R01' WHERE email = '...'`.
Pemetaan kode ke nama asli disimpan di luar basis data.

## Skenario di HP
1. Satu level penuh daring: buka aplikasi dari ikon, kerjakan latihan, misi (salah sekali lalu benar), lihat peragaan sampai selesai, buka petunjuk, selesaikan level.
2. Satu level luring lalu daring: matikan data, kerjakan satu level, hidupkan lagi, tunggu pengiriman (maks. beberapa menit).
3. Sengaja salah ketuk: ketuk area kosong, ketuk cepat 3 kali di satu titik, ketuk tombol Periksa/Jalankan yang belum aktif, jatuhkan blok di luar sasaran, tekan kembali segera setelah masuk layar, diam 40 detik di satu layar.
4. Sengaja menutup paksa aplikasi (geser dari recent apps), lalu buka lagi. Crash nyata: tidak ada tombolnya; `crash_terdeteksi` hanya muncul bila aplikasi benar-benar crash.
5. Ubah satu pengaturan, buka Peringkat, Kamus (satu kartu), kirim satu masukan singkat, keluar akun.

## Kueri SQL
Jalankan `backend/scripts/audit-log.sql` (psql). Tambahan, jenis yang belum muncul:

```sql
SELECT j FROM unnest(ARRAY['app_dibuka','app_ke_latar','app_kembali','crash_terdeteksi','sesi_mulai','sesi_selesai','heartbeat','layar_dibuka','layar_ditutup','notifikasi_diterima','notifikasi_dibuka','level_mulai','level_selesai','jawab_soal','jalankan_misi','peragaan_selesai','buka_petunjuk','blok_diseret_mulai','blok_dijatuhkan','blok_dihapus','galat_aplikasi','antrean_status','ketuk_sia_sia','ketuk_beruntun','kembali_cepat','drop_meleset','jawab_diganti','tombol_nonaktif_diketuk','waktu_ke_aksi_pertama','tidak_aktif','soal_ditinggalkan','peragaan_dilewati','buka_fitur','pengaturan_diubah','lencana_diperoleh','konteks_perangkat','xp_diterima','streak_berubah','peringkat_dilihat','kartu_kamus_dibuka','ekspresi_pyt_ditampilkan','umpan_balik_pengguna']) j
WHERE j NOT IN (SELECT DISTINCT jenis FROM log_aktivitas);
```

Catatan: `susunan_direset` tidak dipasang karena aplikasi tidak punya tombol reset. `galat_aplikasi`, `antrean_status`, `notifikasi_*`, dan crash perlu dipicu sengaja atau mungkin tidak muncul.
