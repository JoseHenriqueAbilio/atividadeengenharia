package com.atividadeengenharia.atividadeengenharia.sistema;

import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

class PriorizarSistemaTest extends SystemTestBase {

    private void criarTarefa(String conteudo) {
        Tarefa t = new Tarefa();
        t.setConteudo(conteudo);
        t.setPrioridade(false);
        t.setConcluida(false);
        t.setAtributos(new ArrayList<>());
        tarefaRepository.save(t);
    }

    @Test
    void priorizarTarefaMostraTagESobeParaOTopo() {
        criarTarefa("A - Tarefa comum");
        criarTarefa("B - Tarefa urgente");

        page.navigate(URL_APP);
        Locator primeira = page.locator("#lista-tarefas li.tarefa").first();
        assertThat(primeira).containsText("A - Tarefa comum");

        Locator tarefaUrgente = page.locator(
                "#lista-tarefas li.tarefa",
                new Page.LocatorOptions().setHasText("B - Tarefa urgente")
        );
        tarefaUrgente.locator("button", new Locator.LocatorOptions().setHasText("Priorizar")).click();

        assertThat(primeira).containsText("B - Tarefa urgente");
        assertThat(primeira.locator(".tag.prioridade")).hasText("Prioridade");
    }
}
