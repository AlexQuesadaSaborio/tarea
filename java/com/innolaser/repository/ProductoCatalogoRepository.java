package com.innolaser.repository;

import com.innolaser.model.ProductoCatalogo;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ProductoCatalogoRepository extends JpaRepository<ProductoCatalogo, Long> {

    Optional<ProductoCatalogo> findByCodigo(String codigo);

    List<ProductoCatalogo> findByActivoTrue();

    boolean existsByCodigoIgnoreCase(String codigo);

    @Query("""
        SELECT DISTINCT p
        FROM ProductoCatalogo p
        LEFT JOIN FETCH p.categoria c
        WHERE
            (:q IS NULL OR :q = '' OR
                LOWER(p.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR
                LOWER(p.codigo) LIKE LOWER(CONCAT('%', :q, '%'))
            )
            AND (:categoriaId IS NULL OR c.id = :categoriaId)
            AND (:activo IS NULL OR p.activo = :activo)
            AND (:disp IS NULL OR :disp = '' OR p.disponibilidad = :disp)
        ORDER BY p.id DESC
    """)
    List<ProductoCatalogo> buscarConFiltros(@Param("q") String q, @Param("categoriaId") Long categoriaId,
            @Param("activo") Boolean activo, @Param("disp") String disponibilidad);
}
