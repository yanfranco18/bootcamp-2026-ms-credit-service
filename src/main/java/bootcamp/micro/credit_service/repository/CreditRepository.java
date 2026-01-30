package bootcamp.micro.credit_service.repository;

import bootcamp.micro.credit_service.repository.entity.Credit;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface CreditRepository extends ReactiveMongoRepository<Credit, String> {

    // Para validar que no se repita el número de contrato o tarjeta
    Mono<Credit> findByContractNumber(String contractNumber);

    // Para obtener todos los créditos de un cliente (necesario para validaciones de negocio)
    Flux<Credit> findByCustomerId(String customerId);
}
