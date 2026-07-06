# Colección de Comandos cURL para Pruebas

Este archivo contiene la colección de comandos `curl` necesarios para probar los nuevos endpoints de Transacciones y las consignas de `BancoService` basadas en programación funcional (Streams y Mapas).

Asumimos que el servidor local de Spring Boot se ejecuta en `http://localhost:8080`.

---

## 1. Preparación de Datos (Clientes y Transacciones)

### Crear Cliente 1 (Activo)
```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Ana",
    "apellidoORazonSocial": "Garcia",
    "documentoOCuit": "20-11111111-9",
    "email": "ana.garcia@email.com",
    "tipoCliente": "FISICA",
    "activo": true
  }'
```

### Crear Cliente 2 (Activo)
```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Bruno",
    "apellidoORazonSocial": "Lopez",
    "documentoOCuit": "20-22222222-9",
    "email": "bruno.lopez@email.com",
    "tipoCliente": "FISICA",
    "activo": true
  }'
```

### Crear Cliente 3 (Inactivo)
```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Carla",
    "apellidoORazonSocial": "Martinez",
    "documentoOCuit": "27-33333333-9",
    "email": "carla.martinez@email.com",
    "tipoCliente": "FISICA",
    "activo": false
  }'
```

### Crear Cliente 4 (Activo)
```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Diego",
    "apellidoORazonSocial": "Fernandez",
    "documentoOCuit": "20-44444444-9",
    "email": "diego.fernandez@email.com",
    "tipoCliente": "FISICA",
    "activo": true
  }'
```

### Listar Clientes Existentes (para obtener IDs generados)
```bash
curl -X GET http://localhost:8080/clientes
```

---

### Registrar Transacciones para Clientes
*Nota: Reemplaza el campo `"clientId"` con los IDs reales generados si difieren de `1`, `2`, `3` y `4`.*

#### Transacciones para Cliente 1 (Ana Garcia, ID: 1)
```bash
# Depósito de 5000.00
curl -X POST http://localhost:8080/transacciones \
  -H "Content-Type: application/json" \
  -d '{"clientId": 1, "tipo": "DEPOSITO", "monto": 5000.0}'

# Extracción de 2000.00
curl -X POST http://localhost:8080/transacciones \
  -H "Content-Type: application/json" \
  -d '{"clientId": 1, "tipo": "EXTRACCION", "monto": 2000.0}'
```

#### Transacciones para Cliente 2 (Bruno Lopez, ID: 2)
```bash
# Depósito de 3000.00
curl -X POST http://localhost:8080/transacciones \
  -H "Content-Type: application/json" \
  -d '{"clientId": 2, "tipo": "DEPOSITO", "monto": 3000.0}'

# Transferencia de 500.00
curl -X POST http://localhost:8080/transacciones \
  -H "Content-Type: application/json" \
  -d '{"clientId": 2, "tipo": "TRANSFERENCIA", "monto": 500.0}'
```

#### Transacciones para Cliente 3 (Carla Martinez, ID: 3)
```bash
# Depósito de 7000.00
curl -X POST http://localhost:8080/transacciones \
  -H "Content-Type: application/json" \
  -d '{"clientId": 3, "tipo": "DEPOSITO", "monto": 7000.0}'
```

#### Transacciones para Cliente 4 (Diego Fernandez, ID: 4)
```bash
# Depósito de 2600.00
curl -X POST http://localhost:8080/transacciones \
  -H "Content-Type: application/json" \
  -d '{"clientId": 4, "tipo": "DEPOSITO", "monto": 2600.0}'
```

### Listar todas las transacciones registradas
```bash
curl -X GET http://localhost:8080/transacciones
```

---

## 2. Endpoints de Consulta de BancoService (Consignas del Trabajo Práctico)

### Consigna 1a: Obtener clientes activos (Ana, Bruno, Diego)
```bash
curl -X GET http://localhost:8080/banco/clientes-activos
```

### Consigna 1b: Obtener nombres completos ("Nombre Apellido")
```bash
curl -X GET http://localhost:8080/banco/nombres-completos
```

### Consigna 1c: Obtener clientes ordenados por apellido (Fernandez, Garcia, Lopez, Martinez)
```bash
curl -X GET http://localhost:8080/banco/clientes-ordenados
```

### Consigna 2a: Obtener transacciones de un cliente específico (ej: Cliente ID 1)
```bash
curl -X GET http://localhost:8080/banco/transacciones/1
```

### Consigna 2b: Calcular saldos totales por cliente (suma de montos brutos)
```bash
curl -X GET http://localhost:8080/banco/saldos
```

### Consigna 2c: Obtener ID de cliente con mayor saldo (debería retornar "1" o "3", con $7000.0)
```bash
curl -X GET http://localhost:8080/banco/cliente-mayor-saldo
```

### Consigna 3a: Obtener todos los depósitos (lista plana de transacciones tipo "DEPOSITO")
```bash
curl -X GET http://localhost:8080/banco/todos-los-depositos
```

### Consigna 3b: Verificar si existe transacción mayor a un umbral (ej: 4000 -> true)
```bash
curl -X GET "http://localhost:8080/banco/existe-transaccion-mayor?umbral=4000"
```

### Consigna 3b (alternativo): Verificar si existe transacción mayor a un umbral (ej: 10000 -> false)
```bash
curl -X GET "http://localhost:8080/banco/existe-transaccion-mayor?umbral=10000"
```

### Consigna 3c: Calcular promedio de transacciones de un cliente (ej: Cliente ID 2 -> 1750.0)
```bash
curl -X GET http://localhost:8080/banco/promedio-transacciones/2
```
