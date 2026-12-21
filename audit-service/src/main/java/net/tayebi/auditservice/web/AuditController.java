package net.tayebi.auditservice.web;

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
