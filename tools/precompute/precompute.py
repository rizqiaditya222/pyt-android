"""Precompute jejak eksekusi untuk satu level.

Pemakaian:
    python precompute.py ../../data/spec/L01.json ../../data/generated

Keluaran: <out>/<id level>.jejak.json berisi
  - susunan: peta kunci susunan -> id jejak
  - jejak:   id jejak -> {hasil, peristiwa, keluaran, galat, barisGalat, umpanBalik}

Aturan:
  - Kunci susunan per baris = "<kunci blok>:<indent>[:<token>]", digabung dengan "|".
    Kunci blok = field "kunci" bila ada (untuk blok kembar), selain itu "id".
  - Hanya susunan yang lolos kompilasi atau gagal karena alasan selain indentasi
    yang disimpan. Indentasi tidak sah divalidasi aplikasi secara lokal (lihat docs/05).
  - Setiap jejak wajib cocok dengan satu aturan umpanBalik. Bila tidak, skrip gagal (KNF-02).
"""
import itertools, json, os, sys
from pelacak import jalankan

RUMPANG = "__"


def blok_semua(p):
    return p["blok"] + p.get("pengecoh", [])


def kunci_blok(b):
    return b.get("kunci", b["id"])


def susunan_semua(p):
    bloks = blok_semua(p)
    n, mx = p["jumlahBaris"], p["indentMaksimal"]
    lihat = set()
    for urut in itertools.permutations(bloks, n):
        pilihan_token = []
        for b in urut:
            r = b.get("rumpang")
            pilihan_token.append(r["pilihan"] if r and RUMPANG in b["kode"] else [None])
        for tokens in itertools.product(*pilihan_token):
            for ind in itertools.product(range(mx + 1), repeat=n):
                bagian = []
                for b, t, i in zip(urut, tokens, ind):
                    bagian.append(f"{kunci_blok(b)}:{i}" + (f":{t}" if t is not None else ""))
                kunci = "|".join(bagian)
                if kunci in lihat:
                    continue
                lihat.add(kunci)
                baris = [("    " * i) + (b["kode"].replace(RUMPANG, t) if t is not None else b["kode"])
                         for b, t, i in zip(urut, tokens, ind)]
                yield kunci, "\n".join(baris) + "\n", urut


def nilai_hasil(p, peristiwa, hasil):
    if hasil != "SELESAI":
        return hasil
    t = p["target"]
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
    return True


def proses(spec_path, out_dir):
    spec = json.load(open(spec_path, encoding="utf-8"))
    hasil_level = {"level": spec["id"], "puzzle": {}}
    for p in spec["puzzle"]:
        susunan, jejak, isi_ke_id = {}, {}, {}
        indent_tidak_sah = 0
        for kunci, kode, urut in susunan_semua(p):
            peristiwa, h = jalankan(kode)
            if h == "GALAT_AWAL" and peristiwa[0]["nilai"] in ("IndentationError", "TabError"):
                indent_tidak_sah += 1
                continue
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
            isi = json.dumps(j, sort_keys=True, ensure_ascii=False)
            if isi not in isi_ke_id:
                isi_ke_id[isi] = f"j{len(isi_ke_id) + 1}"
                jejak[isi_ke_id[isi]] = j
            susunan[kunci] = isi_ke_id[isi]
        benar = [k for k, v in susunan.items() if jejak[v]["hasil"] == "BENAR"]
        if not benar:
            raise SystemExit(f"{p['id']}: tidak ada susunan BENAR")
        hasil_level["puzzle"][p["id"]] = {
            "susunan": susunan,
            "jejak": jejak,
            "statistik": {"susunan": len(susunan), "jejakBerbeda": len(jejak),
                          "susunanBenar": len(benar), "indentasiTidakSah": indent_tidak_sah},
        }
        print(f"{p['id']}: {len(susunan)} susunan, {len(jejak)} jejak, {len(benar)} benar, {indent_tidak_sah} indentasi tidak sah")
    os.makedirs(out_dir, exist_ok=True)
    out = os.path.join(out_dir, f"{spec['id']}.jejak.json")
    with open(out, "w", encoding="utf-8", newline="\n") as f:  # LF di semua OS
        json.dump(hasil_level, f, ensure_ascii=False, indent=1)
    print("ditulis", out)


if __name__ == "__main__":
    out = sys.argv[-1]
    for s in sys.argv[1:-1]:
        proses(s, out)
