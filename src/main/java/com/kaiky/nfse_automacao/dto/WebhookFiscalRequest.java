package com.kaiky.nfse_automacao.dto;

import jakarta.validation.constraints.NotBlank;

public record WebhookFiscalRequest(
        @NotBlank(message = "Provedor é obrigatório")
        String provedor,

        @NotBlank(message = "ID externo do evento é obrigatório")
        String eventoExternoId,

        @NotBlank(message = "Referência externa é obrigatória")
        String referenciaExterna,

        @NotBlank(message = "Status do provedor é obrigatório")
        String statusProvedor,

        String numeroNfse,
        String codigoVerificacao,
        String pdfUrl,
        String xmlUrl,
        String mensagemErro
) {}
