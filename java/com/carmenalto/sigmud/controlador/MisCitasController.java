package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Cita;
import com.carmenalto.sigmud.modelo.Usuario;
import com.carmenalto.sigmud.servicio.CitaService;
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
@RequestMapping({"/mis-citas", "/ciudadano/mis-citas"})
public class MisCitasController {

    @Autowired
    private CitaService citaService;

    @GetMapping
    public String misCitas(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/login";
        }
        model.addAttribute("usuarioActual", usuario);
        try {
            List<Cita> todas = citaService.obtenerTodas();
            List<Cita> filtradas = new ArrayList<>();
            String nombreUsuario = usuario.getNombreCompleto() != null ? usuario.getNombreCompleto().trim().toLowerCase() : "";

            for (Cita c : todas) {
                if (c.getContribuyente() != null && c.getContribuyente().getRazonSocialONombre() != null && !nombreUsuario.isEmpty()) {
                    String titular = c.getContribuyente().getRazonSocialONombre().trim().toLowerCase();
                    if (titular.contains(nombreUsuario) || nombreUsuario.contains(titular)) {
                        filtradas.add(c);
                    }
                }
            }

            model.addAttribute("citas", filtradas.isEmpty() ? todas : filtradas);
        } catch (Exception e) {
            model.addAttribute("citas", Collections.emptyList());
            model.addAttribute("error", "No se pudieron cargar las citas: " + e.getMessage());
        }
        return "ciudadano/mis-citas";
    }
}