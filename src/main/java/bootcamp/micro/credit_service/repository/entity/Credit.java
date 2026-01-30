package bootcamp.micro.credit_service.repository.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "credits")
public class Credit {
    @Id
    private String id;
    private String contractNumber; // Número único de contrato o tarjeta
    private String type; // PERSONAL_LOAN, BUSINESS_LOAN, CREDIT_CARD
    private BigDecimal limitAmount; // Límite de crédito otorgado
    private BigDecimal balanceDue; // Saldo deudor (lo que el cliente debe)
    private String customerId; // Referencia al ID del microservicio Customer
    private LocalDateTime createdAt;
    private List<String> holders; // Lista de titulares (IDs o nombres)
    private List<String> authorizedSigners; // Lista de firmantes autorizados
}
