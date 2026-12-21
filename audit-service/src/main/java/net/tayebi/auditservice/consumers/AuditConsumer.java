package net.tayebi.auditservice.consumers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.tayebi.auditservice.entities.AuditEntry;
import net.tayebi.auditservice.events.CreditEvent;
import net.tayebi.auditservice.repositories.AuditRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditConsumer {
    private final AuditRepository repository;
    private final ObjectMapper mapper;

    @KafkaListener(topics = {"credit.request.created", "credit.request.decided"})
    public void on(String payload) {
        CreditEvent e = mapper.readValue(payload, CreditEvent.class);
        if (repository.existsByEventId(e.eventId())) {
            log.info("Événement {} déjà audité, ignoré", e.eventId());
            return;
        }
        try {
            repository.save(AuditEntry.builder()
                    .eventId(e.eventId()).reference(e.reference()).type(e.type()).status(e.status())
                    .channel(e.channel()).amount(e.amount()).durationMonths(e.durationMonths())
                    .decisionReason(e.decisionReason()).occurredAt(e.occurredAt()).build());
        } catch (DataIntegrityViolationException dup) {
            log.info("Doublon ignoré {}", e.eventId());
        }
    }
}
