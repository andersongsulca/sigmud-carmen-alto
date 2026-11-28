package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Reclamo;
import com.carmenalto.sigmud.modelo.Usuario;
import com.carmenalto.sigmud.servicio.ReclamoService;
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
@RequestMapping({"/mis-reclamos", "/ciudadano/mis-reclamos"})
public class MisReclamosController {

    @Autowired
    private ReclamoService reclamoService;

    @GetMapping
    public String misReclamos(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuarioActual", usuario);
        try {
            List<Reclamo> todos = reclamoService.obtenerTodos();
            List<Reclamo> filtrados = new ArrayList<>();
            String nombreUsuario = usuario.getNombreCompleto() != null ? usuario.getNombreCompleto().trim().toLowerCase() : "";

            for (Reclamo r : todos) {
                if (r.getContribuyente() != null && r.getContribuyente().getRazonSocialONombre() != null && !nombreUsuario.isEmpty()) {
                    String titular = r.getContribuyente().getRazonSocialONombre().trim().toLowerCase();
                    if (titular.contains(nombreUsuario) || nombreUsuario.contains(titular)) {
                        filtrados.add(r);
                    }
                }
            }

            model.addAttribute("reclamos", filtrados.isEmpty() ? todos : filtrados);
        } catch (Exception e) {
            model.addAttribute("reclamos", Collections.emptyList());
            model.addAttribute("error", "No se pudieron cargar los reclamos: " + e.getMessage());
        }
        return "ciudadano/mis-reclamos";
    }
}