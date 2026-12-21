package net.tayebi.creditservice.web;

import lombok.RequiredArgsConstructor;
import net.tayebi.creditservice.entities.CreditRequest;
import net.tayebi.creditservice.model.Channel;
import net.tayebi.creditservice.services.CreditService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequestMapping("/credit-requests")
@RequiredArgsConstructor
public class CreditController {
    private final CreditService service;

    public record CreateCreditDTO(double amount, int durationMonths) {}
    public record DecisionDTO(boolean accepted, String reason) {}

    @PostMapping
    @PreAuthorize("hasAuthority('CLIENT')")
    public CreditRequest create(@RequestBody CreateCreditDTO dto, JwtAuthenticationToken auth) {
        Jwt jwt = auth.getToken();
        // identité = celle du TOKEN, jamais celle du corps de la requête
        return service.submit(jwt.getSubject(), jwt.getClaimAsString("preferred_username"),
                dto.amount(), dto.durationMonths(), Channel.ANGULAR);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAuthority('CLIENT')")
    public List<CreditRequest> mine(JwtAuthenticationToken auth) {
        return service.mine(auth.getToken().getSubject());
    }

    @GetMapping("/{reference}")
    public CreditRequest one(@PathVariable String reference, JwtAuthenticationToken auth) {
        boolean advisor = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ADVISOR"));
        return service.getFor(reference, auth.getToken().getSubject(), advisor);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADVISOR')")
    public List<CreditRequest> all() {
        return service.all();
    }

    @PutMapping("/{reference}/decision")
    @PreAuthorize("hasAuthority('ADVISOR')")
    public CreditRequest decide(@PathVariable String reference, @RequestBody DecisionDTO dto,
                                JwtAuthenticationToken auth) {
        return service.decide(reference, dto.accepted(), dto.reason(),
                auth.getToken().getClaimAsString("preferred_username"));
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAuthority('ADVISOR')")
    public CreditService.Stats stats(@RequestParam(required = false) Instant from,
                                     @RequestParam(required = false) Instant to) {
        return service.stats(from != null ? from : Instant.EPOCH,
                to != null ? to : Instant.now().plus(1, ChronoUnit.DAYS));
    }
}