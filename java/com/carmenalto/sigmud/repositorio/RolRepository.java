package com.carmenalto.sigmud.repositorio;

import com.carmenalto.sigmud.modelo.Rol;
import com.carmenalto.sigmud.modelo.TipoRol;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {
    Optional<Rol> findByNombre(TipoRol nombre);
    boolean existsByNombre(TipoRol nombre);
}