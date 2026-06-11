package com.bankplatform.accounts.service;

import com.bankplatform.accounts.dto.BalanceHistoryResponse;
import com.bankplatform.accounts.model.*;
import com.bankplatform.accounts.repository.AccountRepository;
import com.bankplatform.accounts.repository.BalanceHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BalanceHistoryServiceTest {

    @Mock
    private BalanceHistoryRepository balanceHistoryRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private BalanceHistoryService balanceHistoryService;

    @Test
    void getBalanceHistoryByAccountId_Success() {
        UUID accountId = UUID.randomUUID();
        BalanceHistory history = BalanceHistory.builder()
                .id(UUID.randomUUID())
                .accountId(accountId)
                .solde(new BigDecimal("123.45"))
                .date(LocalDate.now())
                .build();

        when(balanceHistoryRepository.findByAccountIdOrderByDateAsc(accountId))
                .thenReturn(List.of(history));

        List<BalanceHistoryResponse> result = balanceHistoryService.getBalanceHistoryByAccountId(accountId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(new BigDecimal("123.45"), result.get(0).getSolde());
        verify(balanceHistoryRepository, times(1)).findByAccountIdOrderByDateAsc(accountId);
    }

    @Test
    void createSnapshotsForDate_CreatesNewSnapshot() {
        LocalDate date = LocalDate.now();
        UUID accountId = UUID.randomUUID();
        Account account = Account.builder()
                .id(accountId)
                .solde(new BigDecimal("5000.00"))
                .build();

        when(accountRepository.findAll()).thenReturn(List.of(account));
        when(balanceHistoryRepository.findByAccountIdAndDate(accountId, date)).thenReturn(Optional.empty());

        balanceHistoryService.createSnapshotsForDate(date);

        verify(balanceHistoryRepository, times(1)).save(any(BalanceHistory.class));
    }

    @Test
    void createSnapshotsForDate_AlreadyExists_DoesNotCreateDuplicate() {
        LocalDate date = LocalDate.now();
        UUID accountId = UUID.randomUUID();
        Account account = Account.builder()
                .id(accountId)
                .solde(new BigDecimal("5000.00"))
                .build();

        BalanceHistory existing = BalanceHistory.builder()
                .id(UUID.randomUUID())
                .accountId(accountId)
                .solde(new BigDecimal("5000.00"))
                .date(date)
                .build();

        when(accountRepository.findAll()).thenReturn(List.of(account));
        when(balanceHistoryRepository.findByAccountIdAndDate(accountId, date)).thenReturn(Optional.of(existing));

        balanceHistoryService.createSnapshotsForDate(date);

        verify(balanceHistoryRepository, never()).save(any(BalanceHistory.class));
    }
}
