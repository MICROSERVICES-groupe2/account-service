package com.bankplatform.accounts.repository;

import com.bankplatform.accounts.model.Account;
import com.bankplatform.accounts.model.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {
    List<Account> findByClientId(UUID clientId);

    long countByClientIdAndStatut(UUID clientId, AccountStatus statut);
}
