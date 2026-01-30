package com.innolaser.controller;

import com.innolaser.model.Categoria;
import com.innolaser.service.CategoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categorias")
public class AdminCategoriasController {

    private final CategoriaService categoriaService;

    public AdminCategoriasController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("categorias", categoriaService.listar(q));
        return "admin/categorias/categorias";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("categoria", new Categoria());
        return "admin/categorias/categorias-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("categoria", categoriaService.obtenerPorId(id));
        return "admin/categorias/categorias-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Categoria categoria, RedirectAttributes ra) {
        try {
            categoriaService.guardar(categoria);
            ra.addFlashAttribute("mensajeExito", "Categoría guardada correctamente.");
            return "redirect:/admin/categorias";

        } catch (Exception ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
            if (categoria.getId() != null) {
                return "redirect:/admin/categorias/editar/" + categoria.getId();
            }
            return "redirect:/admin/categorias/nuevo";
        }
    }

    @PostMapping("/{id}/inhabilitar")
    public String inhabilitar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            categoriaService.inactivar(id);
            ra.addFlashAttribute("mensajeExito", "Categoría inhabilitada correctamente.");
        } catch (Exception ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/categorias";
    }
}