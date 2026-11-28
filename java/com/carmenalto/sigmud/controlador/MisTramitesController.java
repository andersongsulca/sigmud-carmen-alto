package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Tramite;
import com.carmenalto.sigmud.modelo.Usuario;
import com.carmenalto.sigmud.servicio.TramiteService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping({"/mis-tramites", "/ciudadano/mis-tramites"})
public class MisTramitesController {

    @Autowired
    private TramiteService tramiteService;

    @GetMapping
    public String misTramites(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuarioActual", usuario);
        try {
            List<Tramite> todos = tramiteService.obtenerTodos();
            List<Tramite> filtrados = new ArrayList<>();
            String nombreUsuario = usuario.getNombreCompleto() != null ? usuario.getNombreCompleto().trim().toLowerCase() : "";

            for (Tramite t : todos) {
                if (t.getContribuyente() != null && t.getContribuyente().getRazonSocialONombre() != null && !nombreUsuario.isEmpty()) {
                    String titular = t.getContribuyente().getRazonSocialONombre().trim().toLowerCase();
                    if (titular.contains(nombreUsuario) || nombreUsuario.contains(titular)) {
                        filtrados.add(t);
                    }
                }
            }

            model.addAttribute("tramites", filtrados.isEmpty() ? todos : filtrados);
        } catch (Exception e) {
            model.addAttribute("tramites", Collections.emptyList());
            model.addAttribute("error", "No se pudieron cargar los trámites: " + e.getMessage());
        }
        return "ciudadano/mis-tramites";
    }
}