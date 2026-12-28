package com.aegisone.requestintake;

import com.aegisone.requestintake.common.client.DownstreamDispatchClient;
import com.aegisone.requestintake.common.entity.RequestRecord;
import com.aegisone.requestintake.common.entity.RequestStatus;
import com.aegisone.requestintake.common.repository.RequestRecordRepository;
import com.aegisone.requestintake.common.repository.RequestValidationErrorRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.client.ResourceAccessException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RequestIntakeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RequestRecordRepository requestRecordRepository;

    @Autowired
    private RequestValidationErrorRepository validationErrorRepository;

    @MockitoBean
    private DownstreamDispatchClient downstreamDispatchClient;

    @BeforeEach
    void cleanDb() {
        validationErrorRepository.deleteAll();
        requestRecordRepository.deleteAll();
    }

    @Test
    void submitRequest_ValidationFailure_PersistsVerificationFailedAndReturns400() throws Exception {
        String body = """
                {
                  "targetService": "unknown-service",
                  "eventType": "UNKNOWN_EVENT",
                  "payload": {}
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("ERR_REQUEST_VALIDATION_FAILED"))
                .andExpect(jsonPath("$.requestId").isNotEmpty())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        String requestId = json.get("requestId").asText();

        RequestRecord saved = requestRecordRepository.findByRequestId(requestId).orElseThrow();
        assertEquals(RequestStatus.VERIFICATION_FAILED, saved.getStatus());
        assertFalse(validationErrorRepository.findByRequestIdOrderByCreatedAtAsc(requestId).isEmpty());
    }

    @Test
    void submitRequest_Success_DispatchesAndRecordsCompletedLifecycleAndHistory() throws Exception {
        JsonNode downstreamBody = objectMapper.readTree("{\"id\":\"acc-123\",\"status\":\"ACTIVE\"}");
        when(downstreamDispatchClient.dispatch(anyString(), any(), anyString(), any(), anyString(), anyString(), any(), any()))
                .thenReturn(ResponseEntity.ok(downstreamBody));

        String body = """
                {
                  "targetService": "core-banking-service",
                  "eventType": "CREATE_ACCOUNT",
                  "payload": {
                    "customerId": "CUST-1001",
                    "accountHolderName": "Alice Morgan",
                    "accountType": "SAVINGS"
                  }
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/requests")
                        .header("Idempotency-Key", "idem-create-001")
                        .header("X-User-Id", "CUST-1001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.duplicate").value(false))
                .andExpect(jsonPath("$.downstreamResponse.id").value("acc-123"))
                .andReturn();

        String requestId = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("requestId").asText();

        mockMvc.perform(get("/api/v1/requests/" + requestId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value(requestId))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(get("/api/v1/requests/" + requestId + "/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[0].currentStatus").value("RECEIVED"))
                .andExpect(jsonPath("$[1].currentStatus").value("VERIFIED"))
                .andExpect(jsonPath("$[2].currentStatus").value("DISPATCHED"))
                .andExpect(jsonPath("$[3].currentStatus").value("PROCESSING"))
                .andExpect(jsonPath("$[4].currentStatus").value("COMPLETED"));
    }

    @Test
    void submitRequest_DuplicateIdempotencyKey_ReturnsExistingWithoutRedispatching() throws Exception {
        JsonNode downstreamBody = objectMapper.readTree("{\"status\":\"SUCCESS\"}");
        when(downstreamDispatchClient.dispatch(anyString(), any(), anyString(), any(), anyString(), anyString(), any(), any()))
                .thenReturn(ResponseEntity.ok(downstreamBody));

        String body = """
                {
                  "targetService": "core-banking-service",
                  "eventType": "CREATE_ACCOUNT",
                  "payload": {
                    "customerId": "CUST-1001"
                  }
                }
                """;

        MvcResult first = mockMvc.perform(post("/api/v1/requests")
                        .header("Idempotency-Key", "idem-dup-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duplicate").value(false))
                .andReturn();

        String requestId = objectMapper.readTree(first.getResponse().getContentAsString())
                .get("requestId").asText();

        mockMvc.perform(post("/api/v1/requests")
                        .header("Idempotency-Key", "idem-dup-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.requestId").value(requestId))
                .andExpect(jsonPath("$.duplicate").value(true))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        verify(downstreamDispatchClient, times(1))
                .dispatch(anyString(), any(), anyString(), any(), anyString(), anyString(), any(), any());
    }

    @Test
    void submitRequest_DownstreamUnavailable_MarksRetryPending() throws Exception {
        when(downstreamDispatchClient.dispatch(anyString(), any(), anyString(), any(), anyString(), anyString(), any(), any()))
                .thenThrow(new ResourceAccessException("Connection refused"));

        String body = """
                {
                  "targetService": "credit-card-service",
                  "eventType": "ISSUE_CARD",
                  "payload": {
                    "customerId": "CUST-1001"
                  }
                }
                """;

        mockMvc.perform(post("/api/v1/requests")
                        .header("Idempotency-Key", "idem-retry-001")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RETRY_PENDING"))
                .andExpect(jsonPath("$.retryCount").value(1));
    }

    @Test
    void getRequest_NotFound_Returns404() throws Exception {
        mockMvc.perform(get("/api/v1/requests/REQ-NOT-FOUND"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value("ERR_REQUEST_NOT_FOUND"));
    }
}
