package net.tayebi.auditservice.web;

import lombok.RequiredArgsConstructor;
import net.tayebi.auditservice.entities.AuditEntry;
import net.tayebi.auditservice.repositories.AuditRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/audit")
@RequiredArgsConstructor
public class AuditController {
    private final AuditRepository repository;

    @GetMapping("/{reference}")
    @PreAuthorize("hasAuthority('ADVISOR')")
    public List<AuditEntry> history(@PathVariable String reference) {
        return repository.findByReferenceOrderByOccurredAtAsc(reference);
    }
}
