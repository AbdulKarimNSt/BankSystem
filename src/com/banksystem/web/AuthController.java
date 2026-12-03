package com.banksystem.web;

import com.banksystem.model.Nasabah;
import com.banksystem.model.Rekening;
import com.banksystem.model.Transaksi;
import com.banksystem.model.User;
import com.banksystem.model.KategoriLaporan;
import com.banksystem.model.LaporanPetugas;
import com.banksystem.service.AuthService;
import com.banksystem.service.LaporanPetugasService;
import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import com.banksystem.service.TransaksiService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class AuthController {

    private final AuthService authService;
    private final NasabahService nasabahService;
    private final RekeningService rekeningService;
    private final TransaksiService transaksiService;
    private final LaporanPetugasService laporanPetugasService;

    public AuthController(
            AuthService authService,
            NasabahService nasabahService,
            RekeningService rekeningService,
            TransaksiService transaksiService,
            LaporanPetugasService laporanPetugasService) {

        this.authService = authService;
        this.nasabahService = nasabahService;
        this.rekeningService = rekeningService;
        this.transaksiService = transaksiService;
        this.laporanPetugasService = laporanPetugasService;
    }

    @GetMapping("/")
    public String beranda(HttpSession session) {
        return session.getAttribute("user") == null
                ? "redirect:/login" : "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String formLogin(HttpSession session) {
        if (session.getAttribute("user") != null) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirect) {

        User user = authService.login(username, password);

        if (user == null) {
            redirect.addFlashAttribute("error", "Username atau password salah!");
            return "redirect:/login";
        }

        session.setAttribute("user", SesiUser.dari(user));
        redirect.addFlashAttribute(
                "sukses", "Selamat datang, " + user.getUsername() + "!"
        );
        return "redirect:/dashboard";
    }

    @GetMapping("/tentang-kami")
    public String tentangKami(HttpSession session, Model model) {

        SesiUser user = (SesiUser) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "tentang-kami";
    }

    @GetMapping("/keamanan")
    public String keamanan(HttpSession session, Model model) {

        SesiUser user = WebAkses.user(session);
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "keamanan";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirect) {
        session.invalidate();
        redirect.addFlashAttribute("sukses", "Anda berhasil logout.");
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(
            @RequestParam(required = false) String nasabahQ,
            HttpSession session,
            Model model) {

        SesiUser user = (SesiUser) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);

        if (user.isAdmin()) {
            isiDashboardAdmin(model);
        } else {
            isiDashboardPetugas(model, user, nasabahQ);
        }

        return "dashboard";
    }

    private void isiDashboardPetugas(Model model, SesiUser user, String nasabahQ) {

        String keyword = nasabahQ == null ? "" : nasabahQ.trim();
        List<Nasabah> semuaNasabah = nasabahService.getDaftarNasabah();

        List<Nasabah> hasilNasabah = keyword.isEmpty()
                ? List.of()
                : semuaNasabah.stream()
                        .filter(n -> cocok(n.getIdNasabah(), keyword)
                                || cocok(n.getNik(), keyword)
                                || cocok(n.getNama(), keyword))
                        .limit(5)
                        .toList();

        List<Rekening> rekeningSorotan;

        if (keyword.isEmpty()) {
            rekeningSorotan = rekeningService.getDaftarRekening().stream()
                    .sorted(Comparator.comparing(Rekening::getNomorRekening).reversed())
                    .limit(3)
                    .toList();
        } else {
            Map<String, Rekening> unik = new LinkedHashMap<>();
            for (Nasabah nasabah : hasilNasabah) {
                for (Rekening rekening : rekeningService.cariRekeningByNasabah(nasabah)) {
                    unik.putIfAbsent(rekening.getNomorRekening(), rekening);
                }
            }
            rekeningSorotan = unik.values().stream()
                    .sorted(Comparator.comparing(Rekening::getNomorRekening).reversed())
                    .limit(6)
                    .toList();
        }

        List<Transaksi> transaksiTerbaru =
                new ArrayList<>(transaksiService.getDaftarTransaksi());
        Collections.reverse(transaksiTerbaru);

        model.addAttribute("nasabahQ", keyword);
        model.addAttribute("nasabahHasil", hasilNasabah);
        model.addAttribute("rekeningSorotan", rekeningSorotan);
        model.addAttribute("transaksiTerbaru",
                transaksiTerbaru.stream().limit(6).toList());
        model.addAttribute("jumlahNasabah", nasabahService.getJumlahNasabah());
        model.addAttribute("jumlahRekening", rekeningService.getJumlahRekening());

        List<LaporanPetugas> laporanSaya =
                laporanPetugasService.getLaporanPetugas(user.getIdUser());

        model.addAttribute("kategoriList", KategoriLaporan.values());
        model.addAttribute("nasabahAktifList", semuaNasabah.stream()
                .filter(Nasabah::isAktif)
                .sorted(Comparator.comparing(Nasabah::getNama))
                .toList());
        model.addAttribute("laporanSaya",
                laporanSaya.stream().limit(5).toList());
        model.addAttribute("laporanSayaBaru", laporanSaya.stream()
                .filter(LaporanPetugas::isBaru)
                .count());
        model.addAttribute("laporanSayaTotal", laporanSaya.size());
    }

    private void isiDashboardAdmin(Model model) {

        List<Nasabah> semuaNasabah = nasabahService.getDaftarNasabah();
        List<Rekening> semuaRekening = rekeningService.getDaftarRekening();

        model.addAttribute("totalSaldo", rekeningService.getTotalSaldo());
        model.addAttribute("totalSaldoBeku", rekeningService.getTotalSaldoBeku());
        model.addAttribute("jumlahRekening", rekeningService.getJumlahRekening());

        model.addAttribute("jumlahNasabah", nasabahService.getJumlahNasabah());
        model.addAttribute("nasabahAktif", nasabahService.getJumlahNasabahAktif());
        model.addAttribute("nasabahBeku", nasabahService.getJumlahNasabahBeku());
        model.addAttribute("nasabahDitutup", nasabahService.getJumlahNasabahDitutup());

        model.addAttribute("jumlahTransaksi", transaksiService.getJumlahTransaksi());
        model.addAttribute("jumlahGagal", transaksiService.getJumlahTransaksiGagal());

        model.addAttribute("nasabahBekuList", semuaNasabah.stream()
                .filter(Nasabah::isDibekukan)
                .limit(5)
                .toList());
        model.addAttribute("rekeningBekuList", semuaRekening.stream()
                .filter(Rekening::isDibekukan)
                .limit(5)
                .toList());

        List<LaporanPetugas> semuaLaporan =
                laporanPetugasService.getDaftarLaporan();

        model.addAttribute("laporanPerluTindakan", semuaLaporan.stream()
                .filter(l -> !l.isSelesai())
                .limit(5)
                .toList());
        model.addAttribute("laporanBaru", semuaLaporan.stream()
                .filter(LaporanPetugas::isBaru).count());
        model.addAttribute("laporanDiproses", semuaLaporan.stream()
                .filter(LaporanPetugas::isDiproses).count());
        model.addAttribute("laporanSelesai", semuaLaporan.stream()
                .filter(LaporanPetugas::isSelesai).count());
        model.addAttribute("laporanTotal", semuaLaporan.size());
    }

    private boolean cocok(String nilai, String keyword) {
        return nilai != null
                && nilai.toLowerCase().contains(keyword.toLowerCase());
    }
}
