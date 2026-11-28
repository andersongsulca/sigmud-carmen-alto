package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Usuario;
import com.carmenalto.sigmud.servicio.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping({"/", "/login"})
    public String mostrarLogin(HttpSession session, Model model) {
        if (session.getAttribute("usuario") != null) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam String username,
                                @RequestParam String password,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        try {
            String identificador = username.trim().toLowerCase();
            Usuario usuario = usuarioService.autenticar(identificador, password);
            session.setAttribute("usuario", usuario);
            if (usuario.getRol() != null) {
                session.setAttribute("rol", usuario.getRol().getNombre());
            }
            return "redirect:/dashboard";
        } catch (Exception e) {
            e.printStackTrace();
            String detalle = (e.getMessage() != null && !e.getMessage().isBlank())
                    ? e.getMessage()
                    : "No se pudo validar las credenciales (" + e.getClass().getSimpleName() + ").";
            redirectAttributes.addFlashAttribute("error", detalle);
            return "redirect:/login";
        }
    }

    @GetMapping("/logout")
    public String cerrarSesion(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("mensaje", "Has cerrado sesión correctamente.");
        return "redirect:/login";
    }
}