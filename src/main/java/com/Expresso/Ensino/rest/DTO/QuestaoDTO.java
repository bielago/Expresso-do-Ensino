package com.Expresso.Ensino.rest.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestaoDTO {
    private Long id;
    private String enunciado;
    private String assunto;
    private Boolean gabarito;
    private Boolean tipoQuestao; // true = objetiva, false = discursiva
    private Boolean geradaPorIA;
    private Double pontos;
    private Integer atividadeId;
    private boolean salvarNoAcervo;
    private List<AlternativaDTO> alternativas;
    private Integer respostaAlunoId;
}
