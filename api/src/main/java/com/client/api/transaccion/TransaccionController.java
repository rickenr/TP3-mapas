package com.client.api.transaccion;

import com.client.api.transaccion.dto.TransaccionRequest;
import com.client.api.transaccion.dto.TransaccionResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/transacciones")
public class TransaccionController {

    private final TransaccionService transaccionService;

    public TransaccionController(TransaccionService transaccionService) {
        this.transaccionService = transaccionService;
    }

    @Operation(summary = "Listar todas las transacciones")
    @GetMapping
    public List<TransaccionResponse> getTransacciones() {
        return transaccionService.getTransacciones();
    }

    @Operation(summary = "Registrar una nueva transacción")
    @PostMapping
    public ResponseEntity<TransaccionResponse> addTransaccion(@Valid @RequestBody TransaccionRequest request) {
        TransaccionResponse response = transaccionService.addTransaccion(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
