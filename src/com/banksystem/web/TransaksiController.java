package com.banksystem.web;

import com.banksystem.model.Transaksi;
import com.banksystem.service.TransaksiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
public class TransaksiController {

    private final TransaksiService transaksiService;

    public TransaksiController(TransaksiService transaksiService) {
        this.transaksiService = transaksiService;
    }

    @GetMapping("/transaksi")
    public String daftar(
            @RequestParam(required = false) String q,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        String keyword = q == null ? "" : q.trim();
        List<Transaksi> semua = transaksiService.getDaftarTransaksi();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        List<Transaksi> hasil = keyword.isEmpty() ? semua : semua.stream()
                .filter(t -> cocok(t.getIdTransaksi(), keyword)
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
                .toList();

        model.addAttribute("transaksiList", hasil);
        model.addAttribute("q", keyword);
        model.addAttribute("jumlahTransaksi", semua.size());
        model.addAttribute("jumlahTampil", hasil.size());
        model.addAttribute("jumlahGagal", transaksiService.getJumlahTransaksiGagal());
        model.addAttribute("user", WebAkses.user(session));
        return "transaksi/list";
    }

    private boolean cocok(String nilai, String keyword) {
        return nilai != null && nilai.toLowerCase().contains(keyword.toLowerCase());
    }
}
