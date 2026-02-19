package com.Expresso.Ensino.service;

import com.Expresso.Ensino.rest.DTO.TurmaAlunoDTO;
import com.Expresso.Ensino.model.AlunoModel;
import com.Expresso.Ensino.model.TurmaAlunoModel;
import com.Expresso.Ensino.model.TurmaModel;
import com.Expresso.Ensino.repository.AlunoRepository;
import com.Expresso.Ensino.repository.TurmaAlunoRepository;
import com.Expresso.Ensino.repository.TurmaRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TurmaAlunoService {

    @Autowired
    private TurmaAlunoRepository turmaAlunoRepository;

    @Autowired
    private TurmaRepository turmaRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public TurmaAlunoDTO matricular(TurmaAlunoDTO dto) {
        TurmaAlunoModel matricula = new TurmaAlunoModel();

        // Se for edição
        if (dto.getId() != null) {
            matricula.setId(dto.getId());
        }

        // Busca Turma
        TurmaModel turma = turmaRepository.findById(dto.getTurmaId())
                .orElseThrow(() -> new RuntimeException("Turma não encontrada!"));

        // Busca Aluno
        AlunoModel aluno = alunoRepository.findById(dto.getAlunoId())
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado!"));

        matricula.setTurma(turma);
        matricula.setAluno(aluno);

        TurmaAlunoModel salvo = turmaAlunoRepository.save(matricula);
        return modelMapper.map(salvo, TurmaAlunoDTO.class);
    }

    public List<TurmaAlunoDTO> listarPorAluno(Integer alunoId) {
        return turmaAlunoRepository.findByAlunoId(alunoId).stream()
                .map(tm -> modelMapper.map(tm, TurmaAlunoDTO.class))
                .collect(Collectors.toList());
    }

    public void cancelarMatricula(Integer id) {
        turmaAlunoRepository.deleteById(id);
    }
}