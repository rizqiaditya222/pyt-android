"""Ekspor semua soal (latihan + misi) dari data/spec/*.json ke docs/Bank_Soal.md.

Pemakaian:
    python tools/ekspor_soal/ekspor_soal.py [--keluaran docs/Bank_Soal.md]
"""
import argparse
import glob
import json
import os
from collections import Counter

AKAR = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))

NAMA_JENIS = {
    "tebak_output": "Tebak output",
    "benar_salah": "Benar/salah",
    "isi_rumpang": "Isi rumpang",
    "lacak_variabel": "Lacak variabel",
    "cari_bug": "Cari bug",
    "susun_blok": "Susun blok",
    "misi": "Misi cerita",
}
URUTAN_JENIS = list(NAMA_JENIS)
HURUF = "ABCDEFGH"


def kode_blok(kode, bernomor=False):
    baris = kode.split("\n")
    if bernomor:
        lebar = len(str(len(baris)))
        baris = [f"{i:>{lebar}} | {b}" for i, b in enumerate(baris, 1)]
    return "```python\n" + "\n".join(baris) + "\n```"


def sel(teks):
    return "?" if teks is None else str(teks).replace("|", "\\|")


def daftar_pilihan(pilihan):
    return "\n".join(f"- **{HURUF[i]}.** `{p}`" for i, p in enumerate(pilihan))


def kunci_pilihan(q):
    j = q["jawaban"]
    return f"**Kunci:** {HURUF[j]} — `{q['pilihan'][j]}`"


def baris_blok(b, tampil_indent=True):
    kode = b["kode"]
    if "rumpang" in b:
        r = b["rumpang"]
        kode += f"    # __ dipilih dari: {', '.join(r['pilihan'])}"
    pre = "    " * b.get("indent", 0) if tampil_indent else ""
    return pre + kode


def blok_terisi(b):
    kode = b["kode"]
    if "rumpang" in b:
        kode = kode.replace("__", b["rumpang"]["jawaban"], 1)
    return "    " * b.get("indent", 0) + kode


def target_teks(t):
    bag = []
    if t.get("keluaran") is not None:
        bag.append("keluaran: " + ", ".join(f"`{k}`" for k in t["keluaran"]))
    if t.get("aksi"):
        bag.append("aksi Pyt: " + " → ".join(f"`{a}`" for a in t["aksi"]))
    if t.get("urutan"):
        bag.append("urutan: " + " → ".join(f"`{a}`" for a in t["urutan"]))
    return "; ".join(bag) or "-"


def bagian_susun(p, out):
    """Dipakai bersama oleh susun_blok dan misi."""
    if p.get("kodeAwal"):
        out.append("Kode awal (sudah tersedia):")
        out.append(kode_blok("\n".join(p["kodeAwal"])))
    out.append(f"Jumlah baris: {p.get('jumlahBaris', len(p['blok']))}, "
               f"indentasi maksimal: {p.get('indentMaksimal', 0)}")
    out.append("")
    out.append("Blok yang tersedia (tanpa indentasi, diacak di aplikasi):")
    for b in p["blok"]:
        out.append(f"- `{baris_blok(b, False)}`")
    for d in p.get("pengecoh", []):
        info = f" _(pengecoh, miskonsepsi {d['miskonsepsi']})_" if d.get("miskonsepsi") else " _(pengecoh)_"
        out.append(f"- `{d['kode']}`{info}")
    out.append("")
    out.append(f"Target: {target_teks(p['target'])}")
    out.append("")
    out.append("**Kunci (susunan benar):**")
    out.append(kode_blok("\n".join(blok_terisi(b) for b in p["blok"])))
    if p.get("ketergantungan"):
        out.append("")
        out.append("Urutan wajib: " + "; ".join(" sebelum ".join(k) for k in p["ketergantungan"]))
    if p.get("petunjuk"):
        out.append("")
        out.append("Petunjuk bertingkat:")
        for i, h in enumerate(p["petunjuk"], 1):
            isi = h.replace("\n", " / ")
            out.append(f"{i}. {isi}")


def render_soal(q, puzzle, out):
    jenis = q["jenis"]
    judul = NAMA_JENIS.get(jenis, jenis)
    konsep = f" (konsep: {q['konsep']})" if q.get("konsep") else ""
    out.append(f"### {q['id']} · {judul}{konsep}")
    out.append("")
    if q.get("bingkai"):
        out.append(f"> _Pyt:_ {q['bingkai']}")
        out.append("")

    if jenis == "tebak_output":
        out.append("Apa yang muncul?")
        out.append(kode_blok(q["kode"]))
        out.append(daftar_pilihan(q["pilihan"]))
        out.append("")
        out.append(kunci_pilihan(q))
    elif jenis == "benar_salah":
        out.append(f"Pernyataan: {q['pernyataan']}")
        out.append("")
        out.append(f"**Kunci:** {'Benar' if q['jawaban'] else 'Salah'}")
    elif jenis == "isi_rumpang":
        if q.get("pertanyaan"):
            out.append(q["pertanyaan"])
        out.append(kode_blok(q["kode"]))
        out.append(daftar_pilihan(q["pilihan"]))
        out.append("")
        out.append(kunci_pilihan(q))
    elif jenis == "lacak_variabel":
        if q.get("pertanyaan"):
            out.append(q["pertanyaan"])
        out.append(kode_blok(q["kode"], bernomor=True))
        t = q.get("tabel")
        if t:
            out.append("")
            out.append("| " + " | ".join(sel(k) for k in t["kolom"]) + " |")
            out.append("|" + " --- |" * len(t["kolom"]))
            for r in t["baris"]:
                out.append("| " + " | ".join(sel(c) for c in r) + " |")
            out.append("")
            out.append("Isi sel `?`:")
        out.append(daftar_pilihan(q["pilihan"]))
        out.append("")
        out.append(kunci_pilihan(q))
    elif jenis == "cari_bug":
        if q.get("pertanyaan"):
            out.append(q["pertanyaan"])
        out.append(kode_blok(q["kode"], bernomor=True))
        out.append("")
        bs = q["barisSalah"]
        bs = bs if isinstance(bs, list) else [bs]
        out.append(f"**Kunci:** baris {', '.join(map(str, bs))}. Perbaikan:")
        out.append(kode_blok(q["perbaikan"]))
    elif jenis == "susun_blok":
        bagian_susun(q, out)
    elif jenis == "misi":
        p = puzzle.get(q["puzzle"])
        if p is None:
            out.append(f"_Puzzle `{q['puzzle']}` tidak ditemukan._")
        else:
            m = p.get("misi", {})
            if m:
                out.append(f"**Misi: {m.get('judul', '')}** — {m.get('teks', '')}")
                out.append("")
                if m.get("perintahBaru"):
                    out.append("Perintah baru:")
                    for pb in m["perintahBaru"]:
                        out.append(f"- `{pb['kode']}` — {pb['arti']}")
                    out.append("")
            if p.get("instruksi"):
                out.append(f"Instruksi: {p['instruksi']}")
                out.append("")
            bagian_susun(p, out)
            ub = [u for u in p.get("umpanBalik", []) if u.get("cocok", {}).get("hasil") == "BENAR"]
            if ub:
                out.append("")
                out.append(f"**Umpan balik (benar):** {ub[0].get('isi', '')}")
            salah = [u for u in p.get("umpanBalik", []) if u.get("kesalahan")]
            if salah:
                out.append("")
                out.append("Kesalahan umum yang ditangani:")
                for u in salah:
                    out.append(f"- {u['kesalahan']} → {u.get('isi', '')}")
    else:
        out.append("```json")
        out.append(json.dumps({k: v for k, v in q.items() if k != "templat"}, ensure_ascii=False, indent=2))
        out.append("```")

    if isinstance(q.get("umpanBalik"), str):
        out.append("")
        out.append(f"**Umpan balik:** {q['umpanBalik']}")
    out.append("")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--keluaran", default=os.path.join(AKAR, "docs", "Bank_Soal.md"))
    args = ap.parse_args()

    level = []
    for f in sorted(glob.glob(os.path.join(AKAR, "data", "spec", "L*.json"))):
        with open(f, encoding="utf-8") as fh:
            level.append(json.load(fh))

    total = Counter()
    per_level = []
    for lv in level:
        c = Counter(q["jenis"] for q in lv["soal"])
        per_level.append((lv, c))
        total.update(c)

    out = ["# Bank Soal Pyt", ""]
    out.append(f"Diekspor otomatis dari `data/spec/L01–L{len(level):02d}.json` oleh "
               "`tools/ekspor_soal/ekspor_soal.py`. Jangan diedit manual; jalankan ulang skripnya.")
    out.append("")
    out.append("Catatan: di aplikasi, urutan pilihan dan blok diacak. Di dokumen ini kunci ditulis "
               "sesuai urutan di data. Soal varian (`data/generated/*.varian.json`) tidak dimuat.")
    out.append("")
    out.append(f"Total **{sum(total.values())} soal** dalam {len(level)} level.")
    out.append("")
    kolom = [j for j in URUTAN_JENIS if total[j]] + sorted(j for j in total if j not in URUTAN_JENIS)
    out.append("| Level | " + " | ".join(NAMA_JENIS.get(j, j) for j in kolom) + " | Jumlah |")
    out.append("|" + " --- |" * (len(kolom) + 2))
    for lv, c in per_level:
        out.append(f"| {lv['id']} · {lv['judul']} | " + " | ".join(str(c[j] or "–") for j in kolom)
                   + f" | {sum(c.values())} |")
    out.append("| **Total** | " + " | ".join(f"**{total[j]}**" for j in kolom)
               + f" | **{sum(total.values())}** |")
    out.append("")

    out.append("## Daftar isi")
    out.append("")
    for lv in level:
        out.append(f"- {lv['id']} · {lv['judul']} — {lv.get('konsep', '')}")
    out.append("")

    for lv in level:
        out.append(f"## {lv['id']} · {lv['judul']} — {lv.get('konsep', '')}")
        out.append("")
        out.append(f"Bab {lv.get('bab', '-')}, urutan {lv.get('urutan', '-')}.")
        out.append("")
        puzzle = {p["id"]: p for p in lv.get("puzzle", [])}
        for q in lv["soal"]:
            render_soal(q, puzzle, out)

    os.makedirs(os.path.dirname(args.keluaran), exist_ok=True)
    with open(args.keluaran, "w", encoding="utf-8", newline="\n") as fh:
        fh.write("\n".join(out).rstrip() + "\n")

    print(f"Tulis {args.keluaran}")
    for j in kolom:
        print(f"  {NAMA_JENIS.get(j, j):<15} {total[j]}")
    print(f"  {'TOTAL':<15} {sum(total.values())}")


if __name__ == "__main__":
    main()
