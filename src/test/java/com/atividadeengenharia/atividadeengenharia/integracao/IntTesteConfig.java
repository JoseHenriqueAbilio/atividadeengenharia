package com.atividadeengenharia.atividadeengenharia.integracao;

import com.atividadeengenharia.atividadeengenharia.repositories.AtributoRepository;
import com.atividadeengenharia.atividadeengenharia.repositories.TarefaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
public abstract class IntTesteConfig {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:16-alpine");

    static {
        postgres.start();
    }

    @Value("${local.server.port}")
    protected int porta;

    @Autowired
    protected TarefaRepository tarefaRepository;

    @Autowired
    protected AtributoRepository atributoRepository;

    @BeforeEach
    void limparBanco(){
        tarefaRepository.deleteAll();
        atributoRepository.deleteAll();
    }

    protected String url(String caminho){
        return "http://localhost:" + porta + caminho;
    }
}
