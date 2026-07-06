package com.client.api.transaccion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record TransaccionRequest(
    @NotNull(message = "El ID del cliente es obligatorio")
    Long clientId,

    @NotBlank(message = "El tipo de transacción es obligatorio")
    String tipo, // "DEPOSITO", "EXTRACCION", "TRANSFERENCIA"

    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser positivo")
    Double monto,

    LocalDate fecha
) {
}
