package com.innolaser.controller;

import com.innolaser.model.enums.EstadoComentario;
import com.innolaser.service.ComentarioProductoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/comentarios")
public class AdminComentariosController {

    private final ComentarioProductoService comentarioService;

    public AdminComentariosController(ComentarioProductoService comentarioService) {
        this.comentarioService = comentarioService;
    }

    @GetMapping
    public String listar(@RequestParam(value = "estado", required = false) String estado,
            @RequestParam(value = "q", required = false) String q,
            Model model) {

        EstadoComentario estadoEnum = null;
        if (estado != null && !estado.isBlank()) {
            estadoEnum = EstadoComentario.valueOf(estado);
        }

        model.addAttribute("comentarios", comentarioService.listarAdmin(estadoEnum, q));
        model.addAttribute("estadoSeleccionado", estado);
        model.addAttribute("q", q);

        return "admin/comentarios/comentarios";
    }

    @PostMapping("/{id}/aprobar")
    public String aprobar(@PathVariable Long id, RedirectAttributes ra) {
        comentarioService.aprobar(id);
        ra.addFlashAttribute("mensajeExito", "Comentario aprobado y publicado");
        return "redirect:/admin/comentarios";
    }

    @PostMapping("/{id}/ocultar")
    public String ocultar(@PathVariable Long id, RedirectAttributes ra) {
        comentarioService.ocultar(id);
        ra.addFlashAttribute("mensajeExito", "Comentario ocultado");
        return "redirect:/admin/comentarios";
    }
}