package org.example.idempotencyproject1.entities;

import jakarta.persistence.*;
import lombok.*;
import org.example.idempotencyproject1.enums.WalStatus;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "wal_entries"
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WalEntry {
    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    private Long id;
    private String idempotencyKey;
    private String operation;
    @Enumerated(EnumType.STRING)
    private WalStatus status;
    @Column(
            columnDefinition = "TEXT"
    )
    private String payload;
    @CreationTimestamp
    private LocalDateTime createdAt;
}