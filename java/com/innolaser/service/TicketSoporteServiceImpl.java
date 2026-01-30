package com.innolaser.service;

import com.innolaser.model.*;
import com.innolaser.repository.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class TicketSoporteServiceImpl implements TicketSoporteService {

    private final TicketSoporteRepository ticketRepo;
    private final TicketAdjuntoRepository adjuntoRepo;
    private final EstadoRepository estadoRepo;
    private final UsuarioService usuarioService;
    private final FileStorageService storageService;
    private final TicketEmailService ticketEmailService;

    public TicketSoporteServiceImpl(
            TicketSoporteRepository ticketRepo,
            TicketAdjuntoRepository adjuntoRepo,
            EstadoRepository estadoRepo,
            UsuarioService usuarioService,
            FileStorageService storageService,
            TicketEmailService ticketEmailService
    ) {
        this.ticketRepo = ticketRepo;
        this.adjuntoRepo = adjuntoRepo;
        this.estadoRepo = estadoRepo;
        this.usuarioService = usuarioService;
        this.storageService = storageService;
        this.ticketEmailService = ticketEmailService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketSoporte> obtenerTicketsDelUsuario(String emailUsuario) {

        Usuario usuario = usuarioService.buscarPorEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        return ticketRepo.findByUsuarioIdOrderByFechaDesc(usuario.getId());
    }

    @Override
    @Transactional
    public Long crearTicket(String emailUsuario, String asunto, String descripcion, MultipartFile archivoAdjunto) {

        Usuario usuario = usuarioService.buscarPorEmail(emailUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado."));

        if (asunto == null || asunto.isBlank()) {
            throw new IllegalArgumentException("El asunto es obligatorio.");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new IllegalArgumentException("La descripción del problema es obligatoria.");
        }

        Estado estadoAbierto = estadoRepo.findByNombre("ABIERTO")
                .orElseThrow(() -> new RuntimeException("Estado ABIERTO no existe en la BD."));

        TicketSoporte ticket = new TicketSoporte();
        ticket.setUsuario(usuario);
        ticket.setAsunto(asunto.trim());
        ticket.setMensaje(descripcion.trim());
        ticket.setEstado(estadoAbierto);

        TicketSoporte guardado = ticketRepo.save(ticket);

        String urlAdjunto = null;

        if (archivoAdjunto != null && !archivoAdjunto.isEmpty()) {

            urlAdjunto = storageService.guardarAdjuntoTicket(archivoAdjunto);

            TicketAdjunto adj = new TicketAdjunto();
            adj.setTicket(guardado);
            adj.setArchivoUrl(urlAdjunto);
            adj.setNombreArchivo(archivoAdjunto.getOriginalFilename());
            adj.setTipoContenido(archivoAdjunto.getContentType());

            adjuntoRepo.save(adj);
        }

        ticketEmailService.enviarNuevoTicketSoporte(guardado, urlAdjunto);

        return guardado.getId();
    }
}