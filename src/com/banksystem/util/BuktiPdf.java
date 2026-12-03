package com.banksystem.util;

import com.banksystem.model.Transaksi;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Membuat berkas PDF bukti transaksi langsung dari data transaksi.
 * Dipakai endpoint /transaksi/{id}/bukti/pdf agar bukti dapat diunduh.
 */
public final class BuktiPdf {

    private static final DateTimeFormatter WAKTU =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private static final Color NAVY = new Color(20, 38, 77);
    private static final Color BLUE = new Color(46, 90, 167);
    private static final Color MUTED = new Color(74, 92, 128);
    private static final Color LINE = new Color(214, 210, 196);
    private static final Color CREAM = new Color(255, 251, 234);
    private static final Color GOLD = new Color(248, 230, 160);
    private static final Color GOLD_DARK = new Color(122, 92, 16);
    private static final Color GREEN_BG = new Color(221, 241, 228);
    private static final Color GREEN = new Color(30, 96, 56);

    private static final Font BRAND =
            new Font(Font.HELVETICA, 20, Font.BOLD, NAVY);
    private static final Font SUB_BRAND =
            new Font(Font.HELVETICA, 8, Font.BOLD, MUTED);
    private static final Font TITLE =
            new Font(Font.HELVETICA, 16, Font.BOLD, NAVY);
    private static final Font BODY =
            new Font(Font.HELVETICA, 10.5f, Font.NORMAL, NAVY);
    private static final Font BODY_BOLD =
            new Font(Font.HELVETICA, 10.5f, Font.BOLD, NAVY);
    private static final Font LABEL =
            new Font(Font.HELVETICA, 9.5f, Font.NORMAL, MUTED);
    private static final Font ID_FONT =
            new Font(Font.COURIER, 10, Font.BOLD, NAVY);
    private static final Font NOMINAL_LABEL =
            new Font(Font.HELVETICA, 8.5f, Font.BOLD, GOLD_DARK);
    private static final Font NOMINAL =
            new Font(Font.HELVETICA, 24, Font.BOLD, NAVY);
    private static final Font BADGE =
            new Font(Font.HELVETICA, 9, Font.BOLD, GREEN);
    private static final Font SMALL =
            new Font(Font.HELVETICA, 8.5f, Font.NORMAL, MUTED);

    private BuktiPdf() {
    }

    /** Menghasilkan byte PDF satu halaman untuk transaksi BERHASIL. */
    public static byte[] buat(Transaksi transaksi) {

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            Document document = new Document(
                    PageSize.A4, 46, 46, 46, 46
            );
            PdfWriter.getInstance(document, output);
            document.open();

            document.add(kepala());
            document.add(judul(transaksi));
            document.add(kotakNominal(transaksi));
            document.add(rincian(transaksi));
            document.add(kaki(transaksi));

            document.close();
            return output.toByteArray();

        } catch (DocumentException e) {
            throw new IllegalStateException(
                    "Gagal membuat PDF bukti transaksi: " + e.getMessage(), e
            );
        }
    }

    private static PdfPTable kepala() throws DocumentException {

        PdfPTable table = new PdfPTable(new float[]{72, 28});
        table.setWidthPercentage(100);

        PdfPCell brand = new PdfPCell();
        brand.setBorder(Rectangle.NO_BORDER);
        brand.setPadding(0);
        brand.setPaddingBottom(12);

        Paragraph nama = new Paragraph("BANK KARMA", BRAND);
        nama.setSpacingAfter(1);
        brand.addElement(nama);
        brand.addElement(new Paragraph("SISTEM OPERASIONAL BANK", SUB_BRAND));
        table.addCell(brand);

        PdfPCell status = new PdfPCell(new Phrase("BERHASIL", BADGE));
        status.setHorizontalAlignment(Element.ALIGN_CENTER);
        status.setVerticalAlignment(Element.ALIGN_MIDDLE);
        status.setBackgroundColor(GREEN_BG);
        status.setBorder(Rectangle.NO_BORDER);
        status.setPaddingTop(7);
        status.setPaddingBottom(7);
        table.addCell(status);

        return table;
    }

    private static PdfPTable judul(Transaksi transaksi)
            throws DocumentException {

        PdfPTable table = new PdfPTable(new float[]{68, 32});
        table.setWidthPercentage(100);
        table.setSpacingBefore(2);

        PdfPCell kiri = new PdfPCell();
        kiri.setBorder(Rectangle.TOP);
        kiri.setBorderColor(NAVY);
        kiri.setBorderWidthTop(2f);
        kiri.setPaddingTop(14);
        kiri.setPaddingBottom(8);

        Paragraph judul = new Paragraph("Bukti Transaksi", TITLE);
        judul.setSpacingAfter(3);
        kiri.addElement(judul);
        kiri.addElement(new Paragraph(
                "Simpan dokumen ini sebagai bukti transaksi yang sah.", SMALL
        ));
        table.addCell(kiri);

        PdfPCell kanan = new PdfPCell(new Phrase(
                aman(transaksi.getIdTransaksi()), ID_FONT
        ));
        kanan.setHorizontalAlignment(Element.ALIGN_RIGHT);
        kanan.setVerticalAlignment(Element.ALIGN_MIDDLE);
        kanan.setBackgroundColor(CREAM);
        kanan.setBorder(Rectangle.BOX);
        kanan.setBorderColor(LINE);
        kanan.setPaddingTop(9);
        kanan.setPaddingBottom(9);
        kanan.setPaddingLeft(8);
        kanan.setPaddingRight(8);
        table.addCell(kanan);

        return table;
    }

    private static PdfPTable kotakNominal(Transaksi transaksi)
            throws DocumentException {

        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingBefore(8);
        table.setSpacingAfter(10);

        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(GOLD);
        cell.setBorderColor(LINE);
        cell.setPaddingTop(12);
        cell.setPaddingBottom(13);

        Paragraph label = new Paragraph("NOMINAL TRANSAKSI", NOMINAL_LABEL);
        label.setAlignment(Element.ALIGN_CENTER);
        label.setSpacingAfter(4);
        cell.addElement(label);

        Paragraph nominal = new Paragraph(
                FormatUang.rupiahStatic(transaksi.getNominal()), NOMINAL
        );
        nominal.setAlignment(Element.ALIGN_CENTER);
        cell.addElement(nominal);

        table.addCell(cell);
        return table;
    }

    private static PdfPTable rincian(Transaksi transaksi)
            throws DocumentException {

        PdfPTable table = new PdfPTable(new float[]{30, 70});
        table.setWidthPercentage(100);

        baris(table, "Waktu Transaksi", waktu(transaksi.getTanggalTransaksi()));
        baris(table, "Jenis Transaksi", transaksi.getJenisTransaksi());
        baris(table, "Nasabah", transaksi.getNamaNasabah());
        baris(table, "Rekening", transaksi.getRekeningTerkait());
        baris(table, "Petugas", petugas(transaksi));
        baris(table, "Keterangan", transaksi.getKeterangan());

        return table;
    }

    private static PdfPTable kaki(Transaksi transaksi)
            throws DocumentException {

        PdfPTable table = new PdfPTable(1);
        table.setWidthPercentage(100);
        table.setSpacingBefore(18);

        PdfPCell garis = new PdfPCell();
        garis.setBorder(Rectangle.TOP);
        garis.setBorderColor(LINE);
        garis.setBorderWidthTop(1f);
        garis.setFixedHeight(2f);
        garis.setPadding(0);
        table.addCell(garis);

        PdfPCell isi = new PdfPCell();
        isi.setBorder(Rectangle.NO_BORDER);
        isi.setPaddingTop(8);

        Paragraph catatan = new Paragraph(
                "Dokumen ini dihasilkan otomatis oleh sistem Bank Karma dan "
                        + "hanya berlaku untuk transaksi berstatus BERHASIL.",
                SMALL
        );
        catatan.setSpacingAfter(5);
        isi.addElement(catatan);

        Paragraph dicetak = new Paragraph(
                "Dicetak pada " + waktu(LocalDateTime.now()), SMALL
        );
        isi.addElement(dicetak);

        table.addCell(isi);
        return table;
    }

    private static void baris(PdfPTable table, String label, String nilai) {

        PdfPCell kiri = new PdfPCell(new Phrase(aman(label), LABEL));
        kiri.setBorder(Rectangle.BOTTOM);
        kiri.setBorderColor(LINE);
        kiri.setPaddingTop(8);
        kiri.setPaddingBottom(8);
        table.addCell(kiri);

        PdfPCell kanan = new PdfPCell(new Phrase(
                nilai == null || nilai.isBlank() ? "-" : aman(nilai), BODY
        ));
        kanan.setBorder(Rectangle.BOTTOM);
        kanan.setBorderColor(LINE);
        kanan.setPaddingTop(8);
        kanan.setPaddingBottom(8);
        table.addCell(kanan);
    }

    private static String petugas(Transaksi transaksi) {

        String nama = transaksi.getPetugasNama();
        String id = transaksi.getUserId();

        if ((nama == null || nama.isBlank())
                && (id == null || id.isBlank())) {
            return "-";
        }

        if (nama == null || nama.isBlank()) {
            return id;
        }

        if (id == null || id.isBlank()) {
            return nama;
        }

        return nama + " (" + id + ")";
    }

    private static String waktu(LocalDateTime waktu) {
        return waktu == null ? "-" : waktu.format(WAKTU);
    }

    /** Menjaga teks tetap dapat ditulis font standar PDF. */
    private static String aman(String teks) {

        if (teks == null) {
            return "-";
        }

        StringBuilder hasil = new StringBuilder(teks.length());

        for (char karakter : teks.toCharArray()) {
            hasil.append(karakter <= 0xFF ? karakter : '?');
        }

        return hasil.toString();
    }
}
