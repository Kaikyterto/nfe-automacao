package com.kaiky.nfse_automacao.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "empresas_emitentes")
public class EmpresaEmitente {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 14)
    private String cnpj;

    @Column(name = "razao_social", nullable = false, length = 180)
    private String razaoSocial;

    @Column(name = "inscricao_municipal", nullable = false, length = 40)
    private String inscricaoMunicipal;

    @Column(name = "codigo_municipio", nullable = false, length = 7)
    private String codigoMunicipio;

    @Column(nullable = false, length = 40)
    private String provedor = "focus";

    @Column(name = "token_criptografado", columnDefinition = "TEXT")
    private String tokenCriptografado;

    @Column(name = "certificado_valido_ate")
    private OffsetDateTime certificadoValidoAte;

    @Column(nullable = false)
    private boolean ativo = true;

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

    public void setId(UUID id) {
        this.id = id;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getInscricaoMunicipal() {
        return inscricaoMunicipal;
    }

    public void setInscricaoMunicipal(String inscricaoMunicipal) {
        this.inscricaoMunicipal = inscricaoMunicipal;
    }

    public String getCodigoMunicipio() {
        return codigoMunicipio;
    }

    public void setCodigoMunicipio(String codigoMunicipio) {
        this.codigoMunicipio = codigoMunicipio;
    }

    public String getProvedor() {
        return provedor;
    }

    public void setProvedor(String provedor) {
        this.provedor = provedor;
    }

    public String getTokenCriptografado() {
        return tokenCriptografado;
    }

    public void setTokenCriptografado(String tokenCriptografado) {
        this.tokenCriptografado = tokenCriptografado;
    }

    public OffsetDateTime getCertificadoValidoAte() {
        return certificadoValidoAte;
    }

    public void setCertificadoValidoAte(OffsetDateTime certificadoValidoAte) {
        this.certificadoValidoAte = certificadoValidoAte;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}