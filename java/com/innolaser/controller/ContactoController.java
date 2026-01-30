package com.innolaser.controller;

import com.innolaser.model.ContactoWeb;
import com.innolaser.service.UsuarioService;
import com.innolaser.service.ContactoWebService;
import org.springframework.ui.Model;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.util.HashMap;

@Controller
public class ContactoController {

    private final ContactoWebService contactoWebService;
    private final UsuarioService usuarioService;

    public ContactoController(ContactoWebService contactoWebService, UsuarioService usuarioService) {
        this.contactoWebService = contactoWebService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/contacto")
    public String contacto(Model model, Authentication auth) {

        model.addAttribute("nombreUsuario", "");
        model.addAttribute("emailUsuario", "");

        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {

            String emailLogin = auth.getName();

            usuarioService.buscarPorEmail(emailLogin).ifPresent(usuario -> {
                model.addAttribute("nombreUsuario", usuario.getNombre());
                model.addAttribute("emailUsuario", usuario.getEmail());
            });
        }

        return "contacto/contacto";
    }

    @PostMapping("/contacto/enviar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> enviarContacto(@RequestBody Map<String, String> datos) {
        Map<String, Object> response = new HashMap<>();

        try {
            String nombre = datos.get("nombre");
            String telefono = datos.get("telefono");
            String correo = datos.get("correo");
            String tipoConsulta = datos.get("tipoConsulta");
            String mensaje = datos.get("mensaje");

            if (nombre == null || nombre.trim().isEmpty()
                    || telefono == null || telefono.trim().isEmpty()
                    || correo == null || correo.trim().isEmpty()
                    || tipoConsulta == null || tipoConsulta.trim().isEmpty()
                    || mensaje == null || mensaje.trim().isEmpty()) {

                response.put("ok", false);
                response.put("mensaje", "Todos los campos son obligatorios");
                return ResponseEntity.badRequest().body(response);
            }

            ContactoWeb contactoWeb = new ContactoWeb();
            contactoWeb.setNombre(nombre.trim());
            contactoWeb.setTelefono(telefono.trim());
            contactoWeb.setCorreo(correo.trim());
            contactoWeb.setTipoConsulta(tipoConsulta);
            contactoWeb.setMensaje(mensaje.trim());

            String whatsappUrl = contactoWebService.procesarContacto(contactoWeb);

            response.put("ok", true);
            response.put("whatsappUrl", whatsappUrl);
            response.put("mensaje", "Mensaje procesado correctamente");

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            response.put("ok", false);
            response.put("mensaje", "Error al procesar la solicitud. Intente de nuevo.");
            return ResponseEntity.internalServerError().body(response);
        }
    }
}