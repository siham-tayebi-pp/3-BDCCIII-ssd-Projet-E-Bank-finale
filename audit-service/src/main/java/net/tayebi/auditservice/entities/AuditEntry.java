package net.tayebi.auditservice.entities;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = "eventId"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String eventId;
    private String reference;
    private String type;          // CREDIT_REQUEST_CREATED / CREDIT_REQUEST_DECIDED
    private String status;
    private String channel;
    private double amount;
    private int durationMonths;
    private String decisionReason;
    private Instant occurredAt;
}
