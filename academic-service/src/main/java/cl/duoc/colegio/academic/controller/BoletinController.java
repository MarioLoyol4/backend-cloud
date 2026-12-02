package cl.duoc.colegio.academic.controller;

import cl.duoc.colegio.academic.messaging.event.BoletinSolicitadoEvent;
import cl.duoc.colegio.academic.messaging.producer.BoletinEventPublisher;
import cl.duoc.colegio.academic.repository.EstudianteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/boletines")
@RequiredArgsConstructor
public class BoletinController {

    private final BoletinEventPublisher eventPublisher;
    private final EstudianteRepository estudianteRepository;

    @PostMapping("/{estudianteId}")
    public ResponseEntity< Map<String, String> > solicitar(@PathVariable Long estudianteId,
                                     @RequestParam(defaultValue = "docente") String solicitadoPor) {
        if (!estudianteRepository.existsById(estudianteId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Estudiante no encontrado");
        }
        try {
            eventPublisher.solicitado(new BoletinSolicitadoEvent(estudianteId, solicitadoPor));
        } catch (AmqpException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "No se pudo encolar la solicitud de boletín");
        }
        return ResponseEntity.accepted()
                .body(Map.of("estado", "EN_COLA", "estudianteId", String.valueOf(estudianteId)));
    }
}