package com.Expresso.Ensino.service;

import com.Expresso.Ensino.model.AlunoModel;
import com.Expresso.Ensino.model.ProfessorModel;
import com.Expresso.Ensino.repository.AlunoRepository;
import com.Expresso.Ensino.repository.ProfessorRepository;
import com.Expresso.Ensino.rest.DTO.CadastroDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CadastroService {

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    public Object salvar(CadastroDTO dto) {

        // 1. VALIDAÇÃO CRUZADA: O Login ou E-mail já existem em alguma das tabelas?
        // Isso impede que um Aluno use o mesmo login de um Professor e vice-versa.
        validarUnicidadeGlobal(dto);

        if ("ALUNO".equalsIgnoreCase(dto.tipo())) {
            AlunoModel aluno = new AlunoModel();
            aluno.setNome(dto.nome());
            aluno.setLogin(dto.login());
            aluno.setSenha(dto.senha());
            aluno.setEmail(dto.email());
            aluno.setDocumento(dto.documento());
            aluno.setDataNascimento(dto.dataNascimento());

            return alunoRepository.save(aluno);
        }
        else if ("PROFESSOR".equalsIgnoreCase(dto.tipo())) {
            ProfessorModel professor = new ProfessorModel();
            professor.setNome(dto.nome());
            professor.setLogin(dto.login());
            professor.setSenha(dto.senha());
            professor.setEmail(dto.email());
            professor.setDocumento(dto.documento());
            professor.setDataNascimento(dto.dataNascimento());

            return professorRepository.save(professor);
        }

        throw new IllegalArgumentException("Tipo de usuário inválido: " + dto.tipo());
    }

    private void validarUnicidadeGlobal(CadastroDTO dto) {
        // Verifica se o LOGIN já existe em Alunos OU Professores
        boolean loginExistente = alunoRepository.existsByLogin(dto.login()) ||
                professorRepository.existsByLogin(dto.login());

        if (loginExistente) {
            throw new RuntimeException("Este nome de login já está em uso no Expresso.");
        }

        // Verifica se o EMAIL já existe em Alunos OU Professores
        boolean emailExistente = alunoRepository.existsByEmail(dto.email()) ||
                professorRepository.existsByEmail(dto.email());

        if (emailExistente) {
            throw new RuntimeException("Este e-mail já está cadastrado no sistema.");
        }

        // Note que NÃO validamos o documento (CPF) aqui, permitindo a duplicidade entre cargos.
    }
}