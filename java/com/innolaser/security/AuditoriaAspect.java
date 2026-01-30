package com.innolaser.security;

import com.innolaser.model.Auditoria;
import com.innolaser.model.Usuario;
import com.innolaser.repository.AuditoriaRepository;
import com.innolaser.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import java.time.LocalDateTime;

@Aspect
@Component
public class AuditoriaAspect {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioService usuarioService;

    public AuditoriaAspect(AuditoriaRepository auditoriaRepository, UsuarioService usuarioService) {
        this.auditoriaRepository = auditoriaRepository;
        this.usuarioService = usuarioService;
    }

    @Around("@annotation(auditar)")
    public Object registrarAuditoria(ProceedingJoinPoint pjp, Auditar auditar) throws Throwable {

        String email = "ANONIMO";
        Long usuarioId = null;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getName() != null) {
            email = auth.getName();

            Usuario usuario = usuarioService.buscarPorEmail(email).orElse(null);
            if (usuario != null) {
                usuarioId = usuario.getId();
            }
        }

        String endpoint = null;
        String metodoHttp = null;
        String ip = null;
        String userAgent = null;

        try {
            ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attr != null) {
                HttpServletRequest request = attr.getRequest();
                endpoint = request.getRequestURI();
                metodoHttp = request.getMethod();
                ip = request.getRemoteAddr();
                userAgent = request.getHeader("User-Agent");
            }
        } catch (Exception e) {
        }

        String resultado = "EXITOSA";
        String detalle = auditar.detalle();

        try {
            Object response = pjp.proceed();
            return response;

        } catch (Exception ex) {
            resultado = "FALLIDA";
            detalle = detalle + " | ERROR: " + ex.getMessage();
            throw ex;

        } finally {

            Auditoria a = new Auditoria();
            a.setUsuarioId(usuarioId);
            a.setEmail(email);
            a.setAccion(auditar.accion());
            a.setEndpoint(endpoint);
            a.setMetodoHttp(metodoHttp);
            a.setFechaHora(LocalDateTime.now());
            a.setResultado(resultado);
            a.setDetalle(detalle);
            a.setIp(ip);
            a.setUserAgent(userAgent);

            auditoriaRepository.save(a);
        }
    }
}