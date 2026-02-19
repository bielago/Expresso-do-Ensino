package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.model.AtividadeModel;
import com.Expresso.Ensino.model.RespostaModel;
import com.Expresso.Ensino.repository.AtividadeRepository;
import com.Expresso.Ensino.repository.RespostaRepository;
import com.Expresso.Ensino.rest.DTO.AtividadeDTO;
import com.Expresso.Ensino.rest.DTO.AtividadeRespostaDTO;
import com.Expresso.Ensino.service.AtividadeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/atividades")
public class AtividadeController {

    @Autowired
    private AtividadeService service;

    @Autowired
    private AtividadeRepository atividadeRepository;

    @Autowired
    private RespostaRepository respostaRepository;

    @Autowired
    private org.modelmapper.ModelMapper modelMapper;

    @PutMapping("/{id}")
    public ResponseEntity<AtividadeDTO> atualizar(@PathVariable Integer id, @RequestBody AtividadeDTO dto) {
        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @PostMapping("/salvar")
    public ResponseEntity<AtividadeDTO> salvar(@RequestBody AtividadeDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.salvar(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AtividadeDTO> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @GetMapping("/turma/{turmaId}")
    public ResponseEntity<List<AtividadeDTO>> listarPorTurma(@PathVariable Integer turmaId) {
        List<AtividadeDTO> atividades = service.listarPorTurma(turmaId);
        return ResponseEntity.ok(atividades);
    }


    // Listar atividades criadas pelo professor
    @GetMapping("/professor/{professorId}")
    public ResponseEntity<List<AtividadeDTO>> listarPorProfessor(@PathVariable Integer professorId) {
        return ResponseEntity.ok(service.listarPorProfessor(professorId));
    }

    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<AtividadeDTO>> listarAtividadesParaDesempenho(@PathVariable Integer alunoId) {
        // Reutilizamos a lógica que busca todas as atividades do aluno
        List<AtividadeDTO> atividades = service.listarTodasAsAtividadesDoAluno(alunoId);
        return ResponseEntity.ok(atividades);
    }

    @GetMapping("/aluno/{alunoId}/todas")
    public ResponseEntity<List<AtividadeDTO>> listarTodasDoAluno(@PathVariable Integer alunoId) {
        // Busca todas as turmas que o aluno está matriculado e traz as atividades delas
        return ResponseEntity.ok(service.listarTodasAsAtividadesDoAluno(alunoId));
    }

    @GetMapping("/{id}/revisao/{alunoId}")
    public ResponseEntity<AtividadeDTO> gerarRevisao(
            @PathVariable Integer id,
            @PathVariable Integer alunoId) {

        // 1. Busca os dados básicos da atividade
        AtividadeDTO dto = service.buscarPorId(id);

        // 2. NOVIDADE: Calcula a nota final e coloca no DTO
        Double notaFinal = service.calcularNotaFinal(alunoId, id);
        dto.setNotaFinal(notaFinal); // Certifique-se que o AtividadeDTO tem esse campo!

        // 3. Preenche o campo respostaAlunoId para cada questão (como você já fazia)
        if (dto.getQuestoes() != null) {
            dto.getQuestoes().forEach(qDto -> {
                Integer idAlternativaMarcada = service.buscarRespostaDoAluno(alunoId, qDto.getId());
                qDto.setRespostaAlunoId(idAlternativaMarcada);
            });
        }

        return ResponseEntity.ok(dto);
    }

    @PostMapping("/finalizar")
    public ResponseEntity<Void> finalizar(@RequestBody AtividadeRespostaDTO dto) {
        service.processarRespostas(dto);
        return ResponseEntity.ok().build();
    }

    // Adicione este método no seu Controller
    @GetMapping("/{id}/detalhes")
    public ResponseEntity<AtividadeDTO> obterDetalhes(@PathVariable Integer id) {
        // Usamos o buscarPorId que você já tem no service
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id) {
        service.deletar(id);
        return ResponseEntity.noContent().build();
    }
}