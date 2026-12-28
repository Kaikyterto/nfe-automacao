package com.kaiky.nfse_automacao.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "solicitacoes_nota")
public class SolicitacaoNota {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empresa_emitente_id")
    private EmpresaEmitente empresaEmitente;

    @Column(nullable = false, unique = true, length = 64)
    private String token;

    @Column(name = "servico_descricao", nullable = false, columnDefinition = "TEXT")
    private String servicoDescricao;

    @Column(name = "codigo_servico", length = 20)
    private String codigoServico;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusSolicitacao status = StatusSolicitacao.PENDENTE;

    @Column(name = "cliente_documento", length = 18)
    private String clienteDocumento;

    @Column(name = "cliente_nome", length = 160)
    private String clienteNome;

    @Column(name = "cliente_email", length = 160)
    private String clienteEmail;

    @Column(name = "cliente_cep", length = 9)
    private String clienteCep;

    @Column(name = "cliente_logradouro", length = 180)
    private String clienteLogradouro;

    @Column(name = "cliente_numero", length = 30)
    private String clienteNumero;

    @Column(name = "cliente_bairro", length = 100)
    private String clienteBairro;

    @Column(name = "cliente_cidade", length = 100)
    private String clienteCidade;

    @Column(name = "cliente_uf", length = 2)
    private String clienteUf;

    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;

    @Column(name = "requested_at")
    private OffsetDateTime requestedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public EmpresaEmitente getEmpresaEmitente() {
        return empresaEmitente;
    }

    public void setEmpresaEmitente(EmpresaEmitente empresaEmitente) {
        this.empresaEmitente = empresaEmitente;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getServicoDescricao() {
        return servicoDescricao;
    }

    public void setServicoDescricao(String servicoDescricao) {
        this.servicoDescricao = servicoDescricao;
    }

    public String getCodigoServico() {
        return codigoServico;
    }

    public void setCodigoServico(String codigoServico) {
        this.codigoServico = codigoServico;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public StatusSolicitacao getStatus() {
        return status;
    }

    public void setStatus(StatusSolicitacao status) {
        this.status = status;
    }

    public String getClienteDocumento() {
        return clienteDocumento;
    }

    public void setClienteDocumento(String clienteDocumento) {
        this.clienteDocumento = clienteDocumento;
    }

    public String getClienteNome() {
        return clienteNome;
    }

    public void setClienteNome(String clienteNome) {
        this.clienteNome = clienteNome;
    }

    public String getClienteEmail() {
        return clienteEmail;
    }

    public void setClienteEmail(String clienteEmail) {
        this.clienteEmail = clienteEmail;
    }

    public String getClienteCep() {
        return clienteCep;
    }

    public void setClienteCep(String clienteCep) {
        this.clienteCep = clienteCep;
    }

    public String getClienteLogradouro() {
        return clienteLogradouro;
    }

    public void setClienteLogradouro(String clienteLogradouro) {
        this.clienteLogradouro = clienteLogradouro;
    }

    public String getClienteNumero() {
        return clienteNumero;
    }

    public void setClienteNumero(String clienteNumero) {
        this.clienteNumero = clienteNumero;
    }

    public String getClienteBairro() {
        return clienteBairro;
    }

    public void setClienteBairro(String clienteBairro) {
        this.clienteBairro = clienteBairro;
    }

    public String getClienteCidade() {
        return clienteCidade;
    }

    public void setClienteCidade(String clienteCidade) {
        this.clienteCidade = clienteCidade;
    }

    public String getClienteUf() {
        return clienteUf;
    }

    public void setClienteUf(String clienteUf) {
        this.clienteUf = clienteUf;
    }

    public OffsetDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(OffsetDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public OffsetDateTime getRequestedAt() {
        return requestedAt;
    }

    public void setRequestedAt(OffsetDateTime requestedAt) {
        this.requestedAt = requestedAt;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}