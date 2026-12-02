package com.banksystem.web;

import com.banksystem.model.KategoriLaporan;
import com.banksystem.model.LaporanPetugas;
import com.banksystem.model.Nasabah;
import com.banksystem.service.LaporanPetugasService;
import com.banksystem.service.NasabahService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Comparator;
import java.util.List;

@Controller
public class LaporanPetugasController {

    private static final List<String> PILIHAN_STATUS =
            List.of(LaporanPetugas.STATUS_BARU,
                    LaporanPetugas.STATUS_DIPROSES,
                    LaporanPetugas.STATUS_SELESAI);

    private final LaporanPetugasService laporanService;
    private final NasabahService nasabahService;

    public LaporanPetugasController(
            LaporanPetugasService laporanService,
            NasabahService nasabahService) {

        this.laporanService = laporanService;
        this.nasabahService = nasabahService;
    }

    /* =========================
       Sisi Petugas
       ========================= */

    @GetMapping("/lapor")
    public String index(
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        SesiUser user = WebAkses.user(session);
        if (!user.isPetugas()) {
            return "redirect:/lapor/masuk";
        }

        isiModelPetugas(model, user);
        return "lapor/index";
    }

    @PostMapping("/lapor")
    public String kirim(
            @RequestParam String kategori,
            @RequestParam(required = false) String nasabahId,
            @RequestParam String judul,
            @RequestParam String isi,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluPetugas(session, redirect)) {
            return "redirect:/dashboard";
        }

        SesiUser user = WebAkses.user(session);

        try {
            LaporanPetugas laporan = laporanService.buatLaporan(
                    user.getIdUser(), nasabahId, kategori, judul, isi
            );
            redirect.addFlashAttribute(
                    "sukses",
                    "Laporan " + laporan.getIdLaporan()
                            + " terkirim ke Admin."
            );
        } catch (IllegalArgumentException
                 | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/lapor";
    }

    /* =========================
       Sisi Admin
       ========================= */

    @GetMapping("/lapor/masuk")
    public String masuk(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        List<LaporanPetugas> semua = laporanService.getDaftarLaporan();

        String filterStatus = status == null ? "" : status.trim().toUpperCase();
        String filterQ = q == null ? "" : q.trim();

        List<LaporanPetugas> hasil = semua.stream()
                .filter(l -> filterStatus.isEmpty()
                        || filterStatus.equals(l.getStatus()))
                .filter(l -> filterQ.isEmpty() || cocok(l, filterQ))
                .toList();

        model.addAttribute("user", WebAkses.user(session));
        model.addAttribute("laporanList", hasil);
        model.addAttribute("filterStatus", filterStatus);
        model.addAttribute("filterQ", filterQ);
        model.addAttribute("statusList", PILIHAN_STATUS);
        model.addAttribute("jumlahBaru", hitung(semua, LaporanPetugas.STATUS_BARU));
        model.addAttribute("jumlahDiproses", hitung(semua, LaporanPetugas.STATUS_DIPROSES));
        model.addAttribute("jumlahSelesai", hitung(semua, LaporanPetugas.STATUS_SELESAI));
        model.addAttribute("jumlahTotal", semua.size());

        return "lapor/masuk";
    }

    @GetMapping("/lapor/{id}")
    public String detail(
            @PathVariable String id,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        LaporanPetugas laporan = laporanService.getLaporan(id);
        if (laporan == null) {
            redirect.addFlashAttribute("error", "Laporan tidak ditemukan!");
            return "redirect:/lapor/masuk";
        }

        model.addAttribute("user", WebAkses.user(session));
        model.addAttribute("laporan", laporan);
        model.addAttribute("statusList", List.of(
                LaporanPetugas.STATUS_DIPROSES,
                LaporanPetugas.STATUS_SELESAI
        ));
        return "lapor/detail";
    }

    @PostMapping("/lapor/{id}/tangani")
    public String tangani(
            @PathVariable String id,
            @RequestParam String status,
            @RequestParam(required = false) String catatanAdmin,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        SesiUser user = WebAkses.user(session);

        try {
            laporanService.tanganiLaporan(
                    id, status, catatanAdmin, user.getIdUser()
            );
            redirect.addFlashAttribute(
                    "sukses", "Laporan " + id + " berhasil diperbarui."
            );
        } catch (IllegalArgumentException
                 | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/lapor/" + id;
    }

    private void isiModelPetugas(Model model, SesiUser user) {
        List<Nasabah> nasabahAktif = nasabahService.getDaftarNasabah().stream()
                .filter(Nasabah::isAktif)
                .sorted(Comparator.comparing(Nasabah::getNama))
                .toList();

        model.addAttribute("user", user);
        model.addAttribute("kategoriList", KategoriLaporan.values());
        model.addAttribute("nasabahAktifList", nasabahAktif);
        model.addAttribute("laporanSaya",
                laporanService.getLaporanPetugas(user.getIdUser()));
    }

    private boolean cocok(LaporanPetugas laporan, String keyword) {
        String k = keyword.toLowerCase();
        return cocok(laporan.getIdLaporan(), k)
                || cocok(laporan.getJudul(), k)
                || cocok(laporan.getIsi(), k)
                || cocok(laporan.getPetugasNama(), k)
                || cocok(laporan.getNasabahNama(), k)
                || cocok(laporan.getKategoriLabel(), k);
    }

    private boolean cocok(String nilai, String keyword) {
        return nilai != null && nilai.toLowerCase().contains(keyword);
    }

    private long hitung(List<LaporanPetugas> daftar, String status) {
        return daftar.stream()
                .filter(l -> status.equals(l.getStatus()))
                .count();
    }
}
