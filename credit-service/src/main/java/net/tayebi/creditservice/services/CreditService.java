
package net.tayebi.creditservice.services;

import lombok.RequiredArgsConstructor;
import net.tayebi.creditservice.entities.CreditRequest;
import net.tayebi.creditservice.events.CreditEventPublisher;
import net.tayebi.creditservice.model.Channel;
import net.tayebi.creditservice.model.CreditStatus;
import net.tayebi.creditservice.repositories.CreditRequestRepository;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreditService {

    private final CreditRequestRepository repository;
    private final CreditEventPublisher publisher;

    public record Stats(
            long pending,
            long accepted,
            long refused,
            double avgDecisionSeconds
    ) {}

    // 1. Déposer une demande de crédit
    @McpTool(description = "Submit a new credit request")
    public CreditRequest submit(
            @McpToolParam(description = "Authenticated customer subject ID")
            String ownerSub,

            @McpToolParam(description = "Customer name")
            String ownerName,

            @McpToolParam(description = "Requested credit amount")
            double amount,

            @McpToolParam(description = "Credit duration in months")
            int durationMonths,

            @McpToolParam(description = "Request channel")
            Channel channel
    ) {

        if (amount <= 0)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Montant invalide"
            );

        if (durationMonths <= 0 || durationMonths > 360)
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Durée invalide (1 à 360 mois)"
            );

        CreditRequest request = CreditRequest.builder()
                .reference("CR-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase())
                .ownerSub(ownerSub)
                .ownerName(ownerName)
                .amount(amount)
                .durationMonths(durationMonths)
                .status(CreditStatus.PENDING)
                .channel(channel)
                .createdAt(Instant.now())
                .build();

        request = repository.save(request);
        publisher.publishCreated(request);

        return request;
    }

    // 2. Prendre une décision sur une demande
    @McpTool(description = "Accept or refuse a credit request")
    public CreditRequest decide(
            @McpToolParam(description = "Credit request reference")
            String reference,

            @McpToolParam(description = "True to accept, false to refuse")
            boolean accept,

            @McpToolParam(description = "Reason for the decision")
            String reason,

            @McpToolParam(description = "Advisor identifier")
            String advisor
    ) {

        if (reason == null || reason.isBlank())
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le motif est obligatoire"
            );

        CreditRequest r = repository.findById(reference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Demande introuvable"
                ));

        if (r.getStatus() != CreditStatus.PENDING)
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Demande déjà traitée : décision conservée"
            );

        r.setStatus(
                accept ? CreditStatus.ACCEPTED : CreditStatus.REFUSED
        );

        r.setDecisionReason(reason);
        r.setDecidedBy(advisor);
        r.setDecidedAt(Instant.now());

        r = repository.save(r);
        publisher.publishDecided(r);

        return r;
    }

    // 3. Consulter une demande
    @McpTool(description = "Find a credit request by reference and check its owner")
    public CreditRequest getFor(
            @McpToolParam(description = "Credit request reference")
            String reference,

            @McpToolParam(description = "Customer subject ID")
            String sub,

            @McpToolParam(description = "Whether the requester is an advisor")
            boolean advisor
    ) {

        CreditRequest r = repository.findById(reference)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Demande introuvable"
                ));

        if (!advisor && !r.getOwnerSub().equals(sub))
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cette demande ne vous appartient pas"
            );

        return r;
    }

    // 4. Consulter ses propres demandes
    @McpTool(description = "Get all credit requests belonging to a customer")
    public List<CreditRequest> mine(
            @McpToolParam(description = "Customer subject ID")
            String sub
    ) {
        return repository.findByOwnerSubOrderByCreatedAtDesc(sub);
    }

    // 5. Consulter toutes les demandes
    @McpTool(description = "Get all credit requests")
    public List<CreditRequest> all() {
        return repository.findAll();
    }

    // 6. Consulter les statistiques
    @McpTool(description = "Get credit request statistics between two dates")
    public Stats stats(
            @McpToolParam(description = "Start date and time")
            Instant from,

            @McpToolParam(description = "End date and time")
            Instant to
    ) {

        List<CreditRequest> list =
                repository.findByCreatedAtBetween(from, to);

        long pending = list.stream()
                .filter(r -> r.getStatus() == CreditStatus.PENDING)
                .count();

        long accepted = list.stream()
                .filter(r -> r.getStatus() == CreditStatus.ACCEPTED)
                .count();

        long refused = list.stream()
                .filter(r -> r.getStatus() == CreditStatus.REFUSED)
                .count();

        double avg = list.stream()
                .filter(r -> r.getDecidedAt() != null)
                .mapToLong(r -> Duration.between(
                        r.getCreatedAt(),
                        r.getDecidedAt()
                ).toSeconds())
                .average()
                .orElse(0);

        return new Stats(pending, accepted, refused, avg);
    }
}
