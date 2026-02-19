package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.rest.DTO.AlternativaDTO;
import com.Expresso.Ensino.service.AlternativaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alternativas")
public class AlternativaController {

    @Autowired
    private AlternativaService service;

    @PutMapping("/{id}")
    public ResponseEntity<AlternativaDTO> atualizar(@PathVariable Integer id, @RequestBody AlternativaDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @PostMapping("/salvar")
    public ResponseEntity<AlternativaDTO> salvar(@RequestBody AlternativaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dto));
    }

    @GetMapping("/questao/{questaoId}")
    public ResponseEntity<List<AlternativaDTO>> listarPorQuestao(@PathVariable Integer questaoId) {
        return ResponseEntity.ok(service.listarPorQuestao(questaoId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}