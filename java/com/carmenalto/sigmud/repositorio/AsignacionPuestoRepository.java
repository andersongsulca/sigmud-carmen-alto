package com.carmenalto.sigmud.repositorio;

import com.carmenalto.sigmud.modelo.AsignacionPuesto;
import com.carmenalto.sigmud.modelo.Puesto;
import com.carmenalto.sigmud.modelo.Contribuyente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AsignacionPuestoRepository extends JpaRepository<AsignacionPuesto, Long> {
    List<AsignacionPuesto> findByPuesto(Puesto puesto);
    List<AsignacionPuesto> findByContribuyente(Contribuyente contribuyente);
    Optional<AsignacionPuesto> findByPuestoAndActivoTrue(Puesto puesto);
    List<AsignacionPuesto> findByActivoTrue();
    boolean existsByPuestoAndActivoTrue(Puesto puesto);
}