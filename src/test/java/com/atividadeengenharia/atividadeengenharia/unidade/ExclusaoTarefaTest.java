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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
public class ExclusaoTarefaTest {
    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    void excluirTarefaExistente() {
        UUID id = UUID.randomUUID();
        Tarefa tarefa = new Tarefa();
        tarefa.setId(id);

        when(tarefaRepository.findById(id))
            .thenReturn(Optional.of(tarefa));

        ResponseEntity<?> response = tarefaService.deletarTarefa(id);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(tarefaRepository).deleteById(id);
    }

    @Test
    void tarefaInexistenteParaExclusao() {
        UUID id = UUID.randomUUID();

        when(tarefaRepository.findById(id))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response = tarefaService.deletarTarefa(id);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(tarefaRepository, never()).deleteById(id);
    }
}
