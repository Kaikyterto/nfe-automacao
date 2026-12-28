package com.kaiky.nfse_automacao.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "webhook_eventos")
public class WebhookEvento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 40)
    private String provedor;

    @Column(name = "evento_externo_id", nullable = false, unique = true, length = 120)
    private String eventoExternoId;

    @Column(name = "referencia_externa", length = 100)
    private String referenciaExterna;

    @Column(name = "payload_json", nullable = false, columnDefinition = "TEXT")
    private String payloadJson;

    @Column(nullable = false)
    private boolean processado = false;

    @Column(name = "recebido_em", nullable = false, updatable = false)
    private OffsetDateTime recebidoEm;

    @PrePersist
    protected void onCreate() {
        this.recebidoEm = OffsetDateTime.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getProvedor() {
        return provedor;
    }

    public void setProvedor(String provedor) {
        this.provedor = provedor;
    }

    public String getEventoExternoId() {
        return eventoExternoId;
    }

    public void setEventoExternoId(String eventoExternoId) {
        this.eventoExternoId = eventoExternoId;
    }

    public String getReferenciaExterna() {
        return referenciaExterna;
    }

    public void setReferenciaExterna(String referenciaExterna) {
        this.referenciaExterna = referenciaExterna;
    }

    public String getPayloadJson() {
        return payloadJson;
    }

    public void setPayloadJson(String payloadJson) {
        this.payloadJson = payloadJson;
    }

    public boolean isProcessado() {
        return processado;
    }

    public void setProcessado(boolean processado) {
        this.processado = processado;
    }

    public OffsetDateTime getRecebidoEm() {
        return recebidoEm;
    }
}
