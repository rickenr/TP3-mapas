package com.client.api.exception;

public class ClientNotFoundException extends RuntimeException {

    public ClientNotFoundException(Long id) {
        super("No se encontro el cliente con id " + id);
    }
}
