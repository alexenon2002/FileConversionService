package ru.shim.FileConversionService.conversion;


import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.shim.FileConversionService.event.ResponseConversionEvent;
import ru.shim.FileConversionService.inbox.ClaimedMessage;
import ru.shim.FileConversionService.inbox.InboxRepository;
import ru.shim.FileConversionService.outbox.OutboxRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversionCompletionService {

    private final OutboxRepository outboxRepository;
    private final InboxRepository inboxRepository;
    private final ObjectMapper objectMapper;


    @Transactional
    public void finish(ClaimedMessage claimed, ResponseConversionEvent resultEvent) {
        String payloadJson;
        try {
            payloadJson = objectMapper.writeValueAsString(resultEvent);
        } catch (JacksonException e) {
            throw new IllegalStateException("Не удалось сериализовать событие ответа ", e);
        }

        outboxRepository.insertIfAbsent(resultEvent.resultEventId(), resultEvent.requestEventId(), payloadJson);
        log.info("Ответ сохранён в outbox: requestEventId={}, status={}",
                resultEvent.requestEventId(), resultEvent.status());


        if (inboxRepository.markCompleted(claimed.getEventId()) == 0) {
            throw new IllegalStateException("Не удалось завершить сообщение " + claimed.getEventId()
                    + ": lease expiry истекла");
        }
    }
}
