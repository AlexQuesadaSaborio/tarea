package com.innolaser.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/mis-pedidos")
public class MisPedidosController {
    
    public static class PedidoViewModel {
        private String codigo;
        private LocalDate fecha;
        private String estado;
        private BigDecimal total;
        private boolean puedeConfirmar;

        public PedidoViewModel(String codigo, LocalDate fecha, String estado,
                               BigDecimal total, boolean puedeConfirmar) {
            this.codigo = codigo;
            this.fecha = fecha;
            this.estado = estado;
            this.total = total;
            this.puedeConfirmar = puedeConfirmar;
        }

        public String getCodigo() {
            return codigo;
        }

        public LocalDate getFecha() {
            return fecha;
        }

        public String getEstado() {
            return estado;
        }

        public BigDecimal getTotal() {
            return total;
        }

        public boolean isPuedeConfirmar() {
            return puedeConfirmar;
        }
    }

    public static class ItemPedidoViewModel {
        private String nombreProducto;
        private int cantidad;
        private BigDecimal precioUnitario;

        public ItemPedidoViewModel(String nombreProducto, int cantidad, BigDecimal precioUnitario) {
            this.nombreProducto = nombreProducto;
            this.cantidad = cantidad;
            this.precioUnitario = precioUnitario;
        }

        public String getNombreProducto() {
            return nombreProducto;
        }

        public int getCantidad() {
            return cantidad;
        }

        public BigDecimal getPrecioUnitario() {
            return precioUnitario;
        }

        public BigDecimal getSubtotal() {
            return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        }
    }

    @GetMapping
    public String listarPedidos(Model model) {

        List<PedidoViewModel> pedidos = new ArrayList<>();
        pedidos.add(new PedidoViewModel(
                "P-2025-001",
                LocalDate.of(2025, 11, 10),
                "ENTREGADO",
                new BigDecimal("45000"),
                false
        ));
        pedidos.add(new PedidoViewModel(
                "P-2025-002",
                LocalDate.of(2025, 11, 20),
                "EN_TRANSITO",
                new BigDecimal("32500"),
                true
        ));

        model.addAttribute("pedidos", pedidos);

        return "pedidos/mis-pedidos";
    }

    @GetMapping("/{codigo}")
    public String verDetallePedido(@PathVariable("codigo") String codigo, Model model) {
        boolean entregado = "P-2025-001".equals(codigo);

        PedidoViewModel pedido = new PedidoViewModel(
                codigo,
                entregado ? LocalDate.of(2025, 11, 10) : LocalDate.of(2025, 11, 20),
                entregado ? "ENTREGADO" : "EN_TRANSITO",
                entregado ? new BigDecimal("45000") : new BigDecimal("21000"),
                !entregado
        );

        List<ItemPedidoViewModel> items = new ArrayList<>();
        if (entregado) {
            items.add(new ItemPedidoViewModel("Medallas Maratón Costa Rica", 25, new BigDecimal("1000")));
            items.add(new ItemPedidoViewModel("Medallas IV Open Costa Rica", 20, new BigDecimal("1000")));
        } else {
            items.add(new ItemPedidoViewModel("Medallas Maratón Costa Rica", 12, new BigDecimal("1000")));
            items.add(new ItemPedidoViewModel("Medallas IV Open Costa Rica", 9, new BigDecimal("1000")));
        }

        model.addAttribute("pedido", pedido);
        model.addAttribute("items", items);

        return "pedidos/detalle-pedido";
    }

    @PostMapping("/confirmar-entrega")
    public String confirmarEntrega(@RequestParam("codigoPedido") String codigoPedido,
                                   org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("mensajeExito",
                "Se ha confirmado la recepción del pedido " + codigoPedido + ".");

        return "redirect:/mis-pedidos";
    }
}