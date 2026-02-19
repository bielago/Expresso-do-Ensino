package com.Expresso.Ensino.rest.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DesempenhoDTO {
    private String alunoNome;
    private Double nota; // Pode ser null se não entregou
}