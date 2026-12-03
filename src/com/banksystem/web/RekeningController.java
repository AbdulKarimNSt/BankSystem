package com.banksystem.web;

import com.banksystem.model.Deposito;
import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
public class RekeningController {

    private final NasabahService nasabahService;
    private final RekeningService rekeningService;
    private final TransaksiService transaksiService;

    public RekeningController(
            NasabahService nasabahService,
            RekeningService rekeningService,
            TransaksiService transaksiService) {

        this.nasabahService = nasabahService;
        this.rekeningService = rekeningService;
        this.transaksiService = transaksiService;
    }

    @GetMapping("/rekening")
    public String daftar(
            @RequestParam(required = false) String q,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        String keyword = q == null ? "" : q.trim();
        List<Rekening> semua = rekeningService.getDaftarRekening();
        List<Rekening> hasil = keyword.isEmpty() ? semua : semua.stream()
                .filter(r -> cocok(r.getNomorRekening(), keyword)
                        || (r.getNasabah() != null && cocok(r.getNasabah().getNama(), keyword))
                        || (r.getNasabah() != null && cocok(r.getNasabah().getNik(), keyword))
                        || cocok(r.getJenis(), keyword)
                        || (r.getStatus() != null && cocok(r.getStatus().name(), keyword)))
                .toList();

        model.addAttribute("rekeningList", hasil);
        model.addAttribute("q", keyword);
        model.addAttribute("totalRekening", semua.size());
        model.addAttribute("totalSaldo", rekeningService.getTotalSaldo());
        model.addAttribute("totalSaldoBeku", rekeningService.getTotalSaldoBeku());
        model.addAttribute("user", WebAkses.user(session));
        return "rekening/list";
    }

    private boolean cocok(String nilai, String keyword) {
        return nilai != null && nilai.toLowerCase().contains(keyword.toLowerCase());
    }

    @GetMapping("/rekening/buka")
    public String formBuka(
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluPetugas(session, redirect)) {
            return "redirect:/rekening";
        }

        model.addAttribute("nasabahList", nasabahService.getDaftarNasabah());
        model.addAttribute("user", WebAkses.user(session));
        return "rekening/buka";
    }

    @PostMapping("/rekening/buka")
    public String buka(
            @RequestParam String nik,
            @RequestParam String jenis,
            @RequestParam String saldoAwal,
            @RequestParam(required = false, defaultValue = "1") String tenor,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluPetugas(session, redirect)) {
            return "redirect:/rekening";
        }

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            redirect.addFlashAttribute("error", "Nasabah tidak ditemukan!");
            return "redirect:/rekening/buka";
        }

        try {
            // Saldo awal boleh 0; yang tidak boleh adalah saldo negatif.
            BigDecimal nominal = new BigDecimal(saldoAwal.trim());
            if (nominal.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Saldo awal tidak boleh negatif!");
            }
            Rekening hasil;

            switch (jenis) {
                case "TABUNGAN" -> hasil = rekeningService.bukaTabungan(nasabah, nominal);
                case "GIRO" -> hasil = rekeningService.bukaGiro(nasabah, nominal);
                case "DEPOSITO" -> hasil = rekeningService.bukaDeposito(
                        nasabah, nominal, Integer.parseInt(tenor)
                );
                default -> throw new IllegalArgumentException("Jenis rekening tidak valid!");
            }

            if (hasil != null) {
                redirect.addFlashAttribute(
                        "sukses", "Rekening " + hasil.getNomorRekening() + " berhasil dibuat!"
                );
            } else {
                redirect.addFlashAttribute("error", "Gagal membuka rekening. Cek data dan status nasabah!");
            }

        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", "Data rekening tidak valid: " + e.getMessage());
        }

        return "redirect:/rekening";
    }

    @GetMapping("/rekening/{nomor}/detail")
    public String detail(
            @PathVariable String nomor,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        Rekening rekening = rekeningService.cariRekening(nomor);

        if (rekening == null) {
            redirect.addFlashAttribute("error", "Rekening tidak ditemukan!");
            return "redirect:/rekening";
        }

        model.addAttribute("rekening", rekening);
        model.addAttribute("deposito", rekening instanceof Deposito);
        model.addAttribute("daftarRekening", rekeningService.getDaftarRekening());
        model.addAttribute("user", WebAkses.user(session));
        return "rekening/detail";
    }

    @PostMapping("/rekening/{nomor}/setor")
    public String setor(
            @PathVariable String nomor,
            @RequestParam String nominal,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluPetugas(session, redirect)) {
            return "redirect:/rekening";
        }

        Rekening rekening = rekeningService.cariRekening(nomor);
        if (rekening == null) {
            redirect.addFlashAttribute("error", "Rekening tidak ditemukan!");
            return "redirect:/rekening";
        }

        try {
            boolean berhasil = transaksiService.setor(
                    rekening,
                    parseNominal(nominal),
                    WebAkses.user(session).getIdUser()
            );
            redirect.addFlashAttribute(
                    berhasil ? "sukses" : "error",
                    berhasil ? "Setoran berhasil!" : "Setoran gagal!"
            );
        } catch (NumberFormatException e) {
            redirect.addFlashAttribute("error", "Nominal tidak valid!");
        }

        return "redirect:/rekening/" + nomor + "/detail";
    }

    @PostMapping("/rekening/{nomor}/tarik")
    public String tarik(
            @PathVariable String nomor,
            @RequestParam String nominal,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluPetugas(session, redirect)) {
            return "redirect:/rekening";
        }

        Rekening rekening = rekeningService.cariRekening(nomor);
        if (rekening == null) {
            redirect.addFlashAttribute("error", "Rekening tidak ditemukan!");
            return "redirect:/rekening";
        }

        try {
            boolean berhasil = transaksiService.tarik(
                    rekening,
                    parseNominal(nominal),
                    WebAkses.user(session).getIdUser()
            );
            redirect.addFlashAttribute(
                    berhasil ? "sukses" : "error",
                    berhasil ? "Penarikan berhasil!" : "Penarikan gagal!"
            );
        } catch (NumberFormatException e) {
            redirect.addFlashAttribute("error", "Nominal tidak valid!");
        }

        return "redirect:/rekening/" + nomor + "/detail";
    }

    @PostMapping("/rekening/transfer")
    public String transfer(
            @RequestParam String dari,
            @RequestParam String ke,
            @RequestParam String nominal,
            @RequestParam(required = false) String catatan,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluPetugas(session, redirect)) {
            return "redirect:/rekening";
        }

        Rekening pengirim = rekeningService.cariRekening(dari);
        Rekening penerima = rekeningService.cariRekening(ke);

        if (pengirim == null || penerima == null) {
            redirect.addFlashAttribute("error", "Rekening sumber/tujuan tidak ditemukan!");
            return "redirect:/rekening";
        }

        if (pengirim instanceof Deposito) {
            redirect.addFlashAttribute("error",
                    "Deposito tidak dapat ditransfer. Gunakan menu Cairkan Deposito setelah jatuh tempo.");
            return "redirect:/rekening/" + dari + "/detail";
        }

        if (penerima instanceof Deposito) {
            redirect.addFlashAttribute("error",
                    "Transfer ke rekening Deposito tidak diperbolehkan.");
            return "redirect:/rekening/" + dari + "/detail";
        }

        try {
            boolean berhasil = transaksiService.transfer(
                    pengirim, penerima, parseNominal(nominal), catatan,
                    WebAkses.user(session).getIdUser()
            );
            redirect.addFlashAttribute(
                    berhasil ? "sukses" : "error",
                    berhasil ? "Transfer berhasil!" : "Transfer gagal!"
            );
        } catch (NumberFormatException e) {
            redirect.addFlashAttribute("error", "Nominal tidak valid!");
        }

        return "redirect:/rekening/" + dari + "/detail";
    }

    @PostMapping("/rekening/{nomor}/cair")
    public String cairkanDeposito(
            @PathVariable String nomor,
            @RequestParam String tujuan,
            @RequestParam(required = false) String tanggal,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluPetugas(session, redirect)) {
            return "redirect:/rekening";
        }

        Rekening rekening = rekeningService.cariRekening(nomor);

        if (!(rekening instanceof Deposito deposito)) {
            redirect.addFlashAttribute("error", "Rekening ini bukan deposito!");
            return "redirect:/rekening";
        }

        Rekening penerima = rekeningService.cariRekening(tujuan);

        if (penerima == null) {
            redirect.addFlashAttribute("error", "Rekening tujuan pencairan tidak ditemukan!");
            return "redirect:/rekening/" + nomor + "/detail";
        }

        try {
            LocalDate tanggalCair = tanggal == null || tanggal.isBlank()
                    ? LocalDate.now() : LocalDate.parse(tanggal.trim());

            boolean berhasil = transaksiService.cairkanDeposito(
                    deposito, penerima, tanggalCair,
                    WebAkses.user(session).getIdUser()
            );
            redirect.addFlashAttribute(
                    berhasil ? "sukses" : "error",
                    berhasil ? "Deposito berhasil dicairkan!" : "Pencairan deposito gagal!"
            );

        } catch (DateTimeParseException e) {
            redirect.addFlashAttribute("error", "Tanggal harus format YYYY-MM-DD!");
        }

        return "redirect:/rekening/" + nomor + "/detail";
    }

    @PostMapping("/rekening/{nomor}/pindah")
    public String pindahkanDanaBeku(
            @PathVariable String nomor,
            @RequestParam String tujuan,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluPetugas(session, redirect)) {
            return "redirect:/rekening";
        }

        Rekening sumber = rekeningService.cariRekening(nomor);
        Rekening tujuanRekening = rekeningService.cariRekening(tujuan);

        if (sumber == null || tujuanRekening == null) {
            redirect.addFlashAttribute("error", "Rekening sumber/tujuan tidak ditemukan!");
            return "redirect:/rekening";
        }

        boolean berhasil = transaksiService.pindahkanDanaBeku(
                sumber, tujuanRekening, WebAkses.user(session).getIdUser()
        );
        redirect.addFlashAttribute(
                berhasil ? "sukses" : "error",
                berhasil ? "Dana beku berhasil dipindahkan!" : "Pemindahan dana beku gagal!"
        );
        return "redirect:/rekening/" + nomor + "/detail";
    }

    @PostMapping("/rekening/{nomor}/bunga")
    public String prosesBunga(
            @PathVariable String nomor,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        Rekening rekening = rekeningService.cariRekening(nomor);
        if (rekening == null) {
            redirect.addFlashAttribute("error", "Rekening tidak ditemukan!");
            return "redirect:/rekening";
        }

        boolean berhasil = transaksiService.prosesBungaDanAdministrasi(
                rekening, WebAkses.user(session).getIdUser()
        );
        redirect.addFlashAttribute(
                berhasil ? "sukses" : "error",
                berhasil ? "Bunga & administrasi berhasil diproses!"
                         : "Proses bunga gagal! Pastikan rekening AKTIF."
        );
        return "redirect:/rekening/" + nomor + "/detail";
    }

    private BigDecimal parseNominal(String nilai) {
        BigDecimal nominal = new BigDecimal(nilai.trim());
        if (nominal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new NumberFormatException("Nominal harus lebih dari 0");
        }
        return nominal;
    }
}
