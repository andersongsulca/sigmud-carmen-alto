package com.carmenalto.sigmud.config;

import com.carmenalto.sigmud.modelo.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class SessionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute("usuario") : null;

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        String uri = request.getRequestURI();
        String rol = (usuario.getRol() != null && usuario.getRol().getNombre() != null)
                ? usuario.getRol().getNombre().name().toUpperCase()
                : "";

        if (uri.startsWith("/dashboard") || uri.startsWith("/perfil") || uri.startsWith("/acceso-denegado")) {
            return true;
        }

        if (rol.contains("ADMIN")) {
            return true;
        }

        if (rol.contains("SECRETARIO") || rol.contains("MESA") || rol.contains("FUNCIONARIO")) {
            if (uri.startsWith("/tramites") || uri.startsWith("/citas") || uri.startsWith("/reclamos") || uri.startsWith("/contribuyentes")) {
                return true;
            }
            response.sendRedirect(request.getContextPath() + "/acceso-denegado");
            return false;
        }

        if (rol.contains("ALMACEN")) {
            if (uri.startsWith("/almacen")) {
                return true;
            }
            response.sendRedirect(request.getContextPath() + "/acceso-denegado");
            return false;
        }

        if (rol.contains("INSPECTOR")) {
            if (uri.startsWith("/mercado") || uri.startsWith("/contribuyentes")) {
                return true;
            }
            response.sendRedirect(request.getContextPath() + "/acceso-denegado");
            return false;
        }

        if (rol.contains("CIUDADANO")) {
            if (uri.startsWith("/ciudadano") || uri.startsWith("/mis-")) {
                return true;
            }
            response.sendRedirect(request.getContextPath() + "/acceso-denegado");
            return false;
        }

        return true;
    }
}