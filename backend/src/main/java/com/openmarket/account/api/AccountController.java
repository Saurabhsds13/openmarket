package com.openmarket.account.api;

import com.openmarket.account.application.AccountService;
import com.openmarket.account.domain.TradingAccount;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Trading accounts", description = "Cash accounts held by investors (simulated money)")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) {
        this.service = service;
    }

    @PostMapping("/api/v1/investors/{investorId}/accounts")
    @Operation(summary = "Open a trading account with a zero balance")
    @ApiResponse(responseCode = "201", description = "Opened. The Location header points to the new account")
    @ApiResponse(responseCode = "404", description = "No investor with this id")
    @ApiResponse(responseCode = "422", description = "The investor is not ACTIVE")
    public ResponseEntity<AccountResponse> open(@PathVariable UUID investorId) {
        TradingAccount account = service.openAccount(investorId);
        URI location = URI.create("/api/v1/accounts/" + account.getId());
        return ResponseEntity.created(location).body(AccountResponse.from(account));
    }

    @GetMapping("/api/v1/accounts/{id}")
    @Operation(summary = "Get a trading account and its cash balance")
    @ApiResponse(responseCode = "404", description = "No account with this id")
    public AccountResponse get(@PathVariable UUID id) {
        return AccountResponse.from(service.getById(id));
    }
}
