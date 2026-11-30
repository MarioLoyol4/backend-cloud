package cl.duoc.colegio.communication.service;

import cl.duoc.colegio.communication.messaging.producer.ComunicadoEventPublisher;
import cl.duoc.colegio.communication.model.Comunicado;
import cl.duoc.colegio.communication.repository.ComunicadoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ComunicadoService {

    private final ComunicadoRepository comunicadoRepository;
    private final ComunicadoEventPublisher eventPublisher;

    public Comunicado publicar(Comunicado comunicado) {
        Comunicado guardado = comunicadoRepository.save(comunicado);
        eventPublisher.comunicadoPublicado(guardado);
        return guardado;
    }

    public List<Comunicado> getTodos() {
        return comunicadoRepository.findAll();
    }

    public List<Comunicado> getByDestinatario(String destinatario) {
        return comunicadoRepository.findByDestinatario(destinatario);
    }
}