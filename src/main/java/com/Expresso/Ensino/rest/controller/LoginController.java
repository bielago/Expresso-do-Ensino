package com.Expresso.Ensino.rest.controller;

import com.Expresso.Ensino.model.AlunoModel;
import com.Expresso.Ensino.model.ProfessorModel;
import com.Expresso.Ensino.repository.AlunoRepository;
import com.Expresso.Ensino.repository.ProfessorRepository;
import com.Expresso.Ensino.rest.DTO.LoginDTO;
import com.Expresso.Ensino.rest.DTO.UserResponseDTO;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/usuarios")
public class LoginController {

    @Autowired
    private AlunoRepository alunoRepo;

    @Autowired
    private ProfessorRepository profRepo;

    @PostMapping("/login")
    public ResponseEntity<?> autenticar(@RequestBody LoginDTO dados) {
        // 1. TENTA PROFESSOR PRIMEIRO
        Optional<ProfessorModel> prof = profRepo.findByLogin(dados.getLogin());
        if (prof.isPresent() && prof.get().getSenha().equals(dados.getSenha())) {
            LoginDTO resposta = new LoginDTO();
            resposta.setId(prof.get().getId());
            resposta.setNome(prof.get().getNome());
            resposta.setTipo("PROFESSOR");
            return ResponseEntity.ok(resposta);
        }

        // 2. TENTA ALUNO
        Optional<AlunoModel> aluno = alunoRepo.findByLogin(dados.getLogin());
        if (aluno.isPresent() && aluno.get().getSenha().equals(dados.getSenha())) {
            LoginDTO resposta = new LoginDTO();
            resposta.setId(aluno.get().getId());
            resposta.setNome(aluno.get().getNome());
            resposta.setTipo("ALUNO");
            return ResponseEntity.ok(resposta);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Usuário ou senha inválidos");
    }
}
