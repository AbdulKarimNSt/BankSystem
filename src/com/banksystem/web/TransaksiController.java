package com.banksystem.web;

import com.banksystem.service.TransaksiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TransaksiController {

    private final TransaksiService transaksiService;

    public TransaksiController(TransaksiService transaksiService) {
        this.transaksiService = transaksiService;
    }

    @GetMapping("/transaksi")
    public String daftar(
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        model.addAttribute("transaksiList", transaksiService.getDaftarTransaksi());
        model.addAttribute("jumlahTransaksi", transaksiService.getJumlahTransaksi());
        model.addAttribute("jumlahGagal", transaksiService.getJumlahTransaksiGagal());
        model.addAttribute("user", WebAkses.user(session));
        return "transaksi/list";
    }
}
