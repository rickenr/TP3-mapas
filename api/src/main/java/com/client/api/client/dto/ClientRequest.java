package com.client.api.client.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record ClientRequest(
    @NotBlank(message = "El nombre es obligatorio")
    String nombre,

    String apellidoORazonSocial,

    @NotBlank(message = "El documento o CUIT es obligatorio")
    String documentoOCuit,

    String direccion,
    String telefono,

    @Email(message = "El email no tiene un formato valido")
    String email,

    String tipoCliente,
    Double saldoPendiente,
    LocalDate fechaAlta,
    Boolean activo
) {
}
