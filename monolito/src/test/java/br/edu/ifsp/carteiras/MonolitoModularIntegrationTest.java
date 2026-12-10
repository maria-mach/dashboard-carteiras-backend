package br.edu.ifsp.carteiras;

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
class MonolitoModularIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveConsultarPosicaoCarteiraIntegrandoComModuloCotacoes() throws Exception {
        mockMvc.perform(get("/api/carteiras/1/posicao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeCarteira").value("Aposentadoria"))
                .andExpect(jsonPath("$.ativos.length()").value(2))
                .andExpect(jsonPath("$.patrimonioAtual").isNumber());
    }

    @Test
    void deveAtualizarCotacaoComFallbackQuandoPrimarioNaoTemTicker() throws Exception {
        mockMvc.perform(post("/api/cotacoes/WEGE3/atualizar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.atualizadaComSucesso").value(true))
                .andExpect(jsonPath("$.usouFallback").value(true))
                .andExpect(jsonPath("$.cotacao.ticker").value("WEGE3"));
    }

    @Test
    void deveResponderNosModulosDummy() throws Exception {
        mockMvc.perform(get("/api/performance/carteiras/1/rentabilidade-real"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.indiceInflacao").value("IPCA"));

        mockMvc.perform(get("/api/tributacao/carteiras/1/estimativa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.impostoEstimado").isNumber());

        mockMvc.perform(get("/api/usuarios/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfil").value("INVESTIDOR_PF"));
    }
}
