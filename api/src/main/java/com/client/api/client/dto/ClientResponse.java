package com.client.api.client.dto;

import java.time.LocalDate;

public record ClientResponse(
    Long id,
    String nombre,
    String apellidoORazonSocial,
    String documentoOCuit,
    String direccion,
    String telefono,
    String email,
    String tipoCliente,
    Boolean activo,
    Double saldoPendiente,
    LocalDate fechaAlta,
    int cantidadCuentas
) {
}
