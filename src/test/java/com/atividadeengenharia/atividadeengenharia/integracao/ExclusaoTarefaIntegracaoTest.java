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
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ExclusaoTarefaIntegracaoTest extends IntTesteConfig {

    private final HttpClient http = HttpClient.newHttpClient();

    @Test
    void deletarTarefaRemoveDoBancoEMantemAtributo() throws Exception {
        Atributo atributo = new Atributo();
        atributo.setNome("Trabalho");
        atributo = atributoRepository.save(atributo);

        Tarefa tarefa = new Tarefa();
        tarefa.setConteudo("Revisar código");
        tarefa.setPrioridade(false);
        tarefa.setConcluida(false);
        tarefa.setAtributos(new ArrayList<>(List.of(atributo)));
        tarefa = tarefaRepository.save(tarefa);

        HttpResponse<String> resposta = http.send(
                HttpRequest.newBuilder(URI.create(url("/tarefa/" + tarefa.getId())))
                        .DELETE()
                        .build(),
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(204, resposta.statusCode());
        assertTrue(tarefaRepository.findById(tarefa.getId()).isEmpty());
        assertTrue(atributoRepository.findById(atributo.getId()).isPresent());
    }
}
