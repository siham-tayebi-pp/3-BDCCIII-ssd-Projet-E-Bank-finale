package net.tayebi.ebankbot.mcp;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Component
public class CreditMcpGateway {
    private final List<McpSyncClient> clients;
    private final ObjectMapper mapper;

    public CreditMcpGateway(List<McpSyncClient> clients, ObjectMapper mapper) {
        this.clients = clients;
        this.mapper = mapper;
    }

    public JsonNode call(String tool, Map<String, Object> args) {
        for (McpSyncClient c : clients) {
            boolean has = c.listTools().tools().stream().anyMatch(t -> t.name().equals(tool));
            if (!has) continue;
            McpSchema.CallToolResult res = c.callTool(new McpSchema.CallToolRequest(tool, args));
            if (Boolean.TRUE.equals(res.isError())) throw new IllegalStateException("Erreur outil MCP " + tool);
            String text = ((McpSchema.TextContent) res.content().get(0)).text();
            return mapper.readTree(text);
        }
        throw new IllegalStateException("Service de crédit (MCP) non joignable");
    }

    public String submit(String sub, String name, double amount, int months) {
        return call("submitCreditRequest", Map.of(
                "customerSub", sub, "customerName", name,
                "amount", amount, "durationMonths", months)).get("reference").asString();
    }

    public JsonNode myRequests(String sub) {
        return call("getMyCreditRequests", Map.of("customerSub", sub));
    }
}