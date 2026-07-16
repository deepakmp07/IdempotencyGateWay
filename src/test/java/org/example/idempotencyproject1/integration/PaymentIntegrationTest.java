package org.example.idempotencyproject1.integration;

import lombok.AllArgsConstructor;
import org.example.idempotencyproject1.dto.ErrorResponse;
import org.example.idempotencyproject1.dto.PaymentResponse;
import org.example.idempotencyproject1.repository.IdempotencyRepository;
import org.example.idempotencyproject1.util.JsonUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
public class PaymentIntegrationTest {

    @Autowired
    private IdempotencyRepository idempotencyRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonUtil jsonUtil;

    @Test
    void shouldCreateSuccessFullPayment() throws Exception {
        MvcResult result = mockMvc.perform(
                post("/payments/createpayment")
                        .header("Idempotency-Key", "15")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "1",
                                    "amount": 200
                                }""")
        ).andReturn();

        int statusCode = result.getResponse().getStatus();
        assertEquals(HttpStatus.OK.value(), statusCode);
        PaymentResponse errorResponse = jsonUtil.fromJson(result.getResponse().getContentAsString(), PaymentResponse.class);
        assertEquals("Success", errorResponse.status().toString());
    }

    @Test
     void shouldGetAlreadyReportedRequest() throws Exception {
        MvcResult result = mockMvc.perform(
                post("/payments/createpayment")
                        .header("Idempotency-Key", "16")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "1",
                                    "amount": 200
                                }""")
        ).andReturn();

        int statusCode = result.getResponse().getStatus();
        assertEquals(HttpStatus.ALREADY_REPORTED.value(), statusCode);
        ErrorResponse errorResponse = jsonUtil.fromJson(result.getResponse().getContentAsString(), ErrorResponse.class);
        assertEquals("Already Reported", errorResponse.error());
    }

    @Test
    void shouldGetWrongRequestBody() throws Exception {
        MvcResult result = mockMvc.perform(
                post("/payments/createpayment")
                        .header("Idempotency-Key", "16")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "2",
                                    "amount": 200
                                }""")
        ).andReturn();

        int statusCode = result.getResponse().getStatus();
        assertEquals(HttpStatus.BAD_REQUEST.value(), statusCode);
        ErrorResponse errorResponse = jsonUtil.fromJson(result.getResponse().getContentAsString(), ErrorResponse.class);
        assertEquals("DuplicateKey with different Body", errorResponse.message());
    }
}
