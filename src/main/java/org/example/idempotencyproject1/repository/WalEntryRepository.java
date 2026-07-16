package org.example.idempotencyproject1.repository;

import org.example.idempotencyproject1.entities.WalEntry;
import org.example.idempotencyproject1.enums.WalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WalEntryRepository extends JpaRepository<WalEntry, Long> {
    Optional<WalEntry> findByIdempotencyKey(String idempotencyKey);

    List<WalEntry> findByStatus(WalStatus status);
}
