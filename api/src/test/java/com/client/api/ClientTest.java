package com.client.api;

import com.client.api.client.Client;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ClientTest {

    @Test
    void clienteConAltaDentroDelUmbralEsReciente() {
        Client client = new Client();
        client.setFechaAlta(LocalDate.now().minusDays(10));

        assertThat(client.esClienteReciente(35)).isTrue();
    }

    @Test
    void clienteConAltaFueraDelUmbralNoEsReciente() {
        Client client = new Client();
        client.setFechaAlta(LocalDate.now().minusDays(60));

        assertThat(client.esClienteReciente(35)).isFalse();
    }
}
