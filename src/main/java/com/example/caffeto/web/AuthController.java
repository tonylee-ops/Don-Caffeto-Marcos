package com.example.caffeto.web;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Páginas de inicio de sesión y de acceso denegado. El POST /login lo procesa Spring Security. */
@Controller
public class AuthController {

    @GetMapping("/login")
    public String login(Authentication auth) {
        // Si ya inició sesión, no tiene sentido mostrarle el login otra vez
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        return "login";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }
}
