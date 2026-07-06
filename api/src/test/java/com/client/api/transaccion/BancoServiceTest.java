package com.client.api.transaccion;

import com.client.api.client.Client;
import com.client.api.client.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BancoServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private TransaccionRepository transaccionRepository;

    @InjectMocks
    private BancoService bancoService;

    private Client client1;
    private Client client2;
    private Client client3;
    private Client client4;

    private Transaccion t1;
    private Transaccion t2;
    private Transaccion t3;
    private Transaccion t4;
    private Transaccion t5;
    private Transaccion t6;

    @BeforeEach
    void setUp() {
        // Inicializar Clientes similares a los del PDF
        client1 = new Client();
        client1.setId(1L);
        client1.setNombre("Ana");
        client1.setApellidoORazonSocial("Garcia");
        client1.setActivo(true);

        client2 = new Client();
        client2.setId(2L);
        client2.setNombre("Bruno");
        client2.setApellidoORazonSocial("Lopez");
        client2.setActivo(true);

        client3 = new Client();
        client3.setId(3L);
        client3.setNombre("Carla");
        client3.setApellidoORazonSocial("Martinez");
        client3.setActivo(false); // Inactivo

        client4 = new Client();
        client4.setId(4L);
        client4.setNombre("Diego");
        client4.setApellidoORazonSocial("Fernandez");
        client4.setActivo(true);

        // Inicializar Transacciones
        // C001 (client1) -> 5000 DEPOSITO, 2000 EXTRACCION = 7000 total (suma absoluta)
        t1 = new Transaccion(client1, "DEPOSITO", 5000.0, LocalDate.now());
        t1.setId(10L);
        t2 = new Transaccion(client1, "EXTRACCION", 2000.0, LocalDate.now());
        t2.setId(11L);

        // C002 (client2) -> 3000 DEPOSITO, 500 TRANSFERENCIA = 3500 total
        t3 = new Transaccion(client2, "DEPOSITO", 3000.0, LocalDate.now());
        t3.setId(12L);
        t4 = new Transaccion(client2, "TRANSFERENCIA", 500.0, LocalDate.now());
        t4.setId(13L);

        // C003 (client3) -> 7000 DEPOSITO = 7000 total
        t5 = new Transaccion(client3, "DEPOSITO", 7000.0, LocalDate.now());
        t5.setId(14L);

        // C004 (client4) -> 2600 DEPOSITO = 2600 total
        t6 = new Transaccion(client4, "DEPOSITO", 2600.0, LocalDate.now());
        t6.setId(15L);
    }

    @Test
    void consigna1a_obtieneSoloClientesActivos() {
        when(clientRepository.findAll()).thenReturn(List.of(client1, client2, client3, client4));

        List<Client> activos = bancoService.obtenerClientesActivos();

        assertThat(activos).hasSize(3);
        assertThat(activos).containsExactlyInAnyOrder(client1, client2, client4);
    }

    @Test
    void consigna1b_obtieneNombresCompletos() {
        when(clientRepository.findAll()).thenReturn(List.of(client1, client2, client3, client4));

        List<String> nombres = bancoService.obtenerNombresCompletos();

        assertThat(nombres).containsExactly("Ana Garcia", "Bruno Lopez", "Carla Martinez", "Diego Fernandez");
    }

    @Test
    void consigna1c_obtieneClientesOrdenadosPorApellido() {
        when(clientRepository.findAll()).thenReturn(List.of(client1, client2, client3, client4));

        List<Client> ordenados = bancoService.obtenerClientesOrdenadosPorApellido();

        assertThat(ordenados).containsExactly(client4, client1, client2, client3); // Fernandez, Garcia, Lopez, Martinez
    }

    @Test
    void consigna2a_obtieneTransaccionesDeUnCliente() {
        when(transaccionRepository.findAll()).thenReturn(List.of(t1, t2, t3, t4, t5, t6));

        List<Transaccion> txs = bancoService.obtenerTransacciones("1");

        assertThat(txs).hasSize(2);
        assertThat(txs).containsExactlyInAnyOrder(t1, t2);

        List<Transaccion> txsInexistente = bancoService.obtenerTransacciones("999");
        assertThat(txsInexistente).isEmpty();
    }

    @Test
    void consigna2b_calculaSaldosTotalesPorCliente() {
        when(transaccionRepository.findAll()).thenReturn(List.of(t1, t2, t3, t4, t5, t6));

        Map<String, Double> saldos = bancoService.calcularSaldosTotalesPorCliente();

        assertThat(saldos).hasSize(4);
        assertThat(saldos.get("1")).isEqualTo(7000.0);
        assertThat(saldos.get("2")).isEqualTo(3500.0);
        assertThat(saldos.get("3")).isEqualTo(7000.0);
        assertThat(saldos.get("4")).isEqualTo(2600.0);
    }

    @Test
    void consigna2c_obtieneClienteConMayorSaldo() {
        when(transaccionRepository.findAll()).thenReturn(List.of(t1, t2, t3, t4, t5, t6));

        String mayor = bancoService.obtenerClienteConMayorSaldo();

        // 1 o 3 tienen saldo 7000.0 (cualquiera es válido según consigna)
        assertThat(mayor).isIn("1", "3");
    }

    @Test
    void consigna3a_obtieneTodosLosDepositos() {
        when(transaccionRepository.findAll()).thenReturn(List.of(t1, t2, t3, t4, t5, t6));

        List<Transaccion> depositos = bancoService.obtenerTodosLosDepositos();

        assertThat(depositos).hasSize(4);
        assertThat(depositos).containsExactlyInAnyOrder(t1, t3, t5, t6);
    }

    @Test
    void consigna3b_verificaExisteTransaccionMayorA() {
        when(transaccionRepository.findAll()).thenReturn(List.of(t1, t2, t3, t4, t5, t6));

        assertThat(bancoService.existeTransaccionMayorA(4000.0)).isTrue(); // t1 de 5000 o t5 de 7000
        assertThat(bancoService.existeTransaccionMayorA(10000.0)).isFalse();
    }

    @Test
    void consigna3c_calculaPromedioTransacciones() {
        when(transaccionRepository.findAll()).thenReturn(List.of(t1, t2, t3, t4, t5, t6));

        double promedioC002 = bancoService.calcularPromedioTransacciones("2");
        assertThat(promedioC002).isEqualTo(1750.0); // (3000 + 500) / 2

        double promedioInexistente = bancoService.calcularPromedioTransacciones("999");
        assertThat(promedioInexistente).isEqualTo(0.0);
    }
}
