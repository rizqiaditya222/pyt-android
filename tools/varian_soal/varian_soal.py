"""Membuat varian soal latihan dari field `templat` di data/spec (docs/05 §Varian soal).

Pemakaian:
    python varian_soal.py ../../data/spec/L11.json ../../data/spec/L12.json ../../data/generated
    python varian_soal.py ../../data/spec ../../data/generated      # semua Lxx.json di folder

Keluaran: <out>/<level>.varian.json, hanya untuk level yang punya soal bertemplat:
    {"level": "L12", "soal": {"L12-S1": [ {soal utuh, "varian": 1}, {..., "varian": 2} ]}}
Setiap varian adalah soal lengkap berbentuk sama dengan spec (tanpa `templat`), jadi aplikasi dan
server memakai parser yang sama. Varian 0 = soal asli di spec dan tidak ditulis di sini.

Bentuk `templat` (semua teks boleh memuat {nama} dari `param`; tidak ada eval):
    "param":     daftar set nilai, mis. [{"n": 4, "n1": 3}, {"n": 5, "n1": 4}]
    "kode":      kode soal (wajib)
    "perbaikan": cari_bug, kode yang sudah diperbaiki
    "pilihan":   isi_rumpang, token per pilihan; indeks 0 = jawaban
    "pengecoh":  tebak_output / lacak_variabel, pilihan salah: {"kode": ...} (keluarannya dipakai)
                 atau {"teks": ...}
    "tabel":     lacak_variabel bertabel: {"jenis", "kolom", "baris": [[kolom pertama], ...], "kosong": [baris, kolom]}
    "teks":      field teks yang ikut berubah, mis. {"bingkai": "...", "pertanyaan": "...", "umpanBalik": "..."}

tebak_output "Apa yang dilakukan Pyt?" (verifikasi.urutan) memakai field soal `kalimat`: kunci dan pengecoh
{"kode": ...} dihitung dengan verifikasi_soal.kalimat_urutan, dan verifikasi.urutan varian ditulis dari eksekusi.
Field soal `papan` (panggung L10) dihitung ulang dari kode varian (verifikasi_soal.papan_dari_kode).

Jawaban dihitung dengan menjalankan kode (tools/verifikasi_soal), jawaban selalu di indeks 0 seperti
data asli (aplikasi mengacak urutan tampil). Varian ditolak bila pilihannya kembar, sama dengan soal
asli atau varian lain, atau tidak lolos pemeriksaan verifikasi_soal untuk jenisnya. Skrip gagal bila
satu soal bertemplat menghasilkan kurang dari VARIAN_MINIMAL varian sah.
"""
import json, os, re, sys

sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "verifikasi_soal"))
import verifikasi_soal as vs  # noqa: E402

VARIAN_MINIMAL = 3
JENIS_BERVARIAN = {"tebak_output", "isi_rumpang", "lacak_variabel", "cari_bug"}
PLACEHOLDER = re.compile(r"\{(\w+)\}")


class Tolak(Exception):
    """Varian tidak sah; alasannya dilaporkan, varian dibuang."""


def isi(teks, param):
    """Mengganti {nama} yang ada di `param`. Kurung kurawal lain (mis. dict Python) dibiarkan."""
    def ganti(m):
        return str(param[m.group(1)]) if m.group(1) in param else m.group(0)
    return PLACEHOLDER.sub(ganti, teks)


def pilihan_dari_pengecoh(t, param, tampilan):
    hasil = []
    for p in t.get("pengecoh", []):
        if "kode" in p:
            hasil.append(tampilan(vs.jalankan(isi(p["kode"], param))))
        else:
            hasil.append(isi(p["teks"], param))
    return hasil


def tampilan_tebak(s):
    """Fungsi tampilan jawaban tebak_output, sama dengan periksa_tebak_output."""
    v = s.get("verifikasi", {})
    if "urutan" in v:
        if "kalimat" not in s:
            raise SystemExit(f"{s['id']}: templat tebak_output dengan verifikasi.urutan butuh field kalimat")
        return lambda r: vs.kalimat_urutan(r["urutan"], s["kalimat"])
    if "jumlahAksi" in v:
        return lambda r: vs.TIDAK_BERHENTI if r["hasil"] == "BATAS_LANGKAH" else str(len(r["aksi"]))
    return vs.tampilan_keluaran


def harapan_dari(asli, r):
    """`harapan` varian: kunci yang sama dengan soal asli, nilainya dari eksekusi kode yang benar."""
    if r["hasil"] != "SELESAI":
        raise Tolak(f"kode benar tidak selesai: {vs.ringkas(r)}")
    h = {}
    if "keluaran" in asli:
        h["keluaran"] = r["keluaran"]
    if "aksi" in asli:
        h["aksi"] = r["aksi"]
    if "variabel" in asli:
        h["variabel"] = {k: r["akhir"].get(k) for k in asli["variabel"]}
    return h


def tabel_dari(t, kode):
    """Sel tabel lacak dihitung dari eksekusi, lalu satu sel dikosongkan. Mengembalikan (tabel, isi sel kosong)."""
    r = vs.jalankan(kode)
    if r["hasil"] != "SELESAI":
        raise Tolak(f"kode tidak selesai: {vs.ringkas(r)}")
    baris = []
    for row in t["baris"]:
        kepala = row[0]
        sel = [kepala]
        for j in range(1, len(t["kolom"])):
            ekspresi = t["kolom"][j]
            if t["jenis"] == "putaran":
                ruang = vs._potret_akhir_putaran(r, kode, int(kepala))
            elif t["jenis"] == "setelahBaris":
                ruang = vs._potret_setelah_baris(r, int(kepala))
            elif t["jenis"] == "kondisi":
                ruang, ekspresi = r["akhir"], kepala
            else:
                raise SystemExit(f"tabel.jenis {t['jenis']!r} tidak dikenal")
            sel.append(vs._nilai_ekspresi(ekspresi, ruang))
        baris.append(sel)
    i, j = t["kosong"]
    kunci = baris[i][j]
    baris[i][j] = None
    return {"jenis": t["jenis"], "kolom": t["kolom"], "baris": baris}, kunci


def buat_varian(asli, param):
    t = asli["templat"]
    v = {k: val for k, val in asli.items() if k != "templat"}
    for nama, teks in t.get("teks", {}).items():
        v[nama] = isi(teks, param)
    v["kode"] = isi(t["kode"], param)
    jenis = asli["jenis"]

    if "papan" in asli:
        v["papan"] = vs.papan_dari_kode(v["kode"])

    if jenis == "tebak_output":
        tampilan = tampilan_tebak(asli)
        r = vs.jalankan(v["kode"])
        kunci = tampilan(r)
        v["pilihan"] = [kunci] + pilihan_dari_pengecoh(t, param, tampilan)
        v["jawaban"] = 0
        if "urutan" in asli.get("verifikasi", {}):
            v["verifikasi"] = {**asli["verifikasi"], "urutan": r["urutan"]}

    elif jenis == "isi_rumpang":
        token = [isi(p, param) for p in t["pilihan"]]
        r = vs.jalankan(v["kode"].replace(vs.RUMPANG, token[0]))
        v["harapan"] = harapan_dari(asli["harapan"], r)
        v["pilihan"], v["jawaban"] = token, 0

    elif jenis == "lacak_variabel":
        if "tabel" in t:
            v["tabel"], kunci = tabel_dari(t["tabel"], v["kode"])
        else:
            r = vs.jalankan(v["kode"])
            ver = asli.get("verifikasi", {})
            if "ekspresi" in ver:
                kunci = vs._nilai_ekspresi(ver["ekspresi"], r["akhir"])
            elif "hitungBaris" in ver:
                kunci = str(sum(1 for baris, _ in r["potret"] if baris == ver["hitungBaris"]))
            else:
                raise SystemExit(f"{asli['id']}: lacak_variabel tanpa tabel butuh verifikasi.ekspresi atau hitungBaris")
        v["pilihan"] = [kunci] + pilihan_dari_pengecoh(t, param, vs.tampilan_keluaran)
        v["jawaban"] = 0

    elif jenis == "cari_bug":
        if "perbaikan" not in t:
            raise SystemExit(f"{asli['id']}: templat cari_bug butuh perbaikan")
        v["perbaikan"] = isi(t["perbaikan"], param)
        v["harapan"] = harapan_dari(asli["harapan"], vs.jalankan(v["perbaikan"]))
        a, b = v["kode"].split("\n"), v["perbaikan"].split("\n")
        if sorted(a) == sorted(b) and len(a) == len(b):
            # Perbaikan yang hanya menukar baris: pakai satu baris kunci dari soal asli.
            v["barisSalah"] = asli["barisSalah"]
        else:
            berubah = vs.baris_berubah(v["kode"], v["perbaikan"])
            if len(berubah) == 1:
                v["barisSalah"] = next(iter(berubah))

    p = v.get("pilihan")
    if p is not None and (len(p) < 2 or len(set(p)) != len(p)):
        raise Tolak(f"pilihan kembar {p}")
    masalah = []
    vs.PERIKSA[jenis](v, masalah.append)
    if masalah:
        raise Tolak("; ".join(masalah))
    return v


def sidik(s):
    """Isi yang menentukan soal: dua varian dengan sidik sama dianggap kembar."""
    return json.dumps({k: s.get(k) for k in ("kode", "perbaikan", "pilihan", "tabel")}, sort_keys=True, ensure_ascii=False)


def varian_soal(asli):
    if asli["jenis"] not in JENIS_BERVARIAN:
        raise SystemExit(f"{asli['id']}: jenis {asli['jenis']} tidak bisa diberi templat")
    hasil, lihat = [], {sidik(asli)}
    for param in asli["templat"]["param"]:
        try:
            v = buat_varian(asli, param)
        except Tolak as g:
            print(f"  {asli['id']} {param}: ditolak, {g}")
            continue
        if sidik(v) in lihat:
            print(f"  {asli['id']} {param}: ditolak, sama dengan soal asli atau varian lain")
            continue
        lihat.add(sidik(v))
        v["varian"] = len(hasil) + 1
        hasil.append(v)
    if len(hasil) < VARIAN_MINIMAL:
        raise SystemExit(f"{asli['id']}: hanya {len(hasil)} varian sah, minimal {VARIAN_MINIMAL}")
    return hasil


def proses(spec_path, out_dir):
    spec = json.load(open(spec_path, encoding="utf-8"))
    soal = {s["id"]: varian_soal(s) for s in spec.get("soal", []) if "templat" in s}
    out = os.path.join(out_dir, f"{spec['id']}.varian.json")
    if not soal:
        if os.path.exists(out):
            os.remove(out)  # templat dihapus dari spec: varian lama tidak boleh tertinggal
        return
    os.makedirs(out_dir, exist_ok=True)
    with open(out, "w", encoding="utf-8", newline="\n") as f:  # LF di semua OS, urutan tetap
        json.dump({"level": spec["id"], "soal": soal}, f, ensure_ascii=False, separators=(",", ":"))
        f.write("\n")
    print(f"{spec['id']}: {', '.join(f'{k} {len(v)} varian' for k, v in soal.items())}")
    print("ditulis", out)


if __name__ == "__main__":
    out = sys.argv[-1]
    for path in vs.berkas_dari(sys.argv[1:-1]):
        proses(path, out)
