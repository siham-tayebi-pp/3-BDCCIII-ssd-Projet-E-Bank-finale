package net.tayebi.creditservice.repositories;

import net.tayebi.creditservice.entities.CreditRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;

public interface CreditRequestRepository extends JpaRepository<CreditRequest, String> {
    List<CreditRequest> findByOwnerSubOrderByCreatedAtDesc(String ownerSub);
    List<CreditRequest> findByCreatedAtBetween(Instant from, Instant to);
}