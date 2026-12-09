package ru.shim.FileConversionService.inbox;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "inbox_messages")
@Getter
@Setter
public class InboxMessage {

    @Id
    @Column(name = "event_id")
    private UUID id;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String payload;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InboxStatus status;

    @Column(name = "lease_until")
    private OffsetDateTime leaseUntil;

    @Column(name = "started_at")
    private OffsetDateTime startedAt;

    @Column(name = "received_at", nullable = false)
    private OffsetDateTime receivedAt;

    @Column(name = "processed_at")
    private OffsetDateTime processedAt;

    protected InboxMessage() {
    }

}
