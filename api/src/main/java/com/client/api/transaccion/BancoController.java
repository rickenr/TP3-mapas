package com.client.api.transaccion;

import com.client.api.client.Client;
import com.client.api.client.dto.ClientResponse;
import com.client.api.transaccion.dto.TransaccionResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/banco")
public class BancoController {

    private final BancoService bancoService;

    public BancoController(BancoService bancoService) {
        this.bancoService = bancoService;
    }

    private ClientResponse toClientResponse(Client client) {
        return new ClientResponse(
            client.getId(),
            client.getNombre(),
            client.getApellidoORazonSocial(),
            client.getDocumentoOCuit(),
            client.getDireccion(),
            client.getTelefono(),
            client.getEmail(),
            client.getTipoCliente(),
            client.getActivo(),
            client.getSaldoPendiente(),
            client.getFechaAlta(),
            client.getAccounts() != null ? client.getAccounts().size() : 0
        );
    }

    private TransaccionResponse toTransaccionResponse(Transaccion t) {
        return new TransaccionResponse(
            t.getId(),
            t.getClient().getId(),
            t.getClient().getNombre(),
            t.getTipo(),
            t.getMonto(),
            t.getFecha()
        );
    }

    @Operation(summary = "Consigna 1a: Obtener clientes activos")
    @GetMapping("/clientes-activos")
    public List<ClientResponse> obtenerClientesActivos() {
        return bancoService.obtenerClientesActivos().stream()
            .map(this::toClientResponse)
            .toList();
    }

    @Operation(summary = "Consigna 1b: Obtener nombres completos de todos los clientes")
    @GetMapping("/nombres-completos")
    public List<String> obtenerNombresCompletos() {
        return bancoService.obtenerNombresCompletos();
    }

    @Operation(summary = "Consigna 1c: Obtener clientes ordenados por apellido")
    @GetMapping("/clientes-ordenados")
    public List<ClientResponse> obtenerClientesOrdenadosPorApellido() {
        return bancoService.obtenerClientesOrdenadosPorApellido().stream()
            .map(this::toClientResponse)
            .toList();
    }

    @Operation(summary = "Consigna 2a: Obtener transacciones de un cliente")
    @GetMapping("/transacciones/{clienteId}")
    public List<TransaccionResponse> obtenerTransacciones(@PathVariable String clienteId) {
        return bancoService.obtenerTransacciones(clienteId).stream()
            .map(this::toTransaccionResponse)
            .toList();
    }

    @Operation(summary = "Consigna 2b: Calcular saldos totales por cliente")
    @GetMapping("/saldos")
    public Map<String, Double> calcularSaldosTotalesPorCliente() {
        return bancoService.calcularSaldosTotalesPorCliente();
    }

    @Operation(summary = "Consigna 2c: Obtener cliente con mayor saldo")
    @GetMapping("/cliente-mayor-saldo")
    public String obtenerClienteConMayorSaldo() {
        return bancoService.obtenerClienteConMayorSaldo();
    }

    @Operation(summary = "Consigna 3a: Obtener todos los depósitos")
    @GetMapping("/todos-los-depositos")
    public List<TransaccionResponse> obtenerTodosLosDepositos() {
        return bancoService.obtenerTodosLosDepositos().stream()
            .map(this::toTransaccionResponse)
            .toList();
    }

    @Operation(summary = "Consigna 3b: Verificar si existe transacción mayor a un umbral")
    @GetMapping("/existe-transaccion-mayor")
    public boolean existeTransaccionMayorA(@RequestParam double umbral) {
        return bancoService.existeTransaccionMayorA(umbral);
    }

    @Operation(summary = "Consigna 3c: Calcular promedio de transacciones de un cliente")
    @GetMapping("/promedio-transacciones/{clienteId}")
    public double calcularPromedioTransacciones(@PathVariable String clienteId) {
        return bancoService.calcularPromedioTransacciones(clienteId);
    }
}
