package com.client.api.transaccion.dto;

import java.time.LocalDate;

public record TransaccionResponse(
    Long id,
    Long clientId,
    String clientNombre,
    String tipo,
    Double monto,
    LocalDate fecha
) {
}
