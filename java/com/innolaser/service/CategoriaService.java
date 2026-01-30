package com.innolaser.service;

import com.innolaser.model.Categoria;
import java.util.List;

public interface CategoriaService {

    List<Categoria> listar(String q);

    Categoria obtenerPorId(Long id);

    void guardar(Categoria categoria);

    void inactivar(Long id);
}