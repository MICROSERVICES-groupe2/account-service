package com.bankplatform.accounts.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "account_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountType {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotNull
    @Column(name = "operator_id", nullable = false)
    private UUID operatorId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private AccountTypeEnum type;

    @Column(name = "plafond_depot", precision = 18, scale = 2)
    private BigDecimal plafondDepot;

    @Column(name = "plafond_retrait", precision = 18, scale = 2)
    private BigDecimal plafondRetrait;

    @Column(name = "plafond_solde", precision = 18, scale = 2)
    private BigDecimal plafondSolde;

    @NotNull
    @Column(name = "frais_gestion", nullable = false, precision = 18, scale = 2)
    private BigDecimal fraisGestion;
}
