package com.innolaser.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/inventario")
public class AdminInventarioController {

    @GetMapping("")
    public String verInventario() {
        return "admin/inventario/inventario";
    }

    @GetMapping("/productos/nuevo")
    public String nuevoProducto() {
        return "admin/inventario/productos-form";
    }

    @GetMapping("/compras/nueva")
    public String nuevaCompra() {
        return "admin/inventario/inventario-compra";
    }
}