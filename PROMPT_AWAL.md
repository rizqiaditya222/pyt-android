# Prompt untuk Claude Code

Cara pakai: taruh seluruh isi paket ini di root repo baru (CLAUDE.md di root), commit, lalu buka Claude Code di root repo. Kirim prompt di bawah satu per satu, satu milestone per sesi. Sebelum M3, taruh `story.riv` dan `pyt.riv` (nama huruf kecil) di `android/app/src/main/res/raw/`.

---

## Prompt 1 · Orientasi dan M0

```
Kita mulai membangun aplikasi Pyt. Baca CLAUDE.md, lalu semua berkas di docs/ secara berurutan, lalu lihat screenshot di design/screens/.

Sebelum menulis kode:
1. Ringkas pemahamanmu tentang aplikasi ini dalam 10 poin.
2. Daftar semua penanda [cek], [isi], dan [tentukan] di docs yang memengaruhi M0 sampai M2, beserta usulan nilai sementaramu.
3. Daftar konflik atau hal yang kurang jelas antara docs, data, dan desain.
4. Buat rencana M0 (berkas yang akan dibuat, dependensi beserta versinya).

Berhenti dan tunggu persetujuanku setelah langkah 4.
```

Setelah disetujui:

```
Kerjakan M0 sesuai rencana. Setelah selesai jalankan ./gradlew assembleDebug, ./gradlew testDebugUnitTest, ./gradlew lint, dan npm test. Laporkan hasilnya apa adanya, tulis docs/CATATAN.md, lalu commit.
```

## Prompt 2 · M1 inti domain

```
Kerjakan M1 di docs/07-milestone.md. Mulai dari test: tulis test berbasis data untuk ke-18 susunan di data/generated/L01.jejak.json dan L02.jejak.json sebelum implementasinya. Kunci susunan Kotlin harus sama persis dengan tools/precompute/precompute.py. Jangan mengubah data/generated secara manual. Kalau menemukan masalah di data, ubah data/spec atau skrip, jalankan ulang precompute, lalu jelaskan perubahannya.
```

## Prompt 3 · M2 layar

```
Kerjakan M2. Untuk setiap layar, buka screenshot di design/screens/ dan HTML-nya di design/html/ untuk ukuran dan teks persis. Buat komponen dulu dengan @Preview, baru layarnya. Setelah tiap layar selesai, render Preview atau ambil screenshot emulator, bandingkan dengan desain, lalu tulis perbedaan yang tersisa di docs/CATATAN.md. Panggung pakai PNG sementara dari design/assets. Akhiri dengan alur L01 dan L02 yang bisa dimainkan penuh secara lokal.
```

## Prompt 4 · M3 Rive

```
Berkas Rive ada di android/app/src/main/res/raw/story.riv dan pyt.riv. Kerjakan M3 dimulai dari RiveInspector untuk kedua berkas. Jangan menebak nama artboard, state machine, View Model, properti, atau event. Ambil dari hasil inspeksi, tulis ke docs/04-kontrak-rive.md bagian "Nama final", tunjukkan padaku, dan tunggu konfirmasi sebelum menyambungkannya ke layar Puzzle.
```

## Prompt 5 · M4 backend

```
Kerjakan M4 sesuai docs/06-backend-api.md. Tulis test Supertest lebih dulu untuk setiap endpoint. Gunakan docker-compose untuk PostgreSQL. Jangan commit .env.
```

## Prompt 6 · M5 sambungan

```
Kerjakan M5. Pertahankan assets sebagai cadangan untuk L01 dan L02. Pastikan hasil level yang gagal terkirim masuk antrean dan terkirim ulang saat daring, dan pengiriman ulang tidak dihitung dua kali (idKlien).
```

## Prompt 7 · M6 rapikan

```
Kerjakan M6. Laporkan temuan aksesibilitas dan hasil uji di API 24 dalam bentuk tabel di docs/CATATAN.md.
```

---

## Tips selama pengembangan

- Kalau Claude Code mulai keluar jalur, tekan Esc dan arahkan ulang dengan menyebut berkas docs yang relevan.
- Pakai `/clear` di antara milestone agar konteks tetap bersih. CLAUDE.md dan docs akan dibaca ulang.
- Kalau ada keputusan baru (mis. nama Rive final, durasi peragaan), minta Claude Code menuliskannya di docs yang relevan, bukan hanya di kode.
- Untuk level berikutnya: tulis `data/spec/L03.json`, jalankan precompute, cek statistik dan pastikan setiap jejak punya umpan balik, baru minta Claude Code memasukkannya.
