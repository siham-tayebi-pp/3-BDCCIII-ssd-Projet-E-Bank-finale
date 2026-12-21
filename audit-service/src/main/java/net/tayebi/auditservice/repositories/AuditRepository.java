package net.tayebi.auditservice.repositories;
public interface AuditRepository extends JpaRepository<AuditEntry, Long> {
    boolean existsByEventId(String eventId);
    List<AuditEntry> findByReferenceOrderByOccurredAtAsc(String reference);
}
