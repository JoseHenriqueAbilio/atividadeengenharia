package com.atividadeengenharia.atividadeengenharia.sistema;

import com.atividadeengenharia.atividadeengenharia.repositories.AtributoRepository;
import com.atividadeengenharia.atividadeengenharia.repositories.TarefaRepository;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT)
public abstract class SystemTestBase {

    protected static final String URL_APP = "http://localhost:8080";

    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    static {
        postgres.start();
    }

    @Autowired
    protected TarefaRepository tarefaRepository;

    @Autowired
    protected AtributoRepository atributoRepository;

    private static Playwright playwright;
    private static Browser browser;
    protected Page page;

    @BeforeAll
    static void abrirNavegador() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch();
    }

    @AfterAll
    static void fecharNavegador() {
        browser.close();
        playwright.close();
    }

    @BeforeEach
    void prepararPagina() {
        tarefaRepository.deleteAll();
        atributoRepository.deleteAll();
        page = browser.newPage();
    }

    @AfterEach
    void fecharPagina() {
        page.close();
    }
}