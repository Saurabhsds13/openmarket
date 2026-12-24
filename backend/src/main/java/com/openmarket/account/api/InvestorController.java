package com.openmarket.account.api;

import com.openmarket.account.application.InvestorService;
import com.openmarket.account.domain.Investor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/investors")
@Tag(name = "Investors", description = "Fictional investors. No real personal data is collected")
public class InvestorController {

    private final InvestorService service;

    public InvestorController(InvestorService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "Register a fictional investor")
    @ApiResponse(responseCode = "201", description = "Registered. The Location header points to the new investor")
    @ApiResponse(responseCode = "400", description = "Validation failed")
    @ApiResponse(responseCode = "409", description = "The email is already registered")
    public ResponseEntity<InvestorResponse> register(@Valid @RequestBody RegisterInvestorRequest request) {
        Investor investor = service.register(request.fullName(), request.email());
        URI location = URI.create("/api/v1/investors/" + investor.getId());
        return ResponseEntity.created(location).body(InvestorResponse.from(investor));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an investor by id")
    @ApiResponse(responseCode = "404", description = "No investor with this id")
    public InvestorResponse get(@PathVariable UUID id) {
        return InvestorResponse.from(service.getById(id));
    }
}
