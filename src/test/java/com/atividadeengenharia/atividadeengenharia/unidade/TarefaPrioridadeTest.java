package com.atividadeengenharia.atividadeengenharia.unidade;

import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import com.atividadeengenharia.atividadeengenharia.repositories.TarefaRepository;
import com.atividadeengenharia.atividadeengenharia.services.TarefaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TarefaPrioridadeTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    private Tarefa tarefa(boolean prioridade) {
        Tarefa tarefa = new Tarefa();
        tarefa.setId(UUID.randomUUID());
        tarefa.setConteudo("Tarefa de teste");
        tarefa.setPrioridade(prioridade);
        tarefa.setConcluida(false);
        return tarefa;
    }

    @Test
    void marcaTarefaComoPrioridade() {
        Tarefa tarefa = tarefa(false);
        when(tarefaRepository.findById(tarefa.getId())).thenReturn(Optional.of(tarefa));

        ResponseEntity<?> resposta = tarefaService.marcarPrioridade(tarefa.getId());

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertTrue(tarefa.getPrioridade());
        verify(tarefaRepository).save(tarefa);
    }

    @Test
    void removePrioridadeAoMarcarDeNovo() {
        Tarefa tarefa = tarefa(true);
        when(tarefaRepository.findById(tarefa.getId())).thenReturn(Optional.of(tarefa));

        ResponseEntity<?> resposta = tarefaService.marcarPrioridade(tarefa.getId());

        assertEquals(HttpStatus.OK, resposta.getStatusCode());
        assertFalse(tarefa.getPrioridade());
        verify(tarefaRepository).save(tarefa);
    }
}