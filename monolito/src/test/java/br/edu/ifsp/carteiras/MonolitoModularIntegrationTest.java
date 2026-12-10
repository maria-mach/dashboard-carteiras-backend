package br.edu.ifsp.carteiras;

import br.edu.ifsp.carteiras.cotacoes.api.CotacaoResumoDto;
import br.edu.ifsp.carteiras.cotacoes.api.CotacoesApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MonolitoModularIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CotacoesApi cotacoesApi;

    @Test
    void deveConsultarPosicaoCarteiraIntegrandoComCotacoesApi() throws Exception {
        when(cotacoesApi.buscarCotacaoAtual("PETR4")).thenReturn(Optional.of(
                new CotacaoResumoDto("PETR4", new BigDecimal("38.90"), "BRL", LocalDate.now(), LocalDateTime.now(), "COTACOES_SERVICE", false)
        ));
        when(cotacoesApi.buscarCotacaoAtual("MXRF11")).thenReturn(Optional.of(
                new CotacaoResumoDto("MXRF11", new BigDecimal("10.35"), "BRL", LocalDate.now(), LocalDateTime.now(), "COTACOES_SERVICE", false)
        ));

        mockMvc.perform(get("/api/carteiras/1/posicao"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeCarteira").value("Aposentadoria"))
                .andExpect(jsonPath("$.ativos.length()").value(2))
                .andExpect(jsonPath("$.patrimonioAtual").value(5960.00));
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
