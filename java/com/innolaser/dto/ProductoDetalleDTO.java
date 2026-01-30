package com.innolaser.dto;

import java.util.List;

public class ProductoDetalleDTO {

    private Long id;
    private String nombre;
    private String descripcion;
    private String imagenUrl;
    private double promedioEstrellas;
    private List<ComentarioDTO> comentarios;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public double getPromedioEstrellas() {
        return promedioEstrellas;
    }

    public void setPromedioEstrellas(double promedioEstrellas) {
        this.promedioEstrellas = promedioEstrellas;
    }

    public List<ComentarioDTO> getComentarios() {
        return comentarios;
    }

    public void setComentarios(List<ComentarioDTO> comentarios) {
        this.comentarios = comentarios;
    }
}