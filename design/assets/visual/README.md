# Aset visual P1

Dibuat 2026-12-03 dari daftar P1 di `Aset_Visual.md`. Gaya mengikuti pyt.riv dan layar desain: bentuk membulat, gradien lembut, bibir bawah lebih gelap seperti node peta, palet biru `#2E6AB8`/`#1F4F8F`, kuning `#F8C846`/`#DE8F1E`, teks `#13213A`.

Ikon dan lencana sudah ada di `android/app/src/main/res/drawable` sebagai Vector Drawable (46 berkas, dikonversi dengan `Svg2Vector` dari sdk-common, sama dengan Import Drawables di Android Studio). Kalau SVG di sini diubah, konversi ulang lalu timpa berkas di sana. Ilustrasi, latar dan identitas belum diimpor. Ikon UI (`ic_tutup` dan kawan-kawan) berwarna `#13213A` dan bisa di-tint dari theme.

| Folder | Isi |
| --- | --- |
| `ikon/` | Navigasi 24 px (`ic_nav_beranda`, `peta`, `latihan`, `profil`, masing-masing ada versi `_aktif`). Status 24 px (`ic_streak`, `ic_streak_padam`, `ic_xp`, `ic_telur_utuh`, `ic_telur_retak`, `ic_telur_menetas`). Fitur 48 px (`ic_fitur_review`, `tantangan`, `kamus`, `lencana`, `ic_peti_tertutup`, `terbuka`, `kosong`). UI 24 px (`ic_tutup`, `kembali`, `petunjuk`, `jalankan`, `benar`, `salah`, `kunci`) |
| `lencana/` | 9 lencana P1, 128 px, masing-masing versi terbuka dan `_terkunci` (abu-abu + gembok) |
| `ilustrasi/` | `ill_pyt_wajah` 512×512 dan `ill_pyt_utuh` 512×640, PNG transparan, dirender dari pyt.riv |
| `latar/` | `bg_bab1`–`bg_bab4` 1080×900 (PNG + WebP) dari panggung level 3, 4, 7, 12 tanpa tokoh. `bg_langit` 1080×2400 (SVG) |
| `identitas/` | `ill_logo` (wordmark Nunito Black jadi path), `ic_launcher_background` (SVG 108), `ic_launcher_foreground` (PNG 432, xxxhdpi) |

Animasi P1 (`anim_pyt_idle`, `anim_pyt_rayakan`, `anim_fx_confetti`, `anim_fx_peti`) ada sebagai artboard di pyt.riv. Kontraknya ada di `docs/04-kontrak-rive.md`.

Tidak dibuat di sini: XP melayang dan getar kartu (Compose), serta aset P2 dan P3.
