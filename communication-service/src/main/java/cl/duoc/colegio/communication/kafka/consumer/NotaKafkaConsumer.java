package cl.duoc.colegio.communication.kafka.consumer;

import cl.duoc.colegio.communication.kafka.dto.NotaEventoDto;
import cl.duoc.colegio.communication.kafka.service.NotificacionKafkaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotaKafkaConsumer {

    private final NotificacionKafkaService servicio;

    @KafkaListener(topics = "${app.kafka.topics.notas}", groupId = "${spring.kafka.consumer.group-id}")
    public void onNota(@Payload NotaEventoDto evento,
                       @Header(KafkaHeaders.RECEIVED_TOPIC) String topico,
                       @Header(KafkaHeaders.RECEIVED_PARTITION) int particion,
                       @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("Kafka recibido: {} partición {} offset {}", topico, particion, offset);
        servicio.procesarNota(evento);
    }
}