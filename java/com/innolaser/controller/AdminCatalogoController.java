package com.innolaser.controller;

import com.innolaser.model.ProductoCatalogo;
import com.innolaser.service.CategoriaService;
import com.innolaser.service.FileStorageService;
import com.innolaser.service.ProductoCatalogoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/catalogo")
public class AdminCatalogoController {

    private final ProductoCatalogoService productoService;
    private final CategoriaService categoriaService;
    private final FileStorageService storageService;

    public AdminCatalogoController(ProductoCatalogoService productoService,
            CategoriaService categoriaService,
            FileStorageService storageService) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
        this.storageService = storageService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String disponibilidad,
            Model model) {

        Boolean activo = null;
        if ("ACTIVO".equalsIgnoreCase(estado)) {
            activo = true;
        }
        if ("INACTIVO".equalsIgnoreCase(estado)) {
            activo = false;
        }

        model.addAttribute("productos",
                productoService.listarFiltrado(q, categoriaId, activo, disponibilidad));

        model.addAttribute("categorias", categoriaService.listar(null));
        return "admin/catalogo/servicios";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("producto", new ProductoCatalogo());
        model.addAttribute("categorias", categoriaService.listar(null));
        return "admin/catalogo/servicios-form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("producto", productoService.obtenerPorId(id));
        model.addAttribute("categorias", categoriaService.listar(null));
        return "admin/catalogo/servicios-form";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("producto") ProductoCatalogo producto,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
            RedirectAttributes ra) {

        try {
            if (producto.getId() != null) {
                ProductoCatalogo actual = productoService.obtenerPorId(producto.getId());

                if (imagenFile == null || imagenFile.isEmpty()) {
                    producto.setImagenUrl(actual.getImagenUrl());
                }
            }

            if (imagenFile != null && !imagenFile.isEmpty()) {
                String url = storageService.guardarImagenCatalogo(imagenFile);
                producto.setImagenUrl(url);
            }

            productoService.guardar(producto);
            ra.addFlashAttribute("mensajeExito", "Producto guardado correctamente.");
            return "redirect:/admin/catalogo";

        } catch (Exception ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
            if (producto.getId() != null) {
                return "redirect:/admin/catalogo/editar/" + producto.getId();
            }
            return "redirect:/admin/catalogo/nuevo";
        }
    }

    @PostMapping("/{id}/inhabilitar")
    public String inhabilitar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            productoService.inactivar(id);
            ra.addFlashAttribute("mensajeExito", "Producto inhabilitado correctamente.");
        } catch (Exception ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/catalogo";
    }

    @PostMapping("/{id}/reactivar")
    public String reactivar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            productoService.reactivar(id);
            ra.addFlashAttribute("mensajeExito", "Producto reactivado correctamente.");
        } catch (Exception ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/catalogo";
    }
}
