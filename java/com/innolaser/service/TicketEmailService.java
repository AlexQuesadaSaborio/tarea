package com.innolaser.service;

import com.innolaser.model.TicketSoporte;

public interface TicketEmailService {

    void enviarNuevoTicketSoporte(TicketSoporte ticket, String adjuntoUrl);
}