package com.atividadeengenharia.atividadeengenharia.unidade;

import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import com.atividadeengenharia.atividadeengenharia.repositories.TarefaRepository;
import com.atividadeengenharia.atividadeengenharia.services.TarefaService;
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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinalizadasServiceTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    private Tarefa tarefaConcluida(String texto) {
        Tarefa t = new Tarefa();
        t.setId(UUID.randomUUID());
        t.setConteudo(texto);
        t.setPrioridade(false);
        t.setConcluida(true);
        t.setAtributos(new ArrayList<>());
        return t;
    }

    @Test
    void chamaRepoComConcluidaTrue() {
        when(tarefaRepository.buscarPorFiltros(null, true)).thenReturn(List.of());

        tarefaService.buscar(null, true, null, 0);

        verify(tarefaRepository).buscarPorFiltros(null, true);
    }

    @Test
    void retornaSoOQueRepoDevolveu() {
        Tarefa t1 = tarefaConcluida("Feita 1");
        Tarefa t2 = tarefaConcluida("Feita 2");
        when(tarefaRepository.buscarPorFiltros(null, true)).thenReturn(List.of(t1, t2));

        Page<Tarefa> page = tarefaService.buscar(null, true, null, 0);

        assertEquals(List.of(t1, t2), page.getContent());
        verify(tarefaRepository).buscarPorFiltros(null, true);
    }

    @Test
    void resultadoVazio() {
        when(tarefaRepository.buscarPorFiltros(null, true)).thenReturn(List.of());

        Page<Tarefa> page = tarefaService.buscar(null, true, null, 0);

        assertTrue(page.getContent().isEmpty());
        assertEquals(0, page.getTotalElements());
        verify(tarefaRepository).buscarPorFiltros(null, true);
    }
}
