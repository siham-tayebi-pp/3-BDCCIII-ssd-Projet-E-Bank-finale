package net.tayebi.creditservice.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TelegramLinkCode {
    @Id private String code;
    private String ownerSub;
    private String ownerName;
    private Instant expiresAt;
}