package com.atividadeengenharia.atividadeengenharia.unidade;

import com.atividadeengenharia.atividadeengenharia.models.Atributo;
import com.atividadeengenharia.atividadeengenharia.repositories.AtributoRepository;
import com.atividadeengenharia.atividadeengenharia.services.AtributoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtributoServiceTest {

    @Mock
    private AtributoRepository atributoRepository;

    @InjectMocks
    private AtributoService atributoService;

    @Test
    void nomeDuplicadoRetorna409ENaoSalva() {
        when(atributoRepository.existsByNomeIgnoreCase("trabalho")).thenReturn(true);

        ResponseEntity<?> resposta = atributoService.adicionarAtributo("trabalho");

        assertEquals(409, resposta.getStatusCode().value());
        assertEquals("Já existe um atributo com esse nome.", resposta.getBody());
        verify(atributoRepository, never()).save(any());
    }

    @Test
    void excluirAtributoInexistenteRetorna404() {
        UUID id = UUID.randomUUID();
        when(atributoRepository.existsById(id)).thenReturn(false);

        ResponseEntity<?> resposta = atributoService.deletarAtributo(id);

        assertEquals(404, resposta.getStatusCode().value());
        verify(atributoRepository, never()).removerVinculosComTarefas(any());
        verify(atributoRepository, never()).deleteById(any());
    }
}
