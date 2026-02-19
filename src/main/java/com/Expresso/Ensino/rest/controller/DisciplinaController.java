package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.model.DisciplinaModel;
import com.Expresso.Ensino.repository.DisciplinaRepository;
import com.Expresso.Ensino.rest.DTO.DisciplinaDTO;
import com.Expresso.Ensino.service.DisciplinaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {

    @Autowired
    private DisciplinaService disciplinaService;

    @Autowired
    private DisciplinaRepository repository;

    // CREATE
    @PostMapping("/salvar")
    public ResponseEntity<DisciplinaDTO> salvar(@RequestBody DisciplinaDTO dto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(disciplinaService.salvar(dto));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<DisciplinaDTO> atualizar(
            @PathVariable Integer id,
            @RequestBody DisciplinaDTO dto) {

        return ResponseEntity.ok(disciplinaService.atualizar(id, dto));
    }

    @GetMapping("/listarTodas")
    public List<DisciplinaModel> listarTodas() {
        return repository.findAll();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ResponseEntity<DisciplinaDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(disciplinaService.buscarPorId(id));
    }


    @GetMapping("/buscar")
    public ResponseEntity<List<DisciplinaDTO>> buscarPorNome(
            @RequestParam String nome) {

        return ResponseEntity.ok(disciplinaService.buscarPorNome(nome));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        disciplinaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}