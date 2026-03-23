package uk.ac.bnu.wms.finance.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class FinanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnFinanceSummary() throws Exception {
        mockMvc.perform(get("/api/finance/summary"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.salesTotal").value(1125.00))
            .andExpect(jsonPath("$.purchaseTotal").value(600.00))
            .andExpect(jsonPath("$.netCashPosition").value(525.00));
    }

    @Test
    void shouldReturnFilteredFinanceSummary() throws Exception {
        mockMvc.perform(get("/api/finance/summary")
                .param("from", "2026-03-01")
                .param("to", "2026-03-10")
                .param("transactionType", "PURCHASE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.salesTotal").value(0))
            .andExpect(jsonPath("$.purchaseTotal").value(600.00))
            .andExpect(jsonPath("$.netCashPosition").value(-600.00))
            .andExpect(jsonPath("$.transactionCount").value(2));
    }

    @Test
    void shouldReturnFilteredTransactions() throws Exception {
        mockMvc.perform(get("/api/finance/transactions")
                .param("from", "2026-03-12")
                .param("to", "2026-03-12")
                .param("transactionType", "SALE"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].description").value("Sale to Crown Build UK"))
            .andExpect(jsonPath("$[0].transactionType").value("SALE"));
    }
}
