package com.kaiky.nfse_automacao.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SolicitarEmissaoClienteRequest(
        @NotBlank(message = "CPF ou CNPJ é obrigatório")
        @Size(max = 18, message = "Documento inválido")
        String clienteDocumento,

        @NotBlank(message = "Nome ou razão social é obrigatório")
        @Size(max = 160, message = "Nome deve ter no máximo 160 caracteres")
        String clienteNome,

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 160, message = "E-mail deve ter no máximo 160 caracteres")
        String clienteEmail,

        @Size(max = 9, message = "CEP inválido")
        String clienteCep,

        @Size(max = 180, message = "Logradouro deve ter no máximo 180 caracteres")
        String clienteLogradouro,

        @Size(max = 30, message = "Número deve ter no máximo 30 caracteres")
        String clienteNumero,

        @Size(max = 100, message = "Bairro deve ter no máximo 100 caracteres")
        String clienteBairro,

        @Size(max = 100, message = "Cidade deve ter no máximo 100 caracteres")
        String clienteCidade,

        @Pattern(regexp = "^[A-Za-z]{2}$", message = "UF deve conter 2 letras")
        String clienteUf
) {}
