package com.banksystem.web;

import com.banksystem.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/user")
    public String daftar(
            HttpSession session,
            Model model,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        model.addAttribute("userList", authService.getDaftarUser());
        model.addAttribute("user", WebAkses.user(session));
        return "user/list";
    }

    @PostMapping("/user/tambah")
    public String tambah(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String role,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        boolean berhasil = authService.tambahUser(username, password, role);
        redirect.addFlashAttribute(
                berhasil ? "sukses" : "error",
                berhasil ? "Pengguna berhasil ditambahkan!" : "Gagal menambahkan pengguna!"
        );
        return "redirect:/user";
    }

    @PostMapping("/user/{username}/status")
    public String ubahStatus(
            @PathVariable String username,
            @RequestParam String status,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        boolean berhasil = authService.ubahStatusUser(username, status);
        redirect.addFlashAttribute(
                berhasil ? "sukses" : "error",
                berhasil ? "Status pengguna berhasil diubah!" : "Gagal mengubah status pengguna!"
        );
        return "redirect:/user";
    }

    @PostMapping("/user/{username}/hapus")
    public String hapus(
            @PathVariable String username,
            HttpSession session,
            RedirectAttributes redirect) {

        if (WebAkses.perluAdmin(session, redirect)) {
            return "redirect:/dashboard";
        }

        boolean berhasil = authService.hapusUser(username);
        redirect.addFlashAttribute(
                berhasil ? "sukses" : "error",
                berhasil ? "Pengguna berhasil dihapus!" : "Gagal menghapus pengguna!"
        );
        return "redirect:/user";
    }
}
