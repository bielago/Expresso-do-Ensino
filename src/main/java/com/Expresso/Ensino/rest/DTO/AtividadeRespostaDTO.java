package com.Expresso.Ensino.rest.DTO;

import lombok.Data;
import java.util.List;

@Data
public class AtividadeRespostaDTO {
    private Integer alunoId;
    private Integer atividadeId;
    private List<ItemRespostaDTO> respostas;

    @Data
    public static class ItemRespostaDTO {
        private Long questaoId;
        private Long alternativaId; // O ID da alternativa que o aluno escolheu
    }
}