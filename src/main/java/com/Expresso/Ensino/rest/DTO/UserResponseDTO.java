package com.Expresso.Ensino.rest.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserResponseDTO {
    private String nome;
    private String tipo; // "ALUNO" ou "PROFESSOR"
}
