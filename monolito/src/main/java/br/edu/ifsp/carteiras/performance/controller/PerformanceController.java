package br.edu.ifsp.carteiras.performance.controller;

import br.edu.ifsp.carteiras.performance.dto.PerformanceRealDummyResponse;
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
@RequestMapping("/api/performance")
@Tag(name = "Performance (Dummy)", description = "Endpoints dummy de rentabilidade real e comparativo com indices (HU10, HU11, HU17)")
public class PerformanceController {

    @GetMapping("/carteiras/{carteiraId}/rentabilidade-real")
    @Operation(summary = "[DUMMY] Retorna rentabilidade nominal, IPCA acumulado e rentabilidade real (HU17)")
    public ResponseEntity<PerformanceRealDummyResponse> consultarRentabilidadeReal(
            @PathVariable Long carteiraId,
            @RequestParam(defaultValue = "12M") String periodo) {
        return ResponseEntity.ok(new PerformanceRealDummyResponse(
                carteiraId,
                periodo,
                "IPCA",
                new BigDecimal("14.20"),
                new BigDecimal("4.65"),
                new BigDecimal("9.13"),
                "Endpoint dummy: valores ilustrativos sem persistencia para demonstracao da estrutura do modulo."
        ));
    }
}
