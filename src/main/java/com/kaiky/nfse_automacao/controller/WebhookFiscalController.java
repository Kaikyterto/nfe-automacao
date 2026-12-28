package com.kaiky.nfse_automacao.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kaiky.nfse_automacao.model.WebhookEvento;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/nfse")
public class WebhookFiscalController {

    private final ObjectMapper objectMapper;

    public WebhookFiscalController(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostMapping("/{provedor}")
    public ResponseEntity<?> receber(
            @PathVariable String provedor,
            @RequestHeader(value = "X-Webhook-Secret", required = false) String secret,
            @RequestBody Map<String, Object> payload
    ) throws Exception {
        // 1. Validar segredo/assinatura se configurado (retornar 401/403 se inválido)
        // 2. Serializar payload para JSON e montar/gravar WebhookEvento com chave de idempotência
        String rawJson = objectMapper.writeValueAsString(payload);

        // 3. Se evento já processado, retornar 200 OK sem reaplicar transição de estado
        // 4. Atualizar EmissaoFiscal / SolicitacaoNota (ex.: EMITIDA, ERRO, CANCELADA)

        WebhookEvento ignored = null; // placeholder até plugar o repository/service
        return ResponseEntity.ok(Map.of(
                "provedor", provedor.toLowerCase(),
                "status", "recebido",
                "tamanhoPayload", rawJson.length()
        ));
    }
}