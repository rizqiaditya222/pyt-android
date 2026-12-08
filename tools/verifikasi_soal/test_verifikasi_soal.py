"""Uji kalimat urutan dan papan jalan L10 (docs/05 §Soal latihan). Jalankan: python -m unittest test_verifikasi_soal"""
import unittest

import verifikasi_soal as vs

K = {"aksi:kepak": "Pyt mengepak", "aksi:sapa": "Pyt menyapa", "bicara": "Pyt berkata {ucapan}", "kosong": "Pyt diam saja"}


class KalimatUrutan(unittest.TestCase):
    def test_kosong(self):
        self.assertEqual("Pyt diam saja", vs.kalimat_urutan([], K))

    def test_langkah_sama_digabung_dan_dipisah_lalu(self):
        self.assertEqual(
            "Pyt mengepak 2 kali, lalu Pyt menyapa, lalu Pyt mengepak",
            vs.kalimat_urutan(["aksi:kepak", "aksi:kepak", "aksi:sapa", "aksi:kepak"], K),
        )

    def test_bicara_memakai_ucapan_dan_huruf_pertama_kapital(self):
        self.assertEqual("Pyt berkata Selesai", vs.kalimat_urutan(["bicara:Selesai"], K))
        self.assertEqual("Belok kiri", vs.kalimat_urutan(["aksi:ke_kiri"], {"aksi:ke_kiri": "belok kiri"}))

    def test_aksi_tanpa_kalimat_ditolak(self):
        with self.assertRaises(KeyError):
            vs.kalimat_urutan(["aksi:lompat"], K)


class Papan(unittest.TestCase):
    def test_if_elif_else(self):
        kode = "angka = 7\nif angka < 5:\n    pyt.ke_kiri()\nelif angka > 5:\n    pyt.jalan()\nelse:\n    pyt.ke_kanan()"
        self.assertEqual(["< 5", "> 5", "lainnya"], vs.papan_dari_kode(kode))

    def test_cabang_kurang_diisi_strip(self):
        kode = "angka = 9\nif angka > 5:\n    print(\"a\")\nelif angka > 8:\n    print(\"b\")"
        self.assertEqual(["> 5", "> 8", "–"], vs.papan_dari_kode(kode))

    def test_tanpa_cabang_dan_cabang_bersarang_diabaikan(self):
        self.assertEqual([], vs.papan_dari_kode("print(7 > 5)"))
        self.assertEqual([], vs.papan_dari_kode("for i in range(2):\n    if i > 0:\n        print(i)"))

    def test_periksa_papan(self):
        salah = []
        s = {"kode": "x = 1\nif x < 3:\n    pyt.jalan()\nelse:\n    pyt.ke_kanan()", "papan": ["< 3", "lainnya", "–"]}
        vs.periksa_papan(s, salah.append)
        self.assertEqual([], salah)
        vs.periksa_papan({**s, "papan": ["< 5", "lainnya", "–"]}, salah.append)
        vs.periksa_papan({"kode": "print(1)", "papan": ["7", "7", "7"]}, salah.append)
        self.assertEqual(2, len(salah))


if __name__ == "__main__":
    unittest.main()
