package net.tayebi.creditservice.events;

import lombok.RequiredArgsConstructor;
import net.tayebi.creditservice.entities.CreditRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;   // Boot 4 = Jackson 3. (Boot 3 : com.fasterxml.jackson.databind.ObjectMapper)

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CreditEventPublisher {
    public static final String TOPIC_CREATED = "credit.request.created";
    public static final String TOPIC_DECIDED = "credit.request.decided";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper mapper;

    public void publishCreated(CreditRequest r) {
        send(TOPIC_CREATED, "CREDIT_REQUEST_CREATED", r);
    }

    public void publishDecided(CreditRequest r) {
        send(TOPIC_DECIDED, "CREDIT_REQUEST_DECIDED", r);
    }

    private void send(String topic, String type, CreditRequest r) {
        CreditEvent event = new CreditEvent(
                UUID.randomUUID().toString(), type, r.getReference(), r.getOwnerSub(),
                r.getAmount(), r.getDurationMonths(), r.getStatus().name(),
                r.getDecisionReason(), r.getChannel().name(), Instant.now());
        // clé Kafka = référence de la demande
        kafkaTemplate.send(topic, r.getReference(), mapper.writeValueAsString(event));
    }
}