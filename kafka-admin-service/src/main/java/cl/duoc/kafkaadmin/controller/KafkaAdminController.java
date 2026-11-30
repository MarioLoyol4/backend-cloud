package cl.duoc.kafkaadmin.controller;

import cl.duoc.kafkaadmin.dto.*;
import cl.duoc.kafkaadmin.service.KafkaAdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/kafka")
@RequiredArgsConstructor
public class KafkaAdminController {

    private final KafkaAdminService servicio;

    @PostMapping("/topics")
    @ResponseStatus(HttpStatus.CREATED)
    public TopicInfoResponse crear(@Valid @RequestBody TopicRequest req) {
        return servicio.crearTopico(req);
    }

    @GetMapping("/topics")
    public List<TopicInfoResponse> listar() {
        return servicio.listarTopicos();
    }

    @GetMapping("/topics/{name}")
    public TopicInfoResponse describir(@PathVariable String name) {
        return servicio.describirTopico(name);
    }

    @PutMapping("/topics/{name}/config")
    public TopicInfoResponse modificarConfig(@PathVariable String name,
                                             @Valid @RequestBody ConfigUpdateRequest req) {
        return servicio.modificarConfig(name, req);
    }

    @PutMapping("/topics/{name}/partitions")
    public TopicInfoResponse aumentarParticiones(@PathVariable String name,
                                                 @Valid @RequestBody PartitionsRequest req) {
        return servicio.aumentarParticiones(name, req);
    }

    @DeleteMapping("/topics/{name}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable String name) {
        servicio.eliminarTopico(name);
    }

    @GetMapping("/consumer-groups")
    public List<String> grupos() {
        return servicio.listarGrupos();
    }

    @GetMapping("/consumer-groups/{id}")
    public ConsumerGroupInfoResponse grupo(@PathVariable String id) {
        return servicio.describirGrupo(id);
    }
}