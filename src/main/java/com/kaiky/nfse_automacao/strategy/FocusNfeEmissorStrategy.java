package com.kaiky.nfse_automacao.strategy;

import com.kaiky.nfse_automacao.model.SolicitacaoNota;
import java.time.Duration;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class FocusNfeEmissorStrategy implements EmissorNfseStrategy {

    private final RestClient restClient;

    public FocusNfeEmissorStrategy(
            @Value("${nfse.focus.base-url:https://api.focusnfe.com.br}") String baseUrl,
            @Value("${nfse.focus.timeout-seconds:15}") int timeoutSeconds
    ) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(timeoutSeconds));
        factory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    @Override
    public String provedor() {
        return "focus";
    }

    @Override
    public Map<String, Object> emitir(SolicitacaoNota solicitacao) {
        throw new UnsupportedOperationException("Mapear payload Focus NFe após fechar campos do RPS/NFS-e");
    }

    @Override
    public Map<String, Object> consultar(String referenciaExterna) {
        throw new UnsupportedOperationException("Mapear consulta Focus NFe");
    }

    @Override
    public void cancelar(String referenciaExterna, String motivo) {
        throw new UnsupportedOperationException("Mapear cancelamento Focus NFe");
    }
}