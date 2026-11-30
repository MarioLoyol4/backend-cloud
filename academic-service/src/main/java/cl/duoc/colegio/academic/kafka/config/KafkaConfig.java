package cl.duoc.colegio.academic.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    NewTopic notasTopic(@Value("${app.kafka.topics.notas}") String nombre) {
        return TopicBuilder.name(nombre).partitions(3).replicas(3)
                .config(TopicConfig.RETENTION_MS_CONFIG, "604800000")
                .config(TopicConfig.CLEANUP_POLICY_CONFIG, TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .build();
    }

    @Bean
    NewTopic notasDltTopic(@Value("${app.kafka.topics.notas}") String nombre) {
        return TopicBuilder.name(nombre + ".DLT").partitions(3).replicas(3).build();
    }
}