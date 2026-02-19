package com.Expresso.Ensino.rest.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AtividadeDTO {
    private Integer id;
    private String titulo;
    private LocalDateTime prazo;
    private String dificuldade;
    private Integer disciplinaId;
    private String labelDisciplina;
    private Double notaMax;
    private Integer turmaId;
    private String labelTurma;
    private Integer professorId;
    private String labelProfessor;
    private List<QuestaoDTO> questoes;
    private boolean concluida;
    private Double notaFinal;
}