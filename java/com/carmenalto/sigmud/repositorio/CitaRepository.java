package com.carmenalto.sigmud.repositorio;

import com.carmenalto.sigmud.modelo.Cita;
import com.carmenalto.sigmud.modelo.EstadoCita;
import com.carmenalto.sigmud.modelo.Contribuyente;
import com.carmenalto.sigmud.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Long> {
    List<Cita> findByContribuyente(Contribuyente contribuyente);
    List<Cita> findByFuncionario(Usuario funcionario);
    List<Cita> findByEstado(EstadoCita estado);

    @Query("SELECT c FROM Cita c WHERE c.fechaHora BETWEEN :inicio AND :fin")
    List<Cita> findByFechaHoraBetween(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    @Query("SELECT COUNT(c) FROM Cita c WHERE c.fechaHora BETWEEN :inicio AND :fin AND c.estado = :estado")
    long countByFechaHoraBetweenAndEstado(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin, @Param("estado") EstadoCita estado);

    boolean existsByContribuyenteAndFechaHoraAndEstadoIn(Contribuyente contribuyente, LocalDateTime fechaHora, List<EstadoCita> estados);

    List<Cita> findByEstadoOrderByFechaHoraAsc(EstadoCita estado);
}