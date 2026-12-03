package com.banksystem.web;

import com.banksystem.model.Nasabah;
import com.banksystem.service.NasabahService;
import com.banksystem.service.PinUtil;
import com.banksystem.service.RekeningService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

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
            @RequestParam(required = false) String q,
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluLogin(session, redirect)) {
            return "redirect:/login";
        }

        String keyword = q == null ? "" : q.trim();
        List<Nasabah> semua = nasabahService.getDaftarNasabah();
        List<Nasabah> hasil = keyword.isEmpty() ? semua : semua.stream()
                .filter(n -> cocok(n.getIdNasabah(), keyword)
                        || cocok(n.getNik(), keyword)
                        || cocok(n.getNama(), keyword)
                        || cocok(n.getNoTelepon(), keyword)
                        || cocok(n.getEmail(), keyword)
                        || cocok(n.getStatus() == null ? "" : n.getStatus().name(), keyword))
                .toList();

        model.addAttribute("nasabahList", hasil);
        model.addAttribute("q", keyword);
        model.addAttribute("totalNasabah", semua.size());
        model.addAttribute("user", WebAkses.user(session));
        return "nasabah/list";
    }

    private boolean cocok(String nilai, String keyword) {
        return nilai != null && nilai.toLowerCase().contains(keyword.toLowerCase());
    }

    @GetMapping("/nasabah/tambah")
    public String formTambah(
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluPetugas(session, redirect)) {
            return "redirect:/nasabah";
        }

        model.addAttribute("nasabah", new NasabahForm());
        model.addAttribute("idOtomatis", nasabahService.generateIdNasabah());
        model.addAttribute("user", WebAkses.user(session));
        return "nasabah/form";
    }

    @PostMapping("/nasabah/tambah")
    public String tambah(
            @RequestParam String nik,
            @RequestParam String nama,
            @RequestParam(required = false) String alamat,
            @RequestParam(required = false) String telepon,
            @RequestParam String email,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluPetugas(session, redirect)) {
            return "redirect:/nasabah";
        }

        String nikBersih = nik == null ? "" : nik.trim();
        String namaBersih = nama == null ? "" : nama.trim();
        String alamatBersih = alamat == null ? "" : alamat.trim();
        String teleponBersih = telepon == null ? "" : telepon.trim();
        String emailBersih = email == null ? "" : email.trim();

        if (nikBersih.isEmpty() || namaBersih.isEmpty()
                || teleponBersih.isEmpty() || emailBersih.isEmpty()
                || alamatBersih.isEmpty()) {
            redirect.addFlashAttribute("error",
                    "NIK, Nama Lengkap, No. Telepon, Email, dan Alamat wajib diisi!");
            return "redirect:/nasabah/tambah";
        }

        try {
            String id = nasabahService.generateIdNasabah();
            Nasabah nasabah = new Nasabah(
                    id, nikBersih, namaBersih, alamatBersih,
                    teleponBersih, emailBersih
            );

            if (nasabahService.tambahNasabah(nasabah)) {
                redirect.addFlashAttribute(
                        "sukses", "Nasabah " + id + " berhasil ditambahkan!"
                );
            } else {
                redirect.addFlashAttribute(
                        "error", "Gagal menambah nasabah. Cek NIK duplikat atau coba lagi."
                );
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

    @PostMapping("/nasabah/{nik}/pin")
    public String aturPin(
            @PathVariable String nik,
            @RequestParam(required = false) String pinLama,
            @RequestParam String pinBaru,
            @RequestParam String konfirmasi,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluPetugas(session, redirect)) {
            return "redirect:/nasabah";
        }

        Nasabah nasabah = nasabahService.cariNasabah(nik);

        if (nasabah == null) {
            redirect.addFlashAttribute("error", "Nasabah tidak ditemukan!");
            return "redirect:/nasabah";
        }

        if (nasabah.isDitutup()) {
            redirect.addFlashAttribute(
                    "error", "Nasabah sudah ditutup; PIN tidak dapat diubah!"
            );
            return "redirect:/nasabah/" + nik + "/detail";
        }

        String baru = pinBaru == null ? "" : pinBaru.trim();
        String ulang = konfirmasi == null ? "" : konfirmasi.trim();

        if (!baru.equals(ulang)) {
            redirect.addFlashAttribute(
                    "error", "Konfirmasi PIN baru tidak sama!"
            );
            return "redirect:/nasabah/" + nik + "/detail";
        }

        if (!PinUtil.valid(baru)) {
            redirect.addFlashAttribute(
                    "error", "PIN harus tepat 6 digit angka!"
            );
            return "redirect:/nasabah/" + nik + "/detail";
        }

        boolean sudahPunyaPin = nasabah.punyaPin();
        boolean berhasil;
        String pesanGagal;

        String idNasabah = nasabah.getIdNasabah();

        if (sudahPunyaPin) {
            berhasil = nasabahService.ubahPin(idNasabah, pinLama, baru);
            pesanGagal = "PIN lama salah. PIN baru tidak diubah!";
        } else {
            berhasil = nasabahService.pasangPin(idNasabah, baru);
            pesanGagal = "Gagal membuat PIN. Coba lagi!";
        }

        redirect.addFlashAttribute(
                berhasil ? "sukses" : "error",
                berhasil
                        ? (sudahPunyaPin
                                ? "PIN nasabah berhasil diubah!"
                                : "PIN nasabah berhasil dibuat!")
                        : pesanGagal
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
        private String nik;
        private String nama;
        private String alamat;
        private String telepon;
        private String email;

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
