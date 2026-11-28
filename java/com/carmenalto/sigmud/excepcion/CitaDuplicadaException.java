package com.carmenalto.sigmud.excepcion;

public class CitaDuplicadaException extends RuntimeException {
    public CitaDuplicadaException(String mensaje) {
        super(mensaje);
    }
}