package com.atividadeengenharia.atividadeengenharia.repositories;

import com.atividadeengenharia.atividadeengenharia.models.Atributo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface AtributoRepository extends JpaRepository<Atributo, UUID> {
    boolean existsByNomeIgnoreCase(String nome);

    @Modifying
    @Query(value = "DELETE FROM tarefa_atributo WHERE atributo_id = :id", nativeQuery = true)
    void removerVinculosComTarefas(@Param("id") UUID id);
}