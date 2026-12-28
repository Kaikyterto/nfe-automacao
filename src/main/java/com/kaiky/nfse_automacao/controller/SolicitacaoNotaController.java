package com.kaiky.nfse_automacao.controller;

import com.kaiky.nfse_automacao.dto.CriarSolicitacaoRequest;
import com.kaiky.nfse_automacao.dto.SolicitacaoNotaResponse;
import com.kaiky.nfse_automacao.dto.SolicitarEmissaoClienteRequest;
import com.kaiky.nfse_automacao.service.SolicitacaoNotaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/solicitacoes")
public class SolicitacaoNotaController {

    private final SolicitacaoNotaService solicitacaoService;

    public SolicitacaoNotaController(SolicitacaoNotaService solicitacaoService) {
        this.solicitacaoService = solicitacaoService;
    }

    @PostMapping
    public ResponseEntity<SolicitacaoNotaResponse> criar(
            @Valid @RequestBody CriarSolicitacaoRequest request
    ) {
        SolicitacaoNotaResponse response = solicitacaoService.criarSolicitacao(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{token}")
    public ResponseEntity<SolicitacaoNotaResponse> buscarPorToken(@PathVariable String token) {
        return ResponseEntity.ok(solicitacaoService.buscarPorToken(token));
    }

    @PostMapping("/{token}/emitir")
    public ResponseEntity<SolicitacaoNotaResponse> solicitarEmissao(
            @PathVariable String token,
            @Valid @RequestBody SolicitarEmissaoClienteRequest request
    ) {
        SolicitacaoNotaResponse response = solicitacaoService.solicitarEmissaoPorCliente(token, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/expirar-vencidas")
    public ResponseEntity<Map<String, Integer>> expirarVencidas() {
        int totalAtualizadas = solicitacaoService.expirarSolicitacoesVencidas();
        return ResponseEntity.ok(Map.of("expiradas", totalAtualizadas));
    }
}