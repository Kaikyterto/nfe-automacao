package com.kaiky.nfse_automacao.service;

import com.kaiky.nfse_automacao.dto.CriarSolicitacaoRequest;
import com.kaiky.nfse_automacao.dto.SolicitacaoNotaResponse;
import com.kaiky.nfse_automacao.dto.SolicitarEmissaoClienteRequest;
import com.kaiky.nfse_automacao.model.SolicitacaoNota;
import com.kaiky.nfse_automacao.model.StatusSolicitacao;
import com.kaiky.nfse_automacao.repository.SolicitacaoNotaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.NoSuchElementException;

@Service
public class SolicitacaoNotaService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final SolicitacaoNotaRepository solicitacaoRepository;
    private final EmissaoFiscalService emissaoFiscalService;

    public SolicitacaoNotaService(
            SolicitacaoNotaRepository solicitacaoRepository,
            EmissaoFiscalService emissaoFiscalService
    ) {
        this.solicitacaoRepository = solicitacaoRepository;
        this.emissaoFiscalService = emissaoFiscalService;
    }

    @Transactional
    public SolicitacaoNotaResponse criarSolicitacao(CriarSolicitacaoRequest request) {
        SolicitacaoNota entidade = new SolicitacaoNota();
        entidade.setToken(gerarTokenSeguro());
        entidade.setServicoDescricao(request.servicoDescricao().trim());
        entidade.setCodigoServico(normalizarTexto(request.codigoServico()));
        entidade.setValor(request.valor());
        entidade.setStatus(StatusSolicitacao.PENDENTE);
        entidade.setExpiresAt(request.expiresAt());

        SolicitacaoNota salva = solicitacaoRepository.save(entidade);
        return toResponse(salva);
    }

    @Transactional(readOnly = true)
    public SolicitacaoNotaResponse buscarPorToken(String token) {
        SolicitacaoNota solicitacao = buscarEntidadePorToken(token);
        return toResponse(solicitacao);
    }

    @Transactional
    public SolicitacaoNotaResponse solicitarEmissaoPorCliente(
            String token,
            SolicitarEmissaoClienteRequest request
    ) {
        SolicitacaoNota solicitacao = buscarEntidadePorToken(token);

        if (solicitacao.getExpiresAt() != null && solicitacao.getExpiresAt().isBefore(OffsetDateTime.now())) {
            solicitacao.setStatus(StatusSolicitacao.CANCELADA);
            solicitacaoRepository.save(solicitacao);
            throw new IllegalStateException("Este link de solicitação de NFS-e expirou.");
        }

        if (solicitacao.getStatus() != StatusSolicitacao.PENDENTE
                && solicitacao.getStatus() != StatusSolicitacao.ERRO) {
            throw new IllegalStateException(
                    "Solicitação não pode ser emitida no status atual: " + solicitacao.getStatus()
            );
        }

        solicitacao.setClienteDocumento(somenteDigitos(request.clienteDocumento()));
        solicitacao.setClienteNome(request.clienteNome().trim());
        solicitacao.setClienteEmail(request.clienteEmail().trim().toLowerCase());
        solicitacao.setClienteCep(normalizarCep(request.clienteCep()));
        solicitacao.setClienteLogradouro(normalizarTexto(request.clienteLogradouro()));
        solicitacao.setClienteNumero(normalizarTexto(request.clienteNumero()));
        solicitacao.setClienteBairro(normalizarTexto(request.clienteBairro()));
        solicitacao.setClienteCidade(normalizarTexto(request.clienteCidade()));
        solicitacao.setClienteUf(normalizarUf(request.clienteUf()));
        solicitacao.setRequestedAt(OffsetDateTime.now());
        solicitacao.setStatus(StatusSolicitacao.PROCESSANDO);

        SolicitacaoNota atualizada = solicitacaoRepository.save(solicitacao);
        emissaoFiscalService.iniciarTentativaEmissao(atualizada);

        return toResponse(atualizada);
    }

    @Transactional
    public int expirarSolicitacoesVencidas() {
        return solicitacaoRepository.expirarPendentesVencidas(
                StatusSolicitacao.CANCELADA,
                OffsetDateTime.now()
        );
    }

    public SolicitacaoNota buscarEntidadePorToken(String token) {
        return solicitacaoRepository.findByToken(token)
                .orElseThrow(() -> new NoSuchElementException("Solicitação não encontrada para o token informado."));
    }

    private String gerarTokenSeguro() {
        byte[] bytes = new byte[24];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String normalizarTexto(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private String somenteDigitos(String valor) {
        if (valor == null) {
            return null;
        }
        return valor.replaceAll("\\D", "");
    }

    private String normalizarCep(String cep) {
        String digitos = somenteDigitos(cep);
        if (digitos == null || digitos.isBlank()) {
            return null;
        }
        return digitos;
    }

    private String normalizarUf(String uf) {
        if (uf == null || uf.isBlank()) {
            return null;
        }
        String limpa = uf.trim().toUpperCase();
        if (!limpa.matches("^[A-Z]{2}$")) {
            throw new IllegalArgumentException("UF inválida: deve conter 2 letras.");
        }
        return limpa;
    }

    private SolicitacaoNotaResponse toResponse(SolicitacaoNota s) {
        return new SolicitacaoNotaResponse(
                s.getId(),
                s.getToken(),
                s.getServicoDescricao(),
                s.getCodigoServico(),
                s.getValor(),
                s.getStatus(),
                s.getClienteNome(),
                s.getClienteEmail(),
                s.getExpiresAt(),
                s.getRequestedAt(),
                s.getCreatedAt()
        );
    }
}
