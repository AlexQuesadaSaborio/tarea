package com.innolaser.service;

import com.innolaser.model.ContactoWeb;
import com.innolaser.util.WhatsAppLinkBuilder;
import jakarta.mail.internet.MimeMessage;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class ContactoEmailSenderImpl implements ContactoEmailSender {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${innolaser.admin.email}")
    private String adminEmail;

    public ContactoEmailSenderImpl(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Override
    public void enviarContactoAdmin(ContactoWeb contactoWeb) {

        try {
            Context ctx = new Context();
            ctx.setVariable("nombre", contactoWeb.getNombre());
            ctx.setVariable("telefono", contactoWeb.getTelefono());
            ctx.setVariable("correo", contactoWeb.getCorreo());
            ctx.setVariable("tipoConsulta", contactoWeb.getTipoConsulta());
            ctx.setVariable("mensaje", contactoWeb.getMensaje());
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            ctx.setVariable("fechaRegistro", contactoWeb.getFechaRegistro().format(formatter));
            ctx.setVariable("anio", Year.now().getValue());

            String mensajeRespuesta = String.format(
                    "Hola %s, gracias por contactarnos. En relación a tu consulta sobre %s...",
                    contactoWeb.getNombre(),
                    contactoWeb.getTipoConsulta()
            );
            String whatsappUrl = WhatsAppLinkBuilder.build(contactoWeb.getTelefono(), mensajeRespuesta);
            ctx.setVariable("whatsappUrl", whatsappUrl);

            String html = templateEngine.process("emails/contacto-admin", ctx);

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo(adminEmail);
            helper.setSubject("Innolaser - Nuevo Contacto Web (" + contactoWeb.getTipoConsulta() + ")");
            helper.setText(html, true);

            mailSender.send(mimeMessage);

        } catch (Exception ex) {
            throw new RuntimeException("Error enviando correo de contacto al admin", ex);
        }
    }
}