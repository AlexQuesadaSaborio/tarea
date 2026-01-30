package com.innolaser.service;

import com.innolaser.model.TicketSoporte;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface TicketSoporteService {

    List<TicketSoporte> obtenerTicketsDelUsuario(String emailUsuario);

    Long crearTicket(String emailUsuario, String asunto, String descripcion, MultipartFile archivoAdjunto);
}