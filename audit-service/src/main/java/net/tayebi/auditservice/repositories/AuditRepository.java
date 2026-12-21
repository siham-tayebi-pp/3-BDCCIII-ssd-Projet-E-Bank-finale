package net.tayebi.auditservice.repositories;

import net.tayebi.auditservice.entities.AuditEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditRepository extends JpaRepository<AuditEntry, Long> {
    boolean existsByEventId(String eventId);
    List<AuditEntry> findByReferenceOrderByOccurredAtAsc(String reference);
}
