package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Contribuyente;
import com.carmenalto.sigmud.modelo.TipoPersona;
import com.carmenalto.sigmud.repositorio.ContribuyenteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/contribuyentes")
public class ContribuyenteController {

    @Autowired
    private ContribuyenteRepository contribuyenteRepository;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("contribuyentes", contribuyenteRepository.findAll());
        return "contribuyentes/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("contribuyente", new Contribuyente());
        return "contribuyentes/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return contribuyenteRepository.findById(id)
                .map(c -> {
                    model.addAttribute("contribuyente", c);
                    return "contribuyentes/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "El contribuyente solicitado no existe.");
                    return "redirect:/contribuyentes";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam(required = false) Long id,
                          @RequestParam String tipoPersona,
                          @RequestParam(required = false) String documento,
                          @RequestParam(required = false) String dni,
                          @RequestParam(required = false) String ruc,
                          @RequestParam String razonSocial,
                          @RequestParam(required = false) String telefono,
                          @RequestParam(required = false) String email,
                          @RequestParam String direccion,
                          RedirectAttributes redirectAttributes) {
        try {
            TipoPersona tipo = TipoPersona.valueOf(tipoPersona.toUpperCase());

            String docRaw = documento;
            if (docRaw == null || docRaw.isBlank()) {
                docRaw = (tipo == TipoPersona.NATURAL) ? dni : ruc;
            }
            if (docRaw == null || docRaw.isBlank()) {
                throw new IllegalArgumentException("Debe ingresar el número de DNI o RUC.");
            }

            String docLimpio = docRaw.trim();

            if (tipo == TipoPersona.NATURAL && !docLimpio.matches("\\d{8}")) {
                throw new IllegalArgumentException("El DNI debe tener exactamente 8 dígitos.");
            }
            if (tipo == TipoPersona.JURIDICA && !docLimpio.matches("\\d{11}")) {
                throw new IllegalArgumentException("El RUC debe tener exactamente 11 dígitos.");
            }

            for (Contribuyente existente : contribuyenteRepository.findAll()) {
                if (id == null || !existente.getId().equals(id)) {
                    if (docLimpio.equals(existente.getDni()) || docLimpio.equals(existente.getRuc())) {
                        throw new IllegalArgumentException("Ya existe un contribuyente registrado con el documento " + docLimpio + ".");
                    }
                }
            }

            Contribuyente contribuyente = (id != null)
                    ? contribuyenteRepository.findById(id).orElse(new Contribuyente())
                    : new Contribuyente();

            contribuyente.setTipoPersona(tipo);
            if (tipo == TipoPersona.NATURAL) {
                contribuyente.setDni(docLimpio);
                contribuyente.setRuc(null);
            } else {
                contribuyente.setRuc(docLimpio);
                contribuyente.setDni(null);
            }
            contribuyente.setRazonSocial(razonSocial.trim());
            contribuyente.setTelefono(telefono != null && !telefono.isBlank() ? telefono.trim() : null);
            contribuyente.setEmail(email != null && !email.isBlank() ? email.trim().toLowerCase() : null);
            contribuyente.setDireccion(direccion.trim());

            contribuyenteRepository.save(contribuyente);
            redirectAttributes.addFlashAttribute("mensaje", "Contribuyente guardado correctamente.");
            return "redirect:/contribuyentes";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al guardar contribuyente: " + e.getMessage());
            return (id != null) ? "redirect:/contribuyentes/editar/" + id : "redirect:/contribuyentes/nuevo";
        }
    }
}