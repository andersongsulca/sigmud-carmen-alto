package com.carmenalto.sigmud.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO con las estadísticas de ocupación de un sector del mercado.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OcupacionSectorDTO {

    private String sector;
    private long totalPuestos;
    private long puestosOcupados;
    private double porcentajeOcupacion;

    public long getPuestosDisponibles() {
        return totalPuestos - puestosOcupados;
    }
}
