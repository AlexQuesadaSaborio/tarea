package com.innolaser.controller;

import com.innolaser.service.TicketSoporteService;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mis-tickets")
public class MisTicketsController {

    private final TicketSoporteService ticketSoporteService;

    public MisTicketsController(TicketSoporteService ticketSoporteService) {
        this.ticketSoporteService = ticketSoporteService;
    }

    @GetMapping
    public String verTickets(Model model, Principal principal) {

        String emailUsuario = principal.getName();

        model.addAttribute("tickets", ticketSoporteService.obtenerTicketsDelUsuario(emailUsuario));
        return "soporte/mis-tickets";
    }

    @PostMapping
    public String crearTicket(
            @RequestParam String asunto,
            @RequestParam String descripcion,
            @RequestParam(required = false) MultipartFile archivoAdjunto,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            String emailUsuario = principal.getName();

            Long id = ticketSoporteService.crearTicket(emailUsuario, asunto, descripcion, archivoAdjunto);

            redirectAttributes.addFlashAttribute("mensajeExito",
                    "Ticket #" + id + " creado correctamente.");

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("mensajeError", ex.getMessage());
        }

        return "redirect:/mis-tickets";
    }
}