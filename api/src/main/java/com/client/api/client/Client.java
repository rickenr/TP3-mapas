package com.client.api.client;

import com.client.api.account.Account;
import com.client.api.common.EntidadActiva;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "client")
public class Client extends EntidadActiva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @Column(name = "apellidorazon_social")
    private String apellidoORazonSocial;

    @Column(name = "documentocuit")
    private String documentoOCuit;

    private String direccion;
    private String telefono;
    private String email;

    @Column(name = "tipo_cliente")
    private String tipoCliente;     // persona FISICA o EMPRESA

    @Column(name = "saldo_pendiente")
    private double saldoPendiente;  // deuda acumulada en pesos

    @Column(name = "fecha_alta")
    private LocalDate fechaAlta;    // fecha de registro en el sistema

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Account> accounts = new ArrayList<>();

    public Client() {
    }

    public boolean esClienteReciente(int diasUmbral) {
        if (fechaAlta == null) {
            return false;
        }
        return !fechaAlta.isBefore(LocalDate.now().minusDays(diasUmbral));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidoORazonSocial() {
        return apellidoORazonSocial;
    }

    public void setApellidoORazonSocial(String apellidoORazonSocial) {
        this.apellidoORazonSocial = apellidoORazonSocial;
    }

    public String getDocumentoOCuit() {
        return documentoOCuit;
    }

    public void setDocumentoOCuit(String documentoOCuit) {
        this.documentoOCuit = documentoOCuit;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTipoCliente() {
        return tipoCliente;
    }

    public void setTipoCliente(String tipoCliente) {
        this.tipoCliente = tipoCliente;
    }

    public double getSaldoPendiente() {
        return saldoPendiente;
    }

    public void setSaldoPendiente(double saldoPendiente) {
        this.saldoPendiente = saldoPendiente;
    }

    public LocalDate getFechaAlta() {
        return fechaAlta;
    }

    public void setFechaAlta(LocalDate fechaAlta) {
        this.fechaAlta = fechaAlta;
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts;
    }
}
