package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Contribuyente;
import com.carmenalto.sigmud.modelo.EstadoTramite;
import com.carmenalto.sigmud.modelo.Tramite;
import com.carmenalto.sigmud.modelo.Usuario;
import com.carmenalto.sigmud.repositorio.ContribuyenteRepository;
import com.carmenalto.sigmud.repositorio.TramiteRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/tramites")
public class TramiteController {

    @Autowired
    private TramiteRepository tramiteRepository;

    @Autowired
    private ContribuyenteRepository contribuyenteRepository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("tramites", tramiteRepository.findAll());
        model.addAttribute("estados", EstadoTramite.values());
        return "tramites/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("tramite", new Tramite());
        model.addAttribute("contribuyentes", contribuyenteRepository.findAll());
        return "tramites/form";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam Long contribuyenteId,
                          @RequestParam String descripcion,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        try {
            Contribuyente contribuyente = contribuyenteRepository.findById(contribuyenteId)
                    .orElseThrow(() -> new IllegalArgumentException("Debe seleccionar un contribuyente válido."));

            Tramite tramite = new Tramite();
            long correlativo = tramiteRepository.count() + 1;
            tramite.setCodigo(String.format("TRM-2026-%04d", correlativo));
            tramite.setFechaInicio(LocalDate.now());
            tramite.setEstado(EstadoTramite.INICIADO);
            tramite.setContribuyente(contribuyente);
            tramite.setDescripcion(descripcion.trim());

            Usuario usuarioSesion = (Usuario) session.getAttribute("usuario");
            if (usuarioSesion != null) {
                tramite.setFuncionario(usuarioSesion);
            }

            tramiteRepository.save(tramite);
            redirectAttributes.addFlashAttribute("mensaje", "Trámite registrado correctamente con código " + tramite.getCodigo() + ".");
            return "redirect:/tramites";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar trámite: " + e.getMessage());
            return "redirect:/tramites/nuevo";
        }
    }

    @PostMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable Long id,
                                @RequestParam String estado,
                                RedirectAttributes redirectAttributes) {
        try {
            Tramite tramite = tramiteRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Trámite no encontrado."));
            EstadoTramite nuevoEstado = EstadoTramite.valueOf(estado.toUpperCase());
            tramite.setEstado(nuevoEstado);
            if (nuevoEstado.name().contains("FINALIZ") || nuevoEstado.name().contains("ATEND") || nuevoEstado.name().contains("CERR")) {
                tramite.setFechaFin(LocalDate.now());
            }
            tramiteRepository.save(tramite);
            redirectAttributes.addFlashAttribute("mensaje", "Estado del trámite actualizado a " + nuevoEstado.name() + ".");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo actualizar el estado: " + e.getMessage());
        }
        return "redirect:/tramites";
    }
}