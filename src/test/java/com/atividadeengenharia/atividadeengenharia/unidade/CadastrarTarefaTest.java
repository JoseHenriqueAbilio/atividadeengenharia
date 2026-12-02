package com.atividadeengenharia.atividadeengenharia.unidade;

import com.atividadeengenharia.atividadeengenharia.models.Atributo;
import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import com.atividadeengenharia.atividadeengenharia.repositories.AtributoRepository;
import com.atividadeengenharia.atividadeengenharia.repositories.TarefaRepository;
import com.atividadeengenharia.atividadeengenharia.services.TarefaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CadastrarTarefaTest {

    @Mock
    private TarefaRepository tarefaRepository;

    @Mock
    private AtributoRepository atributoRepository;

    @InjectMocks
    private TarefaService tarefaService;

    private Atributo atributo(UUID id, String nome) {
        Atributo atributo = new Atributo();
        atributo.setId(id);
        atributo.setNome(nome);
        return atributo;
    }

    @Test
    void criaTarefaComPrioridadeEConclusaoDesligadas() {
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

        Tarefa criada = tarefaService.criarTarefa("Estudar Mockito", null);

        assertEquals("Estudar Mockito", criada.getConteudo());
        assertFalse(criada.getPrioridade());
        assertFalse(criada.getConcluida());
    }

    @Test
    void criaTarefaComAtributosValidos() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        Atributo trabalho = atributo(id1, "Trabalho");
        Atributo estudos = atributo(id2, "Estudos");

        when(atributoRepository.findAllById(List.of(id1, id2))).thenReturn(List.of(trabalho, estudos));
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

        Tarefa criada = tarefaService.criarTarefa("Entregar relatório", List.of(id1, id2));

        assertEquals(List.of(trabalho, estudos), criada.getAtributos());
    }

    @Test
    void atributoInexistenteLancaExcecaoENaoSalva() {
        UUID existente = UUID.randomUUID();
        UUID inexistente = UUID.randomUUID();

        when(atributoRepository.findAllById(List.of(existente, inexistente)))
                .thenReturn(List.of(atributo(existente, "Trabalho")));

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> tarefaService.criarTarefa("Tarefa", List.of(existente, inexistente))
        );

        assertEquals("Um ou mais atributos não foram encontrados.", erro.getMessage());
        verify(tarefaRepository, never()).save(any());
    }

    @Test
    void listaNulaCriaTarefaSemAtributos() {
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

        Tarefa criada = tarefaService.criarTarefa("Tarefa simples", null);

        assertTrue(criada.getAtributos().isEmpty());
        verifyNoInteractions(atributoRepository);
    }

    @Test
    void listaVaziaCriaTarefaSemAtributos() {
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

        Tarefa criada = tarefaService.criarTarefa("Tarefa simples", List.of());

        assertTrue(criada.getAtributos().isEmpty());
        verifyNoInteractions(atributoRepository);
    }

    @Test
    void idsRepetidosSaoTratadosComoUmSo() {
        UUID id = UUID.randomUUID();
        Atributo trabalho = atributo(id, "Trabalho");

        when(atributoRepository.findAllById(List.of(id))).thenReturn(List.of(trabalho));
        when(tarefaRepository.save(any(Tarefa.class))).thenAnswer(inv -> inv.getArgument(0));

        Tarefa criada = tarefaService.criarTarefa("Tarefa", List.of(id, id));

        assertEquals(1, criada.getAtributos().size());
        verify(atributoRepository).findAllById(List.of(id));
    }
}