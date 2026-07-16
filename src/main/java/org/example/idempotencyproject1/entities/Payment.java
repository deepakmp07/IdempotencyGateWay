package org.example.idempotencyproject1.entities;

import jakarta.persistence.*;
import lombok.*;
import org.example.idempotencyproject1.enums.PaymentStatus;
@Entity
@Table(
        name = "payments"
)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Payment {
    @Id
    @GeneratedValue(
            strategy = GenerationType.IDENTITY
    )
    private long id;
    private long userId;
    private double amount;
    @Enumerated(EnumType.STRING)
    private PaymentStatus status;
}