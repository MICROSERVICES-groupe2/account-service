package com.bankplatform.accounts.controller;

import com.bankplatform.accounts.client.ClientServiceClient;
import com.bankplatform.accounts.dto.AccountRequest;
import com.bankplatform.accounts.dto.BalanceUpdateRequest;
import com.bankplatform.accounts.model.Account;
import com.bankplatform.accounts.model.AccountStatus;
import com.bankplatform.accounts.model.AccountType;
import com.bankplatform.accounts.model.AccountTypeEnum;
import com.bankplatform.accounts.model.Devise;
import com.bankplatform.accounts.repository.AccountRepository;
import com.bankplatform.accounts.repository.AccountTypeRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AccountControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AccountTypeRepository accountTypeRepository;

    @MockBean
    private ClientServiceClient clientServiceClient;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID clientId;
    private UUID operatorId;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();
        accountTypeRepository.deleteAll();

        clientId = UUID.randomUUID();
        operatorId = UUID.randomUUID();

        // Insérer une configuration de limite par défaut
        AccountType limitConfig = AccountType.builder()
                .operatorId(operatorId)
                .type(AccountTypeEnum.EPARGNE)
                .plafondDepot(new BigDecimal("10000.00"))
                .plafondRetrait(new BigDecimal("5000.00"))
                .plafondSolde(new BigDecimal("50000.00"))
                .fraisGestion(new BigDecimal("5.00"))
                .build();
        accountTypeRepository.save(limitConfig);
    }

    @Test
    void testCreateAccount_Success() throws Exception {
        when(clientServiceClient.verifyClientExists(clientId)).thenReturn(true);

        AccountRequest request = AccountRequest.builder()
                .clientId(clientId)
                .type(AccountTypeEnum.EPARGNE)
                .solde(new BigDecimal("500.00"))
                .devise(Devise.XAF)
                .operatorId(operatorId)
                .build();

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.clientId").value(clientId.toString()))
                .andExpect(jsonPath("$.solde").value(500.0))
                .andExpect(jsonPath("$.statut").value("ACTIVE"));
    }

    @Test
    void testGetAccount_NotFound() throws Exception {
        UUID randomId = UUID.randomUUID();
        mockMvc.perform(get("/api/accounts/" + randomId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Compte introuvable pour l'ID : " + randomId));
    }

    @Test
    void testUpdateBalance_Success() throws Exception {
        Account account = Account.builder()
                .clientId(clientId)
                .type(AccountTypeEnum.EPARGNE)
                .solde(new BigDecimal("1000.00"))
                .devise(Devise.XAF)
                .statut(AccountStatus.ACTIVE)
                .build();
        Account saved = accountRepository.save(account);

        BalanceUpdateRequest request = BalanceUpdateRequest.builder()
                .montant(new BigDecimal("2000.00"))
                .type("DEPOT")
                .build();

        mockMvc.perform(put("/api/accounts/" + saved.getId() + "/balance")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solde").value(3000.0));
    }
}
