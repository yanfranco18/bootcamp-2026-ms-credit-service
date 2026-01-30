# Credit Service

Microservicio encargado de la gestión de productos activos (Créditos y Tarjetas de Crédito).

## Descripción

Este servicio permite:
- Otorgar nuevos créditos (Validación de reglas de negocio para clientes Personal y Business).
- Consultar créditos por cliente.
- Consultar detalle de un crédito.
- Actualizar saldos (utilizado por servicios de transacciones).


## Configuración de Base de Datos

Para levantar la base de datos MongoDB requerida, ejecutar:

```bash
docker run -d --name credit-mongodb -p 27019:27017 -e MONGO_INITDB_ROOT_USERNAME=admin -e MONGO_INITDB_ROOT_PASSWORD=password123 mongo:latest
```

### Explicación del comando
- **docker run**: Crea e inicia un contenedor.
- **-d**: Ejecuta el contenedor en segundo plano (detached mode).
- **--name credit-mongodb**: Nombre asignado al contenedor.
- **-p 27019:27017**: Mapea el puerto 27019 del host al 27017 del contenedor.
- **-e ...USERNAME=admin**: Usuario administrador de la BD.
- **-e ...PASSWORD=password123**: Contraseña del administrador.
- **mongo:latest**: Imagen oficial de MongoDB (última versión).

## Tecnologías

- Java 21
- Spring Boot 3.5.9
- Spring WebFlux (Reactive)
- MongoDB (Reactive)
- MapStruct
- Lombok

## Endpoints

| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| **POST** | `/api/v1/credits` | Crea un nuevo crédito/tarjeta. |
| **GET** | `/api/v1/credits/customer/{customerId}` | Lista créditos de un cliente. |
| **GET** | `/api/v1/credits/{id}` | Obtiene detalle de un crédito. |
| **PATCH** | `/api/v1/credits/{id}/balance` | Actualiza el saldo deudor. |

## Diagramas de Secuencia

Para visualizar el flujo de interacción de cada endpoint, consultar el archivo:
[Diagramas de Secuencia](diagrama-secuencia.md)

## Ejecución

```bash
mvn spring-boot:run
```
