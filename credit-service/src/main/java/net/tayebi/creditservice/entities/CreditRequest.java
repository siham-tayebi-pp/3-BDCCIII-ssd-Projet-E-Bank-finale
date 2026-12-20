package net.tayebi.creditservice.entities;


import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import lombok.*;
import net.tayebi.creditservice.model.Channel;
import net.tayebi.creditservice.model.CreditStatus;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditRequest {
    @Id
    private String reference;          // ex : CR-3F9A1C2B
    private String ownerSub;           // identité vérifiée (claim "sub" du JWT)
    private String ownerName;
    private double amount;
    private int durationMonths;
    @Enumerated(EnumType.STRING)
    private CreditStatus status;
    @Enumerated(EnumType.STRING)
    private Channel channel;
    private Instant createdAt;
    private Instant decidedAt;
    private String decisionReason;
    private String decidedBy;
}
