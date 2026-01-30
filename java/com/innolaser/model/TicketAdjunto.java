package com.innolaser.model;

import jakarta.persistence.*;

@Entity
@Table(name = "ticket_adjuntos")
public class TicketAdjunto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "ticket_id")
    private TicketSoporte ticket;

    @Column(name = "archivo_url", nullable = false, length = 300)
    private String archivoUrl;

    @Column(name = "nombre_archivo", nullable = false, length = 200)
    private String nombreArchivo;

    @Column(name = "tipo_contenido", nullable = false, length = 120)
    private String tipoContenido;

    public Long getId() {
        return id;
    }

    public TicketSoporte getTicket() {
        return ticket;
    }

    public String getArchivoUrl() {
        return archivoUrl;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public String getTipoContenido() {
        return tipoContenido;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTicket(TicketSoporte ticket) {
        this.ticket = ticket;
    }

    public void setArchivoUrl(String archivoUrl) {
        this.archivoUrl = archivoUrl;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public void setTipoContenido(String tipoContenido) {
        this.tipoContenido = tipoContenido;
    }
}