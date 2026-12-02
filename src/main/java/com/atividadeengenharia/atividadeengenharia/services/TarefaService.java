package com.atividadeengenharia.atividadeengenharia.services;

import com.atividadeengenharia.atividadeengenharia.models.Atributo;
import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import com.atividadeengenharia.atividadeengenharia.repositories.AtributoRepository;
import com.atividadeengenharia.atividadeengenharia.repositories.TarefaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.swing.text.html.Option;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class TarefaService {

    private final TarefaRepository tarefaRepository;
    private final AtributoRepository atributoRepository;

    public TarefaService(
            TarefaRepository tarefaRepository,
            AtributoRepository atributoRepository
    ) {
        this.tarefaRepository = tarefaRepository;
        this.atributoRepository = atributoRepository;
    }

    @Transactional(readOnly = true)
    public Page<Tarefa> buscar(
            Boolean prioridade,
            Boolean concluida,
            List<UUID> atributosIds,
            int pagina
    ) {

        // 1. Preparar a paginação
        if (pagina < 0) {
            pagina = 0;
        }

        Pageable pageable = PageRequest.of(pagina, 10);

        // 2. Buscar tarefas por prioridade e conclusão
        List<Tarefa> tarefas = tarefaRepository.buscarPorFiltros(
                prioridade,
                concluida
        );

        // 3. Preparar os atributos
        Set<UUID> ids = atributosIds == null
                ? Set.of()
                : Set.copyOf(atributosIds);

        // 4. Filtrar tarefas que possuem TODOS os atributos
        if (!ids.isEmpty()) {
            tarefas = tarefas.stream()
                    .filter(tarefa -> {
                        Set<UUID> idsTarefa = tarefa.getAtributos()
                                .stream()
                                .map(atributo -> atributo.getId())
                                .collect(Collectors.toSet());

                        return idsTarefa.containsAll(ids);
                    })
                    .toList();
        }

        // 5. Calcular a paginação
        int inicio = (int) pageable.getOffset();
        int fim = Math.min(inicio + pageable.getPageSize(), tarefas.size());

        List<Tarefa> conteudo;

        if (inicio >= tarefas.size()) {
            conteudo = List.of();
        } else {
            conteudo = tarefas.subList(inicio, fim);
        }

        // 6. Retornar a página
        return new PageImpl<>(
                conteudo,
                pageable,
                tarefas.size()
        );
    }

    public ResponseEntity<?> deletarTarefa(UUID id){
        Optional<Tarefa> tarefa = tarefaRepository.findById(id);
        if(tarefa.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        tarefaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public Tarefa criarTarefa(String conteudo, List<UUID> atributosIds) {

        Tarefa tarefa = new Tarefa();

        tarefa.setConteudo(conteudo);
        tarefa.setPrioridade(false);
        tarefa.setConcluida(false);

        if (atributosIds != null && !atributosIds.isEmpty()) {

            List<UUID> ids = atributosIds.stream()
                    .distinct()
                    .toList();

            List<Atributo> atributos =
                    atributoRepository.findAllById(ids);

            if (atributos.size() != ids.size()) {
                throw new IllegalArgumentException(
                        "Um ou mais atributos não foram encontrados."
                );
            }

            tarefa.setAtributos(atributos);
        }

        return tarefaRepository.save(tarefa);
    }

    public ResponseEntity<?> finalizarTarefa(UUID id){
        Optional<Tarefa> tarefa = tarefaRepository.findById(id);
        if(tarefa.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        Tarefa tarefa_1 = tarefa.get();
        Boolean estado_atual = tarefa_1.getConcluida();

        tarefa_1.setConcluida(!estado_atual);

        tarefaRepository.save(tarefa_1);
        return ResponseEntity.ok().build();
    }

    public ResponseEntity<?> marcarPrioridade(UUID id){
        Optional<Tarefa> tarefa = tarefaRepository.findById(id);
        if(tarefa.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        Tarefa tarefa_1 = tarefa.get();
        Boolean estado_atual = tarefa_1.getPrioridade();

        tarefa_1.setPrioridade(!estado_atual);


        tarefaRepository.save(tarefa_1);
        return ResponseEntity.ok().build();
    }
}