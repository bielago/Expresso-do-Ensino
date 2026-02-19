package com.Expresso.Ensino.rest.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfessorDTO {
    private Integer id;
    private String nome;
    private String login;
    private String senha;
    private String email;
    private String documento;
    private LocalDate dataNascimento;
}