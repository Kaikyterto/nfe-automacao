package com.kaiky.nfse_automacao.strategy;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmissorNfseRouter {

    private final Map<String, EmissorNfseStrategy> strategies;
    private final String provedorPadrao;

    public EmissorNfseRouter(
            List<EmissorNfseStrategy> lista,
            @Value("${nfse.provedor-padrao:mock}") String provedorPadrao
    ) {
        this.strategies = lista.stream()
                .collect(Collectors.toUnmodifiableMap(
                        strategy -> strategy.provedor().trim().toLowerCase(),
                        Function.identity()
                ));
        this.provedorPadrao = provedorPadrao.trim().toLowerCase();
    }

    public EmissorNfseStrategy resolver(String provedor) {
        String chave = (provedor == null || provedor.isBlank())
                ? provedorPadrao
                : provedor.trim().toLowerCase();

        EmissorNfseStrategy strategy = strategies.get(chave);
        if (strategy == null) {
            throw new IllegalArgumentException("Provedor NFS-e não suportado: " + chave);
        }
        return strategy;
    }
}