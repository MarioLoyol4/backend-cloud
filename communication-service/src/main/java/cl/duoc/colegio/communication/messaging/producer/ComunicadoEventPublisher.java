package cl.duoc.colegio.communication.messaging.producer;

import cl.duoc.colegio.communication.messaging.config.MessagingProperties;
import cl.duoc.colegio.communication.messaging.event.ComunicadoPublicadoEvent;
import cl.duoc.colegio.communication.model.Comunicado;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class ComunicadoEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final MessagingProperties props;

    public void comunicadoPublicado(Comunicado c) {
        try {
            rabbitTemplate.convertAndSend(props.exchanges().eventos(),
                    props.queues().comunicado().routingKey(),
                    new ComunicadoPublicadoEvent(c.getId(), c.getTitulo(), c.getDestinatario()));
        } catch (AmqpException ex) {
            log.warn("No se pudo publicar comunicado.publicado (el comunicado ya fue guardado): {}", ex.getMessage());
        }
    }
}