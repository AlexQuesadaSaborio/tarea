package com.innolaser.controller;

import com.innolaser.model.Usuario;
import com.innolaser.security.Auditar;
import com.innolaser.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;

@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private final UsuarioService usuarioService;

    public PerfilController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    private Usuario cargarUsuarioActual(Model model, Principal principal) {
        String email = principal.getName();
        Usuario usuario = usuarioService.buscarPorEmail(email).orElse(null);
        model.addAttribute("usuario", usuario);
        return usuario;
    }

    @Auditar(accion = "CONSULTA_PERFIL", detalle = "USUARIO CONSULTO SU PERFIL")
    @GetMapping
    public String mostrarPerfil(Model model, Principal principal) {
        cargarUsuarioActual(model, principal);
        return "perfil/perfil";
    }

    @Auditar(accion = "ACTUALIZA_PERFIL", detalle = "USUARIO ACTUALIZO SU PERFIL")
    @PostMapping("/actualizar")
    public String actualizarPerfil(@RequestParam String nombre, @RequestParam String email,
            @RequestParam(required = false) String password, Principal principal, RedirectAttributes ra) {
        try {
            String emailActual = principal.getName();
            usuarioService.actualizarPerfil(emailActual, nombre, email, password);

            if (!emailActual.equalsIgnoreCase(email)) {
                ra.addFlashAttribute("mensajeExito", "Perfil actualizado. Por favor inicia sesión nuevamente.");
                return "redirect:/logout";
            }

            ra.addFlashAttribute("mensajeExito", "Datos actualizados correctamente.");
            return "redirect:/perfil";

        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/perfil";

        } catch (Exception ex) {
            ra.addFlashAttribute("mensajeError", "Ocurrió un error al actualizar el perfil.");
            return "redirect:/perfil";
        }
    }

    @Auditar(accion = "ELIMINA_PERFIL", detalle = "USUARIO INHABILITO SU CUENTA")
    @PostMapping("/eliminar")
    public String eliminarCuenta(Principal principal, RedirectAttributes ra,
            HttpServletRequest request, HttpServletResponse response) {

        usuarioService.inhabilitarCuenta(principal.getName());
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(request, response, auth);
        }

        ra.addFlashAttribute("mensajeExito", "Cuenta inhabilitada correctamente.");
        return "redirect:/login?logout";
    }
}