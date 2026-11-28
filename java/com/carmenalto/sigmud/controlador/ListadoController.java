package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.repositorio.CitaRepository;
import com.carmenalto.sigmud.repositorio.ContribuyenteRepository;
import com.carmenalto.sigmud.repositorio.ReclamoRepository;
import com.carmenalto.sigmud.repositorio.TramiteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/listados")
public class ListadoController {

    @Autowired
    private TramiteRepository tramiteRepository;

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private ContribuyenteRepository contribuyenteRepository;

    @Autowired
    private ReclamoRepository reclamoRepository;

    @GetMapping
    public String index(@RequestParam(required = false, defaultValue = "todos") String tipo, Model model) {
        model.addAttribute("tipo", tipo);
        model.addAttribute("tramites", tramiteRepository.findAll());
        model.addAttribute("citas", citaRepository.findAll());
        model.addAttribute("contribuyentes", contribuyenteRepository.findAll());
        model.addAttribute("reclamos", reclamoRepository.findAll());
        return "listados/index";
    }
}