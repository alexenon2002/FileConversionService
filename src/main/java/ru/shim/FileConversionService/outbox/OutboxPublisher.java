package ru.shim.FileConversionService.outbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private static final String RESULT_TOPIC = "conversion-response";

    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:1000}")
    public void publishPending() {
        for (OutboxEvent event : outboxRepository.findPendingBatch(50)) {
            try {
                kafkaTemplate.send(RESULT_TOPIC, event.getRequestEventId().toString(), event.getPayload())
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
