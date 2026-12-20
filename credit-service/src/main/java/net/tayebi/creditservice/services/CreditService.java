package net.tayebi.creditservice.services;

import lombok.RequiredArgsConstructor;
import net.tayebi.creditservice.entities.CreditRequest;
import net.tayebi.creditservice.events.CreditEventPublisher;
import net.tayebi.creditservice.model.Channel;
import net.tayebi.creditservice.model.CreditStatus;
import net.tayebi.creditservice.repositories.CreditRequestRepository;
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

    public record Stats(long pending, long accepted, long refused, double avgDecisionSeconds) {}

    public CreditRequest submit(String ownerSub, String ownerName, double amount,
                                int durationMonths, Channel channel) {
        if (amount <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Montant invalide");
        if (durationMonths <= 0 || durationMonths > 360)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Durée invalide (1 à 360 mois)");

        CreditRequest request = CreditRequest.builder()
                .reference("CR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .ownerSub(ownerSub).ownerName(ownerName)
                .amount(amount).durationMonths(durationMonths)
                .status(CreditStatus.PENDING).channel(channel)
                .createdAt(Instant.now())
                .build();
        request = repository.save(request);       // 1) base
        publisher.publishCreated(request);        // 2) puis Kafka
        return request;
    }

    public CreditRequest decide(String reference, boolean accept, String reason, String advisor) {
        if (reason == null || reason.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le motif est obligatoire");
        CreditRequest r = repository.findById(reference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
        if (r.getStatus() != CreditStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Demande déjà traitée : décision conservée");
        r.setStatus(accept ? CreditStatus.ACCEPTED : CreditStatus.REFUSED);
        r.setDecisionReason(reason);
        r.setDecidedBy(advisor);
        r.setDecidedAt(Instant.now());
        r = repository.save(r);
        publisher.publishDecided(r);
        return r;
    }

    public CreditRequest getFor(String reference, String sub, boolean advisor) {
        CreditRequest r = repository.findById(reference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable"));
        if (!advisor && !r.getOwnerSub().equals(sub))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cette demande ne vous appartient pas");
        return r;
    }

    public List<CreditRequest> mine(String sub) {
        return repository.findByOwnerSubOrderByCreatedAtDesc(sub);
    }

    public List<CreditRequest> all() {
        return repository.findAll();
    }

    public Stats stats(Instant from, Instant to) {
        List<CreditRequest> list = repository.findByCreatedAtBetween(from, to);
        long pending = list.stream().filter(r -> r.getStatus() == CreditStatus.PENDING).count();
        long accepted = list.stream().filter(r -> r.getStatus() == CreditStatus.ACCEPTED).count();
        long refused = list.stream().filter(r -> r.getStatus() == CreditStatus.REFUSED).count();
        double avg = list.stream().filter(r -> r.getDecidedAt() != null)
                .mapToLong(r -> Duration.between(r.getCreatedAt(), r.getDecidedAt()).toSeconds())
                .average().orElse(0);
        return new Stats(pending, accepted, refused, avg);
    }
}