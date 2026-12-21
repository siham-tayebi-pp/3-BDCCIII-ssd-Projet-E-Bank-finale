package net.tayebi.creditservice.entities;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TelegramLink {
    @Id private Long chatId;
    private String ownerSub;
    private String ownerName;
}