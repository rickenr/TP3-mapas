package com.client.api.transaccion;

import com.client.api.client.Client;
import com.client.api.client.ClientRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BancoService {

    private final ClientRepository clientRepository;
    private final TransaccionRepository transaccionRepository;

    public BancoService(ClientRepository clientRepository, TransaccionRepository transaccionRepository) {
        this.clientRepository = clientRepository;
        this.transaccionRepository = transaccionRepository;
    }

    // --- Auxiliar para agrupar transacciones por ID de cliente ---
    private Map<String, List<Transaccion>> obtenerMapaTransacciones() {
        return transaccionRepository.findAll().stream()
            .collect(Collectors.groupingBy(t -> String.valueOf(t.getClient().getId())));
    }

    // --- Consigna 1: Operaciones básicas con List ---

    public List<Client> obtenerClientesActivos() {
        return clientRepository.findAll().stream()
            .filter(c -> Boolean.TRUE.equals(c.getActivo()))
            .collect(Collectors.toList());
    }

    public List<String> obtenerNombresCompletos() {
        return clientRepository.findAll().stream()
            .map(c -> c.getNombre() + " " + (c.getApellidoORazonSocial() != null ? c.getApellidoORazonSocial() : ""))
            .collect(Collectors.toList());
    }

    public List<Client> obtenerClientesOrdenadosPorApellido() {
        return clientRepository.findAll().stream()
            .sorted(Comparator.comparing(
                Client::getApellidoORazonSocial,
                Comparator.nullsLast(String::compareTo)
            ))
            .collect(Collectors.toList());
    }

    // --- Consigna 2: Operaciones con Map ---

    public List<Transaccion> obtenerTransacciones(String clienteId) {
        Map<String, List<Transaccion>> transaccionesPorCliente = obtenerMapaTransacciones();
        return transaccionesPorCliente.getOrDefault(clienteId, List.of());
    }

    public Map<String, Double> calcularSaldosTotalesPorCliente() {
        Map<String, List<Transaccion>> transaccionesPorCliente = obtenerMapaTransacciones();
        Map<String, Double> resultado = new HashMap<>();
        transaccionesPorCliente.forEach((clienteId, lista) -> {
            double suma = lista.stream()
                .mapToDouble(Transaccion::getMonto)
                .sum();
            resultado.put(clienteId, suma);
        });
        return resultado;
    }

    public String obtenerClienteConMayorSaldo() {
        Map<String, Double> saldos = calcularSaldosTotalesPorCliente();
        return saldos.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse(null);
    }

    // --- Consigna 3: Streams avanzados ---

    public List<Transaccion> obtenerTodosLosDepositos() {
        Map<String, List<Transaccion>> transaccionesPorCliente = obtenerMapaTransacciones();
        return transaccionesPorCliente.values().stream()
            .flatMap(List::stream)
            .filter(t -> "DEPOSITO".equalsIgnoreCase(t.getTipo()))
            .collect(Collectors.toList());
    }

    public boolean existeTransaccionMayorA(double umbral) {
        Map<String, List<Transaccion>> transaccionesPorCliente = obtenerMapaTransacciones();
        return transaccionesPorCliente.values().stream()
            .flatMap(List::stream)
            .anyMatch(t -> t.getMonto() > umbral);
    }

    public double calcularPromedioTransacciones(String clienteId) {
        Map<String, List<Transaccion>> transaccionesPorCliente = obtenerMapaTransacciones();
        List<Transaccion> transacciones = transaccionesPorCliente.getOrDefault(clienteId, List.of());
        return transacciones.stream()
            .mapToDouble(Transaccion::getMonto)
            .average()
            .orElse(0.0);
    }
}
