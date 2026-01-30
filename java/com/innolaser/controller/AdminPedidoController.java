package com.innolaser.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/pedidos")
public class AdminPedidoController {

    @GetMapping("")
    public String listarPedidos() {
        return "admin/pedidos/pedidos";
    }

    @GetMapping("/detalle")
    public String verDetalle() {
        return "admin/pedidos/pedido-detalle";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevoPedido() {
        return "admin/pedidos/pedidos-form";
    }

    @GetMapping("/editar")
    public String mostrarFormularioEditarPedido() {
        return "admin/pedidos/pedidos-form";
    }
}