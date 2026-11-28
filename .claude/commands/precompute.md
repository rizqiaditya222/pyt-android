---
description: Jalankan ulang precompute untuk semua level di data/spec dan laporkan statistiknya
---
Jalankan precompute untuk semua berkas di data/spec:

```bash
cd tools/precompute && python precompute.py ../../data/spec/*.json ../../data/generated
```

Laporkan statistik per puzzle (susunan, jejak berbeda, benar, indentasi tidak sah). Kalau skrip gagal karena ada jejak tanpa aturan umpanBalik, tampilkan susunan dan jejaknya, lalu usulkan aturan umpanBalik baru untuk data/spec. Jangan menulis aturan tanpa persetujuanku. Setelah berhasil, salin ulang data ke android/app/src/main/assets/levels/ lewat task yang sudah ada dan jalankan unit test domain.
