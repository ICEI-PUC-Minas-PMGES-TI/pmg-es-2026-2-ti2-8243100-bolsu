package com.bolsu.BolsuAPI.service;

import com.bolsu.BolsuAPI.model.CategoriaGasto;
import com.bolsu.BolsuAPI.model.IconeGasto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class SugestaoGastoServiceTest {
    private static final String URL = "https://gemini.example/v1beta/models/modelo-teste:generateContent";
    private MockRestServiceServer servidor;
    private RestClient cliente;

    @BeforeEach
    void prepararCliente() {
        var builder = RestClient.builder().baseUrl("https://gemini.example");
        servidor = MockRestServiceServer.bindTo(builder).build();
        cliente = builder.build();
    }

    @Test
    void enviaTituloComoDadoELeCategoriaEIconeDoGemini() {
        servidor.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-goog-api-key", "chave-teste"))
                .andExpect(jsonPath("$.contents[0].parts[0].text").value("Uber para a faculdade"))
                .andExpect(jsonPath("$.generationConfig.responseJsonSchema.properties.icone.enum.length()")
                        .value(IconeGasto.values().length))
                .andExpect(jsonPath("$.generationConfig.responseJsonSchema.properties.categoria.enum.length()")
                        .value(CategoriaGasto.values().length))
                .andRespond(withSuccess(respostaGemini("TRANSPORTE", "CARRO"), MediaType.APPLICATION_JSON));

        assertThat(servico("chave-teste").sugerir(" Uber para a faculdade "))
                .contains(new SugestaoGastoService.Sugestao("Transporte", IconeGasto.CARRO));
        servidor.verify();
    }

    @Test
    void ignoraIconeForaDoCatalogoMesmoQuandoACategoriaEValida() {
        servidor.expect(requestTo(URL))
                .andRespond(withSuccess(respostaGemini("SAUDE", "DESCONHECIDO"), MediaType.APPLICATION_JSON));

        assertThat(servico("chave-teste").sugerir("Farmácia"))
                .contains(new SugestaoGastoService.Sugestao("Saúde", null));
        servidor.verify();
    }

    @Test
    void ignoraCategoriaForaDoCatalogo() {
        servidor.expect(requestTo(URL))
                .andRespond(withSuccess(respostaGemini("DESCONHECIDO", "GENERICO"), MediaType.APPLICATION_JSON));

        assertThat(servico("chave-teste").sugerir("Compra"))
                .contains(new SugestaoGastoService.Sugestao(null, IconeGasto.GENERICO));
        servidor.verify();
    }

    @Test
    void continuaSemSugestaoQuandoGeminiExcedeACota() {
        servidor.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        assertThat(servico("chave-teste").sugerir("Compra")).isEmpty();
        servidor.verify();
    }

    @Test
    void continuaSemSugestaoQuandoGeminiNaoDevolveCandidato() {
        servidor.expect(requestTo(URL))
                .andRespond(withSuccess("""
                        {"promptFeedback":{"blockReason":"SAFETY"}}
                        """, MediaType.APPLICATION_JSON));

        assertThat(servico("chave-teste").sugerir("Compra")).isEmpty();
        servidor.verify();
    }

    @Test
    void semChaveNaoEnviaPedido() {
        assertThat(servico("").sugerir("Compra")).isEmpty();
        servidor.verify();
    }

    private SugestaoGastoService servico(String chave) {
        return new SugestaoGastoService(cliente, JsonMapper.builder().build(), chave, "modelo-teste");
    }

    private String respostaGemini(String categoria, String icone) {
        return """
                {"candidates":[{"finishReason":"STOP","content":{"parts":[{"text":"{\\"categoria\\":\\"%s\\",\\"icone\\":\\"%s\\"}"}]}}]}
                """.formatted(categoria, icone);
    }
}
