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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListarServiceTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    private List<Tarefa> gerarTarefas(int qtd) {
        List<Tarefa> lista = new ArrayList<>();
        for (int i = 1; i <= qtd; i++) {
            Tarefa t = new Tarefa();
            t.setId(UUID.randomUUID());
            t.setConteudo("Tarefa " + i);
            t.setPrioridade(false);
            t.setConcluida(false);
            t.setAtributos(new ArrayList<>());
            lista.add(t);
        }
        return lista;
    }

    @Test
    void paginaZeroTrazDez() {
        when(tarefaRepository.buscarPorFiltros(null, null)).thenReturn(gerarTarefas(12));

        Page<Tarefa> page = tarefaService.buscar(null, null, null, 0);

        assertEquals(10, page.getContent().size());
        assertEquals(12, page.getTotalElements());
        assertEquals(0, page.getNumber());
    }

    @Test
    void paginaUmTrazDuas() {
        when(tarefaRepository.buscarPorFiltros(null, null)).thenReturn(gerarTarefas(12));

        Page<Tarefa> page = tarefaService.buscar(null, null, null, 1);

        assertEquals(2, page.getContent().size());
        assertEquals(12, page.getTotalElements());
        assertEquals(1, page.getNumber());
    }

    @Test
    void paginaAlemDoFimVazia() {
        when(tarefaRepository.buscarPorFiltros(null, null)).thenReturn(gerarTarefas(12));

        Page<Tarefa> page = tarefaService.buscar(null, null, null, 2);

        assertTrue(page.getContent().isEmpty());
        assertEquals(12, page.getTotalElements());
    }

    @Test
    void paginaNegativaViraZero() {
        when(tarefaRepository.buscarPorFiltros(null, null)).thenReturn(gerarTarefas(12));

        Page<Tarefa> page = tarefaService.buscar(null, null, null, -1);

        assertEquals(0, page.getNumber());
        assertEquals(10, page.getContent().size());
    }
}
