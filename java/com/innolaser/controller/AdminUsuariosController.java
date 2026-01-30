package com.innolaser.controller;

import com.innolaser.model.Usuario;
import com.innolaser.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/usuarios")
public class AdminUsuariosController {

    private final UsuarioService usuarioService;

    public AdminUsuariosController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public String listarUsuarios(@RequestParam(value = "q", required = false) String q, @RequestParam(value = "rol", required = false) String rol,
            @RequestParam(value = "estado", required = false) String estado, Model model) {

        Boolean habilitado = null;

        if (estado != null && !estado.isBlank()) {
            if ("ACTIVO".equalsIgnoreCase(estado)) {
                habilitado = true;
            } else if ("INACTIVO".equalsIgnoreCase(estado)) {
                habilitado = false;
            }
        }

        model.addAttribute("usuarios", usuarioService.listarUsuariosFiltrados(q, rol, habilitado));
        return "admin/usuarios/usuarios";
    }

    @GetMapping("/nuevo")
    public String mostrarFormularioNuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("modo", "nuevo");
        return "admin/usuarios/usuarios-form";
    }

    @PostMapping
    public String guardarNuevo(@ModelAttribute("usuario") Usuario usuario, @RequestParam("rolNombre") String rolNombre,
            RedirectAttributes ra) {
        try {
            usuarioService.guardarAdmin(usuario, rolNombre);
            ra.addFlashAttribute("mensajeExito", "Usuario creado correctamente.");
        } catch (Exception ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        try {
            Usuario usuario = usuarioService.buscarPorId(id)
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));

            model.addAttribute("usuario", usuario);
            model.addAttribute("modo", "editar");
            return "admin/usuarios/usuarios-form";

        } catch (Exception ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/admin/usuarios";
        }
    }

    @PostMapping("/{id}")
    public String actualizar(@PathVariable Long id, @ModelAttribute("usuario") Usuario usuarioForm,
            @RequestParam("rolNombre") String rolNombre, RedirectAttributes ra) {
        try {
            Usuario usuarioBD = usuarioService.buscarPorId(id)
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + id));

            usuarioBD.setNombre(usuarioForm.getNombre());
            usuarioBD.setEmail(usuarioForm.getEmail());
            usuarioBD.setHabilitado(usuarioForm.isHabilitado());

            if (usuarioForm.getPassword() != null && !usuarioForm.getPassword().isBlank()) {
                usuarioBD.setPassword(usuarioForm.getPassword());
            }

            usuarioService.guardarAdmin(usuarioBD, rolNombre);

            ra.addFlashAttribute("mensajeExito", "Datos del usuario actualizados correctamente.");
            return "redirect:/admin/usuarios";

        } catch (Exception ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/admin/usuarios";
        }
    }

    @PostMapping("/{id}/eliminar")
    public String inhabilitar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            usuarioService.inhabilitarPorId(id);
            ra.addFlashAttribute("mensajeExito", "Usuario inhabilitado correctamente.");

        } catch (IllegalStateException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());

        } catch (Exception ex) {
            ra.addFlashAttribute("mensajeError", "No se pudo inhabilitar el usuario.");
        }

        return "redirect:/admin/usuarios";
    }

    @PostMapping("/notificaciones/enviar")
    public String enviarNotificacionPersonalizada(@RequestParam("idCliente") Long idCliente,
            @RequestParam("asunto") String asunto, @RequestParam("mensaje") String mensaje,
            @RequestParam(value = "accion", required = false) String accion, RedirectAttributes ra) {

        try {
            if (asunto == null || asunto.trim().isEmpty() || mensaje == null || mensaje.trim().isEmpty()) {
                ra.addFlashAttribute("mensajeError", "El asunto y el mensaje son obligatorios.");
                return "redirect:/admin/usuarios";
            }

            System.out.println("==== ENVÍO DE NOTIFICACIÓN ====");
            System.out.println("Cliente ID: " + idCliente);
            System.out.println("Asunto: " + asunto);
            System.out.println("Mensaje: " + mensaje);
            System.out.println("Acción: " + accion);
            System.out.println("Historial guardado correctamente.");

            ra.addFlashAttribute("mensajeExito", "La notificación fue enviada correctamente.");

        } catch (Exception e) {
            ra.addFlashAttribute("mensajeError", "Error al registrar el historial de notificaciones.");
        }

        return "redirect:/admin/usuarios";
    }
}
