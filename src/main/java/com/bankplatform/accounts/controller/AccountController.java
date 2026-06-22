package com.bankplatform.accounts.controller;

import com.bankplatform.accounts.dto.AccountRequest;
import com.bankplatform.accounts.dto.AccountResponse;
import com.bankplatform.accounts.dto.BalanceHistoryResponse;
import com.bankplatform.accounts.dto.BalanceUpdateRequest;
import com.bankplatform.accounts.service.AccountService;
import com.bankplatform.accounts.service.BalanceHistoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Slf4j
public class AccountController {

    private final AccountService accountService;
    private final BalanceHistoryService balanceHistoryService;

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountRequest request) {
        log.info("Requête POST /api/accounts de création de compte reçue");
        AccountResponse response = accountService.createAccount(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccountById(@PathVariable UUID id) {
        log.info("Requête GET /api/accounts/{} reçue", id);
        AccountResponse response = accountService.getAccountById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getAllAccountsRoot() {
        log.info("Requête GET /api/accounts reçue");
        List<AccountResponse> response = accountService.getAllAccounts();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        log.info("Requête GET /api/accounts/all reçue");
        List<AccountResponse> response = accountService.getAllAccounts();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<AccountResponse>> getAccountsByClientId(@PathVariable UUID clientId) {
        log.info("Requête GET /api/accounts/client/{} reçue", clientId);
        List<AccountResponse> response = accountService.getAccountsByClientId(clientId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countActiveAccountsByClientId(@RequestParam UUID clientId) {
        log.info("Requête GET /api/accounts/count?clientId={} reçue", clientId);
        long count = accountService.countActiveAccountsByClientId(clientId);
        return ResponseEntity.ok(count);
    }

    @PutMapping("/{id}/suspend")
    public ResponseEntity<AccountResponse> suspendAccount(@PathVariable UUID id) {
        log.info("Requête PUT /api/accounts/{}/suspend reçue", id);
        AccountResponse response = accountService.suspendAccount(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<AccountResponse> activateAccount(@PathVariable UUID id) {
        log.info("Requête PUT /api/accounts/{}/activate reçue", id);
        AccountResponse response = accountService.activateAccount(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/close")
    public ResponseEntity<AccountResponse> closeAccount(@PathVariable UUID id) {
        log.info("Requête PUT /api/accounts/{}/close reçue", id);
        AccountResponse response = accountService.closeAccount(id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}/balance")
    public ResponseEntity<AccountResponse> updateBalance(
            @PathVariable UUID id,
            @Valid @RequestBody BalanceUpdateRequest request) {
        log.info("Requête PUT /api/accounts/{}/balance reçue", id);
        AccountResponse response = accountService.updateBalance(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<BalanceHistoryResponse>> getBalanceHistory(@PathVariable UUID id) {
        log.info("Requête GET /api/accounts/{}/history reçue", id);
        List<BalanceHistoryResponse> response = balanceHistoryService.getBalanceHistoryByAccountId(id);
        return ResponseEntity.ok(response);
    }
}
