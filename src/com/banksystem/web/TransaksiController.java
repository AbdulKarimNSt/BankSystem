package com.banksystem.web;

import com.banksystem.model.Transaksi;
import com.banksystem.service.TransaksiService;
import com.banksystem.util.BuktiPdf;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

@Controller
public class TransaksiController {

    private final TransaksiService transaksiService;

    public TransaksiController(TransaksiService transaksiService) {
        this.transaksiService = transaksiService;
    }

    @GetMapping("/transaksi")
    public String daftar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false, defaultValue = "waktu") String sort,
            @RequestParam(required = false, defaultValue = "desc") String dir,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        String keyword = q == null ? "" : q.trim();
        String kunciSort = kunciSort(sort);
        boolean menurun = !"asc".equalsIgnoreCase(dir);

        List<Transaksi> semua = transaksiService.getDaftarTransaksi();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        List<Transaksi> hasil = semua.stream()
                .filter(t -> keyword.isEmpty()
                        || cocok(t.getIdTransaksi(), keyword)
                        || cocok(t.getNamaNasabah(), keyword)
                        || cocok(t.getRekeningTerkait(), keyword)
                        || cocok(t.getUserId(), keyword)
                        || cocok(t.getPetugasNama(), keyword)
                        || cocok(t.getJenisTransaksi(), keyword)
                        || cocok(t.getStatus(), keyword)
                        || cocok(t.getKeterangan(), keyword)
                        || cocok(t.getNominal() == null ? "" : t.getNominal().toPlainString(), keyword)
                        || (t.getTanggalTransaksi() != null
                            && cocok(t.getTanggalTransaksi().format(fmt), keyword)))
                .sorted(pembanding(kunciSort, menurun))
                .toList();

        model.addAttribute("transaksiList", hasil);
        model.addAttribute("q", keyword);
        model.addAttribute("sort", kunciSort);
        model.addAttribute("dir", menurun ? "desc" : "asc");
        model.addAttribute("jumlahTransaksi", semua.size());
        model.addAttribute("jumlahTampil", hasil.size());
        model.addAttribute("jumlahGagal", transaksiService.getJumlahTransaksiGagal());
        model.addAttribute("user", WebAkses.user(session));
        return "transaksi/list";
    }

    /** Bukti transaksi hanya untuk transaksi yang berstatus BERHASIL. */
    @GetMapping("/transaksi/{id}/bukti")
    public String bukti(
            @PathVariable String id,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        // Melengkapi nama nasabah dan petugas sebelum ditampilkan.
        transaksiService.getDaftarTransaksi();
        Transaksi transaksi = transaksiService.cariTransaksi(id);

        if (transaksi == null) {
            redirect.addFlashAttribute("error", "Transaksi tidak ditemukan!");
            return "redirect:/transaksi";
        }

        if (!"BERHASIL".equals(transaksi.getStatus())) {
            redirect.addFlashAttribute(
                    "error",
                    "Bukti hanya tersedia untuk transaksi yang berhasil."
            );
            return "redirect:/transaksi";
        }

        model.addAttribute("transaksi", transaksi);
        model.addAttribute("dicetakPada", LocalDateTime.now());
        model.addAttribute("user", WebAkses.user(session));
        return "transaksi/bukti";
    }

    /** Unduh bukti transaksi BERHASIL sebagai berkas PDF. */
    @GetMapping("/transaksi/{id}/bukti/pdf")
    public ResponseEntity<byte[]> buktiPdf(
            @PathVariable String id,
            HttpSession session) {

        if (WebAkses.user(session) == null) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, "/login")
                    .<byte[]>build();
        }

        transaksiService.getDaftarTransaksi();
        Transaksi transaksi = transaksiService.cariTransaksi(id);

        if (transaksi == null
                || !"BERHASIL".equals(transaksi.getStatus())) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, "/transaksi")
                    .<byte[]>build();
        }

        byte[] pdf = BuktiPdf.buat(transaksi);
        String namaBerkas = transaksi.getIdTransaksi()
                .replaceAll("[^A-Za-z0-9_-]", "");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"Bukti-" + namaBerkas + ".pdf\""
                )
                .contentLength(pdf.length)
                .body(pdf);
    }

    /** Hanya kunci urutan yang dikenal yang dipakai; selain itu kembali ke waktu. */
    private String kunciSort(String sort) {
        if (sort == null) {
            return "waktu";
        }
        return switch (sort) {
            case "id", "nasabah", "jenis", "nominal", "waktu",
                 "status", "petugas", "keterangan" -> sort;
            default -> "waktu";
        };
    }

    private Comparator<Transaksi> pembanding(String sort, boolean menurun) {
        Comparator<String> teks = String.CASE_INSENSITIVE_ORDER;
        Comparator<Transaksi> alami;

        switch (sort) {
            case "id" -> alami = urutTeks(Transaksi::getIdTransaksi, teks);
            case "nasabah" -> alami = urutTeks(Transaksi::getNamaNasabah, teks);
            case "jenis" -> alami = urutTeks(Transaksi::getJenisTransaksi, teks);
            case "nominal" -> alami = Comparator.comparing(
                    Transaksi::getNominal,
                    Comparator.nullsLast(BigDecimal::compareTo));
            case "status" -> alami = urutTeks(Transaksi::getStatus, teks);
            case "petugas" -> alami = urutTeks(Transaksi::getUserId, teks)
                    .thenComparing(urutTeks(Transaksi::getPetugasNama, teks));
            case "keterangan" -> alami = urutTeks(Transaksi::getKeterangan, teks);
            default -> alami = Comparator.comparing(
                    Transaksi::getTanggalTransaksi,
                    Comparator.nullsLast(LocalDateTime::compareTo))
                    .thenComparingLong(Transaksi::getIdDatabase);
        }

        return menurun ? alami.reversed() : alami;
    }

    private static String aman(String nilai) {
        return nilai == null ? "" : nilai;
    }

    /** Comparator teks dengan tipe eksplisit agar inferensi generik tidak ambigu. */
    private static Comparator<Transaksi> urutTeks(
            Function<Transaksi, String> kunci,
            Comparator<String> urutan) {
        return Comparator.<Transaksi, String>comparing(
                t -> aman(kunci.apply(t)), urutan);
    }

    private boolean cocok(String nilai, String keyword) {
        return nilai != null && nilai.toLowerCase().contains(keyword.toLowerCase());
    }
}
