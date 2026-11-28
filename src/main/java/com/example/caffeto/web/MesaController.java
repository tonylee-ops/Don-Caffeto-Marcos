package com.example.caffeto.web;

import com.example.caffeto.service.MesaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Panel de mesas del mesero: muestra qué mesas están libres u ocupadas. */
@Controller
@RequestMapping("/mesas")
public class MesaController {

    private final MesaService mesaService;

    public MesaController(MesaService mesaService) {
        this.mesaService = mesaService;
    }

    @GetMapping
    public String panel(Model model) {
        var mesas = mesaService.panel();
        model.addAttribute("mesas", mesas);
        model.addAttribute("zonas", mesas.stream().map(m -> m.getMesa().getZona()).distinct().toList());
        model.addAttribute("libres", mesas.stream().filter(m -> !m.getMesa().isOcupada()).count());
        model.addAttribute("ocupadas", mesas.stream().filter(m -> m.getMesa().isOcupada()).count());
        return "mesas/panel";
    }

    @PostMapping("/{id}/liberar")
    public String liberar(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            mesaService.liberar(id);
            redirect.addFlashAttribute("mensaje", "Mesa liberada: ya está disponible");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mesas";
    }
}
