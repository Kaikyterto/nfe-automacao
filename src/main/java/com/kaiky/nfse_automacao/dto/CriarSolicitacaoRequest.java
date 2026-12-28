package com.kaiky.nfse_automacao.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CriarSolicitacaoRequest(
        @NotBlank(message = "A descrição do serviço é obrigatória")
        @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres")
        String servicoDescricao,

        @Size(max = 20, message = "O código de serviço deve ter no máximo 20 caracteres")
        String codigoServico,

        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
        BigDecimal valor,

        OffsetDateTime expiresAt
) {}
