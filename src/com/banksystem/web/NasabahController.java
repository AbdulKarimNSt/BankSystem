package com.banksystem.web;

import com.banksystem.model.Nasabah;
import com.banksystem.service.NasabahService;
import com.banksystem.service.RekeningService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NasabahController {

    private final NasabahService nasabahService;
    private final RekeningService rekeningService;

    public NasabahController(
            NasabahService nasabahService,
            RekeningService rekeningService) {

        this.nasabahService = nasabahService;
        this.rekeningService = rekeningService;
    }

    @GetMapping("/nasabah")
    public String daftar(
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        model.addAttribute("nasabahList", nasabahService.getDaftarNasabah());
        model.addAttribute("user", WebAkses.user(session));
        return "nasabah/list";
    }

    @GetMapping("/nasabah/tambah")
    public String formTambah(
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        model.addAttribute("nasabah", new NasabahForm());
        model.addAttribute("user", WebAkses.user(session));
        return "nasabah/form";
    }

    @PostMapping("/nasabah/tambah")
    public String tambah(
            @RequestParam String idNasabah,
            @RequestParam String nik,
            @RequestParam String nama,
            @RequestParam(required = false) String alamat,
            @RequestParam(required = false) String telepon,
            @RequestParam String email,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        try {
            Nasabah nasabah = new Nasabah(
                    idNasabah, nik, nama, alamat, telepon, email
            );

            if (nasabahService.tambahNasabah(nasabah)) {
                redirect.addFlashAttribute("sukses", "Nasabah berhasil ditambahkan!");
            } else {
                redirect.addFlashAttribute("error", "Gagal menambah nasabah. Cek NIK/ID duplikat.");
            }

        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/nasabah";
    }

    @GetMapping("/nasabah/{nik}/detail")
    public String detail(
            @PathVariable String nik,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            redirect.addFlashAttribute("error", "Nasabah tidak ditemukan!");
            return "redirect:/nasabah";
        }

        model.addAttribute("nasabah", nasabah);
        model.addAttribute("rekeningList",
                rekeningService.cariRekeningByNasabah(nasabah));
        model.addAttribute("user", WebAkses.user(session));
        return "nasabah/detail";
    }

    @GetMapping("/nasabah/{nik}/edit")
    public String formUbah(
            @PathVariable String nik,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            redirect.addFlashAttribute("error", "Nasabah tidak ditemukan!");
            return "redirect:/nasabah";
        }

        model.addAttribute("nasabah", nasabah);
        model.addAttribute("nik", nik);
        model.addAttribute("user", WebAkses.user(session));
        return "nasabah/edit";
    }

    @PostMapping("/nasabah/{nik}/edit")
    public String ubah(
            @PathVariable String nik,
            @RequestParam String nama,
            @RequestParam(required = false) String alamat,
            @RequestParam(required = false) String telepon,
            @RequestParam String email,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        boolean berhasil = nasabahService.ubahNasabah(
                nik, nama, alamat, telepon, email
        );

        redirect.addFlashAttribute(
                berhasil ? "sukses" : "error",
                berhasil ? "Data nasabah berhasil diubah!" : "Gagal mengubah data nasabah!"
        );
        return "redirect:/nasabah/" + nik + "/detail";
    }

    @PostMapping("/nasabah/{nik}/bekukan")
    public String bekukan(
            @PathVariable String nik,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        boolean berhasil = nasabahService.bekukanNasabah(nik);
        redirect.addFlashAttribute(
                berhasil ? "sukses" : "error",
                berhasil ? "Nasabah dan rekeningnya dibekukan!" : "Gagal membekukan nasabah!"
        );
        return "redirect:/nasabah/" + nik + "/detail";
    }

    @PostMapping("/nasabah/{nik}/aktifkan")
    public String aktifkan(
            @PathVariable String nik,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        boolean berhasil = nasabahService.aktifkanNasabah(nik);
        redirect.addFlashAttribute(
                berhasil ? "sukses" : "error",
                berhasil ? "Nasabah diaktifkan kembali!" : "Gagal mengaktifkan nasabah!"
        );
        return "redirect:/nasabah/" + nik + "/detail";
    }

    @PostMapping("/nasabah/{nik}/tutup")
    public String tutup(
            @PathVariable String nik,
            @RequestParam(required = false, defaultValue = "Ditutup melalui web")
            String keterangan,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        boolean berhasil = nasabahService.tutupNasabah(nik, keterangan);
        redirect.addFlashAttribute(
                berhasil ? "sukses" : "error",
                berhasil ? "Nasabah berhasil ditutup/diarsipkan!"
                         : "Gagal menutup nasabah. Pastikan semua rekening DITUTUP dan saldo 0!"
        );
        return "redirect:/nasabah/" + nik + "/detail";
    }

    @PostMapping("/nasabah/{nik}/hapus")
    public String hapusPermanen(
            @PathVariable String nik,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        boolean berhasil = nasabahService.hapusNasabahPermanen(nik);
        redirect.addFlashAttribute(
                berhasil ? "sukses" : "error",
                berhasil ? "Data nasabah dihapus permanen!"
                         : "Gagal menghapus. Nasabah harus DITUTUP dulu!"
        );
        return "redirect:/nasabah";
    }

    /** Form sederhana untuk data tambah nasabah. */
    public static class NasabahForm {
        private String idNasabah;
        private String nik;
        private String nama;
        private String alamat;
        private String telepon;
        private String email;

        public String getIdNasabah() {
            return idNasabah;
        }

        public void setIdNasabah(String idNasabah) {
            this.idNasabah = idNasabah;
        }

        public String getNik() {
            return nik;
        }

        public void setNik(String nik) {
            this.nik = nik;
        }

        public String getNama() {
            return nama;
        }

        public void setNama(String nama) {
            this.nama = nama;
        }

        public String getAlamat() {
            return alamat;
        }

        public void setAlamat(String alamat) {
            this.alamat = alamat;
        }

        public String getTelepon() {
            return telepon;
        }

        public void setTelepon(String telepon) {
            this.telepon = telepon;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }
}
