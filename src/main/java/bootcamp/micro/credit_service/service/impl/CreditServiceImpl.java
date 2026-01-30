package bootcamp.micro.credit_service.service.impl;

import bootcamp.micro.credit_service.client.CustomerClient;
import bootcamp.micro.credit_service.controller.dto.CreditRequest;
import bootcamp.micro.credit_service.controller.dto.CreditResponse;
import bootcamp.micro.credit_service.exception.CustomerException;
import bootcamp.micro.credit_service.mapper.CreditMapper;
import bootcamp.micro.credit_service.repository.CreditRepository;
import bootcamp.micro.credit_service.service.CreditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class CreditServiceImpl implements CreditService {

    private final CreditRepository repository;
    private final CreditMapper mapper;
    private final CustomerClient customerClient;

    @Override
    public Mono<CreditResponse> create(CreditRequest request) {
        log.info("Iniciando solicitud de crédito para cliente: {}", request.customerId());

        return customerClient.getCustomerById(request.customerId())
                .flatMap(customer -> validateCreditRules(customer.type(), request))
                .flatMap(this::validateUniqueContract)
                .map(mapper::toEntity)
                .doOnNext(entity -> entity.setCreatedAt(LocalDateTime.now()))
                .flatMap(repository::save)
                .map(mapper::toResponse)
                .doOnSuccess(res -> log.info("Crédito otorgado exitosamente: {}", res.contractNumber()));
    }

    //Un cliente puede tener un producto de crédito sin la obligación de tener una cuenta bancaria en la institución.
    private Mono<CreditRequest> validateCreditRules(String customerType, CreditRequest request) {
        String profile = customerType.toUpperCase();

        //REGLA PARA EMPRESAS: Titulares y Firmantes
        //Las cuentas bancarias empresariales pueden tener uno o más titulares y cero o más firmantes autorizados.
        if (profile.equals("BUSINESS")) {
            if (request.holders() == null || request.holders().isEmpty()) {
                return Mono.error(new CustomerException(
                        "Una cuenta empresarial debe tener al menos un titular", HttpStatus.BAD_REQUEST));
            }
            // Los firmantes son opcionales (cero o más), por lo que no bloqueamos si está vacío
            return Mono.just(request);
        }

        // REGLA PARA PERSONAL: (Ya implementada anteriormente)
        if (profile.equals("PERSONAL")) {
            return repository.findByCustomerId(request.customerId())
                    .hasElements()
                    .flatMap(exists -> exists
                            ? Mono.error(new CustomerException("Cliente Personal ya tiene un crédito", HttpStatus.BAD_REQUEST))
                            : Mono.just(request));
        }

        return Mono.just(request);
    }

    private Mono<CreditRequest> validateUniqueContract(CreditRequest request) {
        return repository.findByContractNumber(request.contractNumber())
                .flatMap(existing -> Mono.<CreditRequest>error(
                        new CustomerException("El número de contrato/tarjeta ya existe", HttpStatus.BAD_REQUEST)
                ))
                .switchIfEmpty(Mono.just(request));
    }

    @Override
    public Flux<CreditResponse> findByCustomerId(String customerId) {
        log.info("Buscando productos crediticios para el cliente: {}", customerId);
        return repository.findByCustomerId(customerId)
                .map(mapper::toResponse)
                .doOnComplete(() -> log.info("Consulta de créditos completada para el cliente {}", customerId));
    }

    @Override
    public Mono<CreditResponse> findById(String id) {
        return repository.findById(id)
                .map(mapper::toResponse)
                .switchIfEmpty(Mono.error(new CustomerException("Crédito no encontrado", HttpStatus.NOT_FOUND)));
    }

    /**
     * Actualiza el saldo deudor de un crédito específico.
     * Este método es utilizado principalmente por el Transaction Service tras un pago o consumo.
     * * @param id Identificador único del crédito.
     * @param newBalanceDue El nuevo monto que el cliente debe.
     * @return Mono<Void> indicando la finalización de la operación.
     */
    @Override
    public Mono<Void> updateBalance(String id, BigDecimal newBalanceDue) {
        log.info("Actualizando saldo del crédito {}. Nuevo saldo deudor: {}", id, newBalanceDue);

        return repository.findById(id)
                .switchIfEmpty(Mono.error(new CustomerException("Crédito no encontrado", HttpStatus.NOT_FOUND)))
                .flatMap(credit -> {
                    credit.setBalanceDue(newBalanceDue);
                    return repository.save(credit);
                })
                .then(); // Transforma el Mono<Credit> en Mono<Void>
    }
}
