package br.edu.ifsp.carteiras.cotacoes.controller;

import br.edu.ifsp.carteiras.cotacoes.dto.AtualizacaoCotacaoResponse;
import br.edu.ifsp.carteiras.cotacoes.dto.CotacaoRequest;
import br.edu.ifsp.carteiras.cotacoes.dto.CotacaoResponse;
import br.edu.ifsp.carteiras.cotacoes.service.CotacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/cotacoes")
@Tag(name = "Cotacoes", description = "Consulta, historico e atualizacao de cotacoes de ativos (HU18-HU21)")
public class CotacaoController {

    private final CotacaoService service;

    public CotacaoController(CotacaoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista a cotacao mais recente de cada ativo cadastrado")
    public ResponseEntity<List<CotacaoResponse>> listarUltimas() {
        return ResponseEntity.ok(service.listarUltimasCotacoes());
    }

    @GetMapping("/{ticker}")
    @Operation(summary = "Consulta a cotacao mais recente de um ativo pelo ticker")
    public ResponseEntity<CotacaoResponse> obterUltima(@PathVariable String ticker) {
        return ResponseEntity.ok(service.obterUltimaCotacao(ticker));
    }

    @GetMapping("/{ticker}/historico")
    @Operation(summary = "Consulta o historico de cotacoes de um ativo (com filtro opcional de periodo)")
    public ResponseEntity<List<CotacaoResponse>> obterHistorico(
            @PathVariable String ticker,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return ResponseEntity.ok(service.obterHistorico(ticker, inicio, fim));
    }

    @PostMapping
    @Operation(summary = "Registra ou substitui manualmente uma cotacao para (ticker, dataReferencia)")
    public ResponseEntity<CotacaoResponse> registrar(@Valid @RequestBody CotacaoRequest request) {
        CotacaoResponse criada = service.registrarOuSubstituir(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(criada);
    }

    @PostMapping("/{ticker}/atualizar")
    @Operation(summary = "Dispara atualizacao sob demanda usando provedores abstraidos com fallback (HU18/HU20)")
    public ResponseEntity<AtualizacaoCotacaoResponse> atualizarSobDemanda(@PathVariable String ticker) {
        return ResponseEntity.ok(service.atualizarSobDemanda(ticker));
    }

    @DeleteMapping("/{ticker}")
    @Operation(summary = "Remove o historico de cotacoes de um ticker")
    public ResponseEntity<Void> remover(@PathVariable String ticker) {
        service.removerPorTicker(ticker);
        return ResponseEntity.noContent().build();
    }
}
