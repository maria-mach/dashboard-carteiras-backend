package br.edu.ifsp.carteiras.cotacoes.service;

import br.edu.ifsp.carteiras.cotacoes.api.CotacaoResumoDto;
import br.edu.ifsp.carteiras.cotacoes.api.CotacoesApi;
import br.edu.ifsp.carteiras.cotacoes.dto.AtualizacaoCotacaoResponse;
import br.edu.ifsp.carteiras.cotacoes.dto.CotacaoRequest;
import br.edu.ifsp.carteiras.cotacoes.dto.CotacaoResponse;
import br.edu.ifsp.carteiras.cotacoes.entity.Cotacao;
import br.edu.ifsp.carteiras.cotacoes.provider.CotacaoExternaResult;
import br.edu.ifsp.carteiras.cotacoes.provider.ProvedorCotacao;
import br.edu.ifsp.carteiras.cotacoes.repository.CotacaoRepository;
import br.edu.ifsp.carteiras.shared.RecursoNaoEncontradoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Camada de servico do modulo de Cotacoes (Arquitetura em Camadas).
 * Responsavel pelas regras de negocio (HU18-HU21), conversao DTO <-> Entidade
 * e implementacao da interface publica CotacoesApi.
 */
@Service
public class CotacaoService implements CotacoesApi {

    private final CotacaoRepository repository;
    private final List<ProvedorCotacao> provedores;
    private final long limiteDesatualizacaoMinutos;

    public CotacaoService(
            CotacaoRepository repository,
            List<ProvedorCotacao> provedores,
            @Value("${app.cotacoes.limite-desatualizacao-minutos:60}") long limiteDesatualizacaoMinutos) {
        this.repository = repository;
        this.provedores = provedores.stream()
                .sorted(Comparator.comparingInt(ProvedorCotacao::getPrioridade))
                .toList();
        this.limiteDesatualizacaoMinutos = limiteDesatualizacaoMinutos;
    }

    @Override
    public Optional<CotacaoResumoDto> buscarCotacaoAtual(String ticker) {
        String normalizado = normalizarTicker(ticker);
        return repository.findTopByTickerOrderByDataReferenciaDescAtualizadaEmDesc(normalizado)
                .map(this::toResumoDto);
    }

    public List<CotacaoResponse> listarUltimasCotacoes() {
        return repository.findUltimasCotacoesDeTodosAtivos().stream()
                .map(this::toResponse)
                .toList();
    }

    public CotacaoResponse obterUltimaCotacao(String ticker) {
        String normalizado = normalizarTicker(ticker);
        Cotacao cotacao = repository.findTopByTickerOrderByDataReferenciaDescAtualizadaEmDesc(normalizado)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nenhuma cotacao encontrada para o ticker: " + normalizado));
        return toResponse(cotacao);
    }

    public List<CotacaoResponse> obterHistorico(String ticker, LocalDate inicio, LocalDate fim) {
        String normalizado = normalizarTicker(ticker);
        List<Cotacao> registros;
        if (inicio != null && fim != null) {
            registros = repository.findByTickerAndDataReferenciaBetweenOrderByDataReferenciaAsc(normalizado, inicio, fim);
        } else {
            registros = repository.findByTickerOrderByDataReferenciaDesc(normalizado);
        }
        if (registros.isEmpty()) {
            throw new RecursoNaoEncontradoException("Nenhum historico encontrado para o ticker: " + normalizado);
        }
        return registros.stream().map(this::toResponse).toList();
    }

    /**
     * Registra ou substitui cotacao para (ticker, dataReferencia), evitando duplicidade (HU19).
     */
    @Transactional
    public CotacaoResponse registrarOuSubstituir(CotacaoRequest request) {
        String normalizado = normalizarTicker(request.ticker());
        String moeda = (request.moeda() == null || request.moeda().isBlank()) ? "BRL" : request.moeda().trim().toUpperCase();
        String fonte = (request.fonte() == null || request.fonte().isBlank()) ? "MANUAL" : request.fonte().trim();
        LocalDateTime agora = LocalDateTime.now();

        Cotacao entidade = repository.findByTickerAndDataReferencia(normalizado, request.dataReferencia())
                .map(existente -> {
                    existente.setPreco(request.preco());
                    existente.setMoeda(moeda);
                    existente.setAtualizadaEm(agora);
                    existente.setFonte(fonte);
                    return existente;
                })
                .orElseGet(() -> new Cotacao(
                        normalizado,
                        request.preco(),
                        moeda,
                        request.dataReferencia(),
                        agora,
                        fonte
                ));

        Cotacao salva = repository.save(entidade);
        return toResponse(salva);
    }

    /**
     * Atualizacao sob demanda utilizando abstracao de provedores com fallback (HU18 e HU20).
     * Se todos os provedores falharem, preserva a ultima cotacao valida sem apagar o historico (HU18/HU21).
     */
    @Transactional
    public AtualizacaoCotacaoResponse atualizarSobDemanda(String ticker) {
        String normalizado = normalizarTicker(ticker);

        for (int i = 0; i < provedores.size(); i++) {
            ProvedorCotacao provedor = provedores.get(i);
            try {
                Optional<CotacaoExternaResult> resultado = provedor.obterCotacaoAtual(normalizado);
                if (resultado.isPresent()) {
                    CotacaoExternaResult ext = resultado.get();
                    CotacaoRequest req = new CotacaoRequest(
                            ext.ticker(),
                            ext.preco(),
                            ext.moeda(),
                            LocalDate.now(),
                            ext.nomeFonte()
                    );
                    CotacaoResponse salva = registrarOuSubstituir(req);
                    boolean usouFallback = i > 0;
                    String msg = usouFallback
                            ? "Cotacao atualizada utilizando provedor alternativo (fallback): " + ext.nomeFonte()
                            : "Cotacao atualizada com sucesso via " + ext.nomeFonte();
                    return new AtualizacaoCotacaoResponse(true, usouFallback, msg, salva);
                }
            } catch (RuntimeException ignored) {
                // Tenta o proximo provedor configurado (HU20)
            }
        }

        // Todos os provedores falharam: mantem ultimo dado valido se existir (HU18/HU21)
        Optional<Cotacao> ultimaValida = repository.findTopByTickerOrderByDataReferenciaDescAtualizadaEmDesc(normalizado);
        if (ultimaValida.isPresent()) {
            return new AtualizacaoCotacaoResponse(
                    false,
                    false,
                    "Fontes externas indisponiveis para " + normalizado + ". Mantida a ultima cotacao valida armazenada.",
                    toResponse(ultimaValida.get())
            );
        }

        throw new RecursoNaoEncontradoException(
                "Nao foi possivel obter cotacao externa nem ha historico armazenado para o ticker: " + normalizado);
    }

    @Transactional
    public void removerPorTicker(String ticker) {
        String normalizado = normalizarTicker(ticker);
        List<Cotacao> existentes = repository.findByTickerOrderByDataReferenciaDesc(normalizado);
        if (existentes.isEmpty()) {
            throw new RecursoNaoEncontradoException("Nenhuma cotacao encontrada para exclusao do ticker: " + normalizado);
        }
        repository.deleteByTicker(normalizado);
    }

    private boolean isDesatualizada(Cotacao cotacao) {
        long minutosPassados = Duration.between(cotacao.getAtualizadaEm(), LocalDateTime.now()).toMinutes();
        return minutosPassados > limiteDesatualizacaoMinutos;
    }

    private CotacaoResponse toResponse(Cotacao cotacao) {
        boolean desatualizada = isDesatualizada(cotacao);
        String aviso = desatualizada
                ? "Cotacao desatualizada (ultima atualizacao ha mais de " + limiteDesatualizacaoMinutos + " minutos)."
                : null;
        return new CotacaoResponse(
                cotacao.getId(),
                cotacao.getTicker(),
                cotacao.getPreco(),
                cotacao.getMoeda(),
                cotacao.getDataReferencia(),
                cotacao.getAtualizadaEm(),
                cotacao.getFonte(),
                desatualizada,
                aviso
        );
    }

    private CotacaoResumoDto toResumoDto(Cotacao cotacao) {
        return new CotacaoResumoDto(
                cotacao.getTicker(),
                cotacao.getPreco(),
                cotacao.getMoeda(),
                cotacao.getDataReferencia(),
                cotacao.getAtualizadaEm(),
                cotacao.getFonte(),
                isDesatualizada(cotacao)
        );
    }

    private String normalizarTicker(String ticker) {
        if (ticker == null || ticker.isBlank()) {
            throw new IllegalArgumentException("Ticker nao pode ser vazio");
        }
        return ticker.trim().toUpperCase();
    }
}
