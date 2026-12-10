package br.edu.ifsp.carteiras.tributacao.controller;

import br.edu.ifsp.carteiras.tributacao.dto.EstimativaImpostoDummyResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/tributacao")
@Tag(name = "Tributacao (Dummy)", description = "Endpoints dummy de estimativa de IR e historico tributario (HU15-HU16)")
public class TributacaoController {

    @GetMapping("/carteiras/{carteiraId}/estimativa")
    @Operation(summary = "[DUMMY] Retorna estimativa ilustrativa de imposto de renda sobre vendas (HU15)")
    public ResponseEntity<EstimativaImpostoDummyResponse> estimarImposto(
            @PathVariable Long carteiraId,
            @RequestParam(defaultValue = "2026-10") String competencia) {
        return ResponseEntity.ok(new EstimativaImpostoDummyResponse(
                carteiraId,
                competencia,
                new BigDecimal("1850.00"),
                new BigDecimal("350.00"),
                new BigDecimal("15.00"),
                new BigDecimal("225.00"),
                "Endpoint dummy: estimativa ilustrativa que nao substitui orientacao fiscal profissional (HU15)."
        ));
    }
}
