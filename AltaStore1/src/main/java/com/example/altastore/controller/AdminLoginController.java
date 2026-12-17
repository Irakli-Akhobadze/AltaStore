package com.example.altastore.controller;

import com.example.altastore.repository.AdminAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AdminLoginController {
    private final AdminAccountRepository admins;

    public AdminLoginController(AdminAccountRepository admins) {
        this.admins = admins;
    }

    @GetMapping({"/admin/login", "/admin-login"})
    public String login() {
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String signIn(@RequestParam String username, @RequestParam String password,
                         HttpServletRequest request, Model model) {
        var admin = admins.findById(username).orElse(null);
        if (admin == null || !BCrypt.checkpw(password, admin.getPasswordHash())) {
            model.addAttribute("error", "მომხმარებელი ან პაროლი არასწორია");
            return "admin-login";
        }
        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute("adminUsername", admin.getUsername());
        return "redirect:/admin";
    }

    @PostMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("adminUsername");
        return "redirect:/admin/login";
    }
}
