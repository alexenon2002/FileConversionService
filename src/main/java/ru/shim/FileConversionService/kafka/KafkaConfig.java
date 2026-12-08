package ru.shim.FileConversionService.kafka;


import org.springframework.beans.factory.annotation.Value;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic conversionRequestTopic(
            @Value("${app.kafka.topics.conversion-request}") String topic) {
        return TopicBuilder.name(topic).partitions(2).replicas(1).build();
    }

    @Bean
    public NewTopic conversionResponseTopic(
            @Value("${app.kafka.topics.conversion-response}") String topic) {
        return TopicBuilder.name(topic).partitions(2).replicas(1).build();
    }
}
