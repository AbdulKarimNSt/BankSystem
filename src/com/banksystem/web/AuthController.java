package com.banksystem.web;

import com.banksystem.model.User;
import com.banksystem.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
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

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirect) {
        session.invalidate();
        redirect.addFlashAttribute("sukses", "Anda berhasil logout.");
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {

        SesiUser user = (SesiUser) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", user);
        return "dashboard";
    }
}
