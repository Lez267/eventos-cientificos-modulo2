package mx.uv.eventos.common.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Función única reutilizable para bitácora de solo inserción (RF-COM-05, RNF-SEG-10).
 */
@Service
public class AuditoriaService {

    private static final Logger log = LoggerFactory.getLogger(AuditoriaService.class);
    private final AuditoriaRepository auditoriaRepository;

    public AuditoriaService(AuditoriaRepository auditoriaRepository) {
        this.auditoriaRepository = auditoriaRepository;
    }

    /**
     * Registra un evento de auditoría dentro de la transacción actual (ideal cuando refiere a entidades recién creadas).
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public void registrar(Integer idUsuario, String accion, String tablaAfectada, Integer idRegistro, String detalles) {
        guardarEntrada(idUsuario, accion, tablaAfectada, idRegistro, detalles);
    }

    /**
     * Registra un evento de seguridad en una transacción independiente para conservar la evidencia
     * incluso cuando la operación principal se rechaza o revierte (ej. login fallido, acceso denegado, duplicado).
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrarEventoSeguridad(Integer idUsuario, String accion, String tablaAfectada, Integer idRegistro, String detalles) {
        guardarEntrada(idUsuario, accion, tablaAfectada, idRegistro, detalles);
    }

    private void guardarEntrada(Integer idUsuario, String accion, String tablaAfectada, Integer idRegistro, String detalles) {
        Auditoria entrada = new Auditoria(idUsuario, accion, tablaAfectada, idRegistro, detalles);
        auditoriaRepository.save(entrada);
        log.info("AUDITORIA usuario={} accion={} tabla={} registro={}", idUsuario, accion, tablaAfectada, idRegistro);
    }
}
