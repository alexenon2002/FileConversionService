package ru.shim.FileConversionService.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.config.ContainerCustomizer;
import org.springframework.kafka.listener.ConcurrentMessageListenerContainer;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic toConvertTopic(KafkaTopicsProperties topicsProperties) {
        return TopicBuilder.name(topicsProperties.toConvert()).partitions(2).replicas(1).build();
    }

    @Bean
    public NewTopic convertedTopic(KafkaTopicsProperties topicsProperties) {
        return TopicBuilder.name(topicsProperties.converted()).partitions(2).replicas(1).build();
    }

    @Bean
    public NewTopic toConvertDltTopic(KafkaTopicsProperties topicsProperties) {
        return TopicBuilder.name(topicsProperties.toConvertDlq()).partitions(2).replicas(1).build();
    }

    @Bean
    public NewTopic convertedDltTopic(KafkaTopicsProperties topicsProperties) {
        return TopicBuilder.name(topicsProperties.convertedDlq()).partitions(2).replicas(1).build();
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafkaTemplate,
                                                 KafkaTopicsProperties topicsProperties) {
        DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, ex) -> new TopicPartition(
                        record.topic().equals(topicsProperties.toConvert())
                                ? topicsProperties.toConvertDlq()
                                : topicsProperties.convertedDlq(),
                        record.partition()));

        return new DefaultErrorHandler(recoverer, new FixedBackOff(1000L, 2));
    }

    @Bean
    public ContainerCustomizer<String, String, ConcurrentMessageListenerContainer<String, String>>
    containerCustomizer(DefaultErrorHandler kafkaErrorHandler) {
        return container -> container.setCommonErrorHandler(kafkaErrorHandler);
    }
}
