package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Rol;
import com.carmenalto.sigmud.modelo.Usuario;
import com.carmenalto.sigmud.repositorio.RolRepository;
import com.carmenalto.sigmud.repositorio.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired(required = false)
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", usuarioRepository.findAll());
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("roles", rolRepository.findAll());
        return "usuarios/form";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        return usuarioRepository.findById(id)
                .map(usuario -> {
                    model.addAttribute("usuario", usuario);
                    model.addAttribute("roles", rolRepository.findAll());
                    return "usuarios/form";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "El usuario solicitado no existe.");
                    return "redirect:/usuarios";
                });
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam(required = false) Long id,
                          @RequestParam String username,
                          @RequestParam String nombreCompleto,
                          @RequestParam Long rolId,
                          @RequestParam(required = false) String password,
                          @RequestParam(defaultValue = "false") boolean activo,
                          RedirectAttributes redirectAttributes) {
        try {
            String prefijo = username.trim().toLowerCase().replaceAll("\\s+", "");
            if (prefijo.contains("@")) {
                prefijo = prefijo.substring(0, prefijo.indexOf("@"));
            }
            if (prefijo.isEmpty()) {
                throw new IllegalArgumentException("Debe ingresar un identificador válido para el correo institucional.");
            }
            String correoNormalizado = prefijo + "@carmenalto.gob.pe";

            Rol rol = rolRepository.findById(rolId)
                    .orElseThrow(() -> new IllegalArgumentException("Debe seleccionar un rol institucional válido."));

            for (Usuario u : usuarioRepository.findAll()) {
                if (id == null || !u.getId().equals(id)) {
                    boolean mismoUser = u.getUsername() != null && u.getUsername().equalsIgnoreCase(correoNormalizado);
                    boolean mismoEmail = u.getEmail() != null && u.getEmail().equalsIgnoreCase(correoNormalizado);
                    if (mismoUser || mismoEmail) {
                        throw new IllegalArgumentException("El correo institucional " + correoNormalizado + " ya está registrado en otra cuenta.");
                    }
                }
            }

            Usuario usuario;
            if (id != null) {
                usuario = usuarioRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
            } else {
                if (password == null || password.trim().length() < 6) {
                    throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
                }
                usuario = new Usuario();
            }

            usuario.setUsername(correoNormalizado);
            usuario.setEmail(correoNormalizado);
            usuario.setNombreCompleto(nombreCompleto.trim());
            usuario.setRol(rol);
            usuario.setActivo(activo);

            if (password != null && !password.trim().isEmpty()) {
                if (password.trim().length() < 6) {
                    throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
                }
                String passFinal = (passwordEncoder != null) ? passwordEncoder.encode(password.trim()) : password.trim();
                usuario.setPassword(passFinal);
            }

            usuarioRepository.save(usuario);
            redirectAttributes.addFlashAttribute("mensaje", "Cuenta institucional guardada correctamente (" + correoNormalizado + ").");
            return "redirect:/usuarios";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return (id != null) ? "redirect:/usuarios/editar/" + id : "redirect:/usuarios/nuevo";
        }
    }

    @GetMapping("/toggle/{id}")
    public String toggleEstado(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        return usuarioRepository.findById(id)
                .map(u -> {
                    u.setActivo(u.getActivo() == null || !u.getActivo());
                    usuarioRepository.save(u);
                    redirectAttributes.addFlashAttribute("mensaje", "Estado de acceso actualizado para " + u.getUsername());
                    return "redirect:/usuarios";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Usuario no encontrado.");
                    return "redirect:/usuarios";
                });
    }
}