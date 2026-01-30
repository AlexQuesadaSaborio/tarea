package com.innolaser.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/cierres")
public class AdminContabilidadController {

    @GetMapping("")
    public String verCierres() {
        return "admin/contabilidad/cierres-contables";
    }

    @GetMapping("/nuevo")
    public String nuevoCierre() {
        return "admin/contabilidad/cierres-form";
    }

    @GetMapping("/respaldos")
    public String verRespaldos() {
        return "admin/contabilidad/respaldos";
    }

    @GetMapping("/editar/{id}")
    public String editarCierre() {
        return "admin/contabilidad/cierres-form";
    }
}