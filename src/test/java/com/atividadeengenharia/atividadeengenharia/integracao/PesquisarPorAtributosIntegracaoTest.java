package com.atividadeengenharia.atividadeengenharia.integracao;

import com.atividadeengenharia.atividadeengenharia.models.Atributo;
import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;




//Esse teste aqui precisa ter o Docker aberto pra funcionar, assim como outros de integração - José Henrique


class PesquisarPorAtributosIntegracaoTest extends IntTesteConfig {

    private final HttpClient http = HttpClient.newHttpClient();

    private Atributo criarAtributo(String nome) {
        Atributo atributo = new Atributo();
        atributo.setNome(nome);
        return atributoRepository.save(atributo);
    }

    private void criarTarefa(String conteudo, Atributo... atributos) {
        Tarefa tarefa = new Tarefa();
        tarefa.setConteudo(conteudo);
        tarefa.setPrioridade(false);
        tarefa.setConcluida(false);
        tarefa.setAtributos(new ArrayList<>(List.of(atributos)));
        tarefaRepository.save(tarefa);
    }

    @Test
    void pesquisaPorDoisAtributosTrazSoTarefasComOsDois() throws Exception {

        Atributo trabalho = criarAtributo("Trabalho");
        Atributo urgente = criarAtributo("Urgente");

        criarTarefa("Tarefa com os dois", trabalho, urgente);
        criarTarefa("Apenas trabalho", trabalho);
        criarTarefa("Apenas urgente", urgente);
        criarTarefa("Sem atributos");

        String caminho = "/tarefa?atributos=" + trabalho.getId()
                + "&atributos=" + urgente.getId();
        HttpResponse<String> resposta = http.send(
                HttpRequest.newBuilder(URI.create(url(caminho))).GET().build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(200, resposta.statusCode());
        String corpo = resposta.body();
        assertTrue(corpo.contains("Tarefa com os dois"));
        assertFalse(corpo.contains("Apenas trabalho"));
        assertFalse(corpo.contains("Apenas urgente"));
        assertFalse(corpo.contains("Sem atributos"));
    }
}
