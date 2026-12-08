package ru.shim.FileConversionService.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public interface OutboxRepository extends JpaRepository<OutboxEvent, UUID> {

    @Modifying
    @Query(value = """
            INSERT INTO outbox_events (id, request_event_id,payload, status, created_at)
            VALUES (:id, :requestEventId, CAST(:payload AS jsonb),'PENDING', now())
            ON CONFLICT (request_event_id) DO NOTHING
            """, nativeQuery = true)
    void insertIfAbsent(@Param("id") UUID id,
                        @Param("requestEventId") UUID requestEventID,
                        @Param("payload") String payload);

    @Query(value = """
                SELECT * FROM outbox_events
                WHERE status = 'PENDING'
                ORDER BY created_at
                LIMIT :limit
                FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<OutboxEvent> findPendingBatch(@Param("limit") int limit);


    @Modifying
    @Transactional
    @Query(value = """
            UPDATE outbox_events
            SET status = 'SENT',
                sent_at = CURRENT_TIMESTAMP
            WHERE id = :id
            """, nativeQuery = true)
    void markSent(@Param("id") UUID id);

}
