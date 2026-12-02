package cl.duoc.colegio.academic.kafka.consumer;

import cl.duoc.colegio.academic.kafka.dto.NotaEventoDto;
import cl.duoc.colegio.academic.kafka.service.AnaliticaNotasService;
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
public class NotaAnaliticaConsumer {

    private final AnaliticaNotasService servicio;

    @KafkaListener(topics = "${app.kafka.topics.notas}", groupId = "academic-analitica")
    public void onNota(@Payload NotaEventoDto evento,
                       @Header(KafkaHeaders.RECEIVED_PARTITION) int particion,
                       @Header(KafkaHeaders.OFFSET) long offset) {
        log.info("Kafka [academic-analitica] nota {} partición {} offset {}",
                evento.notaId(), particion, offset);
        servicio.registrar(evento);
    }
}