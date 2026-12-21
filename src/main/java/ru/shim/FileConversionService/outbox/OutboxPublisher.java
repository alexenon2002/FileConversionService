package ru.shim.FileConversionService.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.shim.FileConversionService.kafka.KafkaTopicsProperties;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final KafkaTopicsProperties topicsProperties;

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:1000}")
    public void publishPending() {
        for (OutboxEvent event : outboxRepository.findPendingBatch(50)) {
            try {
                kafkaTemplate.send(topicsProperties.getConverted(), event.getRequestEventId().toString(), event.getPayload())
                        .whenComplete((result, ex) -> {
                            if (ex == null) {
                                outboxRepository.markSent(event.getId());
                            }
                        });
            } catch (Exception e) {
                log.error("Не удалось отправить outbox event {}", event.getId(), e);
                break;
            }
        }
    }
}
