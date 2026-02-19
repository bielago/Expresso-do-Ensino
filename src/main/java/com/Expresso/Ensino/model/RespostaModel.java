package com.Expresso.Ensino.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "Resposta")
public class RespostaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Res_id")
    private Integer id;

    @Column(name = "Res_data_hora")
    private LocalDateTime dataHoraEnvio;

    @Column(name = "Res_resposta", length = 100)
    private String conteudoResposta;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne
    @JoinColumn(name = "Alu_id")
    private AlunoModel aluno;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne
    @JoinColumn(name = "Que_id")
    private QuestaoModel questao;
}
