package com.openmarket.instrument;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** End to end: HTTP request through controller, service and repository to the real MySQL seed data. */
@SpringBootTest
@AutoConfigureMockMvc
class InstrumentApiIntegrationTests {

    private final MockMvc mockMvc;

    @Autowired
    InstrumentApiIntegrationTests(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void listsTheSeededInstrumentsSortedBySymbol() throws Exception {
        mockMvc.perform(get("/api/v1/instruments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].symbol").value("DEMOTECH"))
                .andExpect(jsonPath("$[4].symbol").value("TESTPHARMA"));
    }

    @Test
    void findsASeededInstrumentCaseInsensitively() throws Exception {
        mockMvc.perform(get("/api/v1/instruments/demotech"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("DEMOTECH"))
                .andExpect(jsonPath("$.tickSize").value("0.0500"))
                .andExpect(jsonPath("$.previousClose").value("248.0000"));
    }

    @Test
    void exposesTheDelistedAndHaltedStatuses() throws Exception {
        mockMvc.perform(get("/api/v1/instruments/OLDCO"))
                .andExpect(jsonPath("$.status").value("DELISTED"));
        mockMvc.perform(get("/api/v1/instruments/TESTPHARMA"))
                .andExpect(jsonPath("$.status").value("HALTED"));
    }

    @Test
    void returns404ForAnUnknownSymbol() throws Exception {
        mockMvc.perform(get("/api/v1/instruments/NOSUCH"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Instrument not found: NOSUCH"));
    }
}
