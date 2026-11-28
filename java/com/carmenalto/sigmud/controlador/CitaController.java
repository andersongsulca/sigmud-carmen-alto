package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Area;
import com.carmenalto.sigmud.modelo.Cita;
import com.carmenalto.sigmud.modelo.Contribuyente;
import com.carmenalto.sigmud.modelo.EstadoCita;
import com.carmenalto.sigmud.modelo.Prioridad;
import com.carmenalto.sigmud.modelo.Usuario;
import com.carmenalto.sigmud.repositorio.AreaRepository;
import com.carmenalto.sigmud.repositorio.CitaRepository;
import com.carmenalto.sigmud.repositorio.ContribuyenteRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/citas")
public class CitaController {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private ContribuyenteRepository contribuyenteRepository;

    @Autowired
    private AreaRepository areaRepository;

    private List<Area> obtenerAreasDisponibles() {
        List<Area> areas = areaRepository.findAll();
        if (areas.isEmpty()) {
            String[] nombresPorDefecto = {
                "Secretaría General",
                "Mesa de Partes",
                "Rentas y Tributación",
                "Fiscalización y Mercado",
                "Almacén y Logística",
                "Desarrollo Social"
            };
            for (String nombre : nombresPorDefecto) {
                Area a = new Area();
                a.setNombre(nombre);
                a.setDescripcion("Área de atención municipal - " + nombre);
                areaRepository.save(a);
            }
            areas = areaRepository.findAll();
        }
        return areas;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("citas", citaRepository.findAll());
        model.addAttribute("estados", EstadoCita.values());
        return "citas/lista";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("cita", new Cita());
        model.addAttribute("contribuyentes", contribuyenteRepository.findAll());
        model.addAttribute("areas", obtenerAreasDisponibles());
        model.addAttribute("prioridades", Prioridad.values());
        return "citas/form";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam Long contribuyenteId,
                          @RequestParam(required = false) Long areaId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaHora,
                          @RequestParam(defaultValue = "MEDIA") String prioridad,
                          @RequestParam String motivo,
                          @RequestParam(required = false) String observaciones,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        try {
            Contribuyente contribuyente = contribuyenteRepository.findById(contribuyenteId)
                    .orElseThrow(() -> new IllegalArgumentException("Debe seleccionar un contribuyente válido."));

            Cita cita = new Cita();
            cita.setContribuyente(contribuyente);
            cita.setFechaHora(fechaHora);
            cita.setPrioridad(Prioridad.valueOf(prioridad.toUpperCase()));
            cita.setMotivo(motivo.trim());
            cita.setObservaciones(observaciones != null && !observaciones.isBlank() ? observaciones.trim() : null);
            cita.setEstado(EstadoCita.PROGRAMADA);

            if (areaId != null) {
                areaRepository.findById(areaId).ifPresent(area -> {
                    String detalleArea = "Área: " + area.getNombre();
                    if (cita.getObservaciones() != null && !cita.getObservaciones().isBlank()) {
                        cita.setObservaciones(detalleArea + " | " + cita.getObservaciones());
                    } else {
                        cita.setObservaciones(detalleArea);
                    }
                });
            }

            Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
            if (usuarioSesion != null) {
                cita.setFuncionario(usuarioSesion);
            }

            citaRepository.save(cita);
            redirectAttributes.addFlashAttribute("mensaje", "Cita agendada correctamente para " + contribuyente.getRazonSocialONombre() + ".");
            return "redirect:/citas";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al agendar cita: " + e.getMessage());
            return "redirect:/citas/nueva";
        }
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam String estado,
                                RedirectAttributes redirectAttributes) {
        try {
            Cita cita = citaRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Cita no encontrada."));
            cita.setEstado(EstadoCita.valueOf(estado.toUpperCase()));
            citaRepository.save(cita);
            redirectAttributes.addFlashAttribute("mensaje", "Estado de la cita actualizado a " + estado + ".");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo actualizar la cita: " + e.getMessage());
        }
        return "redirect:/citas";
    }
}