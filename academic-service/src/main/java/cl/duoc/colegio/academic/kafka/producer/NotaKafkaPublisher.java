package cl.duoc.colegio.academic.kafka.producer;

import cl.duoc.colegio.academic.kafka.dto.NotaEventoDto;
import cl.duoc.colegio.academic.model.Estudiante;
import cl.duoc.colegio.academic.model.Evaluacion;
import cl.duoc.colegio.academic.model.Nota;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@Slf4j
@RequiredArgsConstructor
public class NotaKafkaPublisher {

    private final KafkaTemplate<String, NotaEventoDto> kafkaTemplate;

    @Value("${app.kafka.topics.notas}")
    private String topico;

    public void publicar(Nota nota) {
        try {
            Estudiante e = nota.getEstudiante();
            Evaluacion ev = nota.getEvaluacion();
            NotaEventoDto evento = new NotaEventoDto(nota.getId(), e.getId(),
                    e.getNombre() + " " + e.getApellido(),
                    ev.getAsignatura().getNombre(),
                    ev.getNombre(), nota.getValor(), Instant.now());

            kafkaTemplate.send(topico, String.valueOf(e.getId()), evento)
                    .whenComplete((res, ex) -> {
                        if (ex != null) {
                            log.error("Kafka: error al publicar la nota {}: {}", nota.getId(), ex.getMessage());
                        } else {
                            log.info("Kafka: nota {} publicada en {} partición {} offset {}", nota.getId(),
                                    res.getRecordMetadata().topic(),
                                    res.getRecordMetadata().partition(),
                                    res.getRecordMetadata().offset());
                        }
                    });
        } catch (Exception ex) {
            log.warn("Kafka no disponible; la nota ya fue guardada: {}", ex.getMessage());
        }
    }
}