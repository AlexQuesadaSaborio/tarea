package com.innolaser.service;

import com.innolaser.dto.ProductoDetalleDTO;
import com.innolaser.model.ProductoCatalogo;
import java.util.List;

public interface ProductoCatalogoService {

    List<ProductoCatalogo> listarFiltrado(String q, Long categoriaId, Boolean activo, String disponibilidad);

    List<ProductoCatalogo> listarPublico();

    ProductoCatalogo obtenerPorId(Long id);
    
    ProductoDetalleDTO obtenerDetallePublico(Long id);

    void guardar(ProductoCatalogo producto);

    void inactivar(Long id);

    void reactivar(Long id);
}