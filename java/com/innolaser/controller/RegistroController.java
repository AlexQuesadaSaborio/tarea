package com.innolaser.controller;

import com.innolaser.model.Usuario;
import com.innolaser.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.innolaser.service.PasswordResetService;
import com.innolaser.util.PasswordPolicyValidator;

@Controller
@RequestMapping("/registro")
public class RegistroController {

    private final UsuarioService usuarioService;
    private final PasswordResetService passwordResetService;
    private final PasswordPolicyValidator passwordPolicyValidator;

    public RegistroController(UsuarioService usuarioService, PasswordResetService passwordResetService,
            PasswordPolicyValidator passwordPolicyValidator) {
        this.usuarioService = usuarioService;
        this.passwordResetService = passwordResetService;
        this.passwordPolicyValidator = passwordPolicyValidator;
    }

    @GetMapping("")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro/registro";
    }

    @PostMapping("")
    public String procesarRegistro(@ModelAttribute("usuario") Usuario usuario,
            @RequestParam("confirm") String confirmPassword, RedirectAttributes ra) {
        try {
            usuarioService.registrarUsuario(usuario, confirmPassword);
            return "redirect:/login?ok";

        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/registro";

        } catch (Exception ex) {
            ra.addFlashAttribute("mensajeError", "Ocurrió un error inesperado. Inténtalo de nuevo.");
            return "redirect:/registro";
        }
    }

    @GetMapping("/recuperar")
    public String mostrarRecuperar() {
        return "registro/recuperar";
    }

    @PostMapping("/recuperar")
    public String procesarRecuperar(@RequestParam("email") String email, RedirectAttributes ra) {

        if (passwordPolicyValidator.esVacio(email)) {
            ra.addFlashAttribute("mensajeError", "Debes ingresar un correo válido.");
            return "redirect:/registro/recuperar";
        }

        passwordResetService.solicitarRecuperacion(email);

        ra.addFlashAttribute("mensajeExito",
                "Si el correo está registrado, recibirás un enlace de recuperación.");
        return "redirect:/registro/recuperar";
    }

    @GetMapping("/restablecer")
    public String mostrarRestablecer(@RequestParam(name = "token", required = false) String token, Model model) {
        model.addAttribute("token", token);
        return "registro/restablecer";
    }

    @PostMapping("/restablecer")
    public String procesarRestablecer(@RequestParam("password") String password, @RequestParam("confirm") String confirm,
            @RequestParam("token") String token, RedirectAttributes ra) {

        if (passwordPolicyValidator.esVacio(password) || passwordPolicyValidator.esVacio(confirm)) {
            ra.addFlashAttribute("mensajeError", "Debes completar todos los campos.");
            return "redirect:/registro/restablecer?token=" + token;
        }

        if (!password.equals(confirm)) {
            ra.addFlashAttribute("mensajeError", "Las contraseñas no coinciden.");
            return "redirect:/registro/restablecer?token=" + token;
        }

        if (!passwordPolicyValidator.esPasswordSegura(password)) {
            ra.addFlashAttribute("mensajeError", "La contraseña no cumple la política de seguridad.");
            return "redirect:/registro/restablecer?token=" + token;
        }

        try {
            passwordResetService.restablecerPassword(token, password);
            ra.addFlashAttribute("mensajeExito", "Contraseña actualizada correctamente.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("mensajeError", ex.getMessage());
            return "redirect:/registro/restablecer?token=" + token;
        }
    }
}