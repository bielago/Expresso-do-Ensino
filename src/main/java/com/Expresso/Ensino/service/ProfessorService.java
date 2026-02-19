package com.Expresso.Ensino.service;

import com.Expresso.Ensino.repository.AlunoRepository;
import com.Expresso.Ensino.rest.DTO.AlunoDTO;
import com.Expresso.Ensino.rest.DTO.ProfessorDTO;
import com.Expresso.Ensino.model.ProfessorModel;
import com.Expresso.Ensino.repository.ProfessorRepository;
import org.jspecify.annotations.NonNull;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProfessorService {

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public ProfessorDTO atualizar(Integer id, ProfessorDTO dto) {
        if (!professorRepository.existsById(id)) {
            throw new RuntimeException("Professor não encontrado para atualização!");
        }
        dto.setId(id); // Garante que o ID do DTO é o mesmo da URL
        return salvar(dto); // Reaproveita a lógica de salvar
    }

    public ProfessorDTO salvar(@NonNull ProfessorDTO dto) {
        // Validação apenas para NOVOS cadastros (id nulo)
        if (dto.getId() == null) {
            // --- Verificações na tabela de PROFESSOR ---
            if (professorRepository.existsByLogin(dto.getLogin())) {
                throw new RuntimeException("Este login já está em uso por outro professor!");
            }
            if (professorRepository.existsByEmail(dto.getEmail())) {
                throw new RuntimeException("Este e-mail já está cadastrado para um professor!");
            }
            if (professorRepository.existsByDocumento(dto.getDocumento())) {
                throw new RuntimeException("Este CPF/Documento já está cadastrado para um professor!");
            }

            // --- VERIFICAÇÃO CRUZADA: Verificações na tabela de ALUNO ---
            if (alunoRepository.existsByLogin(dto.getLogin())) {
                throw new RuntimeException("Este login já está em uso por um aluno!");
            }
            if (alunoRepository.existsByEmail(dto.getEmail())) {
                throw new RuntimeException("Este e-mail já está cadastrado para um aluno!");
            }
            if (alunoRepository.existsByDocumento(dto.getDocumento())) {
                throw new RuntimeException("Este CPF/Documento já está cadastrado para um aluno!");
            }
        }

        // Se passou por todas as validações, prossegue com o salvamento
        ProfessorModel model = modelMapper.map(dto, ProfessorModel.class);
        ProfessorModel salvo = professorRepository.save(model);
        return modelMapper.map(salvo, ProfessorDTO.class);
    }

    public List<ProfessorDTO> listarTodos() {
        return professorRepository.findAll().stream()
                .map(p -> modelMapper.map(p, ProfessorDTO.class))
                .collect(Collectors.toList());
    }

    public ProfessorDTO buscarPorId(Integer id) {
        ProfessorModel professor = professorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Professor não encontrado!"));
        return modelMapper.map(professor, ProfessorDTO.class);
    }

    public void deletar(Integer id) {
        professorRepository.deleteById(id);
    }
}
