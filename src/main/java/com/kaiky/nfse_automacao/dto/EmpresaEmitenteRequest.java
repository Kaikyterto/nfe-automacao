package com.kaiky.nfse_automacao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.OffsetDateTime;

public record EmpresaEmitenteRequest(
        @NotBlank(message = "O CNPJ é obrigatório")
        @Size(min = 14, max = 18, message = "CNPJ inválido")
        String cnpj,

        @NotBlank(message = "A razão social é obrigatória")
        @Size(max = 180)
        String razaoSocial,

        @NotBlank(message = "A inscrição municipal é obrigatória")
        @Size(max = 40)
        String inscricaoMunicipal,

        @NotBlank(message = "O código do município (IBGE) é obrigatório")
        @Size(min = 7, max = 7, message = "Código IBGE deve ter 7 dígitos")
        String codigoMunicipio,

        @Size(max = 40)
        String provedor,

        String tokenProvedor,

        OffsetDateTime certificadoValidoAte,

        Boolean ativo
) {}
