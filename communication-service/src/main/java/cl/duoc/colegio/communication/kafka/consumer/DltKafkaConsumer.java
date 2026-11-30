package cl.duoc.colegio.communication.kafka.consumer;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@Slf4j
public class DltKafkaConsumer {

    @KafkaListener(
            topics = {"${app.kafka.topics.notas}.DLT", "${app.kafka.topics.asistencia}.DLT"},
            groupId = "comunicacion-dlt",
            properties = {"value.deserializer=org.apache.kafka.common.serialization.StringDeserializer"})
    public void onDlt(ConsumerRecord< String, String > registro) {
        Header causa = registro.headers().lastHeader(KafkaHeaders.DLT_EXCEPTION_MESSAGE);
        String motivo = causa != null ? new String(causa.value(), StandardCharsets.UTF_8) : "desconocido";
        log.error("[DLT] {} partición {} offset {} key={} motivo={} payload={}",
                registro.topic(), registro.partition(), registro.offset(),
                registro.key(), motivo, registro.value());
    }
}