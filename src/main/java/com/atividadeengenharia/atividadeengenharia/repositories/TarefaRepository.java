package com.atividadeengenharia.atividadeengenharia.repositories;

import com.atividadeengenharia.atividadeengenharia.models.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TarefaRepository extends JpaRepository<Tarefa, UUID> {

    @Query("""
        SELECT t
        FROM Tarefa t
        WHERE (:prioridade IS NULL OR t.prioridade = :prioridade)
        AND (:concluida IS NULL OR t.concluida = :concluida)
    """)
    List<Tarefa> buscarPorFiltros(
            @Param("prioridade") Boolean prioridade,
            @Param("concluida") Boolean concluida
    );
}