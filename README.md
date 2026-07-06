# API Fintech - UTN

Proyecto Spring Boot para gestionar clientes y cuentas de una fintech básica, ampliado para gestionar transacciones de clientes mediante programación funcional (Streams y Mapas).

Usa Java 21, Spring Boot 4, Spring Web MVC, Spring Data JPA, MySQL, Swagger/OpenAPI y consumo de DolarAPI mediante **OpenFeign** para convertir saldos en USD a pesos con la cotización de compra del dólar MEP.

## Requisitos

- Java 21.
- MySQL en ejecución.
- Base de datos `utn` creada.

```sql
CREATE DATABASE IF NOT EXISTS utn;
```

La configuración actual de MySQL está en `src/main/resources/application.yaml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/utn?useSSL=false&serverTimezone=UTC
    username: root
    password: Netibm01@mysql
```

## Ejecutar

En Windows (incluyendo configuración para bypass de SSL por proxies locales):

```powershell
$env:MAVEN_OPTS='-Djavax.net.ssl.trustStoreType=Windows-ROOT'
.\mvnw.cmd spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

Swagger UI:
```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:
```text
http://localhost:8080/v3/api-docs
```

## Tests

Las pruebas unitarias y de integración usan H2 en memoria y no requieren MySQL:

```powershell
$env:MAVEN_OPTS='-Djavax.net.ssl.trustStoreType=Windows-ROOT'
.\mvnw.cmd test
```

## Endpoints Principales

| Método | Endpoint | Descripción |
| --- | --- | --- |
| **GET** | `/clientes` | Lista todos los clientes |
| **POST** | `/clientes` | Crea un nuevo cliente |
| **GET** | `/cuentas` | Lista cuentas con saldo convertido a pesos |
| **POST** | `/cuentas` | Crea una cuenta vinculada a un cliente |
| **GET** | `/cuentas/{id}` | Busca una cuenta específica |
| **PUT** | `/cuentas/{id}` | Actualiza una cuenta |
| **DELETE** | `/cuentas/{id}` | Elimina una cuenta |
| **GET** | `/cotizaciones/dolar-mep` | Consulta DolarAPI vía Feign Client |
| **GET** | `/transacciones` | Lista todas las transacciones de la BD |
| **POST** | `/transacciones` | Registra una nueva transacción (DEPOSITO/EXTRACCION/TRANSFERENCIA) |

### Endpoints de Consulta de Colecciones (Trabajo Práctico: Mapas y Streams)

Exponen los resultados de la manipulación funcional de colecciones ejecutada en `BancoService`:

| Método | Endpoint | Consigna / Descripción |
| --- | --- | --- |
| **GET** | `/banco/clientes-activos` | **1a**: Retorna clientes activos. |
| **GET** | `/banco/nombres-completos` | **1b**: Retorna nombres completos de clientes (`"Nombre Apellido"`). |
| **GET** | `/banco/clientes-ordenados` | **1c**: Retorna clientes ordenados alfabéticamente por apellido. |
| **GET** | `/banco/transacciones/{clienteId}`| **2a**: Retorna lista de transacciones del cliente (o vacía si no existe). |
| **GET** | `/banco/saldos` | **2b**: Retorna un mapa `clienteId -> saldoTotal` (suma de montos). |
| **GET** | `/banco/cliente-mayor-saldo` | **2c**: Retorna el `clienteId` con el mayor saldo total acumulado. |
| **GET** | `/banco/todos-los-depositos` | **3a**: Retorna lista plana de todas las transacciones de tipo `"DEPOSITO"`. |
| **GET** | `/banco/existe-transaccion-mayor?umbral=X`| **3b**: Verifica si existe alguna transacción superior al umbral. |
| **GET** | `/banco/promedio-transacciones/{clienteId}`| **3c**: Calcula el promedio del monto de transacciones del cliente. |

## Ejemplo de Datos

### Crear Cliente:
```json
{
  "nombre": "Ana",
  "apellidoORazonSocial": "Garcia",
  "documentoOCuit": "20-11111111-9",
  "direccion": "Av. Siempreviva 742",
  "telefono": "1133445566",
  "email": "ana.garcia@mail.com",
  "tipoCliente": "FISICA",
  "activo": true
}
```

### Registrar Transacción:
```json
{
  "clientId": 1,
  "tipo": "DEPOSITO",
  "monto": 5000.0
}
```

## Estructura del Código

- `client`: entidad, repositorio, servicio, controller y DTOs de clientes.
- `account`: entidad, repositorio, servicio, controller y DTOs de cuentas.
- `dolar`: cliente OpenFeign (`DolarClient`) y controller de cotizaciones.
- `transaccion`:
  - `Transaccion.java`: entidad de persistencia para operaciones.
  - `BancoService.java`: lógica de colecciones con streams/lambdas.
  - `BancoController.java` y `TransaccionController.java`: endpoints REST.
- `exception`: excepciones custom y handler global.
- `common`: clase abstracta `EntidadActiva`.

---

La colección de endpoints para importar directamente en Postman está en [postman_collection.json](postman_collection.json).
Se incluye una lista rápida de pruebas mediante cURL en [pruebas-curl.md](pruebas-curl.md).
