package net.tayebi.notificationservice.events;

import java.time.Instant;

public record CreditEvent(
        String eventId,          // UUID unique : sert à l'idempotence côté consommateurs
        String type,             // CREDIT_REQUEST_CREATED | CREDIT_REQUEST_DECIDED
        String reference,
        String ownerSub,
        double amount,
        int durationMonths,
        String status,
        String decisionReason,
        String channel,
        Instant occurredAt) {}
