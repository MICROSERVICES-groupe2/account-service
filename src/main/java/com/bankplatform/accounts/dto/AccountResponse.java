package com.bankplatform.accounts.dto;

import com.bankplatform.accounts.model.AccountStatus;
import com.bankplatform.accounts.model.AccountTypeEnum;
import com.bankplatform.accounts.model.Devise;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountResponse {
    private UUID id;
    private UUID clientId;
    private AccountTypeEnum type;
    private BigDecimal solde;
    private Devise devise;
    private AccountStatus statut;
    private LocalDateTime dateCreation;
    private LocalDateTime dateCloture;
}
