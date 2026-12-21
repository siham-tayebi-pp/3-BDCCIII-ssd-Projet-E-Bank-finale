package net.tayebi.creditservice.mcp;

import lombok.RequiredArgsConstructor;
import net.tayebi.creditservice.entities.CreditRequest;
import net.tayebi.creditservice.model.Channel;
import net.tayebi.creditservice.services.CreditService;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CreditMcpTools {
    private final CreditService service;

    @McpTool(description = "Soumet une demande de crédit pour un client vérifié. À n'appeler qu'après confirmation explicite du client.")
    public CreditRequest submitCreditRequest(
            @McpToolParam(description = "Identifiant vérifié du client (sub Keycloak)") String customerSub,
            @McpToolParam(description = "Nom du client") String customerName,
            @McpToolParam(description = "Montant du crédit") double amount,
            @McpToolParam(description = "Durée en mois") int durationMonths) {
        return service.submit(customerSub, customerName, amount, durationMonths, Channel.TELEGRAM);
    }

    // Pour l'extension « Suivi via Telegram »
    @McpTool(description = "Liste les demandes de crédit d'un client vérifié")
    public List<CreditRequest> getMyCreditRequests(
            @McpToolParam(description = "Identifiant vérifié du client (sub Keycloak)") String customerSub) {
        return service.mine(customerSub);
    }
}