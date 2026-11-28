package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Material;
import com.carmenalto.sigmud.modelo.MovimientoStock;
import com.carmenalto.sigmud.modelo.TipoMovimiento;
import com.carmenalto.sigmud.modelo.Usuario;
import com.carmenalto.sigmud.servicio.AlmacenService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/almacen")
public class AlmacenController {

    @Autowired private AlmacenService almacenService;

    @GetMapping
    public String index(Model model) {
        model.addAttribute("materiales", almacenService.obtenerTodosMateriales());
        model.addAttribute("stockBajo", almacenService.obtenerMaterialesConStockBajo());
        return "almacen/index";
    }

    @GetMapping("/nuevo-material")
    public String nuevoMaterial(Model model) {
        model.addAttribute("material", new Material());
        return "almacen/material_form";
    }

    @PostMapping("/guardar-material")
    public String guardarMaterial(@ModelAttribute Material material, RedirectAttributes flash) {
        try { almacenService.crearMaterial(material); flash.addFlashAttribute("exito", "Material registrado"); }
        catch (Exception e) { flash.addFlashAttribute("error", e.getMessage());
              return "redirect:/almacen/nuevo-material"; }
        return "redirect:/almacen";
    }

    @GetMapping("/movimiento")
    public String movimiento(Model model) {
        model.addAttribute("movimiento", new MovimientoStock());
        model.addAttribute("materiales", almacenService.obtenerTodosMateriales());
        model.addAttribute("tipos", TipoMovimiento.values());
        return "almacen/movimiento_form";
    }

    @PostMapping("/registrar-movimiento")
    public String registrarMovimiento(@ModelAttribute MovimientoStock movimiento,
                                      @RequestParam Long materialId,
                                      HttpSession session, RedirectAttributes flash) {
        try {
            movimiento.setMaterial(almacenService.obtenerMaterialPorId(materialId)
                    .orElseThrow(() -> new RuntimeException("Material no válido")));
            movimiento.setUsuario((Usuario) session.getAttribute("usuario"));
            almacenService.registrarMovimiento(movimiento);
            flash.addFlashAttribute("exito", "Movimiento registrado");
        } catch (Exception e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/almacen/movimiento";
        }
        return "redirect:/almacen";
    }
}