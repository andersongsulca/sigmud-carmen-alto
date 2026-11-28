package com.carmenalto.sigmud.controlador;

import com.carmenalto.sigmud.modelo.Usuario;
import com.carmenalto.sigmud.repositorio.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Controller
@RequestMapping("/perfil")
public class PerfilController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired(required = false)
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public String verPerfil(HttpSession session, Model model) {
        Usuario sesionUsuario = (Usuario) session.getAttribute("usuario");
        if (sesionUsuario == null) {
            return "redirect:/login";
        }
        Usuario actual = usuarioRepository.findById(sesionUsuario.getId()).orElse(sesionUsuario);
        model.addAttribute("usuario", actual);
        return "perfil";
    }

    @PostMapping("/actualizar")
    public String actualizarPerfil(@RequestParam String nombreCompleto,
                                   @RequestParam(required = false) String nuevaPassword,
                                   @RequestParam(value = "archivoFoto", required = false) MultipartFile archivoFoto,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        Usuario sesionUsuario = (Usuario) session.getAttribute("usuario");
        if (sesionUsuario == null) {
            return "redirect:/login";
        }

        try {
            Usuario usuario = usuarioRepository.findById(sesionUsuario.getId())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado en sesión."));

            if (nombreCompleto == null || nombreCompleto.trim().length() < 3) {
                throw new IllegalArgumentException("Debe ingresar sus nombres y apellidos completos.");
            }
            usuario.setNombreCompleto(nombreCompleto.trim());

            if (nuevaPassword != null && !nuevaPassword.trim().isEmpty()) {
                if (nuevaPassword.trim().length() < 6) {
                    throw new IllegalArgumentException("La nueva contraseña debe tener al menos 6 caracteres.");
                }
                String passFinal = (passwordEncoder != null) ? passwordEncoder.encode(nuevaPassword.trim()) : nuevaPassword.trim();
                usuario.setPassword(passFinal);
            }

            if (archivoFoto != null && !archivoFoto.isEmpty()) {
                String contentType = archivoFoto.getContentType();
                if (contentType == null || !contentType.startsWith("image/")) {
                    throw new IllegalArgumentException("El archivo seleccionado debe ser una imagen válida (JPG o PNG).");
                }
                String extension = ".png";
                String original = archivoFoto.getOriginalFilename();
                if (original != null && original.contains(".")) {
                    extension = original.substring(original.lastIndexOf("."));
                }
                String nombreArchivo = "perfil_" + usuario.getId() + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
                Path carpetaDestino = Paths.get("uploads/perfiles");
                Files.createDirectories(carpetaDestino);
                Files.copy(archivoFoto.getInputStream(), carpetaDestino.resolve(nombreArchivo), StandardCopyOption.REPLACE_EXISTING);

                usuario.setFoto("/uploads/perfiles/" + nombreArchivo);
            }

            Usuario guardado = usuarioRepository.save(usuario);
            session.setAttribute("usuario", guardado);
            redirectAttributes.addFlashAttribute("mensaje", "Tus datos y fotografía de perfil se actualizaron correctamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "No se pudo actualizar el perfil: " + e.getMessage());
        }

        return "redirect:/perfil";
    }
}