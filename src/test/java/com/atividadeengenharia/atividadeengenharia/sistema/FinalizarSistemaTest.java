package com.atividadeengenharia.atividadeengenharia.sistema;

import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

class FinalizarSistemaTest extends SystemTestBase {

    private void criarTarefa(String conteudo) {
        Tarefa t = new Tarefa();
        t.setConteudo(conteudo);
        t.setPrioridade(false);
        t.setConcluida(false);
        t.setAtributos(new ArrayList<>());
        tarefaRepository.save(t);
    }

    @Test
    void finalizarTarefaSomeEMarcarFiltroMostraConcluida() {
        criarTarefa("Estudar testes");

        page.navigate(URL_APP);
        assertThat(page.locator("#lista-tarefas")).containsText("Estudar testes");

        page.locator("#lista-tarefas button", new Page.LocatorOptions().setHasText("Finalizar")).click();
        assertThat(page.locator("#lista-tarefas")).not().containsText("Estudar testes");

        page.check("#filtro-finalizadas");
        assertThat(page.locator("#lista-tarefas")).containsText("Estudar testes");
        assertThat(page.locator("#lista-tarefas .tag.concluida")).hasText("Concluída");
    }
}
