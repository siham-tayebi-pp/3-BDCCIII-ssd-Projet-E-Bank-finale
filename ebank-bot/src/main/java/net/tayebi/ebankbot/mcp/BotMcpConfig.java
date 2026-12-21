package net.tayebi.ebankbot.mcp;

import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;
import io.modelcontextprotocol.common.McpTransportContext;
import net.tayebi.ebankbot.security.BotTokenProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.Set;

@Configuration
public class BotMcpConfig {

    // 1) Ajoute "Authorization: Bearer <token du bot>" à chaque appel MCP
    @Bean
    McpSyncHttpClientRequestCustomizer botAuthCustomizer(BotTokenProvider tokens) {
        return (HttpRequest.Builder builder, String method, URI endpoint, String body, McpTransportContext ctx) -> {
            if (endpoint.getPort() == 8058) {   // uniquement credit-service
                builder.header("Authorization", "Bearer " + tokens.getToken());
            }
        };
    }

    // 2) Outils invisibles pour le LLM (appelés uniquement par le code Java du bot)
    public static final Set<String> HIDDEN_FROM_LLM = Set.of("submitCreditRequest", "getMyCreditRequests");
    @Bean
    org.springframework.ai.mcp.McpToolFilter hideCreditTools() {
        return (connectionInfo, tool) -> !BotMcpConfig.HIDDEN_FROM_LLM.contains(tool.name());
    }
}