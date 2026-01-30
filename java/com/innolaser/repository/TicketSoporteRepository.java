package com.innolaser.repository;

import com.innolaser.model.TicketSoporte;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketSoporteRepository extends JpaRepository<TicketSoporte, Long> {

    List<TicketSoporte> findByUsuarioIdOrderByFechaDesc(Long usuarioId);
    
    List<TicketSoporte> findAllByOrderByFechaDesc();
}