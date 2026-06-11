package com.bankplatform.accounts.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BalanceUpdateRequest {

    @NotNull(message = "Le montant est obligatoire")
    @Positive(message = "Le montant de la transaction doit être strictement supérieur à zéro")
    private BigDecimal montant;

    @NotNull(message = "Le type de transaction (DEPOT ou RETRAIT) est obligatoire")
    private String type; // DEPOT, RETRAIT
}
