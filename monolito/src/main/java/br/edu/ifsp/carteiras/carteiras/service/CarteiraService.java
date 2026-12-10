package br.edu.ifsp.carteiras.carteiras.service;

import br.edu.ifsp.carteiras.carteiras.dto.CarteiraRequest;
import br.edu.ifsp.carteiras.carteiras.dto.CarteiraResponse;
import br.edu.ifsp.carteiras.carteiras.dto.CompraRequest;
import br.edu.ifsp.carteiras.carteiras.dto.PosicaoAtivoResponse;
import br.edu.ifsp.carteiras.carteiras.dto.PosicaoCarteiraResponse;
import br.edu.ifsp.carteiras.carteiras.dto.TransacaoResponse;
import br.edu.ifsp.carteiras.carteiras.entity.Carteira;
import br.edu.ifsp.carteiras.carteiras.entity.StatusCarteira;
import br.edu.ifsp.carteiras.carteiras.entity.TipoTransacao;
import br.edu.ifsp.carteiras.carteiras.entity.Transacao;
import br.edu.ifsp.carteiras.carteiras.repository.CarteiraRepository;
import br.edu.ifsp.carteiras.carteiras.repository.TransacaoRepository;
import br.edu.ifsp.carteiras.cotacoes.api.CotacaoResumoDto;
import br.edu.ifsp.carteiras.cotacoes.api.CotacoesApi;
import br.edu.ifsp.carteiras.shared.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Servico do modulo de Carteiras (Core Domain).
 * Consome o modulo de Cotacoes EXCLUSIVAMENTE pela interface publica CotacoesApi,
 * respeitando as regras de fronteira do Monolito Modular.
 */
@Service
public class CarteiraService {

    private final CarteiraRepository carteiraRepository;
    private final TransacaoRepository transacaoRepository;
    private final CotacoesApi cotacoesApi;

    public CarteiraService(
            CarteiraRepository carteiraRepository,
            TransacaoRepository transacaoRepository,
            CotacoesApi cotacoesApi) {
        this.carteiraRepository = carteiraRepository;
        this.transacaoRepository = transacaoRepository;
        this.cotacoesApi = cotacoesApi;
    }

    public List<CarteiraResponse> listar() {
        return carteiraRepository.findAll().stream()
                .map(this::toCarteiraResponse)
                .toList();
    }

    @Transactional
    public CarteiraResponse criar(CarteiraRequest request) {
        Carteira carteira = new Carteira(
                request.nome().trim(),
                request.objetivo(),
                request.prazo(),
                request.perfilRisco()
        );
        return toCarteiraResponse(carteiraRepository.save(carteira));
    }

    @Transactional
    public CarteiraResponse encerrar(Long carteiraId) {
        Carteira carteira = buscarCarteira(carteiraId);
        carteira.setStatus(StatusCarteira.ENCERRADA);
        return toCarteiraResponse(carteiraRepository.save(carteira));
    }

    @Transactional
    public TransacaoResponse registrarCompra(Long carteiraId, CompraRequest request) {
        Carteira carteira = buscarCarteira(carteiraId);
        if (carteira.getStatus() == StatusCarteira.ENCERRADA) {
            throw new IllegalArgumentException("Carteira encerrada nao aceita novas transacoes (HU02).");
        }

        String tickerNormalizado = request.ticker().trim().toUpperCase();
        BigDecimal taxas = request.taxas() != null ? request.taxas() : BigDecimal.ZERO;

        Transacao transacao = new Transacao(
                carteira.getId(),
                tickerNormalizado,
                TipoTransacao.COMPRA,
                request.quantidade(),
                request.precoUnitario(),
                taxas,
                request.dataOperacao()
        );

        Transacao salva = transacaoRepository.save(transacao);
        return toTransacaoResponse(salva);
    }

    public List<TransacaoResponse> listarTransacoes(Long carteiraId) {
        buscarCarteira(carteiraId);
        return transacaoRepository.findByCarteiraIdOrderByDataOperacaoAscIdAsc(carteiraId).stream()
                .map(this::toTransacaoResponse)
                .toList();
    }

    /**
     * Fluxo principal de integracao entre Carteiras e Cotacoes:
     * consolida compras da carteira, consulta a cotacao atual via CotacoesApi
     * e calcula patrimonio atual, lucro/prejuizo e rentabilidade percentual (HU03, HU08, HU10, HU21).
     */
    public PosicaoCarteiraResponse calcularPosicao(Long carteiraId) {
        Carteira carteira = buscarCarteira(carteiraId);
        List<Transacao> transacoes = transacaoRepository.findByCarteiraIdOrderByDataOperacaoAscIdAsc(carteiraId);

        Map<String, AcumuladorPosicao> porTicker = new LinkedHashMap<>();
        for (Transacao t : transacoes) {
            AcumuladorPosicao acc = porTicker.computeIfAbsent(t.getTicker(), k -> new AcumuladorPosicao());
            BigDecimal custoOperacao = t.getPrecoUnitario()
                    .multiply(BigDecimal.valueOf(t.getQuantidade()))
                    .add(t.getTaxas());
            if (t.getTipo() == TipoTransacao.COMPRA) {
                acc.quantidade += t.getQuantidade();
                acc.valorInvestido = acc.valorInvestido.add(custoOperacao);
            }
        }

        List<PosicaoAtivoResponse> posicoes = new ArrayList<>();
        BigDecimal totalInvestido = BigDecimal.ZERO;
        BigDecimal patrimonioAtual = BigDecimal.ZERO;
        boolean possuiDesatualizada = false;

        for (Map.Entry<String, AcumuladorPosicao> entry : porTicker.entrySet()) {
            String ticker = entry.getKey();
            AcumuladorPosicao acc = entry.getValue();
            if (acc.quantidade <= 0) {
                continue;
            }

            BigDecimal precoMedio = acc.valorInvestido.divide(
                    BigDecimal.valueOf(acc.quantidade), 2, RoundingMode.HALF_UP);

            // Chamada atraves da interface publica do modulo de Cotacoes
            CotacaoResumoDto cotacao = cotacoesApi.buscarCotacaoAtual(ticker)
                    .orElseThrow(() -> new RecursoNaoEncontradoException(
                            "Cotacao nao encontrada no modulo de Cotacoes para o ticker: " + ticker));

            BigDecimal valorAtual = cotacao.preco()
                    .multiply(BigDecimal.valueOf(acc.quantidade))
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal lucroPrejuizo = valorAtual.subtract(acc.valorInvestido).setScale(2, RoundingMode.HALF_UP);
            BigDecimal rentabilidade = acc.valorInvestido.compareTo(BigDecimal.ZERO) > 0
                    ? lucroPrejuizo.divide(acc.valorInvestido, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            if (cotacao.desatualizada()) {
                possuiDesatualizada = true;
            }

            totalInvestido = totalInvestido.add(acc.valorInvestido);
            patrimonioAtual = patrimonioAtual.add(valorAtual);

            posicoes.add(new PosicaoAtivoResponse(
                    ticker,
                    acc.quantidade,
                    precoMedio,
                    acc.valorInvestido.setScale(2, RoundingMode.HALF_UP),
                    cotacao.preco(),
                    valorAtual,
                    lucroPrejuizo,
                    rentabilidade,
                    cotacao.atualizadaEm(),
                    cotacao.fonte(),
                    cotacao.desatualizada()
            ));
        }

        BigDecimal lucroTotal = patrimonioAtual.subtract(totalInvestido).setScale(2, RoundingMode.HALF_UP);
        BigDecimal rentabilidadeTotal = totalInvestido.compareTo(BigDecimal.ZERO) > 0
                ? lucroTotal.divide(totalInvestido, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        return new PosicaoCarteiraResponse(
                carteira.getId(),
                carteira.getNome(),
                carteira.getObjetivo(),
                totalInvestido.setScale(2, RoundingMode.HALF_UP),
                patrimonioAtual.setScale(2, RoundingMode.HALF_UP),
                lucroTotal,
                rentabilidadeTotal,
                possuiDesatualizada,
                posicoes
        );
    }

    private Carteira buscarCarteira(Long id) {
        return carteiraRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Carteira nao encontrada com id: " + id));
    }

    private CarteiraResponse toCarteiraResponse(Carteira c) {
        return new CarteiraResponse(c.getId(), c.getNome(), c.getObjetivo(), c.getPrazo(), c.getPerfilRisco(), c.getStatus());
    }

    private TransacaoResponse toTransacaoResponse(Transacao t) {
        BigDecimal custoTotal = t.getPrecoUnitario()
                .multiply(BigDecimal.valueOf(t.getQuantidade()))
                .add(t.getTaxas())
                .setScale(2, RoundingMode.HALF_UP);
        return new TransacaoResponse(
                t.getId(),
                t.getCarteiraId(),
                t.getTicker(),
                t.getTipo(),
                t.getQuantidade(),
                t.getPrecoUnitario(),
                t.getTaxas(),
                custoTotal,
                t.getDataOperacao()
        );
    }

    private static class AcumuladorPosicao {
        int quantidade = 0;
        BigDecimal valorInvestido = BigDecimal.ZERO;
    }
}
