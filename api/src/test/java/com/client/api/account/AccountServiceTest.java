package com.client.api.account;

import com.client.api.account.dto.AccountRequest;
import com.client.api.account.dto.AccountResponse;
import com.client.api.client.Client;
import com.client.api.client.ClientRepository;
import com.client.api.dolar.Dolar;
import com.client.api.dolar.DolarClient;
import com.client.api.exception.AccountNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private DolarClient dolarClient;

    @InjectMocks
    private AccountService accountService;

    @Test
    void obtieneCuentaEnDolaresConSaldoConvertidoAPesos() {
        Client client = buildClient();
        Account account = buildAccount(client, "USD", 20.0);
        Dolar dolar = new Dolar();
        dolar.setCompra(1200.0);

        when(accountRepository.findById(10L)).thenReturn(Optional.of(account));
        when(dolarClient.getDolarMep()).thenReturn(dolar);

        AccountResponse response = accountService.getAccountById(10L);

        assertThat(response.saldoEnPesos()).isEqualTo(24000.0);
        assertThat(response.clientId()).isEqualTo(1L);
    }

    @Test
    void obtieneCuentaEnPesosSinConsultarDolarApi() {
        Client client = buildClient();
        Account account = buildAccount(client, "ARS", 5000.0);

        when(accountRepository.findById(10L)).thenReturn(Optional.of(account));

        AccountResponse response = accountService.getAccountById(10L);

        assertThat(response.saldoEnPesos()).isEqualTo(5000.0);
        verifyNoInteractions(dolarClient);
    }

    @Test
    void lanzaExcepcionCustomCuandoNoExisteLaCuenta() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getAccountById(99L))
            .isInstanceOf(AccountNotFoundException.class)
            .hasMessageContaining("99");
    }

    @Test
    void creaCuentaEnPesosParaClienteExistente() {
        Client client = buildClient();
        AccountRequest request = new AccountRequest("0001-0002", "ars", 1500.0, 1L, true);

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(accountRepository.save(any(Account.class))).thenAnswer(invocation -> {
            Account saved = invocation.getArgument(0);
            saved.setAccountId(25L);
            return saved;
        });

        AccountResponse response = accountService.addAccount(request);

        assertThat(response.accountId()).isEqualTo(25L);
        assertThat(response.moneda()).isEqualTo("ARS");
        assertThat(response.saldoEnPesos()).isEqualTo(1500.0);
        verifyNoInteractions(dolarClient);
    }

    private Client buildClient() {
        Client client = new Client();
        client.setId(1L);
        client.setNombre("Ana");
        return client;
    }

    private Account buildAccount(Client client, String moneda, Double saldo) {
        Account account = new Account();
        account.setAccountId(10L);
        account.setNumeroCuenta("0001-0001");
        account.setMoneda(moneda);
        account.setSaldo(saldo);
        account.setActivo(true);
        account.setClient(client);
        return account;
    }
}
