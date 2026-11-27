package com.banksystem.web;

import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class LaporanController {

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
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        model.addAttribute("jumlahNasabah", nasabahService.getJumlahNasabah());
        model.addAttribute("nasabahAktif", nasabahService.getJumlahNasabahAktif());
        model.addAttribute("nasabahBeku", nasabahService.getJumlahNasabahBeku());
        model.addAttribute("nasabahDitutup", nasabahService.getJumlahNasabahDitutup());

        model.addAttribute("jumlahRekening", rekeningService.getJumlahRekening());
        model.addAttribute("totalSaldo", rekeningService.getTotalSaldo());
        model.addAttribute("totalSaldoBeku", rekeningService.getTotalSaldoBeku());

        model.addAttribute("jumlahTransaksi", transaksiService.getJumlahTransaksi());
        model.addAttribute("jumlahGagal", transaksiService.getJumlahTransaksiGagal());

        Map<String, Object> perJenis = new LinkedHashMap<>();
        for (String jenis : new String[]{
                "SETORAN", "PENARIKAN", "TRANSFER KELUAR", "TRANSFER MASUK",
                "PENCAIRAN DEPOSITO", "PEMINDAHAN DANA BEKU",
                "BUNGA TABUNGAN", "BUNGA GIRO", "ADMINISTRASI"}) {

            Map<String, Object> baris = new LinkedHashMap<>();
            baris.put("jumlah", transaksiService.getJumlahTransaksiBerdasarkanJenis(jenis));
            baris.put("nominal", transaksiService.getTotalNominalBerdasarkanJenis(jenis));
            perJenis.put(jenis, baris);
        }
        model.addAttribute("perJenis", perJenis);
        model.addAttribute("user", WebAkses.user(session));
        return "laporan/index";
    }
}
