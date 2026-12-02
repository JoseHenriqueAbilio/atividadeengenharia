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
public class FinalizarTarefaTest {
    @Mock
    private TarefaRepository tarefaRepository;

    @InjectMocks
    private TarefaService tarefaService;

    @Test
    void finalizaExistente() {
        UUID id = UUID.randomUUID();
        Tarefa tarefa = new Tarefa();
        tarefa.setId(id);
        tarefa.setConcluida(false);

        when(tarefaRepository.findById(id))
                .thenReturn(Optional.of(tarefa));
        when(tarefaRepository.save(tarefa))
                .then(ctx -> {
                    Tarefa savedTarefa = ctx.getArgument(0);
                    tarefa.setConcluida(((Tarefa)ctx.getArgument(0)).getConcluida());
                    return savedTarefa;
                });

        ResponseEntity<?> response = tarefaService.finalizarTarefa(id);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(true, tarefa.getConcluida());
        verify(tarefaRepository).save(tarefa);
    }

    @Test
    void reverteFinalizacao() {
        UUID id = UUID.randomUUID();
        Tarefa tarefa = new Tarefa();
        tarefa.setId(id);
        tarefa.setConcluida(true);

        when(tarefaRepository.findById(id))
                .thenReturn(Optional.of(tarefa));
        when(tarefaRepository.save(tarefa))
                .then(ctx -> {
                    Tarefa savedTarefa = ctx.getArgument(0);
                    tarefa.setConcluida(((Tarefa)ctx.getArgument(0)).getConcluida());
                    return savedTarefa;
                });

        ResponseEntity<?> response = tarefaService.finalizarTarefa(id);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(false, tarefa.getConcluida());
        verify(tarefaRepository).save(tarefa);
    }

    @Test
    void tarefaNaoEncontrada() {
        UUID id = UUID.randomUUID();

        when(tarefaRepository.findById(id))
                .thenReturn(Optional.empty());

        ResponseEntity<?> response = tarefaService.finalizarTarefa(id);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(tarefaRepository, never()).save(new Tarefa());
    }
}
