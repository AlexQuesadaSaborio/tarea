package com.innolaser.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/reportes")
public class AdminReporteController {

    @GetMapping("")
    public String verPantallaReportes() {
        return "admin/reportes/reportes";
    }
}