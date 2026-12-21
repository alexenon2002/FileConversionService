package ru.shim.FileConversionService.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic toConvertTopic(
            @Value("${app.kafka.topics.to-convert}") String topic) {
        return TopicBuilder.name(topic).partitions(2).replicas(1).build();
    }

    @Bean
    public NewTopic convertedTopic(
            @Value("${app.kafka.topics.converted}") String topic) {
        return TopicBuilder.name(topic).partitions(2).replicas(1).build();
    }

    @Bean
    public NewTopic toConvertDltTopic(
            @Value("${app.kafka.topics.to-convert}") String topic) {
        return TopicBuilder.name(topic + ".DLT").partitions(2).replicas(1).build();
    }

    @Bean
    public NewTopic convertedDltTopic(
            @Value("${app.kafka.topics.converted}") String topic) {
        return TopicBuilder.name(topic + ".DLT").partitions(2).replicas(1).build();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, ex) -> new TopicPartition(record.topic() + ".DLT", record.partition()));

        return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2));
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory(
            ConsumerFactory<String, String> consumerFactory,
            DefaultErrorHandler kafkaErrorHandler) {

        ConcurrentKafkaListenerContainerFactory<String, String> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setCommonErrorHandler(kafkaErrorHandler);
        return factory;
    }
}
