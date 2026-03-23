package uk.ac.bnu.wms.supplier.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class SupplierPurchaseOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldListPurchaseOrders() throws Exception {
        mockMvc.perform(get("/api/purchase-orders"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].supplierName").value("North Valley Industrial Supply"));
    }

    @Test
    void shouldCreatePurchaseOrder() throws Exception {
        mockMvc.perform(post("/api/suppliers/8d7277f1-4452-4d96-bdc2-e7b0e77e87f1/purchase-orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "orderLines": [
                        {
                          "stockItemId": "a46cb636-3d08-46d1-a2f6-e9cc90f2fb6c",
                          "quantity": 20,
                          "unitCost": 2.40
                        }
                      ]
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("PLACED"))
            .andExpect(jsonPath("$.totalValue").value(48.0));
    }
}
