package com.carmenalto.sigmud.repositorio;

import com.carmenalto.sigmud.modelo.MovimientoStock;
import com.carmenalto.sigmud.modelo.Material;
import com.carmenalto.sigmud.modelo.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface MovimientoStockRepository extends JpaRepository<MovimientoStock, Long> {
    List<MovimientoStock> findByMaterial(Material material);
    List<MovimientoStock> findByTipo(TipoMovimiento tipo);
    
    @Query("SELECT m FROM MovimientoStock m WHERE m.fecha BETWEEN :inicio AND :fin ORDER BY m.fecha DESC")
    List<MovimientoStock> findByFechaBetween(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
    
    @Query("SELECT SUM(m.cantidad) FROM MovimientoStock m WHERE m.material = :material AND m.tipo = :tipo")
    Double sumCantidadByMaterialAndTipo(@Param("material") Material material, @Param("tipo") TipoMovimiento tipo);
}