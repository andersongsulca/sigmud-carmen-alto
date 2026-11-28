package com.carmenalto.sigmud.config;

/**
 * Constantes globales de la aplicación.
 */
public final class Constantes {

    /** Clave bajo la cual se guarda el usuario autenticado en la sesión HTTP. */
    public static final String SESION_USUARIO = "usuarioSesion";

    /** Máximo de intentos fallidos de login antes de bloquear. */
    public static final int MAX_INTENTOS_LOGIN = 3;

    private Constantes() {
    }
}
