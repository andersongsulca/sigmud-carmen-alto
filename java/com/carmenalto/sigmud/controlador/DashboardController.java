package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Usuario;
import com.carmenalto.sigmud.servicio.CitaService;
import com.carmenalto.sigmud.servicio.ContribuyenteService;
import com.carmenalto.sigmud.servicio.DashboardService;
import com.carmenalto.sigmud.servicio.ReclamoService;
import com.carmenalto.sigmud.servicio.TramiteService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;

@Controller
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private TramiteService tramiteService;

    @Autowired
    private CitaService citaService;

    @Autowired
    private ContribuyenteService contribuyenteService;

    @Autowired
    private ReclamoService reclamoService;

    @GetMapping("/dashboard")
    public String mostrarDashboard(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) return "redirect:/login";

        List<?> tramites = tramiteService.obtenerTodos();
        List<?> citas = citaService.obtenerTodas();
        List<?> contribuyentes = contribuyenteService.obtenerTodos();
        List<?> reclamos = reclamoService.obtenerTodos();

        model.addAttribute("usuario", usuario);
        model.addAttribute("stats", dashboardService.obtenerEstadisticasGenerales(usuario));
        model.addAttribute("totalTramites", tramites != null ? tramites.size() : 0);
        model.addAttribute("totalCitas", citas != null ? citas.size() : 0);
        model.addAttribute("totalContribuyentes", contribuyentes != null ? contribuyentes.size() : 0);
        model.addAttribute("totalReclamos", reclamos != null ? reclamos.size() : 0);

        return "dashboard";
    }
}