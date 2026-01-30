package com.innolaser.service;

import com.innolaser.model.ComentarioProducto;
import com.innolaser.model.enums.EstadoComentario;
import java.util.List;

public interface ComentarioProductoService {

    List<ComentarioProducto> listarAdmin(EstadoComentario estado, String q);

    ComentarioProducto crearPendiente(Long productoId, String emailUsuario, String comentario, int estrellas);

    void aprobar(Long comentarioId);

    void ocultar(Long comentarioId);
}