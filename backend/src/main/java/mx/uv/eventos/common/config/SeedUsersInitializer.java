package mx.uv.eventos.common.config;

import mx.uv.eventos.auth.entity.Rol;
import mx.uv.eventos.auth.entity.Usuario;
import mx.uv.eventos.auth.entity.UsuarioRol;
import mx.uv.eventos.auth.repository.RolRepository;
import mx.uv.eventos.auth.repository.UsuarioRepository;
import mx.uv.eventos.auth.repository.UsuarioRolRepository;
import mx.uv.eventos.catalog.entity.Categoria;
import mx.uv.eventos.catalog.repository.CategoriaRepository;
import mx.uv.eventos.common.audit.AuditoriaService;
import mx.uv.eventos.common.mail.Notificacion;
import mx.uv.eventos.common.mail.NotificacionRepository;
import mx.uv.eventos.evaluadores.entity.*;
import mx.uv.eventos.evaluadores.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Inicializador idempotente de usuarios y registros de demostración para pruebas y evaluación del Módulo 2.
 */
@Component
public class SeedUsersInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedUsersInitializer.class);

    private final boolean enabled;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final CategoriaRepository categoriaRepository;
    private final SolicitudEvaluadorRepository solicitudRepository;
    private final SolicitudCategoriaRepository solicitudCategoriaRepository;
    private final SolicitudDisponibilidadRepository solicitudDisponibilidadRepository;
    private final EvaluadorRepository evaluadorRepository;
    private final EvaluadorCategoriaRepository evaluadorCategoriaRepository;
    private final DisponibilidadRepository disponibilidadRepository;
    private final NotificacionRepository notificacionRepository;
    private final AuditoriaService auditoriaService;
    private final PasswordEncoder passwordEncoder;

    public SeedUsersInitializer(
            @Value("${app.seed-demo-users:true}") boolean enabled,
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            UsuarioRolRepository usuarioRolRepository,
            CategoriaRepository categoriaRepository,
            SolicitudEvaluadorRepository solicitudRepository,
            SolicitudCategoriaRepository solicitudCategoriaRepository,
            SolicitudDisponibilidadRepository solicitudDisponibilidadRepository,
            EvaluadorRepository evaluadorRepository,
            EvaluadorCategoriaRepository evaluadorCategoriaRepository,
            DisponibilidadRepository disponibilidadRepository,
            NotificacionRepository notificacionRepository,
            AuditoriaService auditoriaService,
            PasswordEncoder passwordEncoder
    ) {
        this.enabled = enabled;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.usuarioRolRepository = usuarioRolRepository;
        this.categoriaRepository = categoriaRepository;
        this.solicitudRepository = solicitudRepository;
        this.solicitudCategoriaRepository = solicitudCategoriaRepository;
        this.solicitudDisponibilidadRepository = solicitudDisponibilidadRepository;
        this.evaluadorRepository = evaluadorRepository;
        this.evaluadorCategoriaRepository = evaluadorCategoriaRepository;
        this.disponibilidadRepository = disponibilidadRepository;
        this.notificacionRepository = notificacionRepository;
        this.auditoriaService = auditoriaService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }

        Usuario organizador = crearUsuarioConRolSiNoExiste(
                "organizador@eventos-cientificos.org",
                "Organizador2026!",
                "Alejandro",
                "Lezama Aguilar",
                "2288123456",
                "ORGANIZADOR"
        );

        crearUsuarioConRolSiNoExiste(
                "admin@eventos-cientificos.org",
                "AdminEvento2026!",
                "Carlos",
                "Ramírez Herrera",
                "2288654321",
                "ADMINISTRADOR"
        );

        List<Categoria> categorias = categoriaRepository.findByActivaTrueOrderByIdCategoriaAsc();
        if (categorias.size() < 4) {
            return;
        }

        // Evaluador de ejemplo ya confirmado y activo
        if (usuarioRepository.findByCorreoIgnoreCase("dra.martinez@uv.mx").isEmpty()) {
            Usuario evalUser = crearUsuarioConRolSiNoExiste(
                    "dra.martinez@uv.mx",
                    "Evaluador2026!",
                    "Elena",
                    "Martínez Solís",
                    "2288445566",
                    "EVALUADOR"
            );

            SolicitudEvaluador solConfirmada = new SolicitudEvaluador();
            solConfirmada.setFolio("EV-26-DEMO01");
            solConfirmada.setUsuario(evalUser);
            solConfirmada.setInstitucion("Universidad Veracruzana");
            solConfirmada.setGradoAcademico("Doctorado en Ciencias de la Computación");
            solConfirmada.setAreasFormacion("TI,CI");
            solConfirmada.setLineaInvestigacion("Ciberseguridad aplicada y sistemas distribuidos");
            solConfirmada.setPerfilAcademico("Investigadora titular SNI Nivel I con 12 años de experiencia evaluando proyectos científicos de nivel media superior y superior.");
            solConfirmada.setEstado(SolicitudEvaluador.ESTADO_CONFIRMADA);
            solConfirmada.setFechaSolicitud(LocalDateTime.now().minusDays(5));
            solConfirmada.setFechaRespuesta(LocalDateTime.now().minusDays(3));
            solConfirmada.setObservaciones("Perfil académico destacado y experiencia previa en comités científicos.");
            solConfirmada.setIdRevisor(organizador.getIdUsuario());
            solConfirmada = solicitudRepository.save(solConfirmada);

            solicitudCategoriaRepository.save(new SolicitudCategoria(solConfirmada.getIdSolicitud(), categorias.get(2)));
            solicitudCategoriaRepository.save(new SolicitudCategoria(solConfirmada.getIdSolicitud(), categorias.get(3)));
            solicitudDisponibilidadRepository.save(new SolicitudDisponibilidad(
                    solConfirmada.getIdSolicitud(), LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 20), true));

            Evaluador evaluador = new Evaluador();
            evaluador.setUsuario(evalUser);
            evaluador.setInstitucion(solConfirmada.getInstitucion());
            evaluador.setGradoAcademico(solConfirmada.getGradoAcademico());
            evaluador.setAreasFormacion(solConfirmada.getAreasFormacion());
            evaluador.setLineaInvestigacion(solConfirmada.getLineaInvestigacion());
            evaluador.setPerfilAcademico(solConfirmada.getPerfilAcademico());
            evaluador.setFechaAutorizacion(LocalDateTime.now().minusDays(2));
            evaluador.setActivo(true);
            evaluador = evaluadorRepository.save(evaluador);

            evaluadorCategoriaRepository.save(new EvaluadorCategoria(evaluador.getIdEvaluador(), categorias.get(2)));
            evaluadorCategoriaRepository.save(new EvaluadorCategoria(evaluador.getIdEvaluador(), categorias.get(3)));
            disponibilidadRepository.save(new Disponibilidad(
                    evaluador.getIdEvaluador(), LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 20), true));

            notificacionRepository.save(new Notificacion(
                    evalUser.getIdUsuario(),
                    "Cuenta de evaluador activada",
                    "Tu participación como evaluadora en la Feria Estatal de Divulgación Científica 2026 está confirmada."
            ));

            auditoriaService.registrar(organizador.getIdUsuario(), "EVALUADOR_CONFIRMADO_Y_ACTIVADO", "evaluadores",
                    evaluador.getIdEvaluador(), "Registro inicial de evaluadora confirmada EV-26-DEMO01.");
        }

        // Solicitud pendiente de ejemplo para que el organizador pueda revisar/aprobar/rechazar de inmediato
        if (usuarioRepository.findByCorreoIgnoreCase("dr.torres@itver.edu.mx").isEmpty()) {
            Usuario aspirante = usuarioRepository.save(new Usuario(
                    "dr.torres@itver.edu.mx",
                    passwordEncoder.encode("CuentaInactivaTemporal2026!"),
                    "Jorge",
                    "Torres Villanueva",
                    "2299112233",
                    false
            ));

            SolicitudEvaluador solPendiente = new SolicitudEvaluador();
            solPendiente.setFolio("EV-26-DEMO02");
            solPendiente.setUsuario(aspirante);
            solPendiente.setInstitucion("Instituto Tecnológico de Veracruz");
            solPendiente.setGradoAcademico("Maestría en Ingeniería Ambiental");
            solPendiente.setAreasFormacion("DS,CE");
            solPendiente.setLineaInvestigacion("Energías renovables y monitoreo de calidad del agua");
            solPendiente.setPerfilAcademico("Docente investigador con publicaciones en desarrollo sustentable y experiencia en ferias estatales de ciencia e ingeniería.");
            solPendiente.setEstado(SolicitudEvaluador.ESTADO_PENDIENTE);
            solPendiente.setFechaSolicitud(LocalDateTime.now().minusHours(6));
            solPendiente = solicitudRepository.save(solPendiente);

            solicitudCategoriaRepository.save(new SolicitudCategoria(solPendiente.getIdSolicitud(), categorias.get(1)));
            solicitudCategoriaRepository.save(new SolicitudCategoria(solPendiente.getIdSolicitud(), categorias.get(2)));
            solicitudDisponibilidadRepository.save(new SolicitudDisponibilidad(
                    solPendiente.getIdSolicitud(), LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 22), true));

            auditoriaService.registrar(aspirante.getIdUsuario(), "SOLICITUD_EVALUADOR_CREADA", "solicitudes_evaluador",
                    solPendiente.getIdSolicitud(), "Solicitud pendiente de ejemplo EV-26-DEMO02.");
        }

        log.info("Datos iniciales de demostración del Módulo 2 verificados.");
    }

    private Usuario crearUsuarioConRolSiNoExiste(
            String correo, String contrasenaPlana, String nombre, String apellidos, String telefono, String nombreRol
    ) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseGet(() -> usuarioRepository.save(new Usuario(
                        correo,
                        passwordEncoder.encode(contrasenaPlana),
                        nombre,
                        apellidos,
                        telefono,
                        true
                )));
        Rol rol = rolRepository.findByNombre(nombreRol)
                .orElseThrow(() -> new IllegalStateException("Rol no encontrado: " + nombreRol));
        if (!usuarioRolRepository.existsByIdIdUsuarioAndRolNombre(usuario.getIdUsuario(), nombreRol)) {
            usuarioRolRepository.save(new UsuarioRol(usuario.getIdUsuario(), rol));
        }
        return usuario;
    }
}
