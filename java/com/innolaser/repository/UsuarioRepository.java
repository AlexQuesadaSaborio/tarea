package com.innolaser.repository;

import com.innolaser.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("""
        SELECT DISTINCT u
        FROM Usuario u
        LEFT JOIN u.roles r
        WHERE
            (:q IS NULL OR :q = '' OR
                LOWER(u.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR
                LOWER(u.email)  LIKE LOWER(CONCAT('%', :q, '%'))
            )
            AND (:rol IS NULL OR :rol = '' OR r.nombre = :rol)
            AND (:habilitado IS NULL OR u.habilitado = :habilitado)
    """)
    List<Usuario> buscarConFiltros(@Param("q") String q,
            @Param("rol") String rol,
            @Param("habilitado") Boolean habilitado);
}