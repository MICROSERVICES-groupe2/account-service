package com.bankplatform.accounts.service;

import com.bankplatform.accounts.client.ClientServiceClient;
import com.bankplatform.accounts.dto.AccountRequest;
import com.bankplatform.accounts.dto.AccountResponse;
import com.bankplatform.accounts.dto.BalanceUpdateRequest;
import com.bankplatform.accounts.exception.BusinessException;
import com.bankplatform.accounts.exception.ResourceNotFoundException;
import com.bankplatform.accounts.model.Account;
import com.bankplatform.accounts.model.AccountStatus;
import com.bankplatform.accounts.model.AccountType;
import com.bankplatform.accounts.model.AccountTypeEnum;
import com.bankplatform.accounts.repository.AccountRepository;
import com.bankplatform.accounts.repository.AccountTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountTypeRepository accountTypeRepository;
    private final ClientServiceClient clientServiceClient;

    @Transactional
    public AccountResponse createAccount(AccountRequest request) {
        log.info("Création d'un compte de type {} pour le client {}", request.getType(), request.getClientId());

        // 1. Vérifier l'existence du client via client-service
        clientServiceClient.verifyClientExists(request.getClientId());

        // 2. Récupérer les règles de limites pour le type de compte et l'opérateur
        AccountType limitConfig = accountTypeRepository
                .findByOperatorIdAndType(request.getOperatorId(), request.getType())
                .orElseThrow(() -> new BusinessException("Configuration introuvable pour cet opérateur et ce type de compte"));

        // 3. Valider le solde initial par rapport au plafond de solde
        if (limitConfig.getPlafondSolde() != null && request.getSolde().compareTo(limitConfig.getPlafondSolde()) > 0) {
            throw new BusinessException("Le solde initial dépasse le plafond autorisé de " + limitConfig.getPlafondSolde() + " " + request.getDevise());
        }

        // 4. Créer et enregistrer le compte
        Account account = Account.builder()
                .clientId(request.getClientId())
                .type(request.getType())
                .solde(request.getSolde())
                .devise(request.getDevise())
                .statut(AccountStatus.ACTIVE)
                .build();

        Account savedAccount = accountRepository.save(account);
        log.info("Compte créé avec succès. ID : {}", savedAccount.getId());
        return mapToResponse(savedAccount);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountById(UUID id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable pour l'ID : " + id));
        return mapToResponse(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByClientId(UUID clientId) {
        return accountRepository.findByClientId(clientId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long countActiveAccountsByClientId(UUID clientId) {
        return accountRepository.countByClientIdAndStatut(clientId, AccountStatus.ACTIVE);
    }

    @Transactional
    public AccountResponse suspendAccount(UUID id) {
        log.info("Suspension du compte {}", id);
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable pour l'ID : " + id));

        if (account.getStatut() == AccountStatus.CLOSED) {
            throw new BusinessException("Impossible de suspendre un compte déjà clôturé");
        }

        account.setStatut(AccountStatus.SUSPENDED);
        return mapToResponse(accountRepository.save(account));
    }

    @Transactional
    public AccountResponse activateAccount(UUID id) {
        log.info("Activation du compte {}", id);
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable pour l'ID : " + id));

        if (account.getStatut() == AccountStatus.CLOSED) {
            throw new BusinessException("Impossible d'activer un compte clôturé");
        }

        account.setStatut(AccountStatus.ACTIVE);
        return mapToResponse(accountRepository.save(account));
    }

    @Transactional
    public AccountResponse closeAccount(UUID id) {
        log.info("Clôture du compte {}", id);
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable pour l'ID : " + id));

        if (account.getStatut() == AccountStatus.CLOSED) {
            throw new BusinessException("Le compte est déjà clôturé");
        }

        account.setStatut(AccountStatus.CLOSED);
        account.setDateCloture(LocalDateTime.now());
        return mapToResponse(accountRepository.save(account));
    }

    @Transactional
    public AccountResponse updateBalance(UUID id, BalanceUpdateRequest request) {
        log.info("Mise à jour du solde pour le compte {}. Action: {}, Montant: {}", id, request.getType(), request.getMontant());
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Compte introuvable pour l'ID : " + id));

        if (account.getStatut() != AccountStatus.ACTIVE) {
            throw new BusinessException("Opération impossible. Le statut du compte est : " + account.getStatut());
        }

        // Récupérer la configuration des limites
        List<AccountType> configs = accountTypeRepository.findByType(account.getType());
        AccountType limitConfig = configs.isEmpty() ? null : configs.get(0);

        BigDecimal montant = request.getMontant();
        BigDecimal nouveauSolde;

        if ("DEPOT".equalsIgnoreCase(request.getType())) {
            // Validation plafond dépôt
            if (limitConfig != null && limitConfig.getPlafondDepot() != null && montant.compareTo(limitConfig.getPlafondDepot()) > 0) {
                throw new BusinessException("Le montant du dépôt dépasse le plafond autorisé de : " + limitConfig.getPlafondDepot());
            }

            nouveauSolde = account.getSolde().add(montant);

            // Validation plafond solde
            if (limitConfig != null && limitConfig.getPlafondSolde() != null && nouveauSolde.compareTo(limitConfig.getPlafondSolde()) > 0) {
                throw new BusinessException("L'opération ferait dépasser le plafond de solde autorisé de : " + limitConfig.getPlafondSolde());
            }

        } else if ("RETRAIT".equalsIgnoreCase(request.getType())) {
            // Validation plafond retrait
            if (limitConfig != null && limitConfig.getPlafondRetrait() != null && montant.compareTo(limitConfig.getPlafondRetrait()) > 0) {
                throw new BusinessException("Le montant du retrait dépasse le plafond autorisé de : " + limitConfig.getPlafondRetrait());
            }

            nouveauSolde = account.getSolde().subtract(montant);

            // Validation solde négatif
            if (nouveauSolde.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("Solde insuffisant pour effectuer le retrait");
            }
        } else {
            throw new BusinessException("Type d'opération non supporté : " + request.getType());
        }

        account.setSolde(nouveauSolde);
        Account savedAccount = accountRepository.save(account);
        log.info("Solde mis à jour avec succès. Nouveau solde : {}", savedAccount.getSolde());
        return mapToResponse(savedAccount);
    }

    private AccountResponse mapToResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .clientId(account.getClientId())
                .type(account.getType())
                .solde(account.getSolde())
                .devise(account.getDevise())
                .statut(account.getStatut())
                .dateCreation(account.getDateCreation())
                .dateCloture(account.getDateCloture())
                .build();
    }
}
