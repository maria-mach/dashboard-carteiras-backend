package br.edu.ifsp.carteiras.carteiras.controller;

import br.edu.ifsp.carteiras.carteiras.dto.CarteiraRequest;
import br.edu.ifsp.carteiras.carteiras.dto.CarteiraResponse;
import br.edu.ifsp.carteiras.carteiras.dto.CompraRequest;
import br.edu.ifsp.carteiras.carteiras.dto.PosicaoCarteiraResponse;
import br.edu.ifsp.carteiras.carteiras.dto.TransacaoResponse;
import br.edu.ifsp.carteiras.carteiras.service.CarteiraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/carteiras")
@Tag(name = "Carteiras", description = "Gestao de carteiras, compras e consulta de posicao integrada a Cotacoes (HU01-HU04)")
public class CarteiraController {

    private final CarteiraService service;

    public CarteiraController(CarteiraService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista todas as carteiras cadastradas")
    public ResponseEntity<List<CarteiraResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @PostMapping
    @Operation(summary = "Cria uma nova carteira de investimentos (HU01)")
    public ResponseEntity<CarteiraResponse> criar(@Valid @RequestBody CarteiraRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(request));
    }

    @PatchMapping("/{id}/encerrar")
    @Operation(summary = "Encerra uma carteira impedindo novas transacoes (HU02)")
    public ResponseEntity<CarteiraResponse> encerrar(@PathVariable Long id) {
        return ResponseEntity.ok(service.encerrar(id));
    }

    @PostMapping("/{id}/compras")
    @Operation(summary = "Registra a compra de um ativo na carteira (HU04)")
    public ResponseEntity<TransacaoResponse> registrarCompra(
            @PathVariable Long id,
            @Valid @RequestBody CompraRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registrarCompra(id, request));
    }

    @GetMapping("/{id}/transacoes")
    @Operation(summary = "Lista as transacoes registradas na carteira")
    public ResponseEntity<List<TransacaoResponse>> listarTransacoes(@PathVariable Long id) {
        return ResponseEntity.ok(service.listarTransacoes(id));
    }

    @GetMapping("/{id}/posicao")
    @Operation(summary = "Calcula a posicao atualizada e rentabilidade da carteira consultando Cotacoes")
    public ResponseEntity<PosicaoCarteiraResponse> consultarPosicao(@PathVariable Long id) {
        return ResponseEntity.ok(service.calcularPosicao(id));
    }
}
