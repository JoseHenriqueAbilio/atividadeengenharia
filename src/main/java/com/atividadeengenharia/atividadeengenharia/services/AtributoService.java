package com.atividadeengenharia.atividadeengenharia.services;

import com.atividadeengenharia.atividadeengenharia.models.Atributo;
import com.atividadeengenharia.atividadeengenharia.repositories.AtributoRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AtributoService {
    private AtributoRepository atributoRepository;
    public AtributoService(AtributoRepository atributoRepository){
        this.atributoRepository = atributoRepository;
    }

    public List<Atributo> listarAtributos(){
        return atributoRepository.findAll();
    }

    public ResponseEntity<?> adicionarAtributo(String nome) {
        if (nome == null || nome.isBlank()) {
            return ResponseEntity.badRequest().body("O nome do atributo é obrigatório.");
        }

        String nomeLimpo = nome.trim();

        if (atributoRepository.existsByNomeIgnoreCase(nomeLimpo)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Já existe um atributo com esse nome.");
        }

        Atributo atributo = new Atributo();
        atributo.setNome(nomeLimpo);
        Atributo salvo = atributoRepository.save(atributo);

        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @Transactional
    public ResponseEntity<?> deletarAtributo(UUID id) {
        if (!atributoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        atributoRepository.removerVinculosComTarefas(id);
        atributoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
