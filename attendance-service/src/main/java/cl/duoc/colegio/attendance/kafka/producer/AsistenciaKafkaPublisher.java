package cl.duoc.colegio.attendance.kafka.producer;

import cl.duoc.colegio.attendance.kafka.dto.AsistenciaEventoDto;
import cl.duoc.colegio.attendance.model.Asistencia;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class AsistenciaKafkaPublisher {

    private final KafkaTemplate<String, AsistenciaEventoDto> kafkaTemplate;

    @Value("${app.kafka.topics.asistencia}")
    private String topico;

    public void publicar(Asistencia a) {
        try {
            AsistenciaEventoDto evento = new AsistenciaEventoDto(
                    a.getEstudianteId(), String.valueOf(a.getFecha()), a.getEstado());

            kafkaTemplate.send(topico, String.valueOf(a.getEstudianteId()), evento)
                    .whenComplete((res, ex) -> {
                        if (ex != null) {
                            log.error("Kafka: error al publicar asistencia {}: {}", a.getId(), ex.getMessage());
                        } else {
                            log.info("Kafka: asistencia {} publicada en {} partición {} offset {}", a.getId(),
                                    res.getRecordMetadata().topic(),
                                    res.getRecordMetadata().partition(),
                                    res.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Kafka no disponible; la asistencia ya fue guardada: {}", ex.getMessage());
        }
    }
}