package com.innolaser.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/mis-facturas")
public class MisFacturasController {

    public static class FacturaView {
        private String numero;
        private LocalDate fecha;
        private BigDecimal monto;
        private String estado;

        public FacturaView(String numero, LocalDate fecha, BigDecimal monto, String estado) {
            this.numero = numero;
            this.fecha = fecha;
            this.monto = monto;
            this.estado = estado;
        }

        public String getNumero() { return numero; }
        public LocalDate getFecha() { return fecha; }
        public BigDecimal getMonto() { return monto; }
        public String getEstado() { return estado; }
    }

    @GetMapping
    public String listarFacturas(
            @RequestParam(value = "anio", required = false) Integer anio,
            Model model) {
        List<FacturaView> facturas = Arrays.asList(
            new FacturaView("F-2025-001", LocalDate.of(2025, 1, 10),
                    new BigDecimal("55000"), "PAGADA"),

            new FacturaView("F-2024-115", LocalDate.of(2024, 12, 20),
                    new BigDecimal("32000"), "PAGADA")
        );

        Set<Integer> anios = new TreeSet<>(Collections.reverseOrder());
        facturas.forEach(f -> anios.add(f.getFecha().getYear()));

        if (anio != null) {
            facturas = facturas.stream()
                    .filter(f -> f.getFecha().getYear() == anio)
                    .toList();
        }

        model.addAttribute("facturas", facturas);
        model.addAttribute("anios", anios);
        model.addAttribute("anioSeleccionado", anio);

        return "facturas/mis-facturas";
    }

    @GetMapping("/pdf/{numero}")
    public String descargarPDF(@PathVariable String numero) {
        System.out.println("Descargando PDF de factura: " + numero);
        return "redirect:/mis-facturas";
    }
}