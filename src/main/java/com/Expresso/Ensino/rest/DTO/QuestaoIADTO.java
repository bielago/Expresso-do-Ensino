package com.Expresso.Ensino.rest.DTO;

import java.util.List;

/**
 * Record para capturar a resposta da IA.
 * Records em Java já possuem getters automáticos com o nome do campo.
 */
public record QuestaoIADTO(
        String enunciado,
        List<AlternativaIADTO> alternativas
) {
    // Caso precise de algum método de validação, pode colocar aqui
}