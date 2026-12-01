package com.atividadeengenharia.atividadeengenharia.sistema;

import com.atividadeengenharia.atividadeengenharia.models.Atributo;
import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

class CriarAtributoSistemaTest extends SystemTestBase {

    private void criarTarefa(String conteudo, List<Atributo> atributos) {
        Tarefa tarefa = new Tarefa();
        tarefa.setConteudo(conteudo);
        tarefa.setPrioridade(false);
        tarefa.setConcluida(false);
        tarefa.setAtributos(new ArrayList<>(atributos));
        tarefaRepository.save(tarefa);
    }

    @Test
    void usuarioCriaAtributoEFiltraTarefasPorEle() {
        page.navigate(URL_APP);

        page.click("#btn-abrir-atributo");
        page.fill("#nome-atributo", "Trabalho");
        page.click("#form-atributo button[type=submit]");

        // Espera a API responder: o toast só aparece depois que o atributo foi gravado
        assertThat(page.locator(".toastify")).containsText("Atributo Trabalho criado!");
        assertThat(page.locator("#modal-atributo")).isVisible();

        // Agora o atributo já está no banco
        Atributo trabalho = atributoRepository.findAll().get(0);
        criarTarefa("Tarefa com Trabalho", List.of(trabalho));
        criarTarefa("Tarefa sem atributo", List.of());
        page.reload();

        page.click("#rotulo-filtro-atributos");
        page.locator("#painel-filtro-atributos input[type=checkbox]").check();

        assertThat(page.locator("#lista-tarefas")).containsText("Tarefa com Trabalho");
        assertThat(page.locator("#lista-tarefas")).not().containsText("Tarefa sem atributo");
    }
}