package com.bankplatform.accounts.service;

import com.bankplatform.accounts.dto.BalanceHistoryResponse;
import com.bankplatform.accounts.model.Account;
import com.bankplatform.accounts.model.BalanceHistory;
import com.bankplatform.accounts.repository.AccountRepository;
import com.bankplatform.accounts.repository.BalanceHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BalanceHistoryService {

    private final BalanceHistoryRepository balanceHistoryRepository;
    private final AccountRepository accountRepository;

    @Transactional(readOnly = true)
    public List<BalanceHistoryResponse> getBalanceHistoryByAccountId(UUID accountId) {
        log.info("Récupération de l'historique des soldes pour le compte {}", accountId);
        return balanceHistoryRepository.findByAccountIdOrderByDateAsc(accountId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Tâche planifiée pour exécuter le snapshot quotidien des soldes à minuit.
     */
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void captureDailyBalances() {
        LocalDate today = LocalDate.now();
        log.info("Démarrage du snapshot quotidien des soldes pour le {}", today);
        createSnapshotsForDate(today);
    }

    @Transactional
    public void createSnapshotsForDate(LocalDate date) {
        List<Account> accounts = accountRepository.findAll();
        log.info("Création de snapshots de solde pour {} comptes", accounts.size());

        for (Account account : accounts) {
            // Éviter les doublons si la tâche est relancée le même jour
            boolean alreadyExists = balanceHistoryRepository
                    .findByAccountIdAndDate(account.getId(), date)
                    .isPresent();

            if (!alreadyExists) {
                BalanceHistory snapshot = BalanceHistory.builder()
                        .accountId(account.getId())
                        .solde(account.getSolde())
                        .date(date)
                        .build();
                balanceHistoryRepository.save(snapshot);
            }
        }
        log.info("Fin de la création des snapshots pour le {}", date);
    }

    private BalanceHistoryResponse mapToResponse(BalanceHistory history) {
        return BalanceHistoryResponse.builder()
                .id(history.getId())
                .accountId(history.getAccountId())
                .solde(history.getSolde())
                .date(history.getDate())
                .build();
    }
}
