package com.bankplatform.accounts.service;

import com.bankplatform.accounts.client.ClientServiceClient;
import com.bankplatform.accounts.dto.AccountRequest;
import com.bankplatform.accounts.dto.AccountResponse;
import com.bankplatform.accounts.dto.BalanceUpdateRequest;
import com.bankplatform.accounts.exception.BusinessException;
import com.bankplatform.accounts.exception.ResourceNotFoundException;
import com.bankplatform.accounts.model.*;
import com.bankplatform.accounts.repository.AccountRepository;
import com.bankplatform.accounts.repository.AccountTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountTypeRepository accountTypeRepository;

    @Mock
    private ClientServiceClient clientServiceClient;

    @InjectMocks
    private AccountService accountService;

    private UUID clientId;
    private UUID operatorId;
    private AccountType limitConfig;

    @BeforeEach
    void setUp() {
        clientId = UUID.randomUUID();
        operatorId = UUID.randomUUID();

        limitConfig = AccountType.builder()
                .id(UUID.randomUUID())
                .operatorId(operatorId)
                .type(AccountTypeEnum.EPARGNE)
                .plafondDepot(new BigDecimal("10000.00"))
                .plafondRetrait(new BigDecimal("5000.00"))
                .plafondSolde(new BigDecimal("50000.00"))
                .fraisGestion(new BigDecimal("10.00"))
                .build();
    }

    @Test
    void createAccount_Success() {
        AccountRequest request = AccountRequest.builder()
                .clientId(clientId)
                .type(AccountTypeEnum.EPARGNE)
                .solde(new BigDecimal("1000.00"))
                .devise(Devise.EUR)
                .operatorId(operatorId)
                .build();

        Account mockAccount = Account.builder()
                .id(UUID.randomUUID())
                .clientId(clientId)
                .type(AccountTypeEnum.EPARGNE)
                .solde(new BigDecimal("1000.00"))
                .devise(Devise.EUR)
                .statut(AccountStatus.ACTIVE)
                .build();

        when(clientServiceClient.verifyClientExists(clientId)).thenReturn(true);
        when(accountTypeRepository.findByOperatorIdAndType(operatorId, AccountTypeEnum.EPARGNE))
                .thenReturn(Optional.of(limitConfig));
        when(accountRepository.save(any(Account.class))).thenReturn(mockAccount);

        AccountResponse response = accountService.createAccount(request);

        assertNotNull(response);
        assertEquals(mockAccount.getId(), response.getId());
        assertEquals(AccountStatus.ACTIVE, response.getStatut());
        verify(clientServiceClient, times(1)).verifyClientExists(clientId);
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void createAccount_ExceedsBalanceCeiling_ThrowsException() {
        AccountRequest request = AccountRequest.builder()
                .clientId(clientId)
                .type(AccountTypeEnum.EPARGNE)
                .solde(new BigDecimal("60000.00")) // Plafond à 50000.00
                .devise(Devise.EUR)
                .operatorId(operatorId)
                .build();

        when(clientServiceClient.verifyClientExists(clientId)).thenReturn(true);
        when(accountTypeRepository.findByOperatorIdAndType(operatorId, AccountTypeEnum.EPARGNE))
                .thenReturn(Optional.of(limitConfig));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                accountService.createAccount(request)
        );

        assertTrue(exception.getMessage().contains("Le solde initial dépasse le plafond"));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void updateBalance_Depot_Success() {
        UUID accountId = UUID.randomUUID();
        Account account = Account.builder()
                .id(accountId)
                .clientId(clientId)
                .type(AccountTypeEnum.EPARGNE)
                .solde(new BigDecimal("1000.00"))
                .devise(Devise.EUR)
                .statut(AccountStatus.ACTIVE)
                .build();

        BalanceUpdateRequest request = BalanceUpdateRequest.builder()
                .montant(new BigDecimal("5000.00"))
                .type("DEPOT")
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountTypeRepository.findByType(AccountTypeEnum.EPARGNE)).thenReturn(List.of(limitConfig));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AccountResponse response = accountService.updateBalance(accountId, request);

        assertEquals(new BigDecimal("6000.00"), response.getSolde());
    }

    @Test
    void updateBalance_Depot_ExceedsCeiling_ThrowsException() {
        UUID accountId = UUID.randomUUID();
        Account account = Account.builder()
                .id(accountId)
                .clientId(clientId)
                .type(AccountTypeEnum.EPARGNE)
                .solde(new BigDecimal("1000.00"))
                .devise(Devise.EUR)
                .statut(AccountStatus.ACTIVE)
                .build();

        BalanceUpdateRequest request = BalanceUpdateRequest.builder()
                .montant(new BigDecimal("15000.00")) // Plafond dépôt à 10000.00
                .type("DEPOT")
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountTypeRepository.findByType(AccountTypeEnum.EPARGNE)).thenReturn(List.of(limitConfig));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                accountService.updateBalance(accountId, request)
        );

        assertTrue(exception.getMessage().contains("dépasse le plafond autorisé"));
    }

    @Test
    void updateBalance_Retrait_InsufficientBalance_ThrowsException() {
        UUID accountId = UUID.randomUUID();
        Account account = Account.builder()
                .id(accountId)
                .clientId(clientId)
                .type(AccountTypeEnum.EPARGNE)
                .solde(new BigDecimal("1000.00"))
                .devise(Devise.EUR)
                .statut(AccountStatus.ACTIVE)
                .build();

        BalanceUpdateRequest request = BalanceUpdateRequest.builder()
                .montant(new BigDecimal("2000.00")) // Solde de 1000
                .type("RETRAIT")
                .build();

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountTypeRepository.findByType(AccountTypeEnum.EPARGNE)).thenReturn(List.of(limitConfig));

        BusinessException exception = assertThrows(BusinessException.class, () ->
                accountService.updateBalance(accountId, request)
        );

        assertEquals("Solde insuffisant pour effectuer le retrait", exception.getMessage());
    }
}
