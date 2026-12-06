"""Precompute jejak eksekusi untuk satu level.

Pemakaian:
    python precompute.py ../../data/spec/L01.json ../../data/generated

Keluaran: <out>/<id level>.jejak.json berisi
  - susunan: peta kunci susunan -> id jejak
  - jejak:   id jejak -> {hasil, peristiwa, keluaran, galat, barisGalat, umpanBalik}
  Peristiwa ditulis ringkas (docs/05 §Peristiwa): BARIS = nomor baris saja, peristiwa lain
  = [kode, baris, nilai] (nilai dihilangkan bila kosong). Berkas ditulis tanpa indentasi.

Aturan:
  - Kunci susunan per baris = "<kunci blok>:<indent>[:<token>]", digabung dengan "|".
    Kunci blok = field "kunci" bila ada (untuk blok kembar), selain itu "id".
  - Indentasi dinilai lebih dulu dengan aturan struktural (indentasi_sah), sama dengan
    aplikasi: baris 1 rata kiri, baris sesudah ":" bergeser tepat satu langkah, baris lain
    tidak boleh bergeser lebih jauh dari baris sebelumnya, dan baris terakhir tidak berakhir ":".
    Susunan yang melanggar tidak disimpan (aplikasi menolaknya secara lokal sebagai
    IndentationError). Susunan yang lolos aturan dijamin tidak ditolak Python karena indentasi.
  - Setiap jejak wajib cocok dengan satu aturan umpanBalik. Bila tidak, skrip gagal (KNF-02).
  - target.urutan (opsional): gerak dan ucapan dinilai sebagai satu urutan, mis.
    ["bicara:Halo", "aksi:jalan"]. Tanpa urutan, keluaran dan aksi dinilai terpisah.
  - kodeAwal (opsional): baris tetap dari lingkungan yang dijalankan sebelum susunan.
    Nomor baris di jejak dihitung dari baris susunan pertama (baris kodeAwal = 0).
  - Soal latihan `susun_blok` (spec["soal"]) diproses dengan kunci susunan dan aturan indentasi
    yang sama, lalu ditulis ke "latihan" dengan peristiwa tetapi tanpa aturan umpan balik (umpan
    baliknya satu kalimat di spec). Kunci "latihan" hanya ditulis bila level punya soal susun_blok.
  - Soal latihan berkode lainnya (tebak_output, lacak_variabel, isi_rumpang, cari_bug) mendapat
    jejak peragaan di "peragaanSoal": id soal -> daftar entri per varian (0 = soal asli, sisanya
    dari <level>.varian.json bila ada). Lihat `peragaan_soal`.
  - Perulangan tanpa akhir (BATAS_LANGKAH): peristiwa disimpan sampai PUTARAN_DISIMPAN putaran
    (baris melompat mundur), lalu PE-11. Aplikasi hanya memeragakan 3 putaran.
  - Blok `sintaksSalah: true` (K22, mis. `if tinggi = 2:` di L12): susunan berindentasi sah yang
    memakainya tidak disimpan. Precompute memastikan Python menolaknya dengan SyntaxError tepat di
    baris blok itu, dan aplikasi menilainya lokal seperti indentasi (statistik.sintaksSalah).
"""
import itertools, json, os, sys
from pelacak import jalankan

RUMPANG = "__"
PUTARAN_DISIMPAN = 5


def blok_semua(p):
    return p["blok"] + p.get("pengecoh", [])


def kunci_blok(b):
    return b.get("kunci", b["id"])


def indent_sah_semua(titik_dua, mx):
    """Semua kombinasi indentasi yang lolos `indentasi_sah`, urut leksikografis seperti itertools.product.

    titik_dua[i]: baris i berakhiran ":". Baris pertama 0, sesudah ":" tepat satu lebih dalam,
    selain itu tidak lebih dalam dari baris sebelumnya, dan baris terakhir tidak berakhiran ":".
    """
    n = len(titik_dua)

    def turun(i, sebelum, jalur):
        if i == n:
            if not titik_dua[-1]:
                yield tuple(jalur)
            return
        if i == 0:
            calon = [0]
        elif titik_dua[i - 1]:
            calon = [sebelum + 1] if sebelum + 1 <= mx else []
        else:
            calon = range(sebelum + 1)
        for ind in calon:
            jalur.append(ind)
            yield from turun(i + 1, ind, jalur)
            jalur.pop()

    return turun(0, 0, [])


def susunan_semua(p, statistik):
    """Susunan berindentasi sah: (kunci, kode, blok berurutan).

    Susunan yang ditolak aturan indentasi tidak dibangkitkan satu per satu (L12 punya 165 juta),
    tetapi dihitung ke statistik["indentasiTidakSah"]. Hasilnya, termasuk urutannya, sama dengan
    membangkitkan semua kombinasi lalu menyaring dengan `indentasi_sah`.
    """
    bloks = blok_semua(p)
    n, mx = p["jumlahBaris"], p["indentMaksimal"]
    lihat = set()
    for urut in itertools.permutations(bloks, n):
        pilihan_token = []
        for b in urut:
            r = b.get("rumpang")
            pilihan_token.append(r["pilihan"] if r and RUMPANG in b["kode"] else [None])
        for tokens in itertools.product(*pilihan_token):
            # Blok berkunci sama menghasilkan kunci susunan yang sama untuk semua indentasi.
            kelompok = tuple((kunci_blok(b), t) for b, t in zip(urut, tokens))
            if kelompok in lihat:
                continue
            lihat.add(kelompok)
            kode_baris = [b["kode"].replace(RUMPANG, t) if t is not None else b["kode"] for b, t in zip(urut, tokens)]
            sah = 0
            for ind in indent_sah_semua([k.rstrip().endswith(":") for k in kode_baris], mx):
                sah += 1
                kunci = "|".join(f"{kb}:{i}" + (f":{t}" if t is not None else "") for (kb, t), i in zip(kelompok, ind))
                kode = "\n".join(("    " * i) + k for k, i in zip(kode_baris, ind)) + "\n"
                yield kunci, kode, urut
            statistik["indentasiTidakSah"] += (mx + 1) ** n - sah


def urutan_dari(peristiwa):
    """Gerak (PE-01) dan ucapan (PE-04) dalam urutan terjadinya, mis. ["bicara:Halo", "aksi:jalan"]."""
    return [("aksi:" if e["jenis"] == "PE-01" else "bicara:") + str(e["nilai"])
            for e in peristiwa if e["jenis"] in ("PE-01", "PE-04")]


def indentasi_sah(kode):
    """Aturan struktural indentasi (docs/05). Mengembalikan nomor baris pertama yang salah, atau None."""
    baris = [b for b in kode.split("\n") if b.strip()]
    sebelum, titik_dua = 0, False
    for i, b in enumerate(baris, start=1):
        ind = (len(b) - len(b.lstrip(" "))) // 4
        if i == 1 and ind != 0:
            return 1
        if titik_dua and ind != sebelum + 1:
            return i
        if not titik_dua and ind > sebelum:
            return i
        sebelum, titik_dua = ind, b.rstrip().endswith(":")
    return len(baris) if titik_dua else None


def nilai_hasil(p, peristiwa, hasil):
    if hasil != "SELESAI":
        return hasil
    t = p["target"]
    if "urutan" in t:
        return "BENAR" if urutan_dari(peristiwa) == t["urutan"] else "SALAH"
    keluaran = [e["nilai"] for e in peristiwa if e["jenis"] == "PE-04"]
    aksi = [e["nilai"] for e in peristiwa if e["jenis"] == "PE-01"]
    ok = True
    if "keluaran" in t:
        ok &= keluaran == t["keluaran"]
    if "aksi" in t:
        ok &= aksi == t["aksi"]
    return "BENAR" if ok else "SALAH"


def baris_penyebab(p, peristiwa, j):
    """Baris yang ditandai pada umpan balik.

    GALAT/GALAT_AWAL: baris galat. SALAH: baris keluaran atau aksi pertama yang
    menyimpang dari target, atau baris terakhir bila jejak berhenti terlalu cepat.
    BENAR: tidak ada.
    """
    if j["hasil"] in ("GALAT", "GALAT_AWAL"):
        return j["barisGalat"]
    if j["hasil"] != "SALAH":
        return None
    t = p["target"]
    if "urutan" in t:
        ev = [e for e in peristiwa if e["jenis"] in ("PE-01", "PE-04")]
        seq = urutan_dari(peristiwa)
        for i, e in enumerate(ev):
            if i >= len(t["urutan"]) or seq[i] != t["urutan"][i]:
                return e["baris"]
        if ev:
            return ev[-1]["baris"]
        baris = [e["baris"] for e in peristiwa if e["jenis"] == "BARIS"]
        return baris[-1] if baris else None
    for jenis, kunci in (("PE-04", "keluaran"), ("PE-01", "aksi")):
        if kunci not in t:
            continue
        ev = [e for e in peristiwa if e["jenis"] == jenis]
        for i, e in enumerate(ev):
            if i >= len(t[kunci]) or e["nilai"] != t[kunci][i]:
                return e["baris"]
        if len(ev) < len(t[kunci]) and ev:
            return ev[-1]["baris"]
    baris = [e["baris"] for e in peristiwa if e["jenis"] == "BARIS"]
    return baris[-1] if baris else None


def cocok(aturan, j):
    c = aturan["cocok"]
    if c.get("hasil") and c["hasil"] != j["hasil"]:
        return False
    if "galat" in c and c["galat"] != j["galat"]:
        return False
    if "keluaran" in c and c["keluaran"] != j["keluaran"]:
        return False
    if "keluaranMemuat" in c and c["keluaranMemuat"] not in j["keluaran"]:
        return False
    aksi = [e["nilai"] for e in j["peristiwa"] if e["jenis"] == "PE-01"]
    if "aksi" in c and c["aksi"] != aksi:
        return False
    if "aksiMemuat" in c and c["aksiMemuat"] not in aksi:
        return False
    if "urutan" in c and c["urutan"] != urutan_dari(j["peristiwa"]):
        return False
    return True


def potong_putaran(peristiwa):
    """Peristiwa perulangan tanpa akhir sampai PUTARAN_DISIMPAN putaran, ditambah PE-11.

    Putaran baru = peristiwa BARIS yang barisnya sama atau di atas baris sebelumnya, aturan yang
    sama dengan SusunLangkahPeragaan di aplikasi.
    """
    hasil, sebelum, putaran = [], None, 0
    for e in peristiwa:
        if e["jenis"] == "BARIS":
            if sebelum is not None and e["baris"] <= sebelum:
                putaran += 1
                if putaran >= PUTARAN_DISIMPAN:
                    break
            sebelum = e["baris"]
        hasil.append(e)
    return hasil + [e for e in peristiwa if e["jenis"] == "PE-11"]


def ringkas(peristiwa):
    """Bentuk tersimpan: BARIS -> nomor baris, lainnya -> [kode, baris, nilai]."""
    hasil = []
    for e in peristiwa:
        if e["jenis"] == "BARIS":
            hasil.append(e["baris"])
        else:
            hasil.append([e["jenis"], e["baris"]] + ([] if e["nilai"] is None else [e["nilai"]]))
    return hasil


def baris_sintaks_salah(urut):
    """Nomor baris (1..n) blok `sintaksSalah` pertama dalam susunan, atau None."""
    return next((i for i, b in enumerate(urut, start=1) if b.get("sintaksSalah")), None)


def geser_baris(peristiwa, offset):
    """Nomor baris relatif terhadap baris susunan pertama. Baris kodeAwal menjadi 0."""
    if not offset:
        return peristiwa
    return [dict(e, baris=None if e["baris"] is None else max(0, e["baris"] - offset)) for e in peristiwa]


def proses_latihan(s):
    """Jejak ringkas soal latihan susun_blok: hasil, keluaran, dan galat per susunan."""
    p = {"blok": s["blok"], "pengecoh": s.get("pengecoh", []), "jumlahBaris": s["jumlahBaris"],
         "indentMaksimal": s.get("indentMaksimal", 0), "target": s["target"]}
    susunan, jejak, isi_ke_id = {}, {}, {}
    hitung = {"indentasiTidakSah": 0}
    for kunci, kode, _ in susunan_semua(p, hitung):
        peristiwa, h = jalankan(kode)
        if h == "GALAT_AWAL" and peristiwa[0]["nilai"] in ("IndentationError", "TabError"):
            raise SystemExit(f"{s['id']}: susunan {kunci} lolos aturan indentasi tetapi ditolak Python: {peristiwa}")
        if any(e["jenis"] == "PE-01" for e in peristiwa):
            raise SystemExit(f"{s['id']}: susun_blok latihan tidak boleh memakai perintah pyt (susunan {kunci})")
        j = {
            "hasil": nilai_hasil(p, peristiwa, h),
            "keluaran": [e["nilai"] for e in peristiwa if e["jenis"] == "PE-04"],
            "galat": next((e["nilai"] for e in peristiwa if e["jenis"] in ("PE-09", "PE-10")), None),
            "barisGalat": next((e["baris"] for e in peristiwa if e["jenis"] in ("PE-09", "PE-10")), None),
        }
        j["barisPenyebab"] = baris_penyebab(p, peristiwa, j)
        # Untuk tombol "Lihat Pyt menjalankannya". Keluaran di atas tetap dari jejak lengkap.
        j["peristiwa"] = ringkas(potong_putaran(peristiwa) if h == "BATAS_LANGKAH" else peristiwa)
        isi = json.dumps(j, sort_keys=True, ensure_ascii=False)
        if isi not in isi_ke_id:
            isi_ke_id[isi] = f"j{len(isi_ke_id) + 1}"
            jejak[isi_ke_id[isi]] = j
        susunan[kunci] = isi_ke_id[isi]
    benar = [k for k, v in susunan.items() if jejak[v]["hasil"] == "BENAR"]
    if not benar:
        raise SystemExit(f"{s['id']}: tidak ada susunan BENAR")
    indent_tidak_sah = hitung["indentasiTidakSah"]
    print(f"{s['id']}: {len(susunan)} susunan, {len(jejak)} jejak, {len(benar)} benar, {indent_tidak_sah} indentasi tidak sah")
    return {"susunan": susunan, "jejak": jejak,
            "statistik": {"susunan": len(susunan), "jejakBerbeda": len(jejak),
                          "susunanBenar": len(benar), "indentasiTidakSah": indent_tidak_sah}}


def jejak_peragaan(kode):
    """Jejak ringkas satu program soal latihan untuk diperagakan (peragaanSoal).

    hasil: SELESAI, GALAT, GALAT_AWAL, atau BATAS_LANGKAH. Soal latihan tidak punya target,
    jadi tidak ada BENAR/SALAH di sini: benar-salahnya ditentukan jawaban pemain.
    """
    peristiwa, h = jalankan(kode if kode.endswith("\n") else kode + "\n")
    if h == "BATAS_LANGKAH":
        peristiwa = potong_putaran(peristiwa)
    galat = next((e for e in peristiwa if e["jenis"] in ("PE-09", "PE-10")), None)
    return {
        "hasil": h,
        "peristiwa": ringkas(peristiwa),
        "keluaran": [e["nilai"] for e in peristiwa if e["jenis"] == "PE-04"],
        "galat": galat["nilai"] if galat else None,
        "barisGalat": galat["baris"] if galat else None,
    }


def peragaan_soal(s):
    """Entri peragaanSoal untuk satu soal (satu varian), atau None bila soal tanpa kode.

    tebak_output, lacak_variabel: "utama" = kode soal.
    isi_rumpang: "utama" = kode dengan jawaban benar, "perPilihan" = satu jejak per pilihan.
    cari_bug: "utama" = kode berbug, "perbaikan" = kode yang sudah diperbaiki.
    susun_blok dan benar_salah tidak di sini (susun_blok memakai jejak "latihan").
    """
    jenis = s["jenis"]
    if jenis in ("tebak_output", "lacak_variabel"):
        return {"utama": jejak_peragaan(s["kode"])}
    if jenis == "isi_rumpang":
        per = [jejak_peragaan(s["kode"].replace(RUMPANG, p)) for p in s["pilihan"]]
        return {"utama": per[s["jawaban"]], "perPilihan": per}
    if jenis == "cari_bug":
        return {"utama": jejak_peragaan(s["kode"]),
                "perbaikan": jejak_peragaan(s["perbaikan"])}
    return None


def proses_peragaan_soal(spec, varian):
    """peragaanSoal: id soal -> daftar entri per varian (indeks 0 = soal asli di spec).

    varian: id soal -> daftar soal varian (isi Lxx.varian.json), boleh kosong.
    """
    hasil = {}
    for s in spec.get("soal", []):
        entri = peragaan_soal(s)
        if entri is None:
            continue
        daftar = [entri] + [peragaan_soal(v) for v in varian.get(s["id"], [])]
        hasil[s["id"]] = daftar
    return hasil


def baca_varian(out_dir, level_id):
    """Isi <out>/<level>.varian.json (keluaran tools/varian_soal), atau {} bila belum ada."""
    path = os.path.join(out_dir, f"{level_id}.varian.json")
    if not os.path.exists(path):
        return {}
    return json.load(open(path, encoding="utf-8")).get("soal", {})


def proses(spec_path, out_dir):
    spec = json.load(open(spec_path, encoding="utf-8"))
    hasil_level = {"level": spec["id"], "puzzle": {}}
    for p in spec["puzzle"]:
        susunan, jejak, isi_ke_id = {}, {}, {}
        sintaks_salah = 0
        hitung = {"indentasiTidakSah": 0}
        awal = p.get("kodeAwal", [])
        prefiks = "".join(b + "\n" for b in awal)
        for kunci, kode, urut in susunan_semua(p, hitung):
            baris_sintaks = baris_sintaks_salah(urut)
            if baris_sintaks is not None:
                try:
                    compile(prefiks + kode, "<susunan>", "exec")
                    raise SystemExit(f"{p['id']}: susunan {kunci} memakai blok sintaksSalah tetapi diterima Python")
                except SyntaxError as galat:
                    if type(galat) is not SyntaxError or galat.lineno - len(awal) != baris_sintaks:
                        raise SystemExit(f"{p['id']}: susunan {kunci}: {type(galat).__name__} di baris "
                                         f"{galat.lineno - len(awal)}, bukan SyntaxError di baris {baris_sintaks}")
                sintaks_salah += 1
                continue
            peristiwa, h = jalankan(prefiks + kode)
            peristiwa = geser_baris(peristiwa, len(awal))
            if h == "BATAS_LANGKAH":
                peristiwa = potong_putaran(peristiwa)
            if h == "GALAT_AWAL" and peristiwa[0]["nilai"] in ("IndentationError", "TabError"):
                raise SystemExit(f"{p['id']}: susunan {kunci} lolos aturan indentasi tetapi ditolak Python: {peristiwa}")
            j = {
                "hasil": nilai_hasil(p, peristiwa, h),
                "peristiwa": peristiwa,
                "keluaran": [e["nilai"] for e in peristiwa if e["jenis"] == "PE-04"],
                "galat": next((e["nilai"] for e in peristiwa if e["jenis"] in ("PE-09", "PE-10")), None),
                "barisGalat": next((e["baris"] for e in peristiwa if e["jenis"] in ("PE-09", "PE-10")), None),
            }
            j["barisPenyebab"] = baris_penyebab(p, peristiwa, j)
            idx = next((i for i, a in enumerate(p["umpanBalik"]) if cocok(a, j)), None)
            if idx is None:
                raise SystemExit(f"{p['id']}: jejak tanpa aturan umpanBalik untuk susunan {kunci}: {j['hasil']} {j['keluaran']} {j['galat']}")
            j["umpanBalik"] = idx
            j["peristiwa"] = ringkas(peristiwa)
            isi = json.dumps(j, sort_keys=True, ensure_ascii=False)
            if isi not in isi_ke_id:
                isi_ke_id[isi] = f"j{len(isi_ke_id) + 1}"
                jejak[isi_ke_id[isi]] = j
            susunan[kunci] = isi_ke_id[isi]
        benar = [k for k, v in susunan.items() if jejak[v]["hasil"] == "BENAR"]
        if not benar:
            raise SystemExit(f"{p['id']}: tidak ada susunan BENAR")
        indent_tidak_sah = hitung["indentasiTidakSah"]
        if sintaks_salah and not any(a["cocok"].get("galat") == "SyntaxError" for a in p["umpanBalik"]):
            raise SystemExit(f"{p['id']}: ada blok sintaksSalah tetapi tidak ada aturan umpanBalik galat SyntaxError")
        statistik = {"susunan": len(susunan), "jejakBerbeda": len(jejak),
                     "susunanBenar": len(benar), "indentasiTidakSah": indent_tidak_sah}
        if sintaks_salah:
            statistik["sintaksSalah"] = sintaks_salah
        hasil_level["puzzle"][p["id"]] = {"susunan": susunan, "jejak": jejak, "statistik": statistik}
        print(f"{p['id']}: {len(susunan)} susunan, {len(jejak)} jejak, {len(benar)} benar, "
              f"{indent_tidak_sah} indentasi tidak sah, {sintaks_salah} SyntaxError lokal")
    latihan = {s["id"]: proses_latihan(s) for s in spec.get("soal", []) if s["jenis"] == "susun_blok"}
    if latihan:
        hasil_level["latihan"] = latihan
    peragaan = proses_peragaan_soal(spec, baca_varian(out_dir, spec["id"]))
    if peragaan:
        hasil_level["peragaanSoal"] = peragaan
        print(f"{spec['id']}: peragaan {len(peragaan)} soal latihan")
    os.makedirs(out_dir, exist_ok=True)
    out = os.path.join(out_dir, f"{spec['id']}.jejak.json")
    with open(out, "w", encoding="utf-8", newline="\n") as f:  # LF di semua OS
        json.dump(hasil_level, f, ensure_ascii=False, separators=(",", ":"))
        f.write("\n")
    print("ditulis", out)


if __name__ == "__main__":
    out = sys.argv[-1]
    for s in sys.argv[1:-1]:
        proses(s, out)
