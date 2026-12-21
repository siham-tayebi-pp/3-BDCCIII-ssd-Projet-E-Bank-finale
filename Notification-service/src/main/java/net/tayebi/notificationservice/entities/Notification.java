package net.tayebi.notificationservice.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = "eventId"))   // <-- idempotence garantie par la base
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String eventId;
    private String ownerSub;
    private String reference;
    private String message;
    private Instant createdAt;
}