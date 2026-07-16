package org.example.idempotencyproject1.entities;

import jakarta.persistence.*;
import lombok.*;
import org.example.idempotencyproject1.enums.IdempotencyStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Idempotency {
    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    private long id;
    @Column(
            unique = true,
            nullable = false
    )
    private String idempotencyKey;
    @Column(
            nullable = false
    )
    private String requestHash;
    private IdempotencyStatus status;
    @Column(
            columnDefinition = "TEXT"
    )
    private String responseBody;
    @Column(
            nullable = false,
            updatable = false
    )
    @CreationTimestamp
    private LocalDateTime createdAt;
    @Column(
            nullable = false
    )
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    }