package com.client.api.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record AccountRequest(
    @NotBlank(message = "El numero de cuenta es obligatorio")
    String numeroCuenta,

    @NotBlank(message = "La moneda es obligatoria")
    String moneda,

    @NotNull(message = "El saldo es obligatorio")
    @PositiveOrZero(message = "El saldo no puede ser negativo")
    Double saldo,

    @NotNull(message = "El cliente es obligatorio")
    Long clientId,

    Boolean activo
) {
}
