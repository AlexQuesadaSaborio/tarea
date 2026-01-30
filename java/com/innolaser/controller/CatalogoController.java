package com.innolaser.controller;

import com.innolaser.dto.ComentarioRequest;
import com.innolaser.service.CategoriaService;
import com.innolaser.dto.ProductoDetalleDTO;
import com.innolaser.service.ComentarioProductoService;
import com.innolaser.service.ProductoCatalogoService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class CatalogoController {

    private final ProductoCatalogoService productoCatalogoService;
    private final ComentarioProductoService comentarioProductoService;

    public CatalogoController(ProductoCatalogoService productoCatalogoService, ComentarioProductoService comentarioProductoService) {
        this.productoCatalogoService = productoCatalogoService;
        this.comentarioProductoService = comentarioProductoService;
    }

    @GetMapping("/catalogo")
    public String catalogo(Model model) {
        model.addAttribute("productos", productoCatalogoService.listarPublico());

        return "catalogo/catalogo";
    }

    @GetMapping("/catalogo/producto/{id}")
    @ResponseBody
    public ProductoDetalleDTO detalleProducto(@PathVariable Long id) {
        return productoCatalogoService.obtenerDetallePublico(id);
    }

    @PostMapping("/catalogo/producto/{id}/comentario")
    @ResponseBody
    public void crearComentario(@PathVariable Long id,
            @RequestBody ComentarioRequest req,
            Authentication authentication) {

        String emailLogueado = authentication.getName();
        comentarioProductoService.crearPendiente(id, emailLogueado, req.getComentario(), req.getEstrellas());
    }
}
