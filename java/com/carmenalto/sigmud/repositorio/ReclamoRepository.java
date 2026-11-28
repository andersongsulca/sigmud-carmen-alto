package com.carmenalto.sigmud.repositorio;

import com.carmenalto.sigmud.modelo.Reclamo;
import com.carmenalto.sigmud.modelo.EstadoReclamo;
import com.carmenalto.sigmud.modelo.Contribuyente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReclamoRepository extends JpaRepository<Reclamo, Long> {
    List<Reclamo> findByContribuyente(Contribuyente contribuyente);
    List<Reclamo> findByEstado(EstadoReclamo estado);
    List<Reclamo> findByEstadoOrderByFechaDesc(EstadoReclamo estado);
    long countByEstado(EstadoReclamo estado);
}