package cl.duoc.colegio.academic.kafka;

import cl.duoc.colegio.academic.kafka.dto.NotaEventoDto;
import cl.duoc.colegio.academic.kafka.service.AnaliticaNotasService;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnaliticaNotasServiceTest {

    private final AnaliticaNotasService servicio = new AnaliticaNotasService();

    private NotaEventoDto nota(double valor) {
        return new NotaEventoDto(1L, 1L, "Ana Pérez", "Matemática", "Prueba 1", valor, Instant.now());
    }

    @Test
    void calculaElPromedioPorAsignatura() {
        servicio.registrar(nota(5.0));
        servicio.registrar(nota(7.0));
        assertEquals(6.0, servicio.promedioPorAsignatura().get("Matemática"));
    }

    @Test
    void rechazaNotasFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () -> servicio.registrar(nota(8.5)));
    }
}