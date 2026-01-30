# Diagramas de Secuencia - Credit Service

Este documento detalla el flujo de interacción entre los componentes para cada endpoint del microservicio de Créditos.

## 1. POST /api/v1/credits (Otorgar Crédito)

**Descripción:** Crea un nuevo producto de crédito (personal o empresarial) validando reglas de negocio y existencia previa.

```mermaid
sequenceDiagram
    autonumber
    participant Client as Cliente/API Consumer
    participant Controller as CreditController
    participant Service as CreditService
    participant CustomerClient as CustomerClient (External)
    participant Repo as CreditRepository
    participant DB as MongoDB

    Client->>Controller: POST /api/v1/credits (CreditRequest)
    Controller->>Service: create(CreditRequest)
    
    Service->>CustomerClient: getCustomerById(customerId)
    activate CustomerClient
    CustomerClient-->>Service: Customer DTO
    deactivate CustomerClient

    alt Error al obtener Cliente
        Service-->>Controller: Error (404/500)
        Controller-->>Client: Error Response
    end

    Service->>Service: validateCreditRules(customerType, request)
    
    alt Regla "BUSINESS" (Sin titulares)
        Service-->>Controller: CustomerException (400)
        Controller-->>Client: 400 Bad Request
    else Regla "PERSONAL" (Ya tiene crédito)
        Service->>Repo: findByCustomerId(customerId)
        activate Repo
        Repo->>DB: query
        DB-->>Repo: result
        deactivate Repo
        
        alt Existe crédito previo
            Service-->>Controller: CustomerException (400)
            Controller-->>Client: 400 Bad Request
        end
    end

    Service->>Service: validateUniqueContract(request)
    Service->>Repo: findByContractNumber(contractNumber)
    activate Repo
    Repo->>DB: query
    DB-->>Repo: result (empty or found)
    deactivate Repo

    alt Contrato ya existe
        Service-->>Controller: CustomerException (400)
        Controller-->>Client: 400 Bad Request
    end

    Service->>Repo: save(CreditEntity)
    activate Repo
    Repo->>DB: insert
    DB-->>Repo: saved entity
    deactivate Repo

    Service-->>Controller: CreditResponse
    Controller-->>Client: 201 Created (CreditResponse)
```

## 2. GET /api/v1/credits/customer/{customerId} (Listar por Cliente)

**Descripción:** Obtiene todos los créditos asociados a un cliente específico.

```mermaid
sequenceDiagram
    autonumber
    participant Client as Cliente/API Consumer
    participant Controller as CreditController
    participant Service as CreditService
    participant Repo as CreditRepository
    participant DB as MongoDB

    Client->>Controller: GET /api/v1/credits/customer/{id}
    Controller->>Service: findByCustomerId(id)
    Service->>Repo: findByCustomerId(id)
    activate Repo
    Repo->>DB: query
    DB-->>Repo: Flux<Credit>
    deactivate Repo
    
    loop Map Entities
        Service->>Service: map to CreditResponse
    end

    Service-->>Controller: Flux<CreditResponse>
    Controller-->>Client: 200 OK (List JSON)
```

## 3. GET /api/v1/credits/{id} (Obtener Detalle)

**Descripción:** Obtiene el detalle de un crédito por su ID único.

```mermaid
sequenceDiagram
    autonumber
    participant Client as Cliente/API Consumer
    participant Controller as CreditController
    participant Service as CreditService
    participant Repo as CreditRepository
    participant DB as MongoDB

    Client->>Controller: GET /api/v1/credits/{id}
    Controller->>Service: findById(id)
    Service->>Repo: findById(id)
    activate Repo
    Repo->>DB: query
    DB-->>Repo: result (empty or entity)
    deactivate Repo

    alt No encontrado
        Service-->>Controller: CustomerException (404)
        Controller-->>Client: 404 Not Found
    else Encontrado
        Service-->>Controller: CreditResponse
        Controller-->>Client: 200 OK (JSON)
    end
```

## 4. PATCH /api/v1/credits/{id}/balance (Actualizar Saldo)

**Descripción:** Actualiza el saldo deudor de un crédito. Usado por servicios externos (Transacciones).

```mermaid
sequenceDiagram
    autonumber
    participant Client as TransactionService
    participant Controller as CreditController
    participant Service as CreditService
    participant Repo as CreditRepository
    participant DB as MongoDB

    Client->>Controller: PATCH /api/v1/credits/{id}/balance (amount)
    Controller->>Service: updateBalance(id, amount)
    Service->>Repo: findById(id)
    activate Repo
    Repo->>DB: query
    DB-->>Repo: result
    deactivate Repo

    alt No encontrado
        Service-->>Controller: CustomerException (404)
        Controller-->>Client: 404 Not Found
    else Encontrado
        Service->>Service: setBalanceDue(newBalance)
        Service->>Repo: save(updatedCredit)
        activate Repo
        Repo->>DB: update
        DB-->>Repo: saved entity
        deactivate Repo
        Service-->>Controller: Mono<Void>
        Controller-->>Client: 204 No Content
    end
```
