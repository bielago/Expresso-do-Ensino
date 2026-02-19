package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.rest.DTO.TurmaAlunoDTO;
import com.Expresso.Ensino.service.TurmaAlunoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matriculas")
public class TurmaAlunoController {

    @Autowired
    private TurmaAlunoService service;

    @PostMapping("/matricular")
    public ResponseEntity<TurmaAlunoDTO> matricular(@RequestBody TurmaAlunoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.matricular(dto));
    }

    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<TurmaAlunoDTO>> listarPorAluno(@PathVariable Integer alunoId) {
        return ResponseEntity.ok(service.listarPorAluno(alunoId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarMatricula(@PathVariable Integer id) {
        service.cancelarMatricula(id);
        return ResponseEntity.noContent().build();
    }
}