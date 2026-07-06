package com.client.api.client;

import com.client.api.client.dto.ClientRequest;
import com.client.api.client.dto.ClientResponse;
import com.client.api.exception.ClientNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ClientService {

    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Transactional(readOnly = true)
    public List<ClientResponse> getClients() {
        return clientRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse getClientById(Long id) {
        return toResponse(getClientEntity(id));
    }

    @Transactional
    public ClientResponse addClient(ClientRequest request) {
        Client client = new Client();
        applyRequest(client, request);
        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public ClientResponse updateClient(Long id, ClientRequest request) {
        Client client = getClientEntity(id);
        applyRequest(client, request);
        return toResponse(clientRepository.save(client));
    }

    @Transactional
    public void deleteById(Long id) {
        Client client = getClientEntity(id);
        clientRepository.delete(client);
    }

    @Transactional(readOnly = true)
    public Client getClientEntity(Long id) {
        return clientRepository.findById(id)
            .orElseThrow(() -> new ClientNotFoundException(id));
    }

    private void applyRequest(Client client, ClientRequest request) {
        client.setNombre(request.nombre());
        client.setApellidoORazonSocial(request.apellidoORazonSocial());
        client.setDocumentoOCuit(request.documentoOCuit());
        client.setDireccion(request.direccion());
        client.setTelefono(request.telefono());
        client.setEmail(request.email());
        client.setTipoCliente(request.tipoCliente());
        client.setSaldoPendiente(request.saldoPendiente() == null ? 0.0 : request.saldoPendiente());
        client.setFechaAlta(request.fechaAlta() == null ? LocalDate.now() : request.fechaAlta());
        client.setActivo(request.activo() == null ? true : request.activo());
    }

    private ClientResponse toResponse(Client client) {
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
            client.getAccounts().size()
        );
    }
}
