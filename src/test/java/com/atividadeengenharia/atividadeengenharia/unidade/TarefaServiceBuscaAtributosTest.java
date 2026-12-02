package com.atividadeengenharia.atividadeengenharia.unidade;

import com.atividadeengenharia.atividadeengenharia.models.Atributo;
import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import com.atividadeengenharia.atividadeengenharia.repositories.TarefaRepository;
import com.atividadeengenharia.atividadeengenharia.services.TarefaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TarefaServiceBuscaAtributosTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    private Atributo trabalho;
    private Atributo urgente;
    private Tarefa comOsDois;
    private Tarefa soTrabalho;
    private Tarefa soUrgente;
    private Tarefa semAtributos;

    @BeforeEach
    void montarCenario() {
        trabalho = atributo("Trabalho");
        urgente = atributo("Urgente");

        comOsDois = tarefa("Com os dois", trabalho, urgente);
        soTrabalho = tarefa("So trabalho", trabalho);
        soUrgente = tarefa("So urgente", urgente);
        semAtributos = tarefa("Sem atributos");
    }

    private Atributo atributo(String nome) {
        Atributo atributo = new Atributo();
        atributo.setId(UUID.randomUUID());
        atributo.setNome(nome);
        return atributo;
    }

    private Tarefa tarefa(String conteudo, Atributo... atributos) {
        Tarefa tarefa = new Tarefa();
        tarefa.setId(UUID.randomUUID());
        tarefa.setConteudo(conteudo);
        tarefa.setPrioridade(false);
        tarefa.setConcluida(false);
        tarefa.setAtributos(new ArrayList<>(List.of(atributos)));
        return tarefa;
    }

    private void devoltarTodasTarefas() {
        when(tarefaRepository.buscarPorFiltros(null, null))
                .thenReturn(List.of(comOsDois, soTrabalho, soUrgente, semAtributos));
    }

    @Test
    void comDoisAtributos() {
        devoltarTodasTarefas();

        Page<Tarefa> pagina = tarefaService.buscar(
                null, null, List.of(trabalho.getId(), urgente.getId()), 0);

        assertEquals(List.of(comOsDois), pagina.getContent());
    }

    @Test
    void comUmAtributoVemTodasAsTarefasQueOTem() {
        devoltarTodasTarefas();

        Page<Tarefa> pagina = tarefaService.buscar(
                null, null, List.of(trabalho.getId()), 0);

        assertEquals(List.of(comOsDois, soTrabalho), pagina.getContent());
    }
}
