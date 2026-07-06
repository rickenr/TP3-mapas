package com.client.api.transaccion;

import com.client.api.client.Client;
import com.client.api.client.ClientRepository;
import com.client.api.exception.ClientNotFoundException;
import com.client.api.transaccion.dto.TransaccionRequest;
import com.client.api.transaccion.dto.TransaccionResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TransaccionService {

    private final TransaccionRepository transaccionRepository;
    private final ClientRepository clientRepository;

    public TransaccionService(TransaccionRepository transaccionRepository, ClientRepository clientRepository) {
        this.transaccionRepository = transaccionRepository;
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<TransaccionResponse> getTransacciones() {
        return transaccionRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public TransaccionResponse addTransaccion(TransaccionRequest request) {
        Client client = clientRepository.findById(request.clientId())
            .orElseThrow(() -> new ClientNotFoundException(request.clientId()));

        Transaccion transaccion = new Transaccion();
        transaccion.setClient(client);
        transaccion.setTipo(request.tipo().toUpperCase());
        transaccion.setMonto(request.monto());
        transaccion.setFecha(request.fecha() != null ? request.fecha() : LocalDate.now());

        Transaccion saved = transaccionRepository.save(transaccion);
        return toResponse(saved);
    }

    private TransaccionResponse toResponse(Transaccion t) {
        return new TransaccionResponse(
            t.getId(),
            t.getClient().getId(),
            t.getClient().getNombre(),
            t.getTipo(),
            t.getMonto(),
            t.getFecha()
        );
    }
}
