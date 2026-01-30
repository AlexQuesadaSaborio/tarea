package com.innolaser.service;

import com.innolaser.model.ComentarioProducto;
import com.innolaser.model.ProductoCatalogo;
import com.innolaser.model.Usuario;
import com.innolaser.model.enums.EstadoComentario;
import com.innolaser.repository.ComentarioProductoRepository;
import com.innolaser.repository.ProductoCatalogoRepository;
import com.innolaser.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComentarioProductoServiceImpl implements ComentarioProductoService {

    private final ComentarioProductoRepository comentarioRepo;
    private final ProductoCatalogoRepository productoRepo;
    private final UsuarioRepository usuarioRepo;

    public ComentarioProductoServiceImpl(ComentarioProductoRepository comentarioRepo,
            ProductoCatalogoRepository productoRepo, UsuarioRepository usuarioRepo) {
        this.comentarioRepo = comentarioRepo;
        this.productoRepo = productoRepo;
        this.usuarioRepo = usuarioRepo;
    }

    @Override
    public List<ComentarioProducto> listarAdmin(EstadoComentario estado, String q) {
        return comentarioRepo.buscarAdmin(estado, q);
    }

    @Override
    @Transactional
    public ComentarioProducto crearPendiente(Long productoId, String emailUsuario, String comentario, int estrellas) {

        ProductoCatalogo producto = productoRepo.findById(productoId)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado"));

        Usuario usuario = usuarioRepo.findByEmail(emailUsuario)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        if (estrellas < 1 || estrellas > 5) {
            throw new IllegalArgumentException("Las estrellas deben estar entre 1 y 5");
        }

        if (comentario == null || comentario.trim().isEmpty()) {
            throw new IllegalArgumentException("El comentario no puede ir vacío");
        }

        ComentarioProducto c = new ComentarioProducto();
        c.setProducto(producto);
        c.setNombreCliente(usuario.getNombre());
        c.setComentario(comentario.trim());
        c.setEstrellas(estrellas);
        c.setEstado(EstadoComentario.PENDIENTE);

        return comentarioRepo.save(c);
    }

    @Override
    @Transactional
    public void aprobar(Long comentarioId) {
        ComentarioProducto c = comentarioRepo.findById(comentarioId)
                .orElseThrow(() -> new EntityNotFoundException("Comentario no encontrado"));

        c.setEstado(EstadoComentario.PUBLICADO);
        comentarioRepo.save(c);
    }

    @Override
    @Transactional
    public void ocultar(Long comentarioId) {
        ComentarioProducto c = comentarioRepo.findById(comentarioId)
                .orElseThrow(() -> new EntityNotFoundException("Comentario no encontrado"));

        c.setEstado(EstadoComentario.OCULTO);
        comentarioRepo.save(c);
    }
}