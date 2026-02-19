package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.rest.DTO.DesempenhoDTO;
import com.Expresso.Ensino.service.AtividadeService;
import com.Expresso.Ensino.service.TurmaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/desempenho")
public class DesempenhoController {

    @Autowired
    private TurmaService turmaService;

    @Autowired
    private AtividadeService atividadeService;

    @GetMapping("/turma/{turmaId}/atividade/{atividadeId}")
    public ResponseEntity<List<DesempenhoDTO>> obterDesempenho(
            @PathVariable Integer turmaId,
            @PathVariable Integer atividadeId) {

        List<DesempenhoDTO> desempenho = atividadeService.buscarDesempenhoDaTurma(turmaId, atividadeId);
        return ResponseEntity.ok(desempenho);
    }

    // 1. Pega a nota individual do aluno
    @GetMapping("/aluno/{alunoId}/atividade/{atividadeId}")
    public ResponseEntity<Double> buscarNotaIndividual(@PathVariable Integer alunoId, @PathVariable Integer atividadeId) {
        // Retorna a nota real que o aluno tirou
        return ResponseEntity.ok(atividadeService.calcularNotaFinal(alunoId, atividadeId));
    }

    @GetMapping("/turma/{turmaId}/atividade/{atividadeId}/media")
    public ResponseEntity<Double> buscarMediaGeral(@PathVariable Integer turmaId, @PathVariable Integer atividadeId) {
        // Retorna a média da turma para comparar no gráfico
        return ResponseEntity.ok(atividadeService.calcularMediaTurmaAtividade(turmaId, atividadeId));
    }

}