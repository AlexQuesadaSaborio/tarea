package com.innolaser.service;

import com.innolaser.dto.ComentarioDTO;
import com.innolaser.dto.ProductoDetalleDTO;
import com.innolaser.model.ComentarioProducto;
import com.innolaser.model.ProductoCatalogo;
import com.innolaser.repository.ComentarioProductoRepository;
import com.innolaser.repository.ProductoCatalogoRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoCatalogoServiceImpl implements ProductoCatalogoService {

    private final ProductoCatalogoRepository productoRepo;
    private final ComentarioProductoRepository comentarioRepo;

    public ProductoCatalogoServiceImpl(ProductoCatalogoRepository productoRepo, ComentarioProductoRepository comentarioRepo) {
        this.productoRepo = productoRepo;
        this.comentarioRepo = comentarioRepo;
    }

    @Override
    public List<ProductoCatalogo> listarFiltrado(String q, Long categoriaId, Boolean activo, String disponibilidad) {
        return productoRepo.buscarConFiltros(
                q == null ? "" : q.trim(),
                categoriaId,
                activo,
                disponibilidad == null ? "" : disponibilidad.trim()
        );
    }

    @Override
    public ProductoCatalogo obtenerPorId(Long id) {
        return productoRepo.findById(id).orElseThrow(() -> new RuntimeException("Producto no encontrado."));
    }

    @Override
    @Transactional
    public void guardar(ProductoCatalogo p) {

        if (p.getCategoria() == null || p.getCategoria().getId() == null) {
            throw new IllegalArgumentException("Debe seleccionar una categoría.");
        }

        if (p.getCodigo() == null || p.getCodigo().trim().isEmpty()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }

        if (p.getNombre() == null || p.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }

        if (p.getDescripcion() == null || p.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }

        if (p.getPrecio() != null && p.getPrecio().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }

        String codigoLimpio = p.getCodigo().trim();
        p.setCodigo(codigoLimpio);

        productoRepo.findByCodigo(codigoLimpio).ifPresent(existing -> {
            if (p.getId() == null || !existing.getId().equals(p.getId())) {
                throw new IllegalStateException("Ya existe un producto con ese código.");
            }
        });

        productoRepo.save(p);
    }

    @Override
    @Transactional
    public void inactivar(Long id) {
        ProductoCatalogo p = obtenerPorId(id);
        p.setActivo(false);
        productoRepo.save(p);
    }

    @Override
    @Transactional
    public void reactivar(Long id) {
        ProductoCatalogo p = obtenerPorId(id);
        p.setActivo(true);
        productoRepo.save(p);
    }

    @Override
    public List<ProductoCatalogo> listarPublico() {
        return productoRepo.findByActivoTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDetalleDTO obtenerDetallePublico(Long id) {

        ProductoCatalogo p = productoRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        if (!p.isActivo()) {
            throw new EntityNotFoundException("Producto no disponible");
        }

        List<ComentarioDTO> comentarios = comentarioRepo.findPublicados(id)
                .stream()
                .map(this::mapComentarioDTO)
                .toList();

        Double promedio = comentarioRepo.promedioPublicados(id);
        if (promedio == null) {
            promedio = 0.0;
        }

        ProductoDetalleDTO dto = new ProductoDetalleDTO();
        dto.setId(p.getId());
        dto.setNombre(p.getNombre());
        dto.setDescripcion(p.getDescripcion());
        dto.setImagenUrl(p.getImagenUrl());
        dto.setPromedioEstrellas(promedio);
        dto.setComentarios(comentarios);

        return dto;
    }

    private ComentarioDTO mapComentarioDTO(ComentarioProducto c) {
        ComentarioDTO dto = new ComentarioDTO();
        dto.setNombreCliente(c.getNombreCliente());
        dto.setComentario(c.getComentario());
        dto.setEstrellas(c.getEstrellas());
        return dto;
    }
}
