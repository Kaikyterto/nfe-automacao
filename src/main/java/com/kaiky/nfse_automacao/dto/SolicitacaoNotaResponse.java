package com.kaiky.nfse_automacao.dto;

import com.kaiky.nfse_automacao.model.StatusSolicitacao;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record SolicitacaoNotaResponse(
        UUID id,
        String token,
        String servicoDescricao,
        String codigoServico,
        BigDecimal valor,
        StatusSolicitacao status,
        String clienteNome,
        String clienteEmail,
        OffsetDateTime expiresAt,
        OffsetDateTime requestedAt,
        OffsetDateTime createdAt
) {}
