package com.innolaser.service;

import jakarta.mail.internet.MimeMessage;
import java.time.Year;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class EmailSenderImpl implements EmailSender {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.url.base}")
    private String baseUrl;

    public EmailSenderImpl(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Override
    public void enviarRecuperacionPassword(String correoDestino, String nombre, String tokenPlano) {

        try {
            String link = baseUrl + "/registro/restablecer?token=" + tokenPlano;

            Context ctx = new Context();
            ctx.setVariable("nombre", nombre);
            ctx.setVariable("link", link);
            ctx.setVariable("minutos", 15);
            ctx.setVariable("anio", Year.now().getValue());

            String html = templateEngine.process("emails/reset-password", ctx);

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo(correoDestino);
            helper.setSubject("Innolaser - Restablecer contraseña");
            helper.setText(html, true);

            mailSender.send(mimeMessage);

        } catch (Exception ex) {
            throw new RuntimeException("Error enviando correo de recuperación", ex);
        }
    }
}