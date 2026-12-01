package com.atividadeengenharia.atividadeengenharia.integracao;

import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TarefaIntegracaoTest extends IntTesteConfig {

    private final HttpClient http = HttpClient.newHttpClient();

    @Autowired
    private ObjectMapper mapper;

    private Tarefa salvarTarefa(String conteudo) {
        Tarefa t = new Tarefa();
        t.setConteudo(conteudo);
        t.setPrioridade(false);
        t.setConcluida(false);
        t.setAtributos(new ArrayList<>());
        return tarefaRepository.save(t);
    }

    @Test
    void paginacaoComDozeTarefas() throws Exception {
        for (int i = 1; i <= 12; i++) {
            salvarTarefa("Tarefa " + i);
        }

        HttpResponse<String> resp0 = http.send(
                HttpRequest.newBuilder(URI.create(url("/tarefa?pagina=0"))).GET().build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(200, resp0.statusCode());
        JsonNode json0 = mapper.readTree(resp0.body());
        assertEquals(10, json0.get("content").size());

        HttpResponse<String> resp1 = http.send(
                HttpRequest.newBuilder(URI.create(url("/tarefa?pagina=1"))).GET().build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(200, resp1.statusCode());
        JsonNode json1 = mapper.readTree(resp1.body());
        assertEquals(2, json1.get("content").size());
    }

    @Test
    void finalizarPersisteEApareceNasConcluidas() throws Exception {
        Tarefa tarefa = salvarTarefa("Entregar trabalho");

        HttpResponse<String> patch = http.send(
                HttpRequest.newBuilder(URI.create(url("/tarefa/" + tarefa.getId() + "/finalizar")))
                        .method("PATCH", HttpRequest.BodyPublishers.noBody())
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(200, patch.statusCode());

        Tarefa atualizada = tarefaRepository.findById(tarefa.getId()).orElseThrow();
        assertTrue(atualizada.getConcluida());

        HttpResponse<String> get = http.send(
                HttpRequest.newBuilder(URI.create(url("/tarefa?concluida=true"))).GET().build(),
                HttpResponse.BodyHandlers.ofString()
        );
        assertEquals(200, get.statusCode());
        assertTrue(get.body().contains("Entregar trabalho"));
    }
}
