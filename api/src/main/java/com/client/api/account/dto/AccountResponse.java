package com.client.api.account.dto;

import java.time.LocalDateTime;

public record AccountResponse(
    Long accountId,
    String numeroCuenta,
    String moneda,
    Double saldo,
    Double saldoEnPesos,
    Boolean activo,
    LocalDateTime fechaCreacion,
    LocalDateTime fechaModificacion,
    Long clientId,
    String clientName
) {
}
