package com.innolaser.repository;

import com.innolaser.model.ComentarioProducto;
import com.innolaser.model.enums.EstadoComentario;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ComentarioProductoRepository extends JpaRepository<ComentarioProducto, Long> {

    @Query("""
        SELECT c
        FROM ComentarioProducto c
        WHERE c.producto.id = :productoId
          AND c.estado = com.innolaser.model.enums.EstadoComentario.PUBLICADO
        ORDER BY c.fechaCreacion DESC
    """)
    List<ComentarioProducto> findPublicados(@Param("productoId") Long productoId);

    @Query("""
        SELECT COALESCE(AVG(c.estrellas), 0)
        FROM ComentarioProducto c
        WHERE c.producto.id = :productoId
          AND c.estado = com.innolaser.model.enums.EstadoComentario.PUBLICADO
    """)
    Double promedioPublicados(@Param("productoId") Long productoId);

    @Query("""
        SELECT c
        FROM ComentarioProducto c
        JOIN FETCH c.producto p
        WHERE (:estado IS NULL OR c.estado = :estado)
          AND (
               :q IS NULL OR :q = '' OR
               LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(c.nombreCliente) LIKE LOWER(CONCAT('%', :q, '%')) OR
               LOWER(c.comentario) LIKE LOWER(CONCAT('%', :q, '%'))
          )
        ORDER BY c.fechaCreacion DESC
    """)
    List<ComentarioProducto> buscarAdmin(@Param("estado") EstadoComentario estado,
            @Param("q") String q);
}