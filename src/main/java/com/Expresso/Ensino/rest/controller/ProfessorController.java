package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.rest.DTO.AlunoDTO;
import com.Expresso.Ensino.rest.DTO.ProfessorDTO;
import com.Expresso.Ensino.service.ProfessorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/professores")
public class ProfessorController {

    @Autowired
    private ProfessorService professorService;

    @PutMapping("/{id}")
    public ResponseEntity<ProfessorDTO> atualizar(@PathVariable Integer id, @RequestBody ProfessorDTO dto) {
        return ResponseEntity.ok(professorService.atualizar(id, dto));
    }

    @PostMapping("/salvar")
    public ResponseEntity<?> salvar(@RequestBody ProfessorDTO dto) {
        try {
            ProfessorDTO salvo = professorService.salvar(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
        } catch (RuntimeException e) {
            // Retorna o erro 400 (Bad Request) com a mensagem específica que definimos no Service
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/listarTodos")
    public ResponseEntity<List<ProfessorDTO>> listarTodos() {
        return ResponseEntity.ok(professorService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProfessorDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(professorService.buscarPorId(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        professorService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}