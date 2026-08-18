package com.example.etl.service;

import com.example.etl.ai.ChatModel;
import com.example.etl.ai.ChatResponse;
import com.example.etl.ai.Prompt;
import com.example.etl.entity.IncidentReport;
import com.example.etl.exception.InvalidIncidentDataException;
import com.example.etl.model.UrgencyLevel;
import com.example.etl.repository.IncidentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
class IncidentETLServiceTest {

    @MockBean
    private ChatModel chatModel;

    @Autowired
    private IncidentRepository repository;

    @Autowired
    private IncidentETLService etlService;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("Case 1: Process report successfully when LLM returns JSON inside markdown code block")
    void testProcessReport_Success_WithMarkdownWrapping() {
        String rawMessage = "Tài xế báo xe 30A-12345 đơn ORD-9988 bị xẹp bánh trên cao tốc.";
        String aiMarkdownOutput = """
                ```json
                {
                  "orderCode": "ORD-9988",
                  "licensePlate": "30A-12345",
                  "incidentType": "Flat Tire",
                  "urgency": "HIGH"
                }
                ```
                """;

        when(chatModel.call(any(Prompt.class))).thenReturn(new ChatResponse(aiMarkdownOutput));

        IncidentReport result = etlService.processReport(rawMessage);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals("ORD-9988", result.getOrderCode());
        assertEquals("30A-12345", result.getLicensePlate());
        assertEquals("Flat Tire", result.getIncidentType());
        assertEquals(UrgencyLevel.HIGH, result.getUrgency());
        assertEquals(1, repository.count());
    }

    @Test
    @DisplayName("Case 2: Fail defensive validation when LLM returns null orderCode -> Rollback DB")
    void testProcessReport_Failure_MissingOrderCode() {
        String rawMessage = "Xe bị chết máy giữa đường.";
        String aiInvalidOutput = """
                {
                  "orderCode": null,
                  "licensePlate": "59F1-98765",
                  "incidentType": "Engine Break",
                  "urgency": "CRITICAL"
                }
                """;

        when(chatModel.call(any(Prompt.class))).thenReturn(new ChatResponse(aiInvalidOutput));

        assertThrows(InvalidIncidentDataException.class, () -> {
            etlService.processReport(rawMessage);
        });

        assertEquals(0, repository.count(), "Database should remain empty due to Transaction Rollback");
    }

    @Test
    @DisplayName("Case 3: Fail defensive validation when LLM returns invalid licensePlate format -> Rollback DB")
    void testProcessReport_Failure_InvalidLicensePlate() {
        String rawMessage = "Đơn ORD-1111 gặp sự cố va chạm.";
        String aiInvalidOutput = """
                {
                  "orderCode": "ORD-1111",
                  "licensePlate": "INVALID_PLATE_FORMAT",
                  "incidentType": "Collision",
                  "urgency": "MEDIUM"
                }
                """;

        when(chatModel.call(any(Prompt.class))).thenReturn(new ChatResponse(aiInvalidOutput));

        assertThrows(InvalidIncidentDataException.class, () -> {
            etlService.processReport(rawMessage);
        });

        assertEquals(0, repository.count(), "Database should remain empty due to Transaction Rollback");
    }

    @Test
    @DisplayName("Case 4: Fail defensive validation when LLM returns invalid urgency enum -> Rollback DB")
    void testProcessReport_Failure_InvalidUrgencyEnum() {
        String rawMessage = "Đơn ORD-2222 hỏng phanh.";
        String aiInvalidOutput = """
                {
                  "orderCode": "ORD-2222",
                  "licensePlate": "29C-4567",
                  "incidentType": "Brake Failure",
                  "urgency": "SUPER_SUPER_URGENT"
                }
                """;

        when(chatModel.call(any(Prompt.class))).thenReturn(new ChatResponse(aiInvalidOutput));

        assertThrows(InvalidIncidentDataException.class, () -> {
            etlService.processReport(rawMessage);
        });

        assertEquals(0, repository.count(), "Database should remain empty due to Transaction Rollback");
    }
}
