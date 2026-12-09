package ru.shim.FileConversionService.inbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface InboxRepository extends JpaRepository<InboxMessage, UUID> {


    @Modifying
    @Query(value = """
            INSERT INTO inbox_messages (event_id ,payload, status, received_at)
            VALUES (:eventID, CAST(:payload AS jsonb),'RECEIVED', now())
            ON CONFLICT (event_id) DO NOTHING
            """, nativeQuery = true)
    int insertIfAbsent(@Param("eventID") UUID eventID, @Param("payload") String payload);

    @Query(value = """
            WITH candidate AS (
                SELECT event_id
                FROM inbox_messages
                WHERE status = 'RECEIVED'
                   OR (status = 'PROCESSING' AND lease_until <= CURRENT_TIMESTAMP)
                ORDER BY received_at, event_id
                LIMIT 1
                FOR UPDATE SKIP LOCKED
            )
            UPDATE inbox_messages AS inbox
            SET status = 'PROCESSING',
                started_at = COALESCE(inbox.started_at, CURRENT_TIMESTAMP),
                lease_until = CURRENT_TIMESTAMP + make_interval(secs => :leaseSeconds)
            FROM candidate
            WHERE inbox.event_id = candidate.event_id
            RETURNING inbox.event_id, inbox.payload
            """, nativeQuery = true)
    List<ClaimedMessage> claimNext(@Param("leaseSeconds") long leaseSeconds);

    @Modifying
    @Query(value = """
            UPDATE inbox_messages
            SET status = 'COMPLETED',
                processed_at = CURRENT_TIMESTAMP,
                lease_until = NULL
            WHERE event_id = :eventId
            AND status = 'PROCESSING'
            """, nativeQuery = true)
    int markCompleted(@Param("eventId") UUID eventId);
}