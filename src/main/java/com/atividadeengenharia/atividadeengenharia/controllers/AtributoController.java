package com.atividadeengenharia.atividadeengenharia.controllers;

import com.atividadeengenharia.atividadeengenharia.models.Atributo;
import com.atividadeengenharia.atividadeengenharia.services.AtributoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/atributo")
public class AtributoController {
    private AtributoService atributoService;
    public AtributoController(AtributoService atributoService){
        this.atributoService = atributoService;
    }



    @GetMapping
    public List<Atributo> listarAtributos(){
        return atributoService.listarAtributos();
    }

    @PostMapping
    public ResponseEntity<?> adicionarAtributo(
            @RequestParam String nome
    ){
        return atributoService.adicionarAtributo(nome);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarAtributo(@PathVariable UUID id) {
        return atributoService.deletarAtributo(id);
    }
}
