package cl.duoc.colegio.communication.kafka;

import cl.duoc.colegio.communication.kafka.dto.NotaEventoDto;
import cl.duoc.colegio.communication.kafka.service.NotificacionKafkaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

@SpringBootTest(properties = "spring.rabbitmq.listener.simple.auto-startup=false")
@EmbeddedKafka(partitions = 3, topics = {"colegio.notas.eventos", "colegio.asistencia.eventos"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers")
@DirtiesContext
class NotaKafkaConsumerIT {

    @Autowired
    private KafkaTemplate<String, Object> template;

    @MockBean
    private NotificacionKafkaService servicio;

    @Test
    void consumeUnaNotaPublicada() {
        template.send("colegio.notas.eventos", "1",
                new NotaEventoDto(1L, 1L, "Ana Pérez", "Matemática", "Prueba 1", 6.5, Instant.now()));

        verify(servicio, timeout(15000)).procesarNota(any(NotaEventoDto.class));
    }
}