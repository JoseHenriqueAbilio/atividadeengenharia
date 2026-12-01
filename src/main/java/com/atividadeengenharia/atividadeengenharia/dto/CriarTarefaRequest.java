package com.atividadeengenharia.atividadeengenharia.dto;

import java.util.List;
import java.util.UUID;

public record CriarTarefaRequest(
        String conteudo,
        List<UUID> atributosIds
) {}
