package com.carmenalto.sigmud.config;

import com.carmenalto.sigmud.modelo.Area;
import com.carmenalto.sigmud.modelo.Rol;
import com.carmenalto.sigmud.modelo.Sector;
import com.carmenalto.sigmud.modelo.TipoRol;
import com.carmenalto.sigmud.modelo.Usuario;
import com.carmenalto.sigmud.repositorio.AreaRepository;
import com.carmenalto.sigmud.repositorio.RolRepository;
import com.carmenalto.sigmud.repositorio.SectorRepository;
import com.carmenalto.sigmud.repositorio.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AreaRepository areaRepository;

    @Autowired
    private SectorRepository sectorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        System.out.println(">>> Inicializando datos de seguridad...");

        crearRolSiNoExiste(TipoRol.ADMINISTRADOR);
        crearRolSiNoExiste(TipoRol.SECRETARIO_GENERAL);
        crearRolSiNoExiste(TipoRol.FUNCIONARIO);
        crearRolSiNoExiste(TipoRol.ALMACENERO);
        crearRolSiNoExiste(TipoRol.INSPECTOR_MERCADO);
        crearRolSiNoExiste(TipoRol.CIUDADANO);

        crearUsuarioSiNoExiste("admin", "admin123", "Administrador del Sistema", "admin@carmenalto.gob.pe", TipoRol.ADMINISTRADOR);
        crearUsuarioSiNoExiste("secretario", "secre123", "Secretario General", "secretario@carmenalto.gob.pe", TipoRol.SECRETARIO_GENERAL);
        crearUsuarioSiNoExiste("mesapartes", "mesa123", "Mesa de Partes", "mesapartes@carmenalto.gob.pe", TipoRol.FUNCIONARIO);
        crearUsuarioSiNoExiste("rentas", "rentas123", "Área de Rentas", "rentas@carmenalto.gob.pe", TipoRol.FUNCIONARIO);
        crearUsuarioSiNoExiste("almacen", "almacen123", "Encargado de Almacén", "almacen@carmenalto.gob.pe", TipoRol.ALMACENERO);
        crearUsuarioSiNoExiste("inspector", "inspector123", "Inspector de Mercado", "inspector@carmenalto.gob.pe", TipoRol.INSPECTOR_MERCADO);
        crearUsuarioSiNoExiste("ciudadano", "ciudadano123", "Juan Pérez", "ciudadano@gmail.com", TipoRol.CIUDADANO);

        if (areaRepository.count() == 0) {
            Area area = new Area();
            area.setNombre("Mercado Central");
            area.setDescripcion("Área principal del mercado municipal");
            areaRepository.save(area);

            Sector sector = new Sector();
            sector.setNombre("Sector A - Abastos");
            sector.setArea(area);
            sectorRepository.save(sector);
            System.out.println("    Área y Sector de mercado creados.");
        }

        System.out.println(">>> Datos inicializados correctamente.");
    }

    private void crearRolSiNoExiste(TipoRol tipo) {
        if (!rolRepository.existsByNombre(tipo)) {
            rolRepository.save(new Rol(tipo));
            System.out.println("    Rol creado: " + tipo);
        }
    }

    private void crearUsuarioSiNoExiste(String username, String pass, String nombre, String email, TipoRol tipoRol) {
        if (!usuarioRepository.existsByUsername(username)) {
            Rol rol = rolRepository.findByNombre(tipoRol)
                    .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + tipoRol));

            Usuario u = new Usuario();
            u.setUsername(username);
            u.setPassword(passwordEncoder.encode(pass));
            u.setNombreCompleto(nombre);
            u.setEmail(email);
            u.setRol(rol);
            u.setActivo(true);
            u.setIntentosFallidos(0);

            usuarioRepository.save(u);
            System.out.println("    Usuario creado: " + username + " [" + tipoRol + "]");
        }
    }
}