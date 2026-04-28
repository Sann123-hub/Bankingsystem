package com.banking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "accounts")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long accountNo;

    @DecimalMin(value = "0.0", message = "Balance cannot be negative")
    @Column(nullable = false)
    private Double balance = 0.0;

    // "SAVINGS" or "DEPOSIT"
    @Column(nullable = false)
    private String accountType = "SAVINGS";

    private Double interestRate = 0.0; // used when accountType = DEPOSIT

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
