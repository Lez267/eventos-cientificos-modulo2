package mx.uv.eventos.evaluadores;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import mx.uv.eventos.auth.repository.UsuarioRepository;
import mx.uv.eventos.auth.repository.UsuarioRolRepository;
import mx.uv.eventos.catalog.entity.Evento;
import mx.uv.eventos.catalog.repository.EventoRepository;
import mx.uv.eventos.common.audit.AuditoriaRepository;
import mx.uv.eventos.common.security.RateLimitService;
import mx.uv.eventos.evaluadores.repository.EvaluadorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas integrales y pruebas negativas de seguridad del Módulo 2 (RNF-CAL-01, RNF-CAL-02, Manual §15.2).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class Modulo2SeguridadYFlujoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioRolRepository usuarioRolRepository;

    @Autowired
    private EvaluadorRepository evaluadorRepository;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private AuditoriaRepository auditoriaRepository;

    @Autowired
    private RateLimitService rateLimitService;

    @BeforeEach
    void setUp() {
        rateLimitService.reiniciarTodo();
    }

    @Test
    @DisplayName("Flujo completo seguro: registro público (sin privilegios) -> aprobación -> confirmación única -> acceso evaluador -> logout")
    void flujoCompletoSeguroModulo2() throws Exception {
        String correo = "nuevo.aspirante@uv.mx";

        // 1. Obtener CAPTCHA y enviar registro público
        Map<String, String> captcha = resolverCaptcha();
        Map<String, Object> solicitudPayload = crearPayloadRegistro(correo, captcha.get("token"), captcha.get("respuesta"));

        MvcResult regResult = mockMvc.perform(post("/api/v1/public/evaluadores/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(solicitudPayload)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.exito").value(true))
                .andExpect(jsonPath("$.datos.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.datos.folio").isNotEmpty())
                .andReturn();

        String folio = objectMapper.readTree(regResult.getResponse().getContentAsString())
                .path("datos").path("folio").asText();

        // 2. Verificar RETO DE SEGURIDAD: el registro NO activa al usuario, NO otorga rol EVALUADOR ni crea registro en evaluadores
        var usuarioCreado = usuarioRepository.findByCorreoIgnoreCase(correo).orElseThrow();
        assertThat(usuarioCreado.isActivo()).isFalse();
        assertThat(usuarioRolRepository.existsByIdIdUsuarioAndRolNombre(usuarioCreado.getIdUsuario(), "EVALUADOR")).isFalse();
        assertThat(evaluadorRepository.findByUsuarioIdUsuario(usuarioCreado.getIdUsuario())).isEmpty();

        // 3. Verificar prevención de duplicados sin filtrar datos de terceros (RF-EVA-02, Manual §9.4)
        Map<String, String> captchaDup = resolverCaptcha();
        mockMvc.perform(post("/api/v1/public/evaluadores/solicitudes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(crearPayloadRegistro(correo, captchaDup.get("token"), captchaDup.get("respuesta")))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_EXISTENTE"));

        // 4. Organizador inicia sesión y consulta solicitudes
        String tokenOrg = iniciarSesion("organizador@eventos-cientificos.org", "Organizador2026!");

        MvcResult listResult = mockMvc.perform(get("/api/v1/organizador/solicitudes")
                        .param("busqueda", folio)
                        .header("Authorization", "Bearer " + tokenOrg))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datos.contenido[0].folio").value(folio))
                .andReturn();

        int idSolicitud = objectMapper.readTree(listResult.getResponse().getContentAsString())
                .path("datos").path("contenido").get(0).path("idSolicitud").asInt();

        // 5. Organizador aprueba la solicitud -> se genera enlace seguro de invitación (aún sin activar cuenta hasta confirmar)
        MvcResult aprResult = mockMvc.perform(post("/api/v1/organizador/solicitudes/" + idSolicitud + "/aprobar")
                        .header("Authorization", "Bearer " + tokenOrg)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"observaciones\":\"Cumple con todos los requisitos académicos.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datos.estado").value("APROBADA"))
                .andReturn();

        String enlaceInvitacion = objectMapper.readTree(aprResult.getResponse().getContentAsString())
                .path("datos").path("enlaceInvitacionDesarrollo").asText();
        String tokenInvitacion = enlaceInvitacion.substring(enlaceInvitacion.indexOf("token=") + 6);

        // 6. Contraseña débil rechazada al confirmar (RNF-SEG-01)
        mockMvc.perform(post("/api/v1/public/evaluadores/invitaciones/confirmar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", tokenInvitacion, "contrasena", "123456"))))
                .andExpect(status().isBadRequest());

        // 7. Confirmar invitación con contraseña robusta -> habilita rol EVALUADOR y crea perfil
        mockMvc.perform(post("/api/v1/public/evaluadores/invitaciones/confirmar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", tokenInvitacion, "contrasena", "EvaluadorSeguro2026!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datos.estado").value("CONFIRMADA"));

        // 8. Reutilización del enlace de un solo uso debe ser rechazada (Manual §8.3)
        mockMvc.perform(post("/api/v1/public/evaluadores/invitaciones/confirmar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("token", tokenInvitacion, "contrasena", "OtraClaveSegura2026!"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("TOKEN_EXPIRADO"));

        // 9. Evaluador ahora sí puede iniciar sesión, consultar su perfil y actualizar preferencias (RF-EVA-10)
        String tokenEval = iniciarSesion(correo, "EvaluadorSeguro2026!");
        mockMvc.perform(get("/api/v1/evaluador/perfil")
                        .header("Authorization", "Bearer " + tokenEval))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datos.correo").value(correo))
                .andExpect(jsonPath("$.datos.activo").value(true));

        // 10. Evaluador NO puede acceder a endpoints de organizador (RNF-SEG-02)
        mockMvc.perform(get("/api/v1/organizador/solicitudes")
                        .header("Authorization", "Bearer " + tokenEval))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("SIN_PERMISO"));

        // 11. Integración con Módulo 3 incluye al nuevo evaluador autorizado (RF-EVA-11)
        mockMvc.perform(get("/api/v1/integracion/evaluadores/autorizados")
                        .header("Authorization", "Bearer " + tokenOrg))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datos[?(@.nombreCompleto == 'Ana Sofía López')]").exists());

        // 12. Logout invalida la sesión en servidor (RNF-SEG-05)
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + tokenEval))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/evaluador/perfil")
                        .header("Authorization", "Bearer " + tokenEval))
                .andExpect(status().isUnauthorized());

        // 13. Verificar trazabilidad en bitácora (RNF-SEG-10)
        assertThat(auditoriaRepository.count()).isGreaterThan(0);
    }

    @Test
    @DisplayName("Prueba negativa: rechazar registro cuando el periodo del evento está cerrado (Manual §9.2 y §15.2)")
    void rechazaRegistroCuandoPeriodoEstaCerrado() throws Exception {
        Evento evento = eventoRepository.findFirstByOrderByIdEventoDesc().orElseThrow();
        String estadoOriginal = evento.getEstado();
        try {
            evento.setEstado("CERRADO");
            eventoRepository.save(evento);

            Map<String, String> captcha = resolverCaptcha();
            mockMvc.perform(post("/api/v1/public/evaluadores/solicitudes")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    crearPayloadRegistro("fuera.periodo@uv.mx", captcha.get("token"), captcha.get("respuesta")))))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.codigo").value("REGISTRO_FUERA_DE_PERIODO"));
        } finally {
            evento.setEstado(estadoOriginal);
            eventoRepository.save(evento);
        }
    }

    @Test
    @DisplayName("Prueba negativa: usuario no autenticado no puede aprobar solicitudes ni consultar panel privado")
    void rechazaAccesoNoAutenticado() throws Exception {
        mockMvc.perform(post("/api/v1/organizador/solicitudes/1/aprobar"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/evaluador/perfil"))
                .andExpect(status().isUnauthorized());
    }

    private Map<String, String> resolverCaptcha() throws Exception {
        MvcResult res = mockMvc.perform(get("/api/v1/public/captcha"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode datos = objectMapper.readTree(res.getResponse().getContentAsString()).path("datos");
        String token = datos.path("token").asText();
        String pregunta = datos.path("pregunta").asText(); // "¿Cuánto es A + B?"
        String numeros = pregunta.replaceAll("[^0-9+]", "");
        String[] partes = numeros.split("\\+");
        int suma = Integer.parseInt(partes[0]) + Integer.parseInt(partes[1]);
        return Map.of("token", token, "respuesta", String.valueOf(suma));
    }

    private String iniciarSesion(String correo, String contrasena) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("correo", correo, "contrasena", contrasena))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).path("datos").path("token").asText();
    }

    private Map<String, Object> crearPayloadRegistro(String correo, String captchaToken, String captchaRespuesta) {
        return Map.ofEntries(
                Map.entry("nombre", "Ana Sofía"),
                Map.entry("apellidos", "López"),
                Map.entry("correo", correo),
                Map.entry("telefono", "2288776655"),
                Map.entry("institucion", "Universidad Nacional Autónoma de México"),
                Map.entry("gradoAcademico", "Doctorado en Física Aplicada"),
                Map.entry("areasFormacion", List.of("CE", "TI")),
                Map.entry("lineaInvestigacion", "Instrumentación científica y sensores ópticos"),
                Map.entry("perfilAcademico", "Investigadora con más de diez años de experiencia en proyectos de divulgación científica y evaluación académica nacional."),
                Map.entry("categoriasIds", List.of(3, 4)),
                Map.entry("disponibilidades", List.of(Map.of(
                        "fechaInicio", LocalDate.of(2026, 12, 15).toString(),
                        "fechaFin", LocalDate.of(2026, 12, 20).toString(),
                        "disponible", true
                ))),
                Map.entry("aceptoAvisoPrivacidad", true),
                Map.entry("captchaToken", captchaToken),
                Map.entry("captchaRespuesta", captchaRespuesta)
        );
    }
}
