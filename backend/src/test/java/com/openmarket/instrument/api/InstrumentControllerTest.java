package com.openmarket.instrument.api;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.openmarket.instrument.application.InstrumentService;
import com.openmarket.instrument.domain.Instrument;
import com.openmarket.instrument.domain.InstrumentNotFoundException;
import com.openmarket.shared.domain.Price;
import com.openmarket.shared.domain.TickSize;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Web-layer slice: only controllers and the exception handler are loaded. No database. */
@WebMvcTest(InstrumentController.class)
class InstrumentControllerTest {

    private final MockMvc mockMvc;

    @MockitoBean
    private InstrumentService service;

    @Autowired
    InstrumentControllerTest(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    private static Instrument demoTech() {
        return Instrument.list("DEMOTECH", "Demo Technologies Ltd", "ZZDEMO000012", TickSize.of("0.05"), 1,
                Price.of("248.00"), Instant.parse("2026-01-05T04:00:00Z"));
    }

    @Test
    void returnsAnInstrumentWithDecimalsAsStrings() throws Exception {
        when(service.getBySymbol("DEMOTECH")).thenReturn(demoTech());

        mockMvc.perform(get("/api/v1/instruments/DEMOTECH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("DEMOTECH"))
                .andExpect(jsonPath("$.tickSize").value("0.0500"))
                .andExpect(jsonPath("$.previousClose").value("248.0000"))
                .andExpect(jsonPath("$.lotSize").value(1))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void doesNotExposeInternalEntityFields() throws Exception {
        when(service.getBySymbol("DEMOTECH")).thenReturn(demoTech());

        mockMvc.perform(get("/api/v1/instruments/DEMOTECH"))
                .andExpect(jsonPath("$.version").doesNotExist())
                .andExpect(jsonPath("$.createdAt").doesNotExist());
    }

    @Test
    void listsInstruments() throws Exception {
        when(service.findAll()).thenReturn(List.of(demoTech()));

        mockMvc.perform(get("/api/v1/instruments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].symbol").value("DEMOTECH"));
    }

    @Test
    void returnsAProblemDetailWith404ForAnUnknownSymbol() throws Exception {
        when(service.getBySymbol("NOSUCH")).thenThrow(new InstrumentNotFoundException("NOSUCH"));

        mockMvc.perform(get("/api/v1/instruments/NOSUCH"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.title").value("Resource not found"))
                .andExpect(jsonPath("$.detail").value("Instrument not found: NOSUCH"));
    }
}
