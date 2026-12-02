package cl.duoc.kafkaadmin.service;

import cl.duoc.kafkaadmin.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.admin.*;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.errors.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
@RequiredArgsConstructor
@Slf4j
public class KafkaAdminService {

    private static final long TIMEOUT_SEG = 15;
    private static final List<String> CONFIGS_VISIBLES = List.of(
            "retention.ms", "cleanup.policy", "min.insync.replicas",
            "segment.bytes", "max.message.bytes");

    private final AdminClient admin;

    public TopicInfoResponse crearTopico(TopicRequest req) {
        NewTopic nuevo = new NewTopic(req.name(), req.partitions(), req.replicationFactor());
        if (req.configs() != null && !req.configs().isEmpty()) {
            nuevo.configs(req.configs());
        }
        esperar(admin.createTopics(List.of(nuevo)).all());
        log.info("Tópico {} creado", req.name());
        return describirTopico(req.name());
    }

    public List<TopicInfoResponse> listarTopicos() {
        Set<String> nombres = esperar(admin.listTopics().names());
        List<TopicInfoResponse> lista = new ArrayList<>();
        for (String nombre : new TreeSet<>(nombres)) {
            if (!nombre.startsWith("__")) {
                lista.add(describirTopico(nombre));
            }
        }
        return lista;
    }

    public TopicInfoResponse describirTopico(String nombre) {
        TopicDescription desc = esperar(admin.describeTopics(List.of(nombre)).allTopicNames()).get(nombre);
        int rf = desc.partitions().get(0).replicas().size();
        ConfigResource recurso = new ConfigResource(ConfigResource.Type.TOPIC, nombre);
        Config config = esperar(admin.describeConfigs(List.of(recurso)).all()).get(recurso);
        Map<String, String> visibles = new LinkedHashMap<>();
        for (String clave : CONFIGS_VISIBLES) {
            ConfigEntry entrada = config.get(clave);
            if (entrada != null) {
                visibles.put(clave, entrada.value());
            }
        }
        return new TopicInfoResponse(nombre, desc.partitions().size(), rf, visibles);
    }

    public void eliminarTopico(String nombre) {
        esperar(admin.deleteTopics(List.of(nombre)).all());
        log.info("Tópico {} eliminado", nombre);
    }

    public TopicInfoResponse modificarConfig(String nombre, ConfigUpdateRequest req) {
        ConfigResource recurso = new ConfigResource(ConfigResource.Type.TOPIC, nombre);
        AlterConfigOp op = new AlterConfigOp(new ConfigEntry(req.key(), req.value()), AlterConfigOp.OpType.SET);
        Map<ConfigResource, Collection<AlterConfigOp>> cambios = Map.of(recurso, List.of(op));
        esperar(admin.incrementalAlterConfigs(cambios).all());
        return describirTopico(nombre);
    }

    public TopicInfoResponse aumentarParticiones(String nombre, PartitionsRequest req) {
        esperar(admin.createPartitions(Map.of(nombre, NewPartitions.increaseTo(req.totalPartitions()))).all());
        return describirTopico(nombre);
    }

    public List<String> listarGrupos() {
        return esperar(admin.listConsumerGroups().all()).stream()
                .map(ConsumerGroupListing::groupId).sorted().toList();
    }

    public ConsumerGroupInfoResponse describirGrupo(String groupId) {
        ConsumerGroupDescription desc = esperar(admin.describeConsumerGroups(List.of(groupId)).all()).get(groupId);
        Map<TopicPartition, OffsetAndMetadata> offsets =
                esperar(admin.listConsumerGroupOffsets(groupId).partitionsToOffsetAndMetadata());
        Map<TopicPartition, OffsetSpec> consulta = new HashMap<>();
        offsets.keySet().forEach(tp -> consulta.put(tp, OffsetSpec.latest()));
        Map<TopicPartition, ListOffsetsResult.ListOffsetsResultInfo> finales =
                consulta.isEmpty() ? Map.of() : esperar(admin.listOffsets(consulta).all());

        Map<String, Long> lagPorParticion = new TreeMap<>();
        long total = 0;
        for (Map.Entry<TopicPartition, OffsetAndMetadata> e : offsets.entrySet()) {
            long lag = finales.get(e.getKey()).offset() - e.getValue().offset();
            lagPorParticion.put(e.getKey().toString(), lag);
            total += lag;
        }
        return new ConsumerGroupInfoResponse(groupId, desc.state().toString(), lagPorParticion, total);
    }

    private <T> T esperar(KafkaFuture<T> futuro) {
        try {
            return futuro.get(TIMEOUT_SEG, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            Throwable causa = e.getCause();
            if (causa instanceof UnknownTopicOrPartitionException) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tópico no encontrado");
            }
            if (causa instanceof TopicExistsException) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "El tópico ya existe");
            }
            if (causa instanceof InvalidTopicException || causa instanceof InvalidConfigurationException
                    || causa instanceof InvalidPartitionsException || causa instanceof InvalidReplicationFactorException) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, causa.getMessage());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error de Kafka: " + causa.getMessage());
        } catch (TimeoutException e) {
            throw new ResponseStatusException(HttpStatus.GATEWAY_TIMEOUT, "Kafka no respondió a tiempo");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Operación interrumpida");
        }
    }
}