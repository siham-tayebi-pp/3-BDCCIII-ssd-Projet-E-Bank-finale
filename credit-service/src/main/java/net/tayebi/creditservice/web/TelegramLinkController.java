package net.tayebi.creditservice.web;

import lombok.RequiredArgsConstructor;
import net.tayebi.creditservice.entities.*;
import net.tayebi.creditservice.repositories.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/telegram")
@RequiredArgsConstructor
public class TelegramLinkController {
    private final TelegramLinkCodeRepository codes;
    private final TelegramLinkRepository links;
    private final SecureRandom random = new SecureRandom();

    public record LinkDTO(String code, Long chatId) {}

    // Appelé par ANGULAR (client connecté) : génère un code valable 10 minutes
    @PostMapping("/link-code")
    @PreAuthorize("hasAuthority('CLIENT')")
    public Map<String, Object> createCode(JwtAuthenticationToken auth) {
        String code = String.format("%06d", random.nextInt(1_000_000));
        codes.save(new TelegramLinkCode(code, auth.getToken().getSubject(),
                auth.getToken().getClaimAsString("preferred_username"),
                Instant.now().plusSeconds(600)));
        return Map.of("code", code, "expiresInSeconds", 600);
    }

    // Appelé par le BOT (rôle BOT) : valide le code et crée le lien chatId -> sub
    @PostMapping("/link")
    @PreAuthorize("hasAuthority('BOT')")
    public Map<String, String> link(@RequestBody LinkDTO dto) {
        TelegramLinkCode c = codes.findById(dto.code())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Code invalide"));
        if (c.getExpiresAt().isBefore(Instant.now())) {
            codes.delete(c);
            throw new ResponseStatusException(HttpStatus.GONE, "Code expiré");
        }
        links.save(new TelegramLink(dto.chatId(), c.getOwnerSub(), c.getOwnerName()));
        codes.delete(c);                       // usage unique
        return Map.of("ownerName", c.getOwnerName());
    }

    // Appelé par le BOT : retrouver l'identité liée à un chat
    @GetMapping("/links/{chatId}")
    @PreAuthorize("hasAuthority('BOT')")
    public TelegramLink find(@PathVariable Long chatId) {
        return links.findById(chatId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte non lié"));
    }
}