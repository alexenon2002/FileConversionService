package ru.shim.FileConversionService.inbox;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.shim.FileConversionService.event.RequestConversionEvent;
import ru.shim.FileConversionService.kafka.KafkaTopicsProperties;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;


@Slf4j
@Component
@RequiredArgsConstructor
public class InboxConsumer {

    private final InboxRepository inboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final KafkaTopicsProperties topicsProperties;

    @KafkaListener(topics = "${app.kafka.topics.to-convert}")
    @Transactional
    public void onMessage(String message) {
        RequestConversionEvent event;
        try {
            event = objectMapper.readValue(message, RequestConversionEvent.class);
        } catch (JacksonException e) {
            log.error("Битое сообщение ушло в DLT: {}", message, e);
            kafkaTemplate.send(topicsProperties.toConvertDlq(), message);
            return;
        }

        if (event == null || event.eventId() == null) {
            log.error("Сообщение без eventId ушло в DLT: {}", message);
            kafkaTemplate.send(topicsProperties.toConvertDlq(), message);
            return;
        }

        String payload = objectMapper.writeValueAsString(event);
        int inserted = inboxRepository.insertIfAbsent(event.eventId(), payload);
        log.info(inserted == 1 ? "Сообщение inbox сохранено: eventId={}"
                : "Повторная доставка сообщения проигнорирована: eventId={}", event.eventId());
    }

    private void sendToDlt(String message) {
        kafkaTemplate.send(topicsProperties.toConvertDlq(), message)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Не удалось отправить сообщение в DLT {}: {}",
                                topicsProperties.toConvertDlq(), message, ex);
                    }
                });
    }
}

