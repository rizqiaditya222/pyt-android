import io, sys, contextlib

BATAS_LANGKAH = 200  # batas peristiwa baris untuk perulangan tanpa akhir

class BatasLangkah(Exception):
    pass

class Pyt:
    """Objek perintah karakter. Setiap pemanggilan dicatat sebagai PE-01."""
    def __init__(self, catat):
        self._catat = catat
    def jalan(self):
        self._catat("PE-01", "jalan")
    def ke_kiri(self):
        self._catat("PE-01", "ke_kiri")
    def ke_kanan(self):
        self._catat("PE-01", "ke_kanan")
    def lompat(self):
        self._catat("PE-01", "lompat")
    def kepak(self):
        self._catat("PE-01", "kepak")
    def ambil_telur(self):
        self._catat("PE-01", "ambil_telur")
    def sapa(self):
        self._catat("PE-01", "sapa")
    def hinggap(self):
        self._catat("PE-01", "hinggap")

def jalankan(kode):
    peristiwa, keadaan = [], {"langkah": 0, "baris": None, "lokal": {}, "keluaran": 0}
    keluaran = io.StringIO()

    def catat(jenis, nilai=None):
        peristiwa.append({"jenis": jenis, "baris": keadaan["baris"], "nilai": nilai})

    def bandingkan(lokal):
        for nama, nilai in lokal.items():
            if nama.startswith("__") or nama == "pyt":
                continue
            if nama not in keadaan["lokal"]:
                catat("PE-02", f"{nama}={nilai!r}")
            elif keadaan["lokal"][nama] != nilai:
                catat("PE-03", f"{nama}={nilai!r}")
        teks = keluaran.getvalue()
        if len(teks) > keadaan["keluaran"]:
            catat("PE-04", teks[keadaan["keluaran"]:].rstrip("\n"))
            keadaan["keluaran"] = len(teks)
        keadaan["lokal"] = dict(lokal)

    def pelacak(frame, event, arg):
        if frame.f_code.co_filename != "<susunan>":
            return None
        if event == "line":
            bandingkan(frame.f_locals)
            keadaan["langkah"] += 1
            if keadaan["langkah"] > BATAS_LANGKAH:
                raise BatasLangkah()
            keadaan["baris"] = frame.f_lineno
            catat("BARIS")  # dasar penyorotan baris dan PE-05 sampai PE-08
        return pelacak

    try:
        objek_kode = compile(kode, "<susunan>", "exec")
    except SyntaxError as galat:  # termasuk IndentationError
        return [{"jenis": "PE-10", "baris": galat.lineno, "nilai": type(galat).__name__}], "GALAT_AWAL"

    ruang = {"pyt": Pyt(catat)}
    sys.settrace(pelacak)
    try:
        with contextlib.redirect_stdout(keluaran):
            exec(objek_kode, ruang)
        hasil = "SELESAI"
    except BatasLangkah:
        catat("PE-11")
        hasil = "BATAS_LANGKAH"
    except Exception as galat:
        catat("PE-09", type(galat).__name__)
        hasil = "GALAT"
    finally:
        sys.settrace(None)
    if hasil == "SELESAI":
        bandingkan(ruang)
    return peristiwa, hasil
