package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.rest.DTO.RespostaDTO;
import com.Expresso.Ensino.service.RespostaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/respostas")
public class RespostaController {

    @Autowired
    private RespostaService service;

    @PostMapping("/salvar")
    public ResponseEntity<RespostaDTO> salvar(@RequestBody RespostaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dto));
    }

    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<RespostaDTO>> listarPorAluno(@PathVariable Integer alunoId) {
        return ResponseEntity.ok(service.listarPorAluno(alunoId));
    }
}