package com.example.Backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class InvoiceApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void createsMaharashtraInvoiceAndReturnsCorrectTotals() throws Exception {
        mvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerName": "Ravi Traders",
                                  "customerState": "Maharashtra",
                                  "invoiceDate": "2026-12-30",
                                  "items": [
                                    {
                                      "description": "Visiting cards",
                                      "quantity": 3,
                                      "unitPrice": 249.50,
                                      "gstRate": 18
                                    },
                                    {
                                      "description": "Paper bags",
                                      "quantity": 10,
                                      "unitPrice": 42.00,
                                      "gstRate": 5
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.invoiceNumber").exists())
                .andExpect(jsonPath("$.taxableTotal").value(1168.50))
                .andExpect(jsonPath("$.cgstTotal").value(77.87))
                .andExpect(jsonPath("$.sgstTotal").value(77.87))
                .andExpect(jsonPath("$.igstTotal").value(0))
                .andExpect(jsonPath("$.total").value(1324.24))
                .andExpect(jsonPath("$.status").value("UNPAID"));
    }

    @Test
    void rejectsInvoiceWithNoItems() throws Exception {
        mvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerName": "Ravi Traders",
                                  "customerState": "Maharashtra",
                                  "invoiceDate": "2026-12-30",
                                  "items": []
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("items: Add at least one item"));
    }

    @Test
    void rejectsNegativeQuantity() throws Exception {
        mvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerName": "Ravi Traders",
                                  "customerState": "Maharashtra",
                                  "invoiceDate": "2026-12-30",
                                  "items": [
                                    {
                                      "description": "Visiting cards",
                                      "quantity": -1,
                                      "unitPrice": 249.50,
                                      "gstRate": 18
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("items[0].quantity: Quantity must be greater than 0"));
    }

    @Test
    void rejectsPaymentAboveBalance() throws Exception {
        String createResponse = mvc.perform(post("/api/invoices")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "customerName": "Ravi Traders",
                                  "customerState": "Maharashtra",
                                  "invoiceDate": "2026-12-30",
                                  "items": [
                                    {
                                      "description": "Visiting cards",
                                      "quantity": 1,
                                      "unitPrice": 100.00,
                                      "gstRate": 0
                                    }
                                  ]
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = createResponse.replaceAll(".*\"id\":(\\d+).*", "$1");

        mvc.perform(post("/api/invoices/" + id + "/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\": 101.00}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Amount cannot be more than the balance"));
    }

    @Test
    void returns404ForMissingInvoice() throws Exception {
        mvc.perform(get("/api/invoices/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Invoice not found"));
    }
}
