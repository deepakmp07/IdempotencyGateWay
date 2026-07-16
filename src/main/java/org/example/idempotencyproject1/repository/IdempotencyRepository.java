package org.example.idempotencyproject1.repository;

import org.example.idempotencyproject1.entities.Idempotency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IdempotencyRepository extends JpaRepository<Idempotency, Long> {
    Optional<Idempotency> findByIdempotencyKey(String key);
}
