package com.Expresso.Ensino.rest.DTO;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

public record CadastroDTO(
        String nome,
        String login,
        String senha,
        String email,
        String documento, // Garantir que o JS envie 'documento' e não 'cpf'

        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate dataNascimento,

        String tipo // "ALUNO" ou "PROFESSOR"
    ) {}
