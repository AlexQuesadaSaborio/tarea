package com.innolaser.service;

import com.innolaser.model.TicketSoporte;
import jakarta.mail.internet.MimeMessage;
import java.time.Year;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.*;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class TicketEmailServiceImpl implements TicketEmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${innolaser.admin.email}")
    private String correoSoporte;

    @Value("${app.url.base}")
    private String baseUrl;

    public TicketEmailServiceImpl(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Override
    public void enviarNuevoTicketSoporte(TicketSoporte ticket, String adjuntoUrl) {

        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, true, "UTF-8");

            helper.setTo(correoSoporte);
            helper.setSubject("Nuevo Ticket de Soporte #" + ticket.getId());

            String adminLink = baseUrl + "/admin/soporte/tickets-soporte/" + ticket.getId();

            Context ctx = new Context();
            ctx.setVariable("ticketId", ticket.getId());
            ctx.setVariable("clienteNombre", ticket.getUsuario().getNombre());
            ctx.setVariable("clienteCorreo", ticket.getUsuario().getEmail());
            ctx.setVariable("asunto", ticket.getAsunto());
            ctx.setVariable("descripcion", ticket.getMensaje());
            ctx.setVariable("estado", ticket.getEstado().getNombre());
            ctx.setVariable("fecha", ticket.getFecha().toString());
            ctx.setVariable("adjuntoUrl", adjuntoUrl);
            ctx.setVariable("adminLink", adminLink);
            ctx.setVariable("anio", Year.now().getValue());

            String html = templateEngine.process("emails/ticket-soporte", ctx);

            helper.setText(html, true);
            mailSender.send(mime);

        } catch (Exception ex) {
            System.out.println("No se pudo enviar correo de ticket: " + ex.getMessage());
        }
    }
}
