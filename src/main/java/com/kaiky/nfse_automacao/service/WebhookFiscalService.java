package com.kaiky.nfse_automacao.service;

import com.kaiky.nfse_automacao.dto.WebhookFiscalRequest;
import com.kaiky.nfse_automacao.model.EmissaoFiscal;
import com.kaiky.nfse_automacao.model.SolicitacaoNota;
import com.kaiky.nfse_automacao.model.StatusSolicitacao;
import com.kaiky.nfse_automacao.model.WebhookEvento;
import com.kaiky.nfse_automacao.repository.EmissaoFiscalRepository;
import com.kaiky.nfse_automacao.repository.SolicitacaoNotaRepository;
import com.kaiky.nfse_automacao.repository.WebhookEventoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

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
        if (webhookRepository.existsByEventoExternoId(request.eventoExternoId())) {
            return;
        }

        WebhookEvento evento = new WebhookEvento();
        evento.setProvedor(request.provedor().trim().toUpperCase());
        evento.setEventoExternoId(request.eventoExternoId().trim());
        evento.setReferenciaExterna(request.referenciaExterna().trim());
        evento.setPayloadJson(payloadJsonBruto);
        evento.setProcessado(false);
        webhookRepository.save(evento);

        EmissaoFiscal emissao = emissaoRepository
                .findByReferenciaExternaComSolicitacao(request.referenciaExterna().trim())
                .orElseThrow(() -> new NoSuchElementException(
                        "Emissão não encontrada para referência: " + request.referenciaExterna()
                ));

        emissao.setStatusProvedor(request.statusProvedor().trim().toUpperCase());
        emissao.setNumeroNfse(request.numeroNfse());
        emissao.setCodigoVerificacao(request.codigoVerificacao());
        emissao.setPdfUrl(request.pdfUrl());
        emissao.setXmlUrl(request.xmlUrl());
        emissao.setMensagemErro(request.mensagemErro());
        emissaoRepository.save(emissao);

        SolicitacaoNota solicitacao = emissao.getSolicitacao();
        String statusUpper = request.statusProvedor().trim().toUpperCase();

        if ("AUTORIZADA".equals(statusUpper) || "CONCLUIDO".equals(statusUpper)) {
            solicitacao.setStatus(StatusSolicitacao.AUTORIZADA);
        } else if ("ERRO".equals(statusUpper) || "REJEITADA".equals(statusUpper)) {
            solicitacao.setStatus(StatusSolicitacao.ERRO);
        }
        solicitacaoRepository.save(solicitacao);

        evento.setProcessado(true);
        webhookRepository.save(evento);
    }
}
