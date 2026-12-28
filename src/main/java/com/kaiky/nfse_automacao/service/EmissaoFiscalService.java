package com.kaiky.nfse_automacao.service;

import com.kaiky.nfse_automacao.model.EmissaoFiscal;
import com.kaiky.nfse_automacao.model.SolicitacaoNota;
import com.kaiky.nfse_automacao.repository.EmissaoFiscalRepository;
import com.kaiky.nfse_automacao.strategy.EmissorNfseRouter;
import com.kaiky.nfse_automacao.strategy.EmissorNfseStrategy;
import java.util.Map;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmissaoFiscalService {

    private static final Logger log = LoggerFactory.getLogger(EmissaoFiscalService.class);

    private final EmissaoFiscalRepository emissaoRepository;
    private final EmissorNfseRouter emissorRouter;
    private final String provedorPadrao;

    public EmissaoFiscalService(
            EmissaoFiscalRepository emissaoRepository,
            EmissorNfseRouter emissorRouter,
            @Value("${nfse.provedor-padrao:focus}") String provedorPadrao
    ) {
        this.emissaoRepository = emissaoRepository;
        this.emissorRouter = emissorRouter;
        this.provedorPadrao = provedorPadrao;
    }

    @Transactional
    public EmissaoFiscal iniciarTentativaEmissao(SolicitacaoNota solicitacao) {
        EmissorNfseStrategy strategy = emissorRouter.resolver(provedorPadrao);
        String refInicial = "NFSE-" + solicitacao.getId() + "-" + UUID.randomUUID().toString().substring(0, 8);

        EmissaoFiscal emissao = new EmissaoFiscal();
        emissao.setSolicitacao(solicitacao);
        emissao.setProvedor(strategy.provedor());
        emissao.setReferenciaExterna(refInicial);
        emissao.setStatusProvedor("ENVIANDO");
        emissao = emissaoRepository.save(emissao);

        try {
            Map<String, Object> resposta = strategy.emitir(solicitacao);
            Object refProvedor = resposta.get("referenciaExterna");
            if (refProvedor != null && !refProvedor.toString().isBlank()) {
                emissao.setReferenciaExterna(refProvedor.toString());
            }
            Object status = resposta.get("status");
            emissao.setStatusProvedor(status != null ? status.toString() : "PROCESSANDO");
            return emissaoRepository.save(emissao);
        } catch (RuntimeException ex) {
            log.error("Falha real ao emitir NFS-e no provedor={} ref={}", strategy.provedor(), refInicial, ex);
            emissao.setStatusProvedor("ERRO");
            emissaoRepository.save(emissao);
            throw ex;
        }
    }
}