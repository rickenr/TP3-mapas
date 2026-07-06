package com.client.api.account;

import com.client.api.account.dto.AccountRequest;
import com.client.api.account.dto.AccountResponse;
import com.client.api.client.Client;
import com.client.api.client.ClientRepository;
import com.client.api.dolar.Dolar;
import com.client.api.dolar.DolarClient;
import com.client.api.exception.AccountNotFoundException;
import com.client.api.exception.ClientNotFoundException;
import com.client.api.exception.DolarApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final ClientRepository clientRepository;
    private final DolarClient dolarClient;

    public AccountService(
        AccountRepository accountRepository,
        ClientRepository clientRepository,
        DolarClient dolarClient
    ) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
        this.dolarClient = dolarClient;
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAccounts() {
        List<Account> accounts = accountRepository.findAll();
        Double cotizacionCompra = needsDolarMep(accounts) ? getCotizacionCompraMep() : 1.0;
        return accounts.stream()
            .map(account -> toResponse(account, cotizacionCompra))
            .toList();
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long id) {
        Account account = getAccountEntity(id);
        Double cotizacionCompra = isUsd(account) ? getCotizacionCompraMep() : 1.0;
        return toResponse(account, cotizacionCompra);
    }

    @Transactional
    public AccountResponse addAccount(AccountRequest request) {
        Client client = clientRepository.findById(request.clientId())
            .orElseThrow(() -> new ClientNotFoundException(request.clientId()));

        Account account = new Account();
        applyRequest(account, request);
        account.setClient(client);

        Account savedAccount = accountRepository.save(account);
        Double cotizacionCompra = isUsd(savedAccount) ? getCotizacionCompraMep() : 1.0;
        return toResponse(savedAccount, cotizacionCompra);
    }

    @Transactional
    public AccountResponse updateAccount(Long id, AccountRequest request) {
        Account account = getAccountEntity(id);
        Client client = clientRepository.findById(request.clientId())
            .orElseThrow(() -> new ClientNotFoundException(request.clientId()));

        applyRequest(account, request);
        account.setClient(client);

        Account savedAccount = accountRepository.save(account);
        Double cotizacionCompra = isUsd(savedAccount) ? getCotizacionCompraMep() : 1.0;
        return toResponse(savedAccount, cotizacionCompra);
    }

    @Transactional
    public void deleteAccount(Long id) {
        Account account = getAccountEntity(id);
        accountRepository.delete(account);
    }

    private Account getAccountEntity(Long id) {
        return accountRepository.findById(id)
            .orElseThrow(() -> new AccountNotFoundException(id));
    }

    private void applyRequest(Account account, AccountRequest request) {
        account.setNumeroCuenta(request.numeroCuenta());
        account.setMoneda(request.moneda().toUpperCase());
        account.setSaldo(request.saldo());
        account.setActivo(request.activo() == null ? true : request.activo());
    }

    private boolean needsDolarMep(List<Account> accounts) {
        return accounts.stream().anyMatch(this::isUsd);
    }

    private boolean isUsd(Account account) {
        return "USD".equalsIgnoreCase(account.getMoneda());
    }

    private Double getCotizacionCompraMep() {
        Dolar dolar = dolarClient.getDolarMep();
        if (dolar == null || dolar.getCompra() == null) {
            throw new DolarApiException("La cotizacion del dolar MEP no tiene valor de compra");
        }
        return dolar.getCompra();
    }

    private AccountResponse toResponse(Account account, Double cotizacionCompra) {
        Client client = account.getClient();
        return new AccountResponse(
            account.getAccountId(),
            account.getNumeroCuenta(),
            account.getMoneda(),
            account.getSaldo(),
            account.calcularSaldoEnPesos(cotizacionCompra),
            account.getActivo(),
            account.getFechaCreacion(),
            account.getFechaModificacion(),
            client.getId(),
            client.getNombre()
        );
    }
}
