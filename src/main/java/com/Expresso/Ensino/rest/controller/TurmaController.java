package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.rest.DTO.AlunoDTO;
import com.Expresso.Ensino.rest.DTO.TurmaDTO;
import com.Expresso.Ensino.service.TurmaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/turmas")
public class TurmaController {

    @Autowired
    private TurmaService turmaService;

    @PutMapping("/{id}")
    public ResponseEntity<TurmaDTO> atualizar(@PathVariable Integer id, @RequestBody TurmaDTO dto) {
        return ResponseEntity.ok(turmaService.atualizar(id, dto));
    }

    @PostMapping("/salvar")
    public ResponseEntity<TurmaDTO> salvar(@RequestBody TurmaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(turmaService.salvar(dto));
    }

    @GetMapping("/listarTodos")
    public ResponseEntity<List<TurmaDTO>> listarTodas() {
        return ResponseEntity.ok(turmaService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TurmaDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(turmaService.buscarPorId(id));
    }

    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<TurmaDTO>> listarTurmasDoAluno(@PathVariable Integer alunoId) {
        List<TurmaDTO> turmas = turmaService.listarTurmasPorAluno(alunoId);
        return ResponseEntity.ok(turmas);
    }

    @GetMapping("/{turmaId}/alunos")
    public ResponseEntity<List<AlunoDTO>> listarAlunosDaTurma(@PathVariable Integer turmaId) {
        return ResponseEntity.ok(turmaService.listarAlunosDaTurma(turmaId));
    }

    // Endpoint especial: Listar turmas de um professor
    @GetMapping("/professor/{professorId}")
    public ResponseEntity<List<TurmaDTO>> listarPorProfessor(@PathVariable Integer professorId) {
        return ResponseEntity.ok(turmaService.listarPorProfessor(professorId));
    }

    @PostMapping("/{turmaId}/matricular/{alunoId}")
    public ResponseEntity<?> matricularAluno(@PathVariable Integer turmaId, @PathVariable Integer alunoId) {
        try {
            turmaService.matricularAluno(turmaId, alunoId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{turmaId}/alunos/{alunoId}")
    public ResponseEntity<?> removerAlunoDaTurma(@PathVariable Integer turmaId, @PathVariable Integer alunoId) {
        turmaService.removerAluno(turmaId, alunoId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletar(@PathVariable Integer id) {
        try {
            turmaService.deletar(id);
            return ResponseEntity.ok("Turma excluída");
        } catch (RuntimeException e) {
            // Aqui ele envia a mensagem de "vínculos ativos" que configuramos
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
