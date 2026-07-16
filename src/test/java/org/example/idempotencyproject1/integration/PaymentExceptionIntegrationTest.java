package org.example.idempotencyproject1.integration;

import org.example.idempotencyproject1.TestConfig;
import org.example.idempotencyproject1.dto.ErrorResponse;
import org.example.idempotencyproject1.repository.IdempotencyRepository;
import org.example.idempotencyproject1.util.JsonUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestConfig.class)
public class PaymentExceptionIntegrationTest {

    @Autowired
    private IdempotencyRepository idempotencyRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonUtil jsonUtil;

    @Test
    void shouldCreateSocketTimeoutException() throws Exception {
        MvcResult result = mockMvc.perform(
                post("/payments/createpayment")
                        .header("Idempotency-Key", "29")
                        .param("failureType", "SocketTimeoutException")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "1",
                                    "amount": 200
                                }""")
        ).andReturn();

        int statusCode = result.getResponse().getStatus();
        assertEquals(HttpStatus.GATEWAY_TIMEOUT.value(), statusCode);
        ErrorResponse errorResponse = jsonUtil.fromJson(result.getResponse().getContentAsString(), ErrorResponse.class);
        assertEquals("Failed Due to Network Issue", errorResponse.message());
    }

    @Test
    void shouldCreateIllegalArgumentException() throws Exception {
        MvcResult result = mockMvc.perform(
                post("/payments/createpayment")
                        .header("Idempotency-Key", "35")
                        .param("failureType", "IllegalArgumentException")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "1",
                                    "amount": 200
                                }""")
        ).andReturn();

        int statusCode = result.getResponse().getStatus();
        assertEquals(HttpStatus.BAD_REQUEST.value(), statusCode);
        ErrorResponse errorResponse = jsonUtil.fromJson(result.getResponse().getContentAsString(), ErrorResponse.class);
        assertEquals("IllegalArgumentException", errorResponse.message());
    }


    @Test
    void shouldCreateLogicBugException() throws Exception {
        MvcResult result = mockMvc.perform(
                post("/payments/createpayment")
                        .header("Idempotency-Key", "36")
                        .param("failureType", "LogicBug")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "userId": "1",
                                    "amount": 200
                                }""")
        ).andReturn();

        int statusCode = result.getResponse().getStatus();
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), statusCode);
        ErrorResponse errorResponse = jsonUtil.fromJson(result.getResponse().getContentAsString(), ErrorResponse.class);
        assertEquals("Internal Server Error", errorResponse.message());
    }

}
