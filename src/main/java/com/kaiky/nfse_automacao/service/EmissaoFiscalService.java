package com.kaiky.nfse_automacao.service;

import com.kaiky.nfse_automacao.model.EmissaoFiscal;
import com.kaiky.nfse_automacao.model.SolicitacaoNota;
import com.kaiky.nfse_automacao.repository.EmissaoFiscalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class EmissaoFiscalService {

    private final EmissaoFiscalRepository emissaoRepository;

    public EmissaoFiscalService(EmissaoFiscalRepository emissaoRepository) {
        this.emissaoRepository = emissaoRepository;
    }

    @Transactional
    public EmissaoFiscal iniciarTentativaEmissao(SolicitacaoNota solicitacao) {
        EmissaoFiscal emissao = new EmissaoFiscal();
        emissao.setSolicitacao(solicitacao);
        emissao.setProvedor("SIMULADO");
        emissao.setReferenciaExterna("NFSE-" + solicitacao.getId() + "-" + UUID.randomUUID().toString().substring(0, 8));
        emissao.setStatusProvedor("PROCESSANDO");

        return emissaoRepository.save(emissao);
    }
}
