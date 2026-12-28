package com.kaiky.nfse_automacao.strategy;

import com.kaiky.nfse_automacao.model.EmpresaEmitente;
import com.kaiky.nfse_automacao.model.SolicitacaoNota;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class FocusNfeEmissorStrategy implements EmissorNfseStrategy {

    private final RestClient restClient;
    private final String fallbackToken;
    private final String itemListaServicoPadrao;
    private final String codigoTributacaoPadrao;

    public FocusNfeEmissorStrategy(
            @Value("${nfse.focus.base-url:https://homologacao.focusnfe.com.br}") String baseUrl,
            @Value("${nfse.focus.token:}") String fallbackToken,
            @Value("${nfse.focus.timeout-seconds:15}") int timeoutSeconds,
            @Value("${nfse.focus.servico.item-lista:01.07}") String itemListaServicoPadrao,
            @Value("${nfse.focus.servico.codigo-tributacao:}") String codigoTributacaoPadrao
    ) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(timeoutSeconds));
        factory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl.trim())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .requestFactory(factory)
                .build();

        this.fallbackToken = fallbackToken;
        this.itemListaServicoPadrao = itemListaServicoPadrao;
        this.codigoTributacaoPadrao = codigoTributacaoPadrao;
    }

    @Override
    public String provedor() {
        return "focus";
    }

    public Map<String, Object> emitir(EmissaoContext context) {
        String authHeader = buildBasicAuthHeader(resolveToken(context));
        Map<String, Object> payload = montarPayloadNfse(context);

        @SuppressWarnings("unchecked")
        Map<String, Object> resposta = restClient.post()
                .uri(uriBuilder -> uriBuilder
                        .path("/v2/nfse")
                        .queryParam("ref", context.referenciaExterna())
                        .build())
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(Map.class);

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("referenciaExterna", context.referenciaExterna());
        if (resposta != null) {
            resultado.putAll(resposta);
        }
        resultado.putIfAbsent("status", "PROCESSANDO");
        return resultado;
    }

    public Map<String, Object> consultar(EmissaoContext context, String referenciaExterna) {
        String authHeader = buildBasicAuthHeader(resolveToken(context));

        @SuppressWarnings("unchecked")
        Map<String, Object> resposta = restClient.get()
                .uri("/v2/nfse/{ref}", referenciaExterna)
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .body(Map.class);
        return resposta != null ? resposta : Map.of();
    }

    public void cancelar(EmissaoContext context, String referenciaExterna, String motivo) {
        String authHeader = buildBasicAuthHeader(resolveToken(context));

        restClient.delete()
                .uri(uriBuilder -> uriBuilder
                        .path("/v2/nfse/{ref}")
                        .queryParam("justificativa", motivo)
                        .build(referenciaExterna))
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public Map<String, Object> emitir(SolicitacaoNota solicitacao) {
        throw new UnsupportedOperationException(
                "A emissão pela Focus exige um EmissaoContext com os dados do emitente"
        );
    }

    @Override
    public Map<String, Object> consultar(String referenciaExterna) {
        String authHeader = buildBasicAuthHeader(resolveFallbackToken());

        @SuppressWarnings("unchecked")
        Map<String, Object> resposta = restClient.get()
                .uri("/v2/nfse/{ref}", referenciaExterna)
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .body(Map.class);
        return resposta != null ? resposta : Map.of();
    }

    @Override
    public void cancelar(String referenciaExterna, String motivo) {
        String authHeader = buildBasicAuthHeader(resolveFallbackToken());

        restClient.delete()
                .uri(uriBuilder -> uriBuilder
                        .path("/v2/nfse/{ref}")
                        .queryParam("justificativa", motivo)
                        .build(referenciaExterna))
                .header(HttpHeaders.AUTHORIZATION, authHeader)
                .retrieve()
                .toBodilessEntity();
    }

    private String resolveFallbackToken() {
        if (fallbackToken == null || fallbackToken.isBlank()) {
            throw new IllegalStateException("Token da Focus NFe não configurado");
        }
        return fallbackToken.trim();
    }

    private String resolveToken(EmissaoContext context) {
        String token = context.tokenProvedor();
        if (token == null || token.isBlank()) {
            token = fallbackToken;
        }
        if (token == null || token.isBlank()) {
            String cnpj = context.emitente() != null ? context.emitente().getCnpj() : "desconhecido";
            throw new IllegalStateException("Token da Focus NFe não configurado para o emitente " + cnpj);
        }
        return token.trim();
    }

    private String buildBasicAuthHeader(String token) {
        String encoded = Base64.getEncoder()
                .encodeToString((token + ":").getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }

    private Map<String, Object> montarPayloadNfse(EmissaoContext context) {
        EmpresaEmitente emitente = context.emitente();
        SolicitacaoNota s = context.solicitacao();

        Map<String, Object> prestador = new LinkedHashMap<>();
        prestador.put("cnpj", somenteDigitos(emitente.getCnpj()));
        prestador.put("inscricao_municipal", emitente.getInscricaoMunicipal());
        prestador.put("codigo_municipio", emitente.getCodigoMunicipio());

        Map<String, Object> tomador = new LinkedHashMap<>();
        String doc = somenteDigitos(s.getClienteDocumento());
        if (doc.length() == 14) {
            tomador.put("cnpj", doc);
        } else if (doc.length() == 11) {
            tomador.put("cpf", doc);
        }
        if (s.getClienteNome() != null && !s.getClienteNome().isBlank()) {
            tomador.put("razao_social", s.getClienteNome().trim());
        }
        if (s.getClienteEmail() != null && !s.getClienteEmail().isBlank()) {
            tomador.put("email", s.getClienteEmail().trim());
        }

        Map<String, Object> endereco = new LinkedHashMap<>();
        putIfNotBlank(endereco, "cep", somenteDigitos(s.getClienteCep()));
        putIfNotBlank(endereco, "logradouro", s.getClienteLogradouro());
        putIfNotBlank(endereco, "numero", s.getClienteNumero());
        putIfNotBlank(endereco, "bairro", s.getClienteBairro());
        putIfNotBlank(endereco, "cidade", s.getClienteCidade());
        putIfNotBlank(endereco, "uf", s.getClienteUf());
        if (!endereco.isEmpty()) {
            tomador.put("endereco", endereco);
        }

        Map<String, Object> servico = new LinkedHashMap<>();
        servico.put("discriminacao", s.getServicoDescricao());
        servico.put("valor_servicos", s.getValor());
        servico.put("item_lista_servico",
                (s.getCodigoServico() != null && !s.getCodigoServico().isBlank())
                        ? s.getCodigoServico().trim()
                        : itemListaServicoPadrao);
        if (codigoTributacaoPadrao != null && !codigoTributacaoPadrao.isBlank()) {
            servico.put("codigo_tributario_municipio", codigoTributacaoPadrao.trim());
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("data_emissao", OffsetDateTime.now().toString());
        payload.put("prestador", prestador);
        payload.put("tomador", tomador);
        payload.put("servico", servico);
        return payload;
    }

    private void putIfNotBlank(Map<String, Object> map, String key, String value) {
        if (value != null && !value.isBlank()) {
            map.put(key, value.trim());
        }
    }

    private String somenteDigitos(String valor) {
        return valor == null ? "" : valor.replaceAll("\\D", "");
    }
}