"""Memeriksa soal latihan di data/spec dengan menjalankan kodenya memakai Python (docs/05 §Soal latihan).

Pemakaian:
    python verifikasi_soal.py ../../data/spec/L01.json ../../data/spec/L02.json ...
    python verifikasi_soal.py ../../data/spec            # semua Lxx.json di folder

Yang diperiksa:
  - bentuk: 7 soal per level, id berurutan Lxx-S1..S7, S7 misi yang merujuk puzzle level itu,
    jenis dan konsep dikenal, jawaban di dalam rentang pilihan, pilihan tidak kembar;
  - tebak_output: pilihan kunci sama dengan hasil eksekusi (keluaran, galat, jumlah aksi, atau
    urutan gerak dan ucapan; bila ada `kalimat`, kunci = kalimat urutan itu), dan setiap pengecoh berbeda;
  - papan (opsional, panggung L10): sama dengan syarat cabang if/elif/else di kode;
  - isi_rumpang: kunci memenuhi `harapan`, setiap pengecoh tidak;
  - lacak_variabel: setiap sel tabel (termasuk yang sudah terisi) sama dengan hasil eksekusi,
    kunci sama dengan nilai sel kosong, dan pengecoh berbeda;
  - cari_bug: kode asli galat atau tidak memenuhi `harapan`, `perbaikan` memenuhinya, baris yang
    diubah perbaikan adalah `barisSalah` (untuk tukar urutan: satu baris yang ikut berpindah, yang dijalankan terlalu cepat), wajib ada `pertanyaan`, dan bila kode asli galat, galatnya ada di `barisSalah`;
  - susun_blok: blok yang disusun sesuai urutan dan indentasinya menghasilkan `target.keluaran`;
  - kartu Kamus (data/kamus, di samping folder spec): satu kartu per konsep, contoh kodenya berjalan
    tanpa galat dan menghasilkan `keluaran` (dan `aksi` bila ada), dan `level` mengenalkan konsep itu.
Bila ada yang tidak sesuai, skrip keluar dengan kode 1 dan pesan per soal.
"""
import contextlib, difflib, io, json, os, re, sys

BATAS_LANGKAH = 1000
RUMPANG = "__"
TANPA_KELUARAN = "(tidak ada output)"
TIDAK_BERHENTI = "Tidak berhenti"
GALAT_UMUM = "Galat"

JENIS = {"tebak_output", "benar_salah", "isi_rumpang", "lacak_variabel", "cari_bug", "susun_blok", "misi"}

# Daftar konsep tetap (docs/05 §Konsep). Dipakai Review, statistik penguasaan, dan Kamus.
KONSEP = [
    "print", "teks", "variabel", "urutan", "ganti-nilai", "gabung-teks", "huruf-besar-kecil",
    "perintah-pyt", "boolean", "if", "indentasi", "perbandingan", "else", "elif", "for-range",
    "variabel-perulangan", "range-awal-akhir", "akumulator", "while", "if-dalam-perulangan",
]


class _Batas(Exception):
    pass


class _Pyt:
    """Perintah karakter. Setiap pemanggilan dicatat sebagai aksi."""

    def __init__(self, catat):
        for nama in ("jalan", "ke_kiri", "ke_kanan", "lompat", "kepak", "sapa", "hinggap", "ambil_telur"):
            setattr(self, nama, (lambda n: lambda: catat("aksi", n))(nama))


def jalankan(kode):
    """Menjalankan kode dan mengembalikan hasil, keluaran, aksi, urutan, dan potret variabel per baris."""
    r = {"hasil": "SELESAI", "galat": None, "barisGalat": None, "keluaran": [], "aksi": [], "urutan": [],
         "potret": [], "akhir": {}}

    def catat(jenis, nilai):
        r["urutan"].append(f"{jenis}:{nilai}")
        (r["aksi"] if jenis == "aksi" else r["keluaran"]).append(nilai)

    def cetak(*isi, sep=" ", end="\n"):
        catat("bicara", sep.join(str(x) for x in isi))

    def pelacak(frame, event, arg):
        if frame.f_code.co_filename != "<soal>":
            return None
        if event == "line":
            if len(r["potret"]) >= BATAS_LANGKAH:
                raise _Batas()
            r["potret"].append((frame.f_lineno, _variabel(frame.f_locals)))
        return pelacak

    try:
        objek = compile(kode, "<soal>", "exec")
    except SyntaxError as g:  # termasuk IndentationError
        r.update(hasil="GALAT_AWAL", galat=type(g).__name__, barisGalat=g.lineno)
        return r
    ruang = {"pyt": _Pyt(catat), "print": cetak}
    sys.settrace(pelacak)
    try:
        with contextlib.redirect_stdout(io.StringIO()):
            exec(objek, ruang)
    except _Batas:
        r["hasil"] = "BATAS_LANGKAH"
    except Exception as g:
        tb, baris = g.__traceback__, None
        while tb:
            if tb.tb_frame.f_code.co_filename == "<soal>":
                baris = tb.tb_lineno
            tb = tb.tb_next
        r.update(hasil="GALAT", galat=type(g).__name__, barisGalat=baris)
    finally:
        sys.settrace(None)
    r["akhir"] = _variabel(ruang)
    return r


def _variabel(ruang):
    return {k: v for k, v in ruang.items() if not k.startswith("__") and k not in ("pyt", "print")}


def teks_nilai(v):
    return str(v)


def tampilan_keluaran(r):
    """Hasil eksekusi dalam bentuk pilihan tebak_output."""
    if r["hasil"] == "BATAS_LANGKAH":
        return TIDAK_BERHENTI
    if r["galat"]:
        return r["galat"]
    return "\n".join(r["keluaran"]) if r["keluaran"] else TANPA_KELUARAN


def pilihan_cocok(pilihan, r, tampilan):
    if r["galat"] and pilihan == GALAT_UMUM:
        return True
    return pilihan == tampilan


def memenuhi(r, harapan):
    if r["hasil"] != "SELESAI":
        return False
    if "keluaran" in harapan and r["keluaran"] != harapan["keluaran"]:
        return False
    if "aksi" in harapan and r["aksi"] != harapan["aksi"]:
        return False
    for nama, nilai in harapan.get("variabel", {}).items():
        if r["akhir"].get(nama) != nilai:
            return False
    return True


def ringkas(r):
    if r["hasil"] != "SELESAI":
        return f"{r['hasil']} {r['galat'] or ''} baris {r['barisGalat']}".strip()
    return f"keluaran={r['keluaran']} aksi={r['aksi']}"


# ---- pemeriksaan per jenis ----

def kalimat_urutan(urutan, k):
    """Teks pilihan "Apa yang dilakukan Pyt?" dari urutan eksekusi (field soal `kalimat`, docs/05 §Varian soal).

    k: {"aksi:<perintah>": teks, "bicara": teks berisi {ucapan}, "kosong": teks bila tidak ada apa-apa,
        "ulang": teks berisi {teks} dan {kali} untuk langkah sama yang berurutan (bawaan "{teks} {kali} kali"),
        "gabung": pemisah (bawaan ", lalu ")}. Huruf pertama hasilnya dibuat kapital.
    """
    if not urutan:
        teks = k["kosong"]
    else:
        bagian = []
        for u in urutan:
            jenis, nilai = u.split(":", 1)
            if u in k:
                t = k[u]
            elif jenis == "bicara" and "bicara" in k:
                t = k["bicara"].replace("{ucapan}", nilai)
            else:
                raise KeyError(f"kalimat untuk {u!r} belum ada")
            if bagian and bagian[-1][0] == t:
                bagian[-1][1] += 1
            else:
                bagian.append([t, 1])
        ulang = k.get("ulang", "{teks} {kali} kali")
        teks = k.get("gabung", ", lalu ").join(
            t if n == 1 else ulang.replace("{teks}", t).replace("{kali}", str(n)) for t, n in bagian)
    return teks[:1].upper() + teks[1:]


def periksa_tebak_output(s, salah):
    r = jalankan(s["kode"])
    v = s.get("verifikasi", {})
    kunci = s["pilihan"][s["jawaban"]]
    if "urutan" in v:
        if r["urutan"] != v["urutan"]:
            salah(f"urutan eksekusi {r['urutan']} tidak sama dengan verifikasi.urutan {v['urutan']}")
        if "kalimat" in s:
            teks = kalimat_urutan(r["urutan"], s["kalimat"])
            if kunci != teks:
                salah(f"kunci {kunci!r} tidak sama dengan kalimat urutan {teks!r}")
            for i, p in enumerate(s["pilihan"]):
                if i != s["jawaban"] and p == teks:
                    salah(f"pengecoh {p!r} sama dengan kalimat urutan")
        return
    if "jumlahAksi" in v:
        tampilan = TIDAK_BERHENTI if r["hasil"] == "BATAS_LANGKAH" else str(len(r["aksi"]))
        if r["hasil"] not in ("SELESAI", "BATAS_LANGKAH"):
            salah(f"kode galat: {ringkas(r)}")
    else:
        tampilan = tampilan_keluaran(r)
    if not pilihan_cocok(kunci, r, tampilan):
        salah(f"kunci {kunci!r} tidak sama dengan hasil {tampilan!r}")
    for i, p in enumerate(s["pilihan"]):
        if i != s["jawaban"] and pilihan_cocok(p, r, tampilan):
            salah(f"pengecoh {p!r} juga sama dengan hasil {tampilan!r}")


def periksa_isi_rumpang(s, salah):
    if s["kode"].count(RUMPANG) != 1:
        salah(f"kode harus memuat tepat satu {RUMPANG}")
        return
    for i, p in enumerate(s["pilihan"]):
        r = jalankan(s["kode"].replace(RUMPANG, p))
        ok = memenuhi(r, s["harapan"])
        if i == s["jawaban"] and not ok:
            salah(f"kunci {p!r} tidak memenuhi harapan: {ringkas(r)}")
        if i != s["jawaban"] and ok:
            salah(f"pengecoh {p!r} juga memenuhi harapan")


def _potret_setelah_baris(r, n):
    for k, (baris, _) in enumerate(r["potret"]):
        if baris == n:
            return r["potret"][k + 1][1] if k + 1 < len(r["potret"]) else r["akhir"]
    raise ValueError(f"baris {n} tidak pernah dijalankan")


def _potret_akhir_putaran(r, kode, k):
    """Keadaan di akhir putaran k: saat kepala perulangan diperiksa untuk kali ke-(k+1), atau akhir program."""
    kepala = next(i for i, b in enumerate(kode.split("\n"), start=1) if re.match(r"\s*(for|while)\b", b))
    kunjungan = [v for baris, v in r["potret"] if baris == kepala]
    return kunjungan[k] if k < len(kunjungan) else r["akhir"]


def _nilai_ekspresi(ekspresi, ruang):
    return teks_nilai(eval(ekspresi, {}, dict(ruang)))


def periksa_lacak(s, salah):
    r = jalankan(s["kode"])
    if r["hasil"] != "SELESAI":
        salah(f"kode tidak selesai: {ringkas(r)}")
        return
    kunci = s["pilihan"][s["jawaban"]]
    t = s.get("tabel")
    if t:
        kosong = [(i, j) for i, row in enumerate(t["baris"]) for j, sel in enumerate(row) if sel is None]
        if len(kosong) != 1:
            salah(f"tabel harus punya tepat satu sel kosong, ada {len(kosong)}")
            return
        if any(len(row) != len(t["kolom"]) for row in t["baris"]):
            salah("jumlah sel per baris tidak sama dengan jumlah kolom")
            return
        sebenarnya = None
        for i, row in enumerate(t["baris"]):
            for j in range(1, len(row)):
                try:
                    if t["jenis"] == "kondisi":
                        nilai = _nilai_ekspresi(row[0], r["akhir"])
                    elif t["jenis"] == "setelahBaris":
                        nilai = _nilai_ekspresi(t["kolom"][j], _potret_setelah_baris(r, int(row[0])))
                    elif t["jenis"] == "putaran":
                        nilai = _nilai_ekspresi(t["kolom"][j], _potret_akhir_putaran(r, s["kode"], int(row[0])))
                    else:
                        salah(f"tabel.jenis {t['jenis']!r} tidak dikenal")
                        return
                except Exception as g:
                    salah(f"sel baris {i + 1} kolom {j + 1} tidak bisa dihitung: {g}")
                    continue
                if row[j] is None:
                    sebenarnya = nilai
                elif row[j] != nilai:
                    salah(f"sel baris {i + 1} kolom {t['kolom'][j]!r} tertulis {row[j]!r}, hasil eksekusi {nilai!r}")
    else:
        v = s.get("verifikasi", {})
        if "ekspresi" in v:
            sebenarnya = _nilai_ekspresi(v["ekspresi"], r["akhir"])
        elif "hitungBaris" in v:
            sebenarnya = str(sum(1 for baris, _ in r["potret"] if baris == v["hitungBaris"]))
        else:
            salah("lacak_variabel tanpa tabel butuh verifikasi.ekspresi atau verifikasi.hitungBaris")
            return
    if sebenarnya is None:
        return
    if kunci != sebenarnya:
        salah(f"kunci {kunci!r} tidak sama dengan hasil eksekusi {sebenarnya!r}")
    for i, p in enumerate(s["pilihan"]):
        if i != s["jawaban"] and p == sebenarnya:
            salah(f"pengecoh {p!r} sama dengan hasil eksekusi")


def baris_berubah(asli, perbaikan):
    """Nomor baris kode asli yang diganti atau dihapus oleh perbaikan."""
    a, b = asli.split("\n"), perbaikan.split("\n")
    berubah = set()
    for op, i1, i2, _, _ in difflib.SequenceMatcher(None, a, b, autojunk=False).get_opcodes():
        if op in ("replace", "delete"):
            berubah.update(range(i1 + 1, i2 + 1))
    return berubah


def baris_salah(s):
    """`barisSalah` boleh satu nomor atau daftar nomor (baris yang tertukar); hasilnya himpunan."""
    b = s["barisSalah"]
    return set(b) if isinstance(b, list) else {b}


def periksa_cari_bug(s, salah):
    n = len(s["kode"].split("\n"))
    target = baris_salah(s)
    if not target or not all(isinstance(x, int) and 1 <= x <= n for x in target):
        salah(f"barisSalah {s['barisSalah']} di luar 1..{n}")
        return
    if not s.get("pertanyaan"):
        # Tanpa tujuan yang tertulis, program yang berjalan normal tidak bisa disebut salah.
        salah("cari_bug butuh pertanyaan yang menyebut hasil yang seharusnya")
    asli = jalankan(s["kode"])
    harapan = s.get("harapan", {})
    if memenuhi(asli, harapan):
        salah(f"kode asli tidak salah: {ringkas(asli)}")
    if asli["galat"] and asli["barisGalat"] not in target:
        salah(f"kode asli galat di baris {asli['barisGalat']} ({asli['galat']}), bukan baris {sorted(target)}")
    baik = jalankan(s["perbaikan"])
    if not memenuhi(baik, harapan):
        salah(f"perbaikan tidak memenuhi harapan: {ringkas(baik)}")
    a, b = s["kode"].split("\n"), s["perbaikan"].split("\n")
    if sorted(a) == sorted(b) and len(a) == len(b):
        # Perbaikan hanya menukar urutan baris: barisSalah satu baris yang ikut berpindah
        # (baris yang dijalankan terlalu cepat); pertanyaan harus menyebutnya.
        pindah = {i + 1 for i in range(len(a)) if a[i] != b[i]}
        if len(target) != 1 or not target <= pindah:
            salah(f"perbaikan memindahkan baris {sorted(pindah)}, barisSalah harus satu baris di antaranya, bukan {sorted(target)}")
        return
    berubah = baris_berubah(s["kode"], s["perbaikan"])
    if berubah != target:
        salah(f"perbaikan mengubah baris {sorted(berubah)}, bukan baris {sorted(target)}")


def periksa_susun_blok(s, salah):
    kode = "\n".join("    " * b.get("indent", 0) + b["kode"] for b in s["blok"])
    if len(s["blok"]) != s["jumlahBaris"]:
        salah(f"jumlahBaris {s['jumlahBaris']} tidak sama dengan jumlah blok jawaban {len(s['blok'])}")
    r = jalankan(kode)
    if not memenuhi(r, {"keluaran": s["target"]["keluaran"]}):
        salah(f"blok jawaban tidak menghasilkan target: {ringkas(r)}")


PAPAN_LAINNYA = "lainnya"
PAPAN_KOSONG = "–"
JUMLAH_PAPAN = 3


def papan_dari_kode(kode):
    """Isi tiga papan panggung `level 6` (kiri, tengah, kanan) dari cabang tingkat teratas kode.

    Cabang ke-n mengisi papan ke-n, sama dengan letak jalan di misi L10: `if/elif <variabel> <syarat>:` -> syarat
    tanpa nama variabelnya (mis. "< 5"), `else:` -> "lainnya", papan tanpa cabang -> "–".
    """
    hasil = []
    for baris in kode.split("\n"):
        m = re.match(r"(?:if|elif)\s+\w+\s*(.+?)\s*:\s*$", baris)
        if m:
            hasil.append(m.group(1))
        elif re.match(r"else\s*:\s*$", baris):
            hasil.append(PAPAN_LAINNYA)
    return (hasil + [PAPAN_KOSONG] * JUMLAH_PAPAN)[:JUMLAH_PAPAN] if hasil else []


def periksa_papan(s, salah):
    harus = papan_dari_kode(s.get("kode", ""))
    if not harus:
        salah("papan hanya untuk soal yang kodenya punya cabang if/elif/else")
    elif s["papan"] != harus:
        salah(f"papan {s['papan']} tidak sama dengan cabang kode {harus}")


PERIKSA = {
    "tebak_output": periksa_tebak_output,
    "isi_rumpang": periksa_isi_rumpang,
    "lacak_variabel": periksa_lacak,
    "cari_bug": periksa_cari_bug,
    "susun_blok": periksa_susun_blok,
}


def periksa_level(spec):
    pesan = []
    level = spec["id"]
    soal = spec.get("soal")
    if not soal:
        return [f"{level}: tidak ada soal"]
    if len(soal) != 7:
        pesan.append(f"{level}: jumlah soal {len(soal)}, seharusnya 7")
    puzzle_ids = {p["id"] for p in spec.get("puzzle", [])}
    for urut, s in enumerate(soal, start=1):
        sid = s.get("id", f"#{urut}")

        def salah(m, sid=sid):
            pesan.append(f"{sid}: {m}")

        if sid != f"{level}-S{urut}":
            salah(f"id seharusnya {level}-S{urut}")
        jenis = s.get("jenis")
        if jenis not in JENIS:
            salah(f"jenis {jenis!r} tidak dikenal")
            continue
        if (urut == 7) != (jenis == "misi"):
            salah("misi harus tepat di S7")
        if jenis == "misi":
            if s.get("puzzle") not in puzzle_ids:
                salah(f"puzzle {s.get('puzzle')!r} tidak ada di level ini")
            continue
        if s.get("konsep") not in KONSEP:
            salah(f"konsep {s.get('konsep')!r} tidak ada di daftar konsep")
        if not isinstance(s.get("umpanBalik"), str) or not s["umpanBalik"].strip():
            salah("umpanBalik kosong")
        if "bingkai" in s and (not isinstance(s["bingkai"], str) or not s["bingkai"].strip()):
            salah("bingkai kosong (hapus field bila belum diisi)")
        if "petunjuk" in s and (jenis != "susun_blok" or not s["petunjuk"]
                                or not all(isinstance(x, str) and x.strip() for x in s["petunjuk"])):
            salah("petunjuk hanya untuk susun_blok, berupa daftar teks yang tidak kosong")
        if jenis == "benar_salah":
            if not isinstance(s.get("jawaban"), bool) or not s.get("pernyataan"):
                salah("benar_salah butuh pernyataan dan jawaban true/false")
            continue
        if "pilihan" in s or jenis in ("tebak_output", "isi_rumpang", "lacak_variabel"):
            p = s.get("pilihan", [])
            if len(p) < 2 or len(set(p)) != len(p):
                salah("pilihan minimal 2 dan tidak boleh kembar")
                continue
            if not isinstance(s.get("jawaban"), int) or not 0 <= s["jawaban"] < len(p):
                salah("jawaban harus indeks pilihan")
                continue
        try:
            PERIKSA[jenis](s, salah)
            if "papan" in s:
                periksa_papan(s, salah)
        except Exception as g:  # data rusak: laporkan, jangan berhenti di soal pertama
            salah(f"pemeriksaan gagal: {type(g).__name__}: {g}")
    return pesan


KOLOM_KAMUS = ("konsep", "level", "judul", "ringkas", "penjelasan", "contoh", "keluaran", "ingat")


def periksa_kamus(folder, konsep_level):
    """Kartu Kamus (docs/08 M12). `konsep_level`: konsep -> level pertama yang memakainya di soal."""
    pesan, ada = [], set()
    for nama in sorted(os.listdir(folder)):
        if not nama.endswith(".json"):
            continue
        k = json.load(open(os.path.join(folder, nama), encoding="utf-8"))
        konsep = k.get("konsep")

        def salah(m, konsep=konsep):
            pesan.append(f"kamus {konsep}: {m}")

        kurang = [f for f in KOLOM_KAMUS if not k.get(f) and f != "keluaran"]
        if kurang:
            salah(f"field kosong: {', '.join(kurang)}")
            continue
        if konsep not in KONSEP:
            salah("konsep tidak ada di daftar konsep")
            continue
        if nama != f"{konsep}.json":
            salah(f"nama berkas seharusnya {konsep}.json")
        if konsep in ada:
            salah("kartu kembar")
        ada.add(konsep)
        if konsep in konsep_level and konsep_level[konsep] != k["level"]:
            salah(f"level {k['level']}, padahal konsep ini pertama dipakai di {konsep_level[konsep]}")
        r = jalankan(k["contoh"])
        if r["hasil"] != "SELESAI":
            salah(f"contoh tidak berjalan: {ringkas(r)}")
        elif r["keluaran"] != k["keluaran"] or r["aksi"] != k.get("aksi", []):
            salah(f"contoh menghasilkan {ringkas(r)}, kartu menulis keluaran={k['keluaran']} aksi={k.get('aksi', [])}")
    for konsep in KONSEP:
        if konsep not in ada:
            pesan.append(f"kamus: kartu untuk {konsep} belum ada")
    return pesan


def berkas_dari(argumen):
    for a in argumen:
        if os.path.isdir(a):
            for nama in sorted(os.listdir(a)):
                if re.fullmatch(r"L\d+\.json", nama):
                    yield os.path.join(a, nama)
        else:
            yield a


def main(argumen):
    semua, jumlah, konsep_level = [], 0, {}
    for path in berkas_dari(argumen):
        spec = json.load(open(path, encoding="utf-8"))
        for s in spec.get("soal", []):
            if s.get("konsep") and s["konsep"] not in konsep_level:
                konsep_level[s["konsep"]] = spec["id"]
        pesan = periksa_level(spec)
        n = sum(1 for s in spec.get("soal", []) if s.get("jenis") != "misi")
        jumlah += n
        print(f"{spec['id']}: {n} soal latihan, {'OK' if not pesan else f'{len(pesan)} masalah'}")
        semua += pesan
    folder_spec = next((a for a in argumen if os.path.isdir(a)), None)
    kamus = folder_spec and os.path.join(folder_spec, "..", "kamus")
    if kamus and os.path.isdir(kamus):
        pesan = periksa_kamus(kamus, konsep_level)
        print(f"Kamus: {'OK' if not pesan else f'{len(pesan)} masalah'}")
        semua += pesan
    for p in semua:
        print("  -", p)
    print(f"Total {jumlah} soal latihan, {len(semua)} masalah.")
    return 1 if semua else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:] or [os.path.join(os.path.dirname(__file__), "..", "..", "data", "spec")]))
