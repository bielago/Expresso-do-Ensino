package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.rest.DTO.QuestaoDTO;
import com.Expresso.Ensino.service.QuestaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questoes")
public class QuestaoController {

    @Autowired
    private QuestaoService service;

    @GetMapping("/{id}")
    public ResponseEntity<QuestaoDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    // Alterado de Integer para Long para bater com o Model
    @PutMapping("/{id}")
    public ResponseEntity<QuestaoDTO> atualizar(@PathVariable Long id, @RequestBody QuestaoDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @PostMapping("/salvar")
    public ResponseEntity<QuestaoDTO> salvar(@RequestBody QuestaoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dto));
    }

    /**
     * NOVO ENDPOINT: Chama a IA, gera a questão e já salva no banco de questões.
     * O professorId deve ser enviado pelo Frontend.
     */
    @GetMapping("/gerar-ia")
    public ResponseEntity<QuestaoDTO> gerarQuestaoIA(
            @RequestParam String assunto,
            @RequestParam String disciplina,
            @RequestParam Integer professorId) {

        QuestaoDTO questao = service.gerarESalvarQuestaoIA(assunto, disciplina, professorId);
        return ResponseEntity.ok(questao);
    }

    @GetMapping("/atividade/{atividadeId}")
    public ResponseEntity<List<QuestaoDTO>> listarPorAtividade(@PathVariable Integer atividadeId) {
        return ResponseEntity.ok(service.listarPorAtividade(atividadeId));
    }

    // Alterado de Integer para Long
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<QuestaoDTO>> buscarNoBanco(@RequestParam(required = false, defaultValue = "") String termo) {
        return ResponseEntity.ok(service.buscarNoBanco(termo));
    }
}