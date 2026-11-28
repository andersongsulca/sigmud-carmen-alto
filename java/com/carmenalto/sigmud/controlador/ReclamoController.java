package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Contribuyente;
import com.carmenalto.sigmud.modelo.EstadoReclamo;
import com.carmenalto.sigmud.modelo.Reclamo;
import com.carmenalto.sigmud.repositorio.ContribuyenteRepository;
import com.carmenalto.sigmud.repositorio.ReclamoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/reclamos")
public class ReclamoController {

    @Autowired
    private ReclamoRepository reclamoRepository;

    @Autowired
    private ContribuyenteRepository contribuyenteRepository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("reclamos", reclamoRepository.findAll());
        model.addAttribute("estados", EstadoReclamo.values());
        return "reclamos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("reclamo", new Reclamo());
        model.addAttribute("contribuyentes", contribuyenteRepository.findAll());
        return "reclamos/form";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam Long contribuyenteId,
                          @RequestParam String descripcion,
                          RedirectAttributes redirectAttributes) {
        try {
            Contribuyente contribuyente = contribuyenteRepository.findById(contribuyenteId)
                    .orElseThrow(() -> new IllegalArgumentException("Debe seleccionar un contribuyente válido."));

            Reclamo reclamo = new Reclamo();
            reclamo.setFecha(LocalDate.now());
            reclamo.setEstado(EstadoReclamo.REGISTRADO);
            reclamo.setContribuyente(contribuyente);
            reclamo.setDescripcion(descripcion.trim());

            reclamoRepository.save(reclamo);
            redirectAttributes.addFlashAttribute("mensaje", "Reclamo registrado correctamente.");
            return "redirect:/reclamos";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar reclamo: " + e.getMessage());
            return "redirect:/reclamos/nuevo";
        }
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam String estado,
                                @RequestParam(required = false) String respuesta,
                                RedirectAttributes redirectAttributes) {
        try {
            Reclamo reclamo = reclamoRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Reclamo no encontrado."));
            reclamo.setEstado(EstadoReclamo.valueOf(estado.toUpperCase()));
            if (respuesta != null && !respuesta.isBlank()) {
                reclamo.setRespuesta(respuesta.trim());
            }
            reclamoRepository.save(reclamo);
            redirectAttributes.addFlashAttribute("mensaje", "Reclamo actualizado correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo actualizar el reclamo: " + e.getMessage());
        }
        return "redirect:/reclamos";
    }
}