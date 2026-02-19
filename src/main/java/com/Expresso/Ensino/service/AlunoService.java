package com.Expresso.Ensino.service;

import com.Expresso.Ensino.repository.ProfessorRepository;
import com.Expresso.Ensino.rest.DTO.AlunoDTO;
import com.Expresso.Ensino.model.AlunoModel;
import com.Expresso.Ensino.repository.AlunoRepository;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import org.jspecify.annotations.NonNull;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AlunoService {
    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public AlunoDTO atualizar(Integer id, AlunoDTO dto) {
        if (!alunoRepository.existsById(id)) {
            throw new RuntimeException("Aluno não encontrado!");
        }
        dto.setId(id);
        return salvar(dto);
    }

    public AlunoDTO salvar(@NonNull AlunoDTO dto) {
        // Validação apenas para NOVOS cadastros (id nulo)
        if (dto.getId() == null) {

            // --- 1. Verificações na própria tabela de ALUNO ---
            if (alunoRepository.existsByLogin(dto.getLogin())) {
                throw new RuntimeException("Este login já está em uso por outro aluno!");
            }
            if (alunoRepository.existsByEmail(dto.getEmail())) {
                throw new RuntimeException("Este e-mail já está cadastrado para um aluno!");
            }
            if (alunoRepository.existsByDocumento(dto.getDocumento())) {
                throw new RuntimeException("Este CPF/Documento já está cadastrado para um aluno!");
            }

            // --- 2. VERIFICAÇÃO CRUZADA: Verificações na tabela de PROFESSOR ---
            if (professorRepository.existsByLogin(dto.getLogin())) {
                throw new RuntimeException("Este login já está em uso por um professor!");
            }
            if (professorRepository.existsByEmail(dto.getEmail())) {
                throw new RuntimeException("Este e-mail já está cadastrado para um professor!");
            }
            if (professorRepository.existsByDocumento(dto.getDocumento())) {
                throw new RuntimeException("Este CPF/Documento já está cadastrado para um professor!");
            }
        }

        // Mapeamento e Salvamento
        AlunoModel model = modelMapper.map(dto, AlunoModel.class);
        AlunoModel salvo = alunoRepository.save(model);
        return modelMapper.map(salvo, AlunoDTO.class);
    }

    public Optional<AlunoModel> buscarPorEmail(String email) {
        return alunoRepository.findByEmail(email);
    }

    public List<AlunoDTO> listarTodos() {
        return alunoRepository.findAll().stream()
                .map(a -> modelMapper.map(a, AlunoDTO.class))
                .collect(Collectors.toList());
    }

    public AlunoDTO buscarPorId(Integer id) {
        AlunoModel aluno = alunoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado!"));
        return modelMapper.map(aluno, AlunoDTO.class);
    }

    public void deletar(Integer id) {
        alunoRepository.deleteById(id);
    }
}