package com.banksystem.web;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.model.Transaksi;
import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;
import com.banksystem.util.FormatUang;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class LaporanController {

    private static final String[] JENIS = {
            "SETORAN", "PENARIKAN", "TRANSFER KELUAR", "TRANSFER MASUK",
            "PENCAIRAN DEPOSITO", "PEMINDAHAN DANA BEKU",
            "BUNGA TABUNGAN", "BUNGA GIRO", "ADMINISTRASI"};

    private final NasabahService nasabahService;
    private final RekeningService rekeningService;
    private final TransaksiService transaksiService;

    public LaporanController(
            NasabahService nasabahService,
            RekeningService rekeningService,
            TransaksiService transaksiService) {

        this.nasabahService = nasabahService;
        this.rekeningService = rekeningService;
        this.transaksiService = transaksiService;
    }

    @GetMapping("/laporan")
    public String laporan(
            @RequestParam(required = false) String nasabahQ,
            @RequestParam(required = false) String rekeningQ,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        isiModel(model, nasabahQ, rekeningQ);
        model.addAttribute("user", WebAkses.user(session));
        return "laporan/index";
    }

    @GetMapping("/laporan/ringkasan")
    public String ringkasan(
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        isiModelRingkasan(model);
        model.addAttribute("user", WebAkses.user(session));
        return "laporan/ringkasan";
    }

    @GetMapping("/laporan/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) String nasabahQ,
            @RequestParam(required = false) String rekeningQ,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return ResponseEntity.status(302)
                    .header(HttpHeaders.LOCATION, "/dashboard")
                    .build();
        }

        FilterData data = buildFilter(nasabahQ, rekeningQ);
        String csv = buildCsv(data);
        String nama = "laporan-bank";
        if (data.rekeningDipilih != null) {
            nama = "laporan-rekening-" + data.rekeningDipilih.getNomorRekening();
        } else if (data.nasabahDipilih != null) {
            nama = "laporan-nasabah-" + data.nasabahDipilih.getIdNasabah();
        }
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String filename = nama + "-" + timestamp + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    private void isiModel(Model model, String nasabahQ, String rekeningQ) {
        FilterData data = buildFilter(nasabahQ, rekeningQ);

        model.addAttribute("filterNasabahQ", data.filterNasabahQ);
        model.addAttribute("filterRekeningQ", data.filterRekeningQ);
        model.addAttribute("nasabahDipilih", data.nasabahDipilih);
        model.addAttribute("rekeningDipilih", data.rekeningDipilih);
        model.addAttribute("rekeningLaporan", data.rekeningLaporan);
        model.addAttribute("transaksiLaporan", data.transaksiLaporan);
        model.addAttribute("ringkasanFilter", data.ringkasanFilter);
        model.addAttribute("perJenisFilter", ringkasanJenis(data.transaksiLaporan));
    }

    private void isiModelRingkasan(Model model) {
        model.addAttribute("jumlahNasabah", nasabahService.getJumlahNasabah());
        model.addAttribute("nasabahAktif", nasabahService.getJumlahNasabahAktif());
        model.addAttribute("nasabahBeku", nasabahService.getJumlahNasabahBeku());
        model.addAttribute("nasabahDitutup", nasabahService.getJumlahNasabahDitutup());

        model.addAttribute("jumlahRekening", rekeningService.getJumlahRekening());
        model.addAttribute("totalSaldo", rekeningService.getTotalSaldo());
        model.addAttribute("totalSaldoBeku", rekeningService.getTotalSaldoBeku());

        model.addAttribute("jumlahTransaksi", transaksiService.getJumlahTransaksi());
        model.addAttribute("jumlahGagal", transaksiService.getJumlahTransaksiGagal());
        model.addAttribute("perJenis", ringkasanJenis(transaksiService.getDaftarTransaksi()));
    }

    private FilterData buildFilter(String nasabahQ, String rekeningQ) {
        FilterData data = new FilterData();
        data.filterNasabahQ = nasabahQ == null ? "" : nasabahQ.trim();
        data.filterRekeningQ = rekeningQ == null ? "" : rekeningQ.trim();

        List<Rekening> semuaRekening = rekeningService.getDaftarRekening();
        List<Transaksi> semuaTransaksi = transaksiService.getDaftarTransaksi();

        List<Nasabah> nasabahCocok = data.filterNasabahQ.isEmpty()
                ? new ArrayList<>()
                : nasabahService.getDaftarNasabah().stream()
                    .filter(n -> cocok(n.getIdNasabah(), data.filterNasabahQ)
                            || cocok(n.getNik(), data.filterNasabahQ)
                            || cocok(n.getNama(), data.filterNasabahQ))
                    .collect(Collectors.toList());

        List<Rekening> rekeningCocok = data.filterRekeningQ.isEmpty()
                ? new ArrayList<>()
                : semuaRekening.stream()
                    .filter(r -> cocok(r.getNomorRekening(), data.filterRekeningQ)
                            || (r.getNasabah() != null && cocok(r.getNasabah().getNama(), data.filterRekeningQ))
                            || cocok(r.getJenis(), data.filterRekeningQ))
                    .collect(Collectors.toList());

        boolean adaFilter = !data.filterNasabahQ.isEmpty() || !data.filterRekeningQ.isEmpty();
        if (!adaFilter) {
            data.rekeningLaporan = semuaRekening;
            data.transaksiLaporan = semuaTransaksi;
            data.ringkasanFilter = "Seluruh Bank";
            return data;
        }

        List<Rekening> scope = semuaRekening;
        if (!data.filterNasabahQ.isEmpty()) {
            scope = scope.stream()
                    .filter(r -> r.getNasabah() != null && nasabahCocok.stream()
                            .anyMatch(n -> n.getIdNasabah().equals(r.getNasabah().getIdNasabah())))
                    .collect(Collectors.toList());
        }
        if (!data.filterRekeningQ.isEmpty()) {
            scope = scope.stream()
                    .filter(r -> rekeningCocok.stream()
                            .anyMatch(x -> x.getNomorRekening().equals(r.getNomorRekening())))
                    .collect(Collectors.toList());
        }

        data.rekeningLaporan = scope;
        data.transaksiLaporan = filterTransaksiUntukRekeningList(semuaTransaksi, scope);

        if (nasabahCocok.size() == 1 && data.filterRekeningQ.isEmpty()) {
            data.nasabahDipilih = nasabahCocok.get(0);
        } else if (!data.filterNasabahQ.isEmpty() && nasabahCocok.size() == 1) {
            data.nasabahDipilih = nasabahCocok.get(0);
        }

        if (rekeningCocok.size() == 1 && (data.filterNasabahQ.isEmpty()
                || (data.nasabahDipilih != null && rekeningCocok.get(0).getNasabah() != null
                    && data.nasabahDipilih.getIdNasabah().equals(rekeningCocok.get(0).getNasabah().getIdNasabah())))) {
            data.rekeningDipilih = rekeningCocok.get(0);
        } else if (scope.size() == 1) {
            data.rekeningDipilih = scope.get(0);
            if (data.nasabahDipilih == null) {
                data.nasabahDipilih = scope.get(0).getNasabah();
            }
        }

        StringBuilder ringkasan = new StringBuilder();
        if (!data.filterNasabahQ.isEmpty()) {
            ringkasan.append("Nasabah \"").append(data.filterNasabahQ).append("\"");
            if (nasabahCocok.isEmpty()) ringkasan.append(" (tidak ditemukan)");
            else if (nasabahCocok.size() > 1) ringkasan.append(" (").append(nasabahCocok.size()).append(" cocok)");
        }
        if (!data.filterRekeningQ.isEmpty()) {
            if (ringkasan.length() > 0) ringkasan.append(" | ");
            ringkasan.append("Rekening \"").append(data.filterRekeningQ).append("\"");
            if (rekeningCocok.isEmpty()) ringkasan.append(" (tidak ditemukan)");
            else if (rekeningCocok.size() > 1) ringkasan.append(" (").append(rekeningCocok.size()).append(" cocok)");
        }
        data.ringkasanFilter = ringkasan.length() == 0 ? "Seluruh Bank" : ringkasan.toString();
        return data;
    }

    private boolean cocok(String nilai, String keyword) {
        return nilai != null && nilai.toLowerCase().contains(keyword.toLowerCase());
    }

    private List<Transaksi> filterTransaksiUntukRekening(List<Transaksi> semua, Rekening rekening) {
        return filterTransaksiUntukRekeningList(semua, List.of(rekening));
    }

    private List<Transaksi> filterTransaksiUntukRekeningList(List<Transaksi> semua, List<Rekening> rekeningList) {
        if (rekeningList == null || rekeningList.isEmpty()) {
            return new ArrayList<>();
        }
        List<String> nomor = rekeningList.stream()
                .map(Rekening::getNomorRekening)
                .filter(n -> n != null && !n.isBlank())
                .toList();
        return semua.stream()
                .filter(t -> cocokRekening(t, nomor))
                .collect(Collectors.toList());
    }

    private boolean cocokRekening(Transaksi t, List<String> nomorRekening) {
        String ket = t.getKeterangan() == null ? "" : t.getKeterangan();
        for (String n : nomorRekening) {
            if (ket.contains(n)) {
                return true;
            }
        }
        return false;
    }

    private Map<String, Object> ringkasanJenis(List<Transaksi> transaksiList) {
        Map<String, Object> perJenis = new LinkedHashMap<>();
        for (String jenis : JENIS) {
            long jumlah = transaksiList.stream()
                    .filter(t -> "BERHASIL".equals(t.getStatus()))
                    .filter(t -> jenis.equalsIgnoreCase(t.getJenisTransaksi()))
                    .count();
            BigDecimal nominal = transaksiList.stream()
                    .filter(t -> "BERHASIL".equals(t.getStatus()))
                    .filter(t -> jenis.equalsIgnoreCase(t.getJenisTransaksi()))
                    .map(Transaksi::getNominal)
                    .filter(n -> n != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Map<String, Object> baris = new LinkedHashMap<>();
            baris.put("jumlah", jumlah);
            baris.put("nominal", nominal);
            perJenis.put(jenis, baris);
        }
        return perJenis;
    }

    private String buildCsv(FilterData data) {
        StringBuilder sb = new StringBuilder();
        sb.append('\ufeff'); // BOM for Excel
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        sb.append("LAPORAN BANK KARMA\n");
        sb.append("Dibuat pada,").append(csv(LocalDateTime.now().format(fmt))).append("\n");
        sb.append("Cakupan,").append(csv(data.ringkasanFilter)).append("\n\n");

        if (data.nasabahDipilih != null) {
            Nasabah n = data.nasabahDipilih;
            sb.append("NASABAH\n");
            sb.append("ID,NIK,Nama,Telepon,Email,Status\n");
            sb.append(csv(n.getIdNasabah())).append(',')
                    .append(csv(n.getNik())).append(',')
                    .append(csv(n.getNama())).append(',')
                    .append(csv(n.getNoTelepon())).append(',')
                    .append(csv(n.getEmail())).append(',')
                    .append(csv(n.getStatus() == null ? "" : n.getStatus().name())).append("\n\n");
        }

        sb.append("REKENING\n");
        sb.append("Nomor,Nasabah,Jenis,Saldo,Status\n");
        for (Rekening r : data.rekeningLaporan) {
            sb.append(csv(r.getNomorRekening())).append(',')
                    .append(csv(r.getNasabah() == null ? "" : r.getNasabah().getNama())).append(',')
                    .append(csv(r.getJenis())).append(',')
                    .append(csv(FormatUang.rupiahStatic(r.getSaldo()))).append(',')
                    .append(csv(r.getStatus() == null ? "" : r.getStatus().name())).append("\n");
        }
        sb.append("\n");

        sb.append("RINGKASAN JENIS TRANSAKSI (BERHASIL)\n");
        sb.append("Jenis,Jumlah,Total Nominal\n");
        Map<String, Object> ringkasan = ringkasanJenis(data.transaksiLaporan);
        for (Map.Entry<String, Object> e : ringkasan.entrySet()) {
            @SuppressWarnings("unchecked")
            Map<String, Object> v = (Map<String, Object>) e.getValue();
            sb.append(csv(e.getKey())).append(',')
                    .append(v.get("jumlah")).append(',')
                    .append(csv(FormatUang.rupiahStatic(v.get("nominal")))).append("\n");
        }
        sb.append("\n");

        sb.append("DETAIL TRANSAKSI\n");
        sb.append("No,ID,Nasabah,Jenis,Nominal,Waktu,Status,Keterangan\n");
        DateTimeFormatter tfmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        int no = 1;
        for (Transaksi t : data.transaksiLaporan) {
            sb.append(no++).append(',')
                    .append(csv(t.getIdTransaksi())).append(',')
                    .append(csv(t.getNamaNasabah())).append(',')
                    .append(csv(t.getJenisTransaksi())).append(',')
                    .append(csv(FormatUang.rupiahStatic(t.getNominal()))).append(',')
                    .append(csv(t.getTanggalTransaksi() == null ? "" : t.getTanggalTransaksi().format(tfmt))).append(',')
                    .append(csv(t.getStatus())).append(',')
                    .append(csv(t.getKeterangan())).append("\n");
        }
        return sb.toString();
    }

    private String csv(String value) {
        String v = value == null ? "" : value;
        if (v.contains(",") || v.contains("\"") || v.contains("\n") || v.contains("\r")) {
            v = "\"" + v.replace("\"", "\"\"") + "\"";
        }
        return v;
    }

    private static class FilterData {
        String filterNasabahQ = "";
        String filterRekeningQ = "";
        Nasabah nasabahDipilih;
        Rekening rekeningDipilih;
        List<Rekening> rekeningLaporan = new ArrayList<>();
        List<Transaksi> transaksiLaporan = new ArrayList<>();
        String ringkasanFilter = "Seluruh Bank";
    }
}
