package com.atividadeengenharia.atividadeengenharia.controllers;

import com.atividadeengenharia.atividadeengenharia.dto.CriarTarefaRequest;
import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import com.atividadeengenharia.atividadeengenharia.services.TarefaService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/tarefa")
public class TarefaController {

    private final TarefaService tarefaService;

    public TarefaController(TarefaService tarefaService) {
        this.tarefaService = tarefaService;
    }

    @GetMapping
    public Page<Tarefa> buscar(
            @RequestParam(required = false) Boolean prioridade,
            @RequestParam(required = false) Boolean concluida,
            @RequestParam(required = false) List<UUID> atributos,
            @RequestParam(defaultValue = "0") int pagina
    ) {
        return tarefaService.buscar(
                prioridade,
                concluida,
                atributos,
                pagina
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarTarefa(
            @PathVariable UUID id
    ){
        return tarefaService.deletarTarefa(id);
    }

    @PostMapping
    public ResponseEntity<Tarefa> criar(
            @RequestBody CriarTarefaRequest request
    ) {
        Tarefa tarefa = tarefaService.criarTarefa(
                request.conteudo(),
                request.atributosIds()
        );

        return ResponseEntity.status(201).body(tarefa);
    }

    @PatchMapping("/{id}/finalizar")
    public ResponseEntity<?> finalizar(@PathVariable UUID id) {
        return tarefaService.finalizarTarefa(id);
    }

    @PatchMapping("/{id}/prioridade")
    public ResponseEntity<?> prioridade(@PathVariable UUID id) {
        return tarefaService.marcarPrioridade(id);
    }
}