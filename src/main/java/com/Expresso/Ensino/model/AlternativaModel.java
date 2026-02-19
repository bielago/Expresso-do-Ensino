package com.Expresso.Ensino.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@Entity
@Table(name = "Alternativa")
public class AlternativaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Alt_id")
    private Integer id;

    @Column(name = "Alt_descricao", length = 255)
    private String descricao;

    @Column(name = "Alt_verdadeiro")
    private Boolean correta;

    @Column(name = "Alt_justificativa", length = 255)
    private String justificativa;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne
    @JoinColumn(name = "Que_id")
    private QuestaoModel questao;

}
