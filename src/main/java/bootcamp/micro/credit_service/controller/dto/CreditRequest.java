package bootcamp.micro.credit_service.controller.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

public record CreditRequest(
        @NotBlank(message = "El número de contrato es obligatorio")
        String contractNumber,

        @NotBlank(message = "El tipo de crédito (PERSONAL_LOAN, BUSINESS_LOAN, CREDIT_CARD) es obligatorio")
        String type,

        @NotNull(message = "El monto límite es obligatorio")
        @Positive(message = "El monto debe ser mayor a cero")
        BigDecimal limitAmount,

        @NotNull(message = "El saldo inicial deudor es obligatorio")
        BigDecimal initialBalanceDue,

        List<String> holders,
        List<String> authorizedSigners,

        @NotBlank(message = "El ID del cliente es obligatorio")
        String customerId
) {}
