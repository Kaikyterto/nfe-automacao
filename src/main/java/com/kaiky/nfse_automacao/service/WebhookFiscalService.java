package com.kaiky.nfse_automacao.service;

import com.kaiky.nfse_automacao.dto.WebhookFiscalRequest;
import com.kaiky.nfse_automacao.model.EmissaoFiscal;
import com.kaiky.nfse_automacao.model.SolicitacaoNota;
import com.kaiky.nfse_automacao.model.StatusSolicitacao;
import com.kaiky.nfse_automacao.model.WebhookEvento;
import com.kaiky.nfse_automacao.repository.EmissaoFiscalRepository;
import com.kaiky.nfse_automacao.repository.SolicitacaoNotaRepository;
import com.kaiky.nfse_automacao.repository.WebhookEventoRepository;
import java.util.Locale;
import java.util.NoSuchElementException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WebhookFiscalService {

    private final WebhookEventoRepository webhookRepository;
    private final EmissaoFiscalRepository emissaoRepository;
    private final SolicitacaoNotaRepository solicitacaoRepository;

    public WebhookFiscalService(
            WebhookEventoRepository webhookRepository,
            EmissaoFiscalRepository emissaoRepository,
            SolicitacaoNotaRepository solicitacaoRepository
    ) {
        this.webhookRepository = webhookRepository;
        this.emissaoRepository = emissaoRepository;
        this.solicitacaoRepository = solicitacaoRepository;
    }

    @Transactional
    public void processarEvento(WebhookFiscalRequest request, String payloadJsonBruto) {
        String provedor = request.provedor().trim().toUpperCase(Locale.ROOT);
        String eventoExternoId = request.eventoExternoId().trim();
        String referenciaExterna = request.referenciaExterna().trim();
        String statusUpper = request.statusProvedor().trim().toUpperCase(Locale.ROOT);

        if (webhookRepository.existsByEventoExternoId(eventoExternoId)) {
            return;
        }

        WebhookEvento evento = new WebhookEvento();
        evento.setProvedor(provedor);
        evento.setEventoExternoId(eventoExternoId);
        evento.setReferenciaExterna(referenciaExterna);
        evento.setPayloadJson(payloadJsonBruto);
        evento.setProcessado(false);

        try {
            webhookRepository.saveAndFlush(evento);
        } catch (DataIntegrityViolationException ex) {
            return;
        }

        EmissaoFiscal emissao = emissaoRepository
                .findByReferenciaExternaComSolicitacao(referenciaExterna)
                .orElseThrow(() -> new NoSuchElementException(
                        "Emissão não encontrada para referência: " + referenciaExterna
                ));

        SolicitacaoNota solicitacao = emissao.getSolicitacao();
        boolean jaAutorizada = solicitacao != null && solicitacao.getStatus() == StatusSolicitacao.AUTORIZADA;
        boolean autorizadaAgora = "AUTORIZADA".equals(statusUpper)
                || "CONCLUIDO".equals(statusUpper)
                || "EMITIDA".equals(statusUpper);

        emissao.setStatusProvedor(statusUpper);
        if (request.numeroNfse() != null && !request.numeroNfse().isBlank()) {
            emissao.setNumeroNfse(request.numeroNfse());
        }
        if (request.codigoVerificacao() != null && !request.codigoVerificacao().isBlank()) {
            emissao.setCodigoVerificacao(request.codigoVerificacao());
        }
        if (request.pdfUrl() != null && !request.pdfUrl().isBlank()) {
            emissao.setPdfUrl(request.pdfUrl());
        }
        if (request.xmlUrl() != null && !request.xmlUrl().isBlank()) {
            emissao.setXmlUrl(request.xmlUrl());
        }
        if (autorizadaAgora) {
            emissao.setMensagemErro(null);
        } else if (request.mensagemErro() != null && !request.mensagemErro().isBlank()) {
            emissao.setMensagemErro(request.mensagemErro());
        }
        emissaoRepository.save(emissao);

        if (solicitacao != null) {
            if (autorizadaAgora) {
                solicitacao.setStatus(StatusSolicitacao.AUTORIZADA);
                solicitacaoRepository.save(solicitacao);
            } else if (("ERRO".equals(statusUpper) || "REJEITADA".equals(statusUpper)) && !jaAutorizada) {
                solicitacao.setStatus(StatusSolicitacao.ERRO);
                solicitacaoRepository.save(solicitacao);
            }
        }

        evento.setProcessado(true);
        webhookRepository.save(evento);
    }
}