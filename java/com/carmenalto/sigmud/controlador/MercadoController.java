package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Contribuyente;
import com.carmenalto.sigmud.modelo.EstadoPuesto;
import com.carmenalto.sigmud.modelo.Puesto;
import com.carmenalto.sigmud.modelo.Sector;
import com.carmenalto.sigmud.repositorio.SectorRepository;
import com.carmenalto.sigmud.servicio.ContribuyenteService;
import com.carmenalto.sigmud.servicio.MercadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

@Controller
@RequestMapping("/mercado")
public class MercadoController {

    @Autowired private MercadoService mercadoService;
    @Autowired private ContribuyenteService contribuyenteService;
    @Autowired private SectorRepository sectorRepository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("puestos", mercadoService.obtenerTodosPuestos());
        model.addAttribute("asignaciones", mercadoService.obtenerAsignacionesActivas());
        return "mercado/index";
    }

    @GetMapping("/nuevo-puesto")
    public String nuevoPuesto(Model model) {
        model.addAttribute("puesto", new Puesto());
        model.addAttribute("sectores", sectorRepository.findAll());
        return "mercado/puesto_form";
    }

    @PostMapping("/guardar-puesto")
    public String guardarPuesto(@ModelAttribute Puesto puesto,
                                @RequestParam(required = false) Long sectorId,
                                RedirectAttributes flash) {
        try {
            if (sectorId != null) {
                Sector sector = sectorRepository.findById(sectorId)
                        .orElseThrow(() -> new RuntimeException("Sector no válido"));
                puesto.setSector(sector);
            } else if (puesto.getSector() != null && puesto.getSector().getId() != null) {
                Sector sector = sectorRepository.findById(puesto.getSector().getId())
                        .orElseThrow(() -> new RuntimeException("Sector no válido"));
                puesto.setSector(sector);
            } else {
                throw new RuntimeException("Debe seleccionar un sector");
            }

            if (puesto.getCategoria() == null || puesto.getCategoria().isBlank()) {
                puesto.setCategoria("General");
            } else {
                puesto.setCategoria(puesto.getCategoria().trim());
            }

            if (puesto.getEstado() == null) {
                puesto.setEstado(EstadoPuesto.DISPONIBLE);
            }

            mercadoService.crearPuesto(puesto);
            flash.addFlashAttribute("success", "Puesto creado correctamente");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/mercado/nuevo-puesto";
        }
        return "redirect:/mercado";
    }

    @GetMapping("/asignar/{puestoId}")
    public String asignar(@PathVariable Long puestoId, Model model) {
        model.addAttribute("puesto", mercadoService.obtenerPuestoPorId(puestoId).orElseThrow());
        model.addAttribute("contribuyentes", contribuyenteService.obtenerTodos());
        return "mercado/asignar";
    }

    @PostMapping("/asignar")
    public String asignarPuesto(@RequestParam Long puestoId,
                                @RequestParam Long contribuyenteId,
                                @RequestParam LocalDate fechaInicio,
                                RedirectAttributes flash) {
        try {
            Puesto puesto = mercadoService.obtenerPuestoPorId(puestoId).orElseThrow();
            Contribuyente c = contribuyenteService.obtenerPorId(contribuyenteId).orElseThrow();
            mercadoService.asignarPuesto(puesto, c, fechaInicio);
            flash.addFlashAttribute("success", "Puesto asignado correctamente");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mercado";
    }

    @GetMapping("/liberar/{id}")
    public String liberar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            mercadoService.liberarPuesto(id);
            flash.addFlashAttribute("success", "Puesto liberado");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mercado";
    }

    @GetMapping("/eliminar-puesto/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            mercadoService.eliminarPuesto(id);
            flash.addFlashAttribute("success", "Puesto eliminado");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mercado";
    }
}