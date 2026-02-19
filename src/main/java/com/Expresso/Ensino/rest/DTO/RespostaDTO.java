package com.Expresso.Ensino.rest.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RespostaDTO {
    private Integer id;
    private LocalDateTime dataHoraEnvio;
    private String conteudoResposta;
    private Integer alunoId;
    private Long questaoId;
}
