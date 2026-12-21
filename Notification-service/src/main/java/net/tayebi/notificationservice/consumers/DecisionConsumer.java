package net.tayebi.notificationservice.consumers;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.tayebi.notificationservice.entities.Notification;
import net.tayebi.notificationservice.events.CreditEvent;
import net.tayebi.notificationservice.repositories.NotificationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;

@Component
@RequiredArgsConstructor
@Slf4j
public class DecisionConsumer {
    private final NotificationRepository repository;
    private final ObjectMapper mapper;

    @KafkaListener(topics = "credit.request.decided")
    public void onDecision(String payload) {
        CreditEvent e = mapper.readValue(payload, CreditEvent.class);

        if (repository.existsByEventId(e.eventId())) {          // 1er filet
            log.info("Événement {} déjà traité, ignoré", e.eventId());
            return;
        }
        String verdict = "ACCEPTED".equals(e.status()) ? "acceptée" : "refusée";
        try {
            repository.save(Notification.builder()
                    .eventId(e.eventId()).ownerSub(e.ownerSub()).reference(e.reference())
                    .message("Votre demande " + e.reference() + " a été " + verdict
                            + ". Motif : " + e.decisionReason())
                    .createdAt(Instant.now()).build());
        } catch (DataIntegrityViolationException dup) {          // 2e filet (course entre 2 livraisons)
            log.info("Doublon bloqué par la contrainte unique : {}", e.eventId());
        }
    }
}
