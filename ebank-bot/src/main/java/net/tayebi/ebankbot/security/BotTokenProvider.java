package net.tayebi.ebankbot.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Map;

@Component
public class BotTokenProvider {
    @Value("${bot.keycloak.token-url}") private String tokenUrl;
    @Value("${bot.keycloak.client-id}") private String clientId;
    @Value("${bot.keycloak.client-secret}") private String clientSecret;

    private String token;
    private Instant expiresAt = Instant.EPOCH;

    @SuppressWarnings("unchecked")
    public synchronized String getToken() {
        if (Instant.now().isAfter(expiresAt.minusSeconds(20))) {
            var form = new LinkedMultiValueMap<String, String>();
            form.add("grant_type", "client_credentials");
            form.add("client_id", clientId);
            form.add("client_secret", clientSecret);
            Map<String, Object> r = RestClient.create().post().uri(tokenUrl)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form).retrieve().body(Map.class);
            token = (String) r.get("access_token");
            expiresAt = Instant.now().plusSeconds(((Number) r.get("expires_in")).longValue());
        }
        return token;
    }
}