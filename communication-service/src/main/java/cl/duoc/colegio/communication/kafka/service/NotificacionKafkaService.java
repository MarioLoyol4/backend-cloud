package cl.duoc.colegio.communication.kafka.service;

import cl.duoc.colegio.communication.kafka.dto.AsistenciaEventoDto;
import cl.duoc.colegio.communication.kafka.dto.NotaEventoDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificacionKafkaService {

    public void procesarNota(NotaEventoDto ev) {
        if (ev.estudianteId() == null) {
            throw new IllegalArgumentException("estudianteId es obligatorio");
        }
        if (ev.valor() == null || ev.valor() < 1.0 || ev.valor() > 7.0) {
            throw new IllegalArgumentException("Nota fuera de rango (1.0 a 7.0): " + ev.valor());
        }
        log.info("[KAFKA] [NOTIFICACIÓN] Nota {} para {} en {} ({})",
                ev.valor(), ev.estudianteNombre(), ev.asignatura(), ev.evaluacion());
    }

    public void procesarAsistencia(AsistenciaEventoDto ev) {
        if (ev.estudianteId() == null) {
            throw new IllegalArgumentException("estudianteId es obligatorio");
        }
        if (ev.estado() == null || ev.estado().isBlank()) {
            throw new IllegalArgumentException("El estado de asistencia es obligatorio");
        }
        log.info("[KAFKA] [NOTIFICACIÓN] Estudiante {} el {}: {}",
                ev.estudianteId(), ev.fecha(), ev.estado());
    }
}