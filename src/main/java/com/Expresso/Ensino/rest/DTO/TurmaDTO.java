package com.Expresso.Ensino.rest.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TurmaDTO {
    private Integer id;
    private String nome;
    private Integer professorId; // Referência ao ID do Professor
    private String professorNome;
}