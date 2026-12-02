package com.atividadeengenharia.atividadeengenharia.sistema;

import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import com.microsoft.playwright.Dialog;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

class ExcluirTarefaSistemaTest extends SystemTestBase {

    private void criarTarefa(String conteudo) {
        Tarefa t = new Tarefa();
        t.setConteudo(conteudo);
        t.setPrioridade(false);
        t.setConcluida(false);
        t.setAtributos(new ArrayList<>());
        tarefaRepository.save(t);
    }

    @Test
    void excluirTarefaAceitandoConfirmRemoveDaLista() {
        criarTarefa("Tarefa para excluir");

        page.navigate(URL_APP);
        assertThat(page.locator("#lista-tarefas")).containsText("Tarefa para excluir");

        page.onceDialog(Dialog::accept);
        page.locator("#lista-tarefas button", new Page.LocatorOptions().setHasText("Excluir")).click();

        assertThat(page.locator("#lista-tarefas")).not().containsText("Tarefa para excluir");
    }
}
