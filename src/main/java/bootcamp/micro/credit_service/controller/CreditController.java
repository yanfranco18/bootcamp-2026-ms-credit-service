package bootcamp.micro.credit_service.controller;

import bootcamp.micro.credit_service.controller.dto.CreditRequest;
import bootcamp.micro.credit_service.controller.dto.CreditResponse;
import bootcamp.micro.credit_service.service.CreditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import java.math.BigDecimal;

@Slf4j
@RestController
@RequestMapping("/api/v1/credits")
@RequiredArgsConstructor
@Tag(name = "Credit Controller", description = "API para la gestión de productos crediticios y tarjetas de crédito")
public class CreditController {

    private final CreditService service;

    @Operation(
            summary = "Otorgar un nuevo crédito",
            description = "Crea un producto de crédito (tarjeta o préstamo). Valida reglas de negocio según el tipo de cliente."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Crédito otorgado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Error de validación o violación de reglas de negocio")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<CreditResponse> create(@Valid @RequestBody CreditRequest request) {
        log.info("Recibida solicitud de crédito tipo {} para cliente {}", request.type(), request.customerId());
        return service.create(request);
    }

    @Operation(summary = "Listar créditos por cliente", description = "Obtiene todos los productos de crédito asociados a un ID de cliente.")
    @GetMapping("/customer/{customerId}")
    public Flux<CreditResponse> getByCustomerId(
            @Parameter(description = "ID del cliente", example = "696f7f340dfc0fcf9a97ea4f")
            @PathVariable String customerId) {
        log.info("Buscando créditos para el cliente ID: {}", customerId);
        return service.findByCustomerId(customerId);
    }

    @Operation(summary = "Obtener detalle de un crédito", description = "Busca la información completa de un crédito por su ID único.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Crédito encontrado"),
            @ApiResponse(responseCode = "404", description = "Crédito no encontrado")
    })
    @GetMapping("/{id}")
    public Mono<CreditResponse> getById(@PathVariable String id) {
        return service.findById(id);
    }

    @Operation(
            summary = "Actualizar saldo deudor",
            description = "Modifica el monto que el cliente debe. Este endpoint es consumido principalmente por el Transaction Service."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Saldo actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "ID de crédito no localizado")
    })
    @PatchMapping("/{id}/balance")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> updateBalance(
            @PathVariable String id,
            @Parameter(description = "Nuevo monto de deuda acumulada", example = "1500.50")
            @RequestParam BigDecimal amount) {
        log.info("Petición de actualización de saldo recibida para crédito: {}", id);
        return service.updateBalance(id, amount);
    }
}