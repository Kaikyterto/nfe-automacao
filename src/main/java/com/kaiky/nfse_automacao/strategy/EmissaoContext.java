package com.kaiky.nfse_automacao.strategy;

import com.kaiky.nfse_automacao.model.EmpresaEmitente;
import com.kaiky.nfse_automacao.model.SolicitacaoNota;

public record EmissaoContext(
        SolicitacaoNota solicitacao,
        EmpresaEmitente emitente,
        String tokenProvedor,
        String referenciaExterna
) {}
