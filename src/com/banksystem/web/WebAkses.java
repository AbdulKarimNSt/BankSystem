package com.banksystem.web;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Pemeriksaan sesi dan role untuk halaman web. */
public final class WebAkses {

    private WebAkses() {
    }

    public static SesiUser user(HttpSession session) {
        Object nilai = session.getAttribute("user");
        return nilai instanceof SesiUser ? (SesiUser) nilai : null;
    }

    public static boolean perluLogin(
            HttpSession session, RedirectAttributes redirect) {

        if (user(session) == null) {
            redirect.addFlashAttribute("error", "Silakan login terlebih dahulu!");
            return true;
        }
        return false;
    }

    public static boolean perluAdmin(
            HttpSession session, RedirectAttributes redirect) {

        if (perluLogin(session, redirect)) {
            return true;
        }

        SesiUser user = user(session);
        if (!user.isAdmin()) {
            redirect.addFlashAttribute("error", "Halaman ini hanya untuk ADMIN!");
            return true;
        }
        return false;
    }

    public static boolean perluPetugas(
            HttpSession session, RedirectAttributes redirect) {

        if (perluLogin(session, redirect)) {
            return true;
        }

        SesiUser user = user(session);
        if (!user.isPetugas()) {
            redirect.addFlashAttribute(
                    "error", "Aksi ini hanya dapat dilakukan PETUGAS!");
            return true;
        }
        return false;
    }
}
