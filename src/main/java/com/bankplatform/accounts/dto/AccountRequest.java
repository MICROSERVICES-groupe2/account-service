package com.bankplatform.accounts.dto;

import com.bankplatform.accounts.model.AccountTypeEnum;
import com.bankplatform.accounts.model.Devise;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountRequest {

    @NotNull(message = "Le clientId est obligatoire")
    private UUID clientId;

    @NotNull(message = "Le type de compte est obligatoire")
    private AccountTypeEnum type;

    @NotNull(message = "Le solde initial est obligatoire")
    @PositiveOrZero(message = "Le solde initial doit être positif ou nul")
    private BigDecimal solde;

    @NotNull(message = "La devise est obligatoire")
    private Devise devise;

    @NotNull(message = "L'operatorId est obligatoire pour vérifier les plafonds")
    private UUID operatorId;
}
