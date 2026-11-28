package com.example.caffeto.web;

import com.example.caffeto.model.Rol;
import com.example.caffeto.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

/** Administración de usuarios. Solo el rol ADMIN puede entrar (ver SecurityConfig). */
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioService.listar());
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuarioForm", new UsuarioForm());
        model.addAttribute("roles", Rol.values());
        return "usuarios/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute("usuarioForm") UsuarioForm form,
                          BindingResult result,
                          Model model,
                          RedirectAttributes redirect) {
        if (!result.hasFieldErrors("username") && !usuarioService.usernameDisponible(form.getUsername().trim())) {
            result.rejectValue("username", "duplicado", "Ese nombre de usuario ya existe");
        }
        if (result.hasErrors()) {
            model.addAttribute("roles", Rol.values());
            return "usuarios/form";
        }
        usuarioService.crear(form);
        redirect.addFlashAttribute("mensaje", "Usuario creado correctamente");
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/activar")
    public String activar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        usuarioService.cambiarEstado(id, true, principal.getName());
        redirect.addFlashAttribute("mensaje", "Usuario activado");
        return "redirect:/usuarios";
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable Long id, Principal principal, RedirectAttributes redirect) {
        try {
            usuarioService.cambiarEstado(id, false, principal.getName());
            redirect.addFlashAttribute("mensaje", "Usuario desactivado: ya no podrá iniciar sesión");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
