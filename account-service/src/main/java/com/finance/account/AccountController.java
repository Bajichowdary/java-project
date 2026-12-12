package com.finance.account;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDtos.AccountResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AccountDtos.AccountRequest request) {
        return accountService.create(ownerId(jwt), request);
    }

    @GetMapping
    public List<AccountDtos.AccountResponse> findAll(@AuthenticationPrincipal Jwt jwt) {
        return accountService.findAll(ownerId(jwt));
    }

    @GetMapping("/summary")
    public AccountDtos.AccountSummary summary(@AuthenticationPrincipal Jwt jwt) {
        return accountService.summary(ownerId(jwt));
    }

    @GetMapping("/{id}")
    public AccountDtos.AccountResponse findById(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return accountService.findById(ownerId(jwt), id);
    }

    @PutMapping("/{id}")
    public AccountDtos.AccountResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID id,
            @Valid @RequestBody AccountDtos.AccountRequest request) {
        return accountService.update(ownerId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        accountService.delete(ownerId(jwt), id);
    }

    private UUID ownerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
