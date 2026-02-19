package com.Expresso.Ensino.rest.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TurmaAlunoDTO {
    private Integer id;
    private Integer turmaId;
    private Integer alunoId;
}
