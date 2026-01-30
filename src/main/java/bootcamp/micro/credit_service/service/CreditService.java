package bootcamp.micro.credit_service.service;

import bootcamp.micro.credit_service.controller.dto.CreditRequest;
import bootcamp.micro.credit_service.controller.dto.CreditResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

public interface CreditService {
    Mono<CreditResponse> create(CreditRequest request);
    Flux<CreditResponse> findByCustomerId(String customerId);
    Mono<CreditResponse> findById(String id);
    // Método para actualizar saldo deudor
    Mono<Void> updateBalance(String id, BigDecimal newBalanceDue);
}
