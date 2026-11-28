package com.carmenalto.sigmud.repositorio;

import com.carmenalto.sigmud.modelo.Contribuyente;
import com.carmenalto.sigmud.modelo.TipoPersona;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ContribuyenteRepository extends JpaRepository<Contribuyente, Long> {
    Optional<Contribuyente> findByDni(String dni);
    Optional<Contribuyente> findByRuc(String ruc);
    boolean existsByDni(String dni);
    boolean existsByRuc(String ruc);
    List<Contribuyente> findByTipoPersona(TipoPersona tipoPersona);
    List<Contribuyente> findByRazonSocialContainingIgnoreCase(String razonSocial);
}