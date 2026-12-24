package com.openmarket.instrument.api;

import com.openmarket.instrument.application.InstrumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Read-only view of the securities master. Instruments are managed by the (simulated) exchange. */
@RestController
@RequestMapping("/api/v1/instruments")
@Tag(name = "Instruments", description = "Tradable securities: symbol, tick size, lot size and status")
public class InstrumentController {

    private final InstrumentService service;

    public InstrumentController(InstrumentService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List all instruments, sorted by symbol")
    public List<InstrumentResponse> list() {
        return service.findAll().stream().map(InstrumentResponse::from).toList();
    }

    @GetMapping("/{symbol}")
    @Operation(summary = "Get one instrument by symbol (case-insensitive)")
    @ApiResponse(responseCode = "404", description = "No instrument with this symbol")
    public InstrumentResponse get(
            @Parameter(description = "Symbol such as DEMOTECH", example = "DEMOTECH") @PathVariable String symbol) {
        return InstrumentResponse.from(service.getBySymbol(symbol));
    }
}
