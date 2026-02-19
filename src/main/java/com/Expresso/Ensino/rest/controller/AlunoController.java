package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.rest.DTO.AlunoDTO;
import com.Expresso.Ensino.service.AlunoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alunos")
public class AlunoController {

    @Autowired
    private AlunoService alunoService;

    @PutMapping("/{id}")
    public ResponseEntity<AlunoDTO> atualizar(@PathVariable Integer id, @RequestBody AlunoDTO dto) {
        return ResponseEntity.ok(alunoService.atualizar(id, dto));
    }

    @PostMapping("/salvar")
    public ResponseEntity<?> salvar(@RequestBody AlunoDTO dto) {
        try {
            AlunoDTO salvo = alunoService.salvar(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
        } catch (RuntimeException e) {
            // Retorna o erro 400 (Bad Request) com a mensagem específica que definimos no Service
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/listarTodos")
    public ResponseEntity<List<AlunoDTO>> listarTodos() {
        return ResponseEntity.ok(alunoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AlunoDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(alunoService.buscarPorId(id));
    }

    @GetMapping("/busca")
    public ResponseEntity<?> buscarPorEmail(@RequestParam String email) {
        return alunoService.buscarPorEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        alunoService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}