package com.innolaser.service;

import com.innolaser.model.Categoria;
import com.innolaser.repository.CategoriaRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository repo;

    public CategoriaServiceImpl(CategoriaRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Categoria> listar(String q) {
        if (q == null || q.trim().isEmpty()) {
            return repo.findAll();
        }
        return repo.findByNombreContaining(q.trim());
    }

    @Override
    public Categoria obtenerPorId(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada."));
    }

    @Override
    @Transactional
    public void guardar(Categoria categoria) {

        if (categoria.getNombre() == null || categoria.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }

        String nombreLimpio = categoria.getNombre().trim();
        categoria.setNombre(nombreLimpio);

        repo.findByNombre(nombreLimpio).ifPresent(existing -> {
            if (categoria.getId() == null || !existing.getId().equals(categoria.getId())) {
                throw new IllegalStateException("Ya existe una categoría con ese nombre.");
            }
        });

        repo.save(categoria);
    }

    @Override
    @Transactional
    public void inactivar(Long id) {
        Categoria c = obtenerPorId(id);
        c.setActivo(false);
        repo.save(c);
    }
}