package com.bankplatform.accounts.repository;

import com.bankplatform.accounts.model.AccountType;
import com.bankplatform.accounts.model.AccountTypeEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountTypeRepository extends JpaRepository<AccountType, UUID> {
    Optional<AccountType> findByOperatorIdAndType(UUID operatorId, AccountTypeEnum type);
    List<AccountType> findByType(AccountTypeEnum type);
}
