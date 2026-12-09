package ru.shim.FileConversionService.inbox;

import com.fasterxml.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.shim.FileConversionService.conversion.ConversionCompletionService;
import ru.shim.FileConversionService.conversion.ConversionService;
import ru.shim.FileConversionService.converter.UnsupportedFileTypeException;
import ru.shim.FileConversionService.event.*;
import ru.shim.FileConversionService.storage.exception.PermanentStorageException;
import ru.shim.FileConversionService.storage.exception.StorageException;
import ru.shim.FileConversionService.storage.StorageLocation;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class InboxWorker {

    private static final String RESULT_BUCKET = "uploads";
    private static final Duration LEASE = Duration.ofMinutes(5);

    private final InboxRepository inboxRepository;
    private final ConversionService conversionService;
    private final JsonMapper jsonMapper;
    private final ConversionCompletionService conversionCompletionService;

    @Transactional
    public void processNext() {
        List<ClaimedMessage> claims = inboxRepository.claimNext(LEASE.toSeconds());
        if (claims.isEmpty()) {
            return;
        }
        ClaimedMessage claimed = claims.getFirst();
        log.info("Подтвержденное сообщение: eventId={}", claimed.getEventId());

        try {
            process(claimed);
        } catch (Exception e) {
            log.error("Временный сбой для {},повторная попытка будет предпринята после истечения lease expiry",
                    claimed.getEventId(), e);
        }
    }

    @Transactional
    public void process(ClaimedMessage claimed) throws Exception {
        RequestConversionEvent request;
        try {
            request = jsonMapper.readValue(claimed.getPayload(), RequestConversionEvent.class);
        } catch (Exception parseError) {
            log.error("Невозможно преобразовать payload для {}, пропускаем", claimed.getEventId(), parseError);
            complete(claimed, null, new ConversionError(ErrorCode.INVALID_PAYLOAD, parseError.getMessage()));
            return;
        }

        StorageLocation destination = new StorageLocation(
                RESULT_BUCKET,
                "results/" + claimed.getEventId() + ".pdf"
        );

        try {
            conversionService.convert(
                    new StorageLocation(request.source().bucket(), request.source().key()),
                    destination
            );
            complete(claimed, request, null);
        } catch (UnsupportedFileTypeException e) {
            complete(claimed, request,
                    new ConversionError(ErrorCode.UNSUPPORTED_FILE_TYPE, e.getMessage()));
        } catch (PermanentStorageException e) {
            log.warn("Постоянная ошибка для {}: {}. Ретраи не выполняются.",
                    claimed.getEventId(), e.getMessage());
            complete(claimed, request,
                    new ConversionError(ErrorCode.SOURCE_NOT_FOUND, e.getMessage()));
        } catch (StorageException e) {
            log.warn("Временный сбой при сохранении данных для {},повторная попытка будет предпринята после истечения lease expiry",
                    claimed.getEventId(), e);
            throw e;
        } catch (Exception e) {
            log.error("Не удалось выполнить преобразование для {}", claimed.getEventId(), e);
            complete(claimed, request, new ConversionError(ErrorCode.INTERNAL_ERROR, e.getMessage()));
        }
    }

    private void complete(@NotNull ClaimedMessage claimed,
                          RequestConversionEvent request,
                          ConversionError error) {
        conversionCompletionService.finish(claimed,
                new ResponseConversionEvent(
                        UUID.randomUUID(),
                        claimed.getEventId(),
                        request == null ? null : request.sagaId(),
                        error == null ? new StorageLocationDto(RESULT_BUCKET,
                                "results/" + claimed.getEventId() + ".pdf") : null,
                        error,
                        error == null ? ConversionStatus.SUCCESS : ConversionStatus.FAILED
                ));
    }
}