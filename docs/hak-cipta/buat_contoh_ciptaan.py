#!/usr/bin/env python3
"""
Membuat PDF "contoh ciptaan" PAKAR untuk pencatatan hak cipta DJKI (Program Komputer).

Isi (sesuai docs/HAK_CIPTA_RESEARCH.md dan PROJECT.md bagian 8):
  - Sampul: judul, jenis ciptaan, nama pencipta, pemegang hak cipta, logo kampus.
  - Bagian I Program: uraian singkat, tangkapan layar, potongan kode sumber awal dan akhir.
  - Bagian II Manual penggunaan (dari docs/hak-cipta/MANUAL_PENGGUNAAN.md).
Batas DJKI: satu PDF, maksimal 20 MB.

Pemakaian (dari akar repo):
  pip install reportlab pillow
  python3 docs/hak-cipta/buat_contoh_ciptaan.py \\
      --pencipta "Nama Lengkap Pencipta" --pemegang "Nama Lengkap Pemegang" \\
      --tangkapan docs/hak-cipta/tangkapan-layar \\
      --keluaran docs/hak-cipta/contoh_ciptaan_PAKAR.pdf

Tangkapan layar: berkas .jpg/.png di folder --tangkapan, diurutkan menurut nama. Keterangan
diambil dari nama berkas ("05_beranda.jpg" -> "Beranda"). Ganti isinya dengan tangkapan
layar dari HP sebelum diajukan.
"""
from __future__ import annotations

import argparse
import datetime
import html
import re
import sys
from pathlib import Path

from PIL import Image as PilImage
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import (
    Image,
    PageBreak,
    Paragraph,
    Preformatted,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)

AKAR = Path(__file__).resolve().parents[2]
FONT = AKAR / "app/src/main/res/font"
DRAWABLE = AKAR / "app/src/main/res/drawable"
SUMBER_KODE = AKAR / "app/src/main/java"

ANGGUR = colors.HexColor("#B91F55")
ANGGUR_TUA = colors.HexColor("#8E173F")
COKELAT = colors.HexColor("#3B2320")
ABU = colors.HexColor("#6F5B56")
BEIGE = colors.HexColor("#E5CCC2")
KREM = colors.HexColor("#F7F1EB")

BATAS_BYTE = 20 * 1024 * 1024
HURUF_KODE = "Courier"  # diganti daftarkan_huruf() bila huruf monospace TTF ditemukan
BARIS_KODE = 110  # baris kode awal dan baris kode akhir


def daftarkan_huruf(font_kode: str | None) -> str:
    pdfmetrics.registerFont(TTFont("Jakarta", str(FONT / "plus_jakarta_sans_regular.ttf")))
    pdfmetrics.registerFont(TTFont("Jakarta-Bold", str(FONT / "plus_jakarta_sans_bold.ttf")))
    pdfmetrics.registerFont(TTFont("Fraunces", str(FONT / "fraunces_semibold.ttf")))
    calon = [font_kode] if font_kode else []
    calon += [
        "/usr/share/fonts/truetype/dejavu/DejaVuSansMono.ttf",
        "/Library/Fonts/Courier New.ttf",
        "C:/Windows/Fonts/consola.ttf",
    ]
    global HURUF_KODE
    for c in calon:
        if c and Path(c).exists():
            pdfmetrics.registerFont(TTFont("Kode", c))
            HURUF_KODE = "Kode"
            return HURUF_KODE
    return HURUF_KODE  # Courier, huruf bawaan PDF


def gaya(font_kode: str) -> dict[str, ParagraphStyle]:
    return {
        "judul": ParagraphStyle("judul", fontName="Fraunces", fontSize=40, leading=46, textColor=ANGGUR, alignment=TA_CENTER),
        "subjudul": ParagraphStyle("subjudul", fontName="Jakarta", fontSize=14, leading=20, textColor=ABU, alignment=TA_CENTER),
        "sampul": ParagraphStyle("sampul", fontName="Jakarta", fontSize=12, leading=18, textColor=COKELAT, alignment=TA_CENTER),
        "sampul_tebal": ParagraphStyle("sampul_tebal", fontName="Jakarta-Bold", fontSize=13, leading=19, textColor=COKELAT, alignment=TA_CENTER),
        "bab": ParagraphStyle("bab", fontName="Fraunces", fontSize=24, leading=30, textColor=ANGGUR, spaceAfter=10),
        "sub": ParagraphStyle("sub", fontName="Jakarta-Bold", fontSize=13, leading=18, textColor=ANGGUR_TUA, spaceBefore=10, spaceAfter=4),
        "isi": ParagraphStyle("isi", fontName="Jakarta", fontSize=10.5, leading=16, textColor=COKELAT, spaceAfter=4),
        "butir": ParagraphStyle("butir", fontName="Jakarta", fontSize=10.5, leading=16, textColor=COKELAT, leftIndent=14, bulletIndent=2, spaceAfter=2),
        "keterangan": ParagraphStyle("keterangan", fontName="Jakarta", fontSize=9, leading=12, textColor=ABU, alignment=TA_CENTER),
        "kode": ParagraphStyle("kode", fontName=font_kode, fontSize=6.6, leading=8.4, textColor=COKELAT),
        "kepala_kode": ParagraphStyle("kepala_kode", fontName="Jakarta-Bold", fontSize=8.5, leading=11, textColor=ANGGUR_TUA, spaceBefore=6),
    }


def inline(teks: str) -> str:
    """Markdown sederhana -> markup Paragraph: escape, `kode`, **tebal**."""
    t = html.escape(teks, quote=False)
    t = re.sub(r"`([^`]+)`", lambda m: f'<font name="{HURUF_KODE}">{m.group(1)}</font>', t)
    t = re.sub(r"\*\*([^*]+)\*\*", r"<b>\1</b>", t)
    return t


def gambar_pas(path: Path, lebar_maks: float, tinggi_maks: float) -> Image:
    with PilImage.open(path) as im:
        w, h = im.size
    skala = min(lebar_maks / w, tinggi_maks / h)
    return Image(str(path), width=w * skala, height=h * skala)


def keterangan_dari_nama(path: Path) -> str:
    dasar = re.sub(r"^\d+[_-]", "", path.stem).replace("_", " ").replace("-", " ")
    return dasar[:1].upper() + dasar[1:]


def berkas_kode() -> list[Path]:
    """Urutan kode sumber: titik masuk aplikasi dulu, logika skor kuis paling akhir."""
    semua = sorted(SUMBER_KODE.rglob("*.kt"))
    urutan_awal = ["MainActivity.kt", "PAKARApp.kt", "AppContainer.kt"]
    awal = sorted((p for p in semua if p.name in urutan_awal), key=lambda p: urutan_awal.index(p.name))
    akhir = [p for p in semua if p.name == "SkorKuis.kt"]
    tengah = [p for p in semua if p not in awal and p not in akhir]
    return awal + tengah + akhir


def potongan_kode() -> tuple[list[str], list[str], int, int]:
    baris: list[str] = []
    files = berkas_kode()
    for f in files:
        rel = f.relative_to(AKAR).as_posix()
        baris.append(f"// ===== {rel} =====")
        baris.extend(f.read_text(encoding="utf-8").rstrip("\n").split("\n"))
        baris.append("")
    bernomor = [f"{i + 1:5d}  {b}" for i, b in enumerate(baris)]
    return bernomor[:BARIS_KODE], bernomor[-BARIS_KODE:], len(baris), len(files)


def bagian_manual(md: Path, s: dict) -> list:
    isi: list = []
    for b in md.read_text(encoding="utf-8").split("\n"):
        b = b.rstrip()
        if not b or b.startswith("# "):
            continue
        if b.startswith("## "):
            isi.append(Paragraph(inline(b[3:]), s["sub"]))
        elif re.match(r"^\d+\.\s", b):
            nomor, teks = b.split(" ", 1)
            isi.append(Paragraph(inline(teks), s["butir"], bulletText=nomor))
        elif b.startswith("- "):
            isi.append(Paragraph(inline(b[2:]), s["butir"], bulletText="•"))
        elif b[:1].isspace() and isi and getattr(isi[-1], "bulletText", None):
            # Lanjutan baris butir sebelumnya (diindentasi spasi di Markdown).
            prev = isi.pop()
            isi.append(Paragraph(prev.text + " " + inline(b.strip()), prev.style, bulletText=prev.bulletText))
        else:
            if isi and isinstance(isi[-1], Paragraph) and isi[-1].style.name == "isi" and not isi[-1].text.endswith(">"):
                prev = isi.pop()
                isi.append(Paragraph(prev.text + " " + inline(b), s["isi"]))
            else:
                isi.append(Paragraph(inline(b), s["isi"]))
    return isi


def main() -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--pencipta", default="[NAMA LENGKAP PENCIPTA]")
    ap.add_argument("--pemegang", default="[NAMA LENGKAP PEMEGANG HAK CIPTA]")
    ap.add_argument("--tangkapan", default=str(AKAR / "docs/hak-cipta/tangkapan-layar"))
    ap.add_argument("--keluaran", default=str(AKAR / "docs/hak-cipta/contoh_ciptaan_PAKAR.pdf"))
    ap.add_argument("--versi", default="1.2.0")
    ap.add_argument("--tahun", default=str(datetime.date.today().year))
    ap.add_argument("--font-kode", default=None, help="berkas TTF huruf monospace (opsional)")
    a = ap.parse_args()

    font_kode = daftarkan_huruf(a.font_kode)
    s = gaya(font_kode)
    keluaran = Path(a.keluaran)
    keluaran.parent.mkdir(parents=True, exist_ok=True)
    lebar_isi = A4[0] - 40 * mm

    def kaki(canvas, doc):
        canvas.saveState()
        canvas.setFillColor(KREM)
        canvas.rect(0, 0, A4[0], 14 * mm, stroke=0, fill=1)
        canvas.setFont("Jakarta", 8)
        canvas.setFillColor(ABU)
        canvas.drawString(20 * mm, 6 * mm, f"PAKAR {a.versi} · Contoh Ciptaan Program Komputer")
        canvas.drawRightString(A4[0] - 20 * mm, 6 * mm, f"Halaman {doc.page}")
        canvas.restoreState()

    def sampul(canvas, doc):
        canvas.saveState()
        canvas.setFillColor(ANGGUR)
        canvas.rect(0, A4[1] - 18 * mm, A4[0], 18 * mm, stroke=0, fill=1)
        canvas.setFillColor(ANGGUR_TUA)
        canvas.rect(0, 0, A4[0], 10 * mm, stroke=0, fill=1)
        canvas.restoreState()

    cerita: list = [Spacer(1, 22 * mm)]
    cerita.append(gambar_pas(DRAWABLE / "logo_umpku_official.png", 95 * mm, 30 * mm))
    cerita.append(Spacer(1, 16 * mm))
    cerita.append(gambar_pas(DRAWABLE / "pakar_app_icon.jpg", 34 * mm, 34 * mm))
    cerita.append(Spacer(1, 8 * mm))
    cerita.append(Paragraph("PAKAR", s["judul"]))
    cerita.append(Spacer(1, 3 * mm))
    cerita.append(Paragraph("Platform Aplikasi Kanker", s["subjudul"]))
    cerita.append(Paragraph("Aplikasi Android edukasi kanker payudara", s["subjudul"]))
    cerita.append(Spacer(1, 14 * mm))
    cerita.append(Paragraph("CONTOH CIPTAAN", s["sampul_tebal"]))
    cerita.append(Paragraph(f"Jenis ciptaan: Program Komputer · Versi {a.versi}", s["sampul"]))
    cerita.append(Spacer(1, 10 * mm))
    cerita.append(Paragraph("Pencipta", s["sampul"]))
    cerita.append(Paragraph(html.escape(a.pencipta), s["sampul_tebal"]))
    cerita.append(Spacer(1, 4 * mm))
    cerita.append(Paragraph("Pemegang hak cipta", s["sampul"]))
    cerita.append(Paragraph(html.escape(a.pemegang), s["sampul_tebal"]))
    cerita.append(Spacer(1, 12 * mm))
    cerita.append(Paragraph(f"Universitas Muhammadiyah PKU Surakarta · {a.tahun}", s["sampul"]))
    cerita.append(PageBreak())

    # ---------------- Bagian I: Program ----------------
    cerita.append(Paragraph("I. Program", s["bab"]))
    cerita.append(Paragraph("Uraian ciptaan", s["sub"]))
    for t in [
        "PAKAR adalah program komputer berupa aplikasi Android (Kotlin, Jetpack Compose) untuk edukasi kanker "
        "payudara dalam penelitian di Universitas Muhammadiyah PKU Surakarta. Data tersimpan di server Supabase "
        "(PostgreSQL) dengan pembatas akses per baris (Row Level Security).",
        "Fitur pasien: pendaftaran email atau Google dengan persetujuan penggunaan data, reset kata sandi lewat "
        "tautan email yang membuka aplikasi, empat modul materi (18 bagian) yang dibaca satu bagian per layar "
        "secara berurutan dengan progres per bagian, kuis 14 pernyataan Benar/Salah satu per layar dengan "
        "perhitungan skor dan kategori oleh server, lembar jawaban, riwayat kuis dan pembelajaran, ekspor hasil "
        "kuis ke PDF, bagikan aplikasi, dan 13 sumber referensi yang dapat dicari.",
        "Fitur peneliti (admin): dashboard ringkasan seluruh pasien, pencarian dan penyaringan, detail progres "
        "per bagian dan jawaban kuis tiap pasien, dan ekspor data ke CSV dengan skor pengerjaan pertama untuk "
        "analisis.",
    ]:
        cerita.append(Paragraph(inline(t), s["isi"]))

    cerita.append(Paragraph("Tangkapan layar", s["sub"]))
    gambar = sorted([p for p in Path(a.tangkapan).iterdir() if p.suffix.lower() in (".jpg", ".jpeg", ".png")])
    if not gambar:
        print(f"Tidak ada tangkapan layar di {a.tangkapan}", file=sys.stderr)
        return 1
    sel = []
    for p in gambar:
        lebar = lebar_isi / 2 - 6 * mm
        # Isi sel berupa daftar flowable (KeepTogether di dalam sel tabel tidak didukung).
        sel.append([gambar_pas(p, lebar, 150 * mm), Spacer(1, 2 * mm), Paragraph(keterangan_dari_nama(p), s["keterangan"])])
    baris = [sel[i:i + 2] + [""] * (2 - len(sel[i:i + 2])) for i in range(0, len(sel), 2)]
    tabel = Table(baris, colWidths=[lebar_isi / 2] * 2)
    tabel.setStyle(TableStyle([("VALIGN", (0, 0), (-1, -1), "TOP"), ("BOTTOMPADDING", (0, 0), (-1, -1), 10)]))
    cerita.append(tabel)

    awal, akhir, total_baris, total_berkas = potongan_kode()
    cerita.append(PageBreak())
    cerita.append(Paragraph("Potongan kode sumber", s["sub"]))
    cerita.append(Paragraph(
        inline(f"Kode sumber Kotlin aplikasi: {total_berkas} berkas, {total_baris} baris. Ditampilkan {BARIS_KODE} "
               f"baris awal dan {BARIS_KODE} baris akhir dari seluruh kode yang disusun berurutan (titik masuk "
               f"aplikasi di awal, logika skor kuis di akhir)."),
        s["isi"],
    ))
    cerita.append(Paragraph("Bagian awal", s["kepala_kode"]))
    cerita.append(Preformatted("\n".join(awal), s["kode"], maxLineLength=118, newLineChars=""))
    cerita.append(PageBreak())
    cerita.append(Paragraph("Bagian akhir", s["kepala_kode"]))
    cerita.append(Preformatted("\n".join(akhir), s["kode"], maxLineLength=118, newLineChars=""))

    # ---------------- Bagian II: Manual ----------------
    cerita.append(PageBreak())
    cerita.append(Paragraph("II. Manual Penggunaan", s["bab"]))
    cerita.extend(bagian_manual(AKAR / "docs/hak-cipta/MANUAL_PENGGUNAAN.md", s))

    doc = SimpleDocTemplate(
        str(keluaran), pagesize=A4, leftMargin=20 * mm, rightMargin=20 * mm, topMargin=20 * mm, bottomMargin=22 * mm,
        title="PAKAR - Contoh Ciptaan Program Komputer", author=a.pencipta, subject="Contoh ciptaan untuk pencatatan hak cipta",
    )
    doc.build(cerita, onFirstPage=sampul, onLaterPages=kaki)

    ukuran = keluaran.stat().st_size
    print(f"Selesai: {keluaran} ({ukuran / 1e6:.2f} MB, {len(gambar)} tangkapan layar, kode {total_baris} baris)")
    if ukuran > BATAS_BYTE:
        print("PERINGATAN: lebih dari 20 MB (batas DJKI). Perkecil tangkapan layar.", file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    sys.exit(main())
