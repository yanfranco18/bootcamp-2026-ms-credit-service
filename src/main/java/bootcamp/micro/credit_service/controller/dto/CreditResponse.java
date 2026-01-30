package bootcamp.micro.credit_service.controller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreditResponse(
        String id,
        String contractNumber,
        String type,
        BigDecimal limitAmount,
        BigDecimal balanceDue,
        String customerId,
        LocalDateTime createdAt
) {}
