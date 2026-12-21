package com.openmarket.instrument.api;

import com.openmarket.instrument.application.InstrumentService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Read-only view of the securities master. Instruments are managed by the (simulated) exchange. */
@RestController
@RequestMapping("/api/v1/instruments")
public class InstrumentController {

    private final InstrumentService service;

    public InstrumentController(InstrumentService service) {
        this.service = service;
    }

    @GetMapping
    public List<InstrumentResponse> list() {
        return service.findAll().stream().map(InstrumentResponse::from).toList();
    }

    @GetMapping("/{symbol}")
    public InstrumentResponse get(@PathVariable String symbol) {
        return InstrumentResponse.from(service.getBySymbol(symbol));
    }
}
