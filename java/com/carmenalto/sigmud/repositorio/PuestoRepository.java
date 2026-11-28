package com.carmenalto.sigmud.repositorio;

import com.carmenalto.sigmud.modelo.Puesto;
import com.carmenalto.sigmud.modelo.EstadoPuesto;
import com.carmenalto.sigmud.modelo.Sector;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PuestoRepository extends JpaRepository<Puesto, Long> {
    Optional<Puesto> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
    List<Puesto> findByEstado(EstadoPuesto estado);
    List<Puesto> findBySector(Sector sector);
    long countByEstado(EstadoPuesto estado);
}