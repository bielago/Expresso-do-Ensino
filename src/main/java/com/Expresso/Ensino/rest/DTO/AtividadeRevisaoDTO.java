package com.Expresso.Ensino.rest.DTO;

import lombok.Data;
import java.util.List;

@Data
public class AtividadeRevisaoDTO {
    private String titulo;
    private Double notaFinal;
    private List<QuestaoRevisaoDTO> questoes;

    @Data
    public static class QuestaoRevisaoDTO {
        private String enunciado;
        private Long alternativaMarcadaId; // O que o aluno escolheu
        private List<AlternativaRevisaoDTO> alternativas;
    }

    @Data
    public static class AlternativaRevisaoDTO {
        private Long id;
        private String descricao;
        private boolean correta; // Aqui o aluno pode ver o gabarito
    }
}