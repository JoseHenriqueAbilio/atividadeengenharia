package com.atividadeengenharia.atividadeengenharia.integracao;

import com.atividadeengenharia.atividadeengenharia.models.Atributo;
import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CadastrarTarefaTest extends IntTesteConfig {

    private final HttpClient http = HttpClient.newHttpClient();

    @Autowired
    private ObjectMapper mapper;

    @Test
    void cadastraTarefaComAtributosEListaNaApi() throws Exception {
        Atributo atributo = new Atributo();
        atributo.setNome("Trabalho");
        atributo = atributoRepository.save(atributo);

        String corpo = """
                {"conteudo": "Entregar o relatório", "atributosIds": ["%s"]}
                """.formatted(atributo.getId());

        HttpResponse<String> criacao = http.send(
                HttpRequest.newBuilder(URI.create(url("/tarefa")))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(corpo))
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(201, criacao.statusCode());

        List<Tarefa> noBanco = tarefaRepository.findAll();
        assertEquals(1, noBanco.size());
        assertEquals("Entregar o relatório", noBanco.get(0).getConteudo());

        HttpResponse<String> listagem = http.send(
                HttpRequest.newBuilder(URI.create(url("/tarefa"))).GET().build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(200, listagem.statusCode());
        JsonNode json = mapper.readTree(listagem.body());
        assertEquals(1, json.get("content").size());
        assertTrue(listagem.body().contains("Entregar o relatório"));
        assertTrue(listagem.body().contains("Trabalho"));
    }
}