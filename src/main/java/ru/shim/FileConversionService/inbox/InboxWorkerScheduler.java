package ru.shim.FileConversionService.inbox;

import lombok.NonNull;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@EnableScheduling
@Component
public class InboxWorkerScheduler {

    private final InboxWorker worker;

    public InboxWorkerScheduler(@NonNull InboxWorker worker) {
        this.worker = worker;
    }

    @Scheduled(fixedDelayString = "${app.inbox.poll-delay:1s}")
    public void poll() {
        worker.processNext();
    }
}
