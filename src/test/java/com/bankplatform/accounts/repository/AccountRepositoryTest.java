package com.bankplatform.accounts.repository;

import com.bankplatform.accounts.model.Account;
import com.bankplatform.accounts.model.AccountStatus;
import com.bankplatform.accounts.model.AccountTypeEnum;
import com.bankplatform.accounts.model.Devise;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class AccountRepositoryTest {

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void saveAndFindAccounts() {
        UUID clientId = UUID.randomUUID();

        Account account1 = Account.builder()
                .clientId(clientId)
                .type(AccountTypeEnum.EPARGNE)
                .solde(new BigDecimal("1000.00"))
                .devise(Devise.EUR)
                .statut(AccountStatus.ACTIVE)
                .build();

        Account account2 = Account.builder()
                .clientId(clientId)
                .type(AccountTypeEnum.COURANT)
                .solde(new BigDecimal("250.00"))
                .devise(Devise.EUR)
                .statut(AccountStatus.ACTIVE)
                .build();

        accountRepository.save(account1);
        accountRepository.save(account2);

        List<Account> accounts = accountRepository.findByClientId(clientId);

        assertNotNull(accounts);
        assertEquals(2, accounts.size());
        assertTrue(accounts.stream().anyMatch(a -> a.getType() == AccountTypeEnum.EPARGNE));
        assertTrue(accounts.stream().anyMatch(a -> a.getType() == AccountTypeEnum.COURANT));
    }
}
