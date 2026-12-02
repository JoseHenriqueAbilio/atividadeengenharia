package com.atividadeengenharia.atividadeengenharia.sistema;

import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

class CadastrarTarefaTest extends SystemTestBase {

    @Test
    void cadastrarTarefa() {
        page.navigate(URL_APP);

        page.click("#btn-abrir-tarefa");
        page.fill("#conteudo-tarefa", "Estudar testes com Playwright");
        page.click("#form-tarefa button[type=submit]");

        assertThat(page.locator(".toastify")).containsText("Tarefa criada!");
        assertThat(page.locator("#lista-tarefas")).containsText("Estudar testes com Playwright");
    }
}