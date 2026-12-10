package br.edu.ifsp.carteiras.usuarios.controller;

import br.edu.ifsp.carteiras.usuarios.dto.UsuarioDummyResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Usuarios (Dummy)", description = "Endpoints dummy de autenticacao e auditoria (HU24-HU25)")
public class UsuarioController {

    @GetMapping("/me")
    @Operation(summary = "[DUMMY] Retorna o investidor autenticado simulado (HU24)")
    public ResponseEntity<UsuarioDummyResponse> obterPerfilAtual() {
        return ResponseEntity.ok(new UsuarioDummyResponse(
                1L,
                "Investidor Demonstracao",
                "investidor@ifsp.edu.br",
                "INVESTIDOR_PF",
                "Endpoint dummy: representa o contexto generico de Usuarios e Seguranca."
        ));
    }
}
