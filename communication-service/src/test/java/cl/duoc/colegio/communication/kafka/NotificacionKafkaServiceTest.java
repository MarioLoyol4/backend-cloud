package cl.duoc.colegio.communication.kafka;

import cl.duoc.colegio.communication.kafka.dto.AsistenciaEventoDto;
import cl.duoc.colegio.communication.kafka.dto.NotaEventoDto;
import cl.duoc.colegio.communication.kafka.service.NotificacionKafkaService;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NotificacionKafkaServiceTest {

    private final NotificacionKafkaService servicio = new NotificacionKafkaService();

    private NotaEventoDto nota(Long estudianteId, Double valor) {
        return new NotaEventoDto(1L, estudianteId, "Ana Pérez", "Matemática", "Prueba 1", valor, Instant.now());
    }

    @Test
    void procesaUnaNotaValida() {
        assertDoesNotThrow(() -> servicio.procesarNota(nota(1L, 6.5)));
    }

    @Test
    void rechazaUnaNotaFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () -> servicio.procesarNota(nota(1L, 8.5)));
    }

    @Test
    void rechazaUnaNotaSinEstudiante() {
        assertThrows(IllegalArgumentException.class, () -> servicio.procesarNota(nota(null, 6.0)));
    }

    @Test
    void rechazaUnaAsistenciaSinEstado() {
        assertThrows(IllegalArgumentException.class,
                () -> servicio.procesarAsistencia(new AsistenciaEventoDto(1L, "2026-11-23", "")));
    }
}