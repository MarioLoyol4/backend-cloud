package cl.duoc.colegio.attendance.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.config.TopicConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    NewTopic asistenciaTopic(@Value("${app.kafka.topics.asistencia}") String nombre) {
        return TopicBuilder.name(nombre).partitions(3).replicas(3)
                .config(TopicConfig.RETENTION_MS_CONFIG, "2592000000")
                .config(TopicConfig.CLEANUP_POLICY_CONFIG,
                        TopicConfig.CLEANUP_POLICY_COMPACT + "," + TopicConfig.CLEANUP_POLICY_DELETE)
                .config(TopicConfig.MIN_IN_SYNC_REPLICAS_CONFIG, "2")
                .build();
    }

    @Bean
    NewTopic asistenciaDltTopic(@Value("${app.kafka.topics.asistencia}") String nombre) {
        return TopicBuilder.name(nombre + ".DLT").partitions(3).replicas(3).build();
    }
}