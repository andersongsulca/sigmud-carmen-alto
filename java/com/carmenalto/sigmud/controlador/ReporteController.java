package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.servicio.CitaService;
import com.carmenalto.sigmud.servicio.ContribuyenteService;
import com.carmenalto.sigmud.servicio.ReclamoService;
import com.carmenalto.sigmud.servicio.ReporteService;
import com.carmenalto.sigmud.servicio.TramiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @Autowired
    private TramiteService tramiteService;

    @Autowired
    private CitaService citaService;

    @Autowired
    private ContribuyenteService contribuyenteService;

    @Autowired
    private ReclamoService reclamoService;

    @GetMapping
    public String mostrarReportes(Model model) {
        Map<String, Object> reporteGeneral = reporteService.generarReporteGeneral(
                LocalDateTime.now().minusYears(10),
                LocalDateTime.now().plusYears(10)
        );

        List<?> tramites = tramiteService.obtenerTodos();
        List<?> citas = (List<?>) reporteGeneral.get("citas");
        List<?> contribuyentes = contribuyenteService.obtenerTodos();
        List<?> reclamos = reclamoService.obtenerTodos();

        model.addAttribute("reporteGeneral", reporteGeneral);
        model.addAttribute("totalTramites", tramites != null ? tramites.size() : 0);
        model.addAttribute("totalCitas", citas != null ? citas.size() : 0);
        model.addAttribute("totalContribuyentes", contribuyentes != null ? contribuyentes.size() : 0);
        model.addAttribute("totalReclamos", reclamos != null ? reclamos.size() : 0);

        return "reportes/index";
    }

    @GetMapping("/citas")
    public String reporteCitas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin,
            Model model) {
        model.addAttribute("reporte", reporteService.generarReporteCitas(inicio, fin));
        model.addAttribute("inicio", inicio);
        model.addAttribute("fin", fin);
        return "reportes/citas";
    }

    @GetMapping("/almacen")
    public String reporteAlmacen(Model model) {
        model.addAttribute("reporte", reporteService.generarReporteAlmacen());
        return "reportes/almacen";
    }

    @GetMapping("/mercado")
    public String reporteMercado(Model model) {
        model.addAttribute("reporte", reporteService.generarReporteMercado());
        return "reportes/mercado";
    }
}