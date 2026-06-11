package com.bankplatform.accounts.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BalanceHistoryResponse {
    private UUID id;
    private UUID accountId;
    private BigDecimal solde;
    private LocalDate date;
}
