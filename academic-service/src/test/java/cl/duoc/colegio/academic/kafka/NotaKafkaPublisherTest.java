package cl.duoc.colegio.academic.kafka;

import cl.duoc.colegio.academic.kafka.dto.NotaEventoDto;
import cl.duoc.colegio.academic.kafka.producer.NotaKafkaPublisher;
import cl.duoc.colegio.academic.model.Nota;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class NotaKafkaPublisherTest {

    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, NotaEventoDto> template = mock(KafkaTemplate.class);

    private Nota notaDePrueba() {
        Nota nota = mock(Nota.class, RETURNS_DEEP_STUBS);
        when(nota.getId()).thenReturn(10L);
        when(nota.getValor()).thenReturn(6.5);
        when(nota.getEstudiante().getId()).thenReturn(1L);
        when(nota.getEstudiante().getNombre()).thenReturn("Ana");
        when(nota.getEstudiante().getApellido()).thenReturn("Pérez");
        when(nota.getEvaluacion().getNombre()).thenReturn("Prueba 1");
        when(nota.getEvaluacion().getAsignatura().getNombre()).thenReturn("Matemática");
        return nota;
    }

    @Test
    void publicaConLaKeyDelEstudiante() {
        when(template.send(anyString(), anyString(), any())).thenReturn(new CompletableFuture<>());
        NotaKafkaPublisher publisher = new NotaKafkaPublisher(template);
        ReflectionTestUtils.setField(publisher, "topico", "colegio.notas.eventos");

        publisher.publicar(notaDePrueba());

        verify(template).send(eq("colegio.notas.eventos"), eq("1"), any(NotaEventoDto.class));
    }

    @Test
    void noPropagaErroresDeKafka() {
        when(template.send(anyString(), anyString(), any())).thenThrow(new RuntimeException("Kafka caído"));
        NotaKafkaPublisher publisher = new NotaKafkaPublisher(template);
        ReflectionTestUtils.setField(publisher, "topico", "colegio.notas.eventos");

        assertDoesNotThrow(() -> publisher.publicar(notaDePrueba()));
    }
}