package com.kaiky.nfse_automacao.service;

import com.kaiky.nfse_automacao.model.SolicitacaoNota;
import com.kaiky.nfse_automacao.strategy.EmissorNfseRouter;
import com.kaiky.nfse_automacao.strategy.EmissorNfseStrategy;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmissaoNfseService {

    private final EmissorNfseRouter router;

    public EmissaoNfseService(EmissorNfseRouter router) {
        this.router = router;
    }

    @Transactional
    public Map<String, Object> solicitarEmissao(SolicitacaoNota solicitacao, String provedor) {
        // 1. Persistir SolicitacaoNota / EmissaoFiscal (PENDENTE) + gerar referenciaExterna estável
        EmissorNfseStrategy strategy = router.resolver(provedor);

        // 2. Chamar provedor e atualizar status/referencia em EmissaoFiscal
        return strategy.emitir(solicitacao);
    }

    public Map<String, Object> consultar(String provedor, String referenciaExterna) {
        return router.resolver(provedor).consultar(referenciaExterna);
    }

    @Transactional
    public void cancelar(String provedor, String referenciaExterna, String motivo) {
        router.resolver(provedor).cancelar(referenciaExterna, motivo);
        // Atualizar status para CANCELADA / CANCELAMENTO_SOLICITADO
    }
}