package com.example.caffeto.web;

import com.example.caffeto.model.EstadoPedido;
import com.example.caffeto.service.VentaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Pantalla de pedidos. El cocinero los prepara y los marca como listos;
 * el mesero, el cajero o el administrador los entregan. Los permisos están en SecurityConfig.
 */
@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final VentaService ventaService;

    public PedidoController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("pedidos", ventaService.pedidosActivos());
        return "pedidos/lista";
    }

    @PostMapping("/{id}/preparar")
    public String preparar(@PathVariable Long id, RedirectAttributes redirect) {
        return cambiar(id, EstadoPedido.PENDIENTE, EstadoPedido.EN_PREPARACION, "en preparación", redirect);
    }

    @PostMapping("/{id}/listo")
    public String listo(@PathVariable Long id, RedirectAttributes redirect) {
        return cambiar(id, EstadoPedido.EN_PREPARACION, EstadoPedido.LISTO, "listo para entregar", redirect);
    }

    @PostMapping("/{id}/entregar")
    public String entregar(@PathVariable Long id, RedirectAttributes redirect) {
        return cambiar(id, EstadoPedido.LISTO, EstadoPedido.ENTREGADO, "entregado", redirect);
    }

    private String cambiar(Long id, EstadoPedido desde, EstadoPedido hacia, String texto, RedirectAttributes redirect) {
        try {
            ventaService.cambiarEstado(id, desde, hacia);
            redirect.addFlashAttribute("mensaje", "Pedido #" + id + " " + texto);
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/pedidos";
    }
}
