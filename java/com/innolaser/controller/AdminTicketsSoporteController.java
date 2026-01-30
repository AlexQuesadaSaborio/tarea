package com.innolaser.controller;

import com.innolaser.model.Estado;
import com.innolaser.model.TicketSoporte;
import com.innolaser.repository.EstadoRepository;
import com.innolaser.repository.TicketSoporteRepository;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/soporte")
public class AdminTicketsSoporteController {

    private final TicketSoporteRepository ticketRepo;
    private final EstadoRepository estadoRepo;

    public AdminTicketsSoporteController(TicketSoporteRepository ticketRepo, EstadoRepository estadoRepo) {
        this.ticketRepo = ticketRepo;
        this.estadoRepo = estadoRepo;
    }

    @GetMapping("/tickets-soporte")
    public String listarTickets(Model model) {

        List<TicketSoporte> tickets = ticketRepo.findAllByOrderByFechaDesc();
        model.addAttribute("tickets", tickets);

        return "admin/soporte/tickets-soporte";
    }

    @GetMapping("/tickets-soporte/{id}")
    public String verDetalle(@PathVariable Long id, Model model, RedirectAttributes ra) {

        TicketSoporte ticket = ticketRepo.findById(id).orElse(null);

        if (ticket == null) {
            ra.addFlashAttribute("mensajeError", "Ticket no encontrado.");
            return "redirect:/admin/soporte/tickets-soporte";
        }

        model.addAttribute("ticket", ticket);
        return "admin/soporte/ticket-detalle";
    }

    @PostMapping("/tickets-soporte/{id}/estado")
    public String actualizarEstado(
            @PathVariable Long id,
            @RequestParam String estado,
            RedirectAttributes ra
    ) {

        TicketSoporte ticket = ticketRepo.findById(id).orElse(null);

        if (ticket == null) {
            ra.addFlashAttribute("mensajeError", "Ticket no encontrado.");
            return "redirect:/admin/soporte/tickets-soporte";
        }

        Estado nuevoEstado = estadoRepo.findByNombre(estado).orElse(null);

        if (nuevoEstado == null) {
            ra.addFlashAttribute("mensajeError", "El estado seleccionado no existe.");
            return "redirect:/admin/soporte/tickets-soporte";
        }

        ticket.setEstado(nuevoEstado);
        ticketRepo.save(ticket);

        ra.addFlashAttribute("mensajeExito",
                "Ticket #" + ticket.getId() + " actualizado a " + nuevoEstado.getNombre());

        return "redirect:/admin/soporte/tickets-soporte";
    }
}