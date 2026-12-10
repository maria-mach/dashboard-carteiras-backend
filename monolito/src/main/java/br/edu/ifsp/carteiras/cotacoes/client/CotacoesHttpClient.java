package br.edu.ifsp.carteiras.cotacoes.client;

import br.edu.ifsp.carteiras.cotacoes.api.CotacaoResumoDto;
import br.edu.ifsp.carteiras.cotacoes.api.CotacoesApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

/**
 * Camada Anticorrupcao (ACL) / Cliente HTTP para o microsservico cotacoes-service.
 * Implementa a mesma interface publica CotacoesApi do Monolito Modular usando Spring RestClient,
 * permitindo que CarteiraService permaneca intacto apos a extracao do microsservico.
 */
@Component
public class CotacoesHttpClient implements CotacoesApi {

    private final RestClient restClient;
    private final String baseUrl;

    public CotacoesHttpClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.cotacoes-service.url:http://localhost:8081}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    @Override
    public Optional<CotacaoResumoDto> buscarCotacaoAtual(String ticker) {
        String normalizado = ticker.trim().toUpperCase();
        try {
            CotacaoExternaResponse externa = restClient.get()
                    .uri("/api/cotacoes/{ticker}", normalizado)
                    .retrieve()
                    .body(CotacaoExternaResponse.class);

            if (externa == null) {
                return Optional.empty();
            }

            // Traducao do modelo externo para o modelo interno do monolito (ACL)
            return Optional.of(new CotacaoResumoDto(
                    externa.ticker(),
                    externa.preco(),
                    externa.moeda(),
                    externa.dataReferencia(),
                    externa.atualizadaEm(),
                    externa.fonte(),
                    externa.desatualizada()
            ));
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw new ServicoCotacoesIndisponivelException(
                    "Erro HTTP (" + ex.getStatusCode() + ") ao consultar cotacoes-service em " + baseUrl + " para " + normalizado,
                    ex
            );
        } catch (ResourceAccessException ex) {
            throw new ServicoCotacoesIndisponivelException(
                    "Microsservico cotacoes-service indisponivel em " + baseUrl + " ao consultar o ticker " + normalizado + ": " + ex.getMessage(),
                    ex
            );
        } catch (RestClientException ex) {
            throw new ServicoCotacoesIndisponivelException(
                    "Falha na comunicacao com cotacoes-service em " + baseUrl + " para o ticker " + normalizado,
                    ex
            );
        }
    }
}
