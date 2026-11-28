package com.carmenalto.sigmud.repositorio;

import com.carmenalto.sigmud.modelo.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    Optional<Material> findByCodigo(String codigo);
    boolean existsByCodigo(String codigo);
    List<Material> findByNombreContainingIgnoreCase(String nombre);
    
    @Query("SELECT m FROM Material m WHERE m.stockActual <= m.stockMinimo")
    List<Material> findMaterialesConStockBajo();
    
    @Query("SELECT COUNT(m) FROM Material m WHERE m.stockActual <= m.stockMinimo")
    long countMaterialesConStockBajo();
}