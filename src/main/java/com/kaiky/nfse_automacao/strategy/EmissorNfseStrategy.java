package com.kaiky.nfse_automacao.strategy;

import com.kaiky.nfse_automacao.model.SolicitacaoNota;
import java.util.Map;

public interface EmissorNfseStrategy {

    String provedor();

    Map<String, Object> emitir(SolicitacaoNota solicitacao);

    Map<String, Object> consultar(String referenciaExterna);

    void cancelar(String referenciaExterna, String motivo);
}