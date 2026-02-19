package com.Expresso.Ensino.rest.DTO;

import lombok.Data;
import java.util.List;

@Data
public class AtividadeDetalhesDTO {
    private Integer id;
    private String titulo;
    private String prazo;
    private String dificuldade;
    private List<QuestaoResolucaoDTO> questoes;

    @Data
    public static class QuestaoResolucaoDTO {
        private Long id;
        private String enunciado;
        private List<AlternativaSimplesDTO> alternativas;
    }

    @Data
    public static class AlternativaSimplesDTO {
        private Long id;
        private String descricao;
    }
}