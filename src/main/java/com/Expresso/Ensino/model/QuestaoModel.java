package com.Expresso.Ensino.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.util.List;

@Data
@Entity
@Table(name = "Questao")
public class QuestaoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Que_id")
    private Long id;

    @Column(name = "Que_disciplina", length = 100)
    private String disciplina;

    @Column(name = "Que_assunto", length = 255)
    private String assunto;

    @Column(name = "Que_enunciado", columnDefinition = "TEXT")
    private String enunciado;

    @Column(name = "Que_gabarito")
    private Boolean gabarito;

    @Column(name = "Que_tipo_questao")
    private Boolean tipoQuestao = true;

    @Column(name = "Que_geracao_ia")
    private Boolean geradaPorIA;

    @Column(name = "Que_origem")
    private String origem;

    @Column(name = "Que_pontos")
    private Double pontos;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne
    @JoinColumn(name = "Ati_id", nullable = true)
    private AtividadeModel atividade;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne
    @JoinColumn(name = "Pro_id")
    private ProfessorModel professor;

    @OneToMany(mappedBy = "questao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AlternativaModel> alternativas = new java.util.ArrayList<>();
}