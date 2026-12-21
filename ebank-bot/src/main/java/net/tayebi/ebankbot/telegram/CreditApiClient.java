package net.tayebi.ebankbot.telegram;

import net.tayebi.ebankbot.security.BotTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Component
public class CreditApiClient {
    private final RestClient rest;
    private final BotTokenProvider tokens;

    public CreditApiClient(@Value("${credit.base-url}") String baseUrl, BotTokenProvider tokens) {
        this.rest = RestClient.builder().baseUrl(baseUrl).build();
        this.tokens = tokens;
    }

    public record Link(Long chatId, String ownerSub, String ownerName) {}

    /** Renvoie null si le chat n'est pas lié. */
    public Link findLink(Long chatId) {
        try {
            return rest.get().uri("/telegram/links/{id}", chatId)
                    .header("Authorization", "Bearer " + tokens.getToken())
                    .retrieve().body(Link.class);
        } catch (HttpClientErrorException.NotFound e) {
            return null;
        }
    }

    /** Renvoie le nom du client, ou lève une exception si le code est invalide/expiré. */
    @SuppressWarnings("unchecked")
    public String link(String code, Long chatId) {
        Map<String, String> r = rest.post().uri("/telegram/link")
                .header("Authorization", "Bearer " + tokens.getToken())
                .body(Map.of("code", code, "chatId", chatId))
                .retrieve().body(Map.class);
        return r.get("ownerName");
    }
}