package br.edu.ifsp.carteiras.cotacoes;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CotacoesServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveRetornarUltimaCotacaoDePetr4() throws Exception {
        mockMvc.perform(get("/api/cotacoes/PETR4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("PETR4"))
                .andExpect(jsonPath("$.preco").isNumber())
                .andExpect(jsonPath("$.desatualizada").value(false));
    }

    @Test
    void deveSinalizarCotacaoDesatualizadaParaItub4() throws Exception {
        mockMvc.perform(get("/api/cotacoes/ITUB4"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("ITUB4"))
                .andExpect(jsonPath("$.desatualizada").value(true))
                .andExpect(jsonPath("$.aviso").isNotEmpty());
    }

    @Test
    void deveAtualizarViaFallbackParaTickerDoProvedorSecundario() throws Exception {
        mockMvc.perform(post("/api/cotacoes/WEGE3/atualizar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.atualizadaComSucesso").value(true))
                .andExpect(jsonPath("$.usouFallback").value(true))
                .andExpect(jsonPath("$.cotacao.ticker").value("WEGE3"));
    }
}
