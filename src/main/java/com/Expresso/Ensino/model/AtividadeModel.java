package com.Expresso.Ensino.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime; // Atividade tem HORA de prazo
import java.util.List;

@Data
@Entity
@Table(name = "Atividade")
public class AtividadeModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Ati_id")
    private Integer id;

    @Column(name = "Ati_prazo")
    private LocalDateTime prazo;

    @Column(name = "Ati_titulo")
    private String titulo;

    @Column(name = "Ati_dificuldade", length = 15)
    private String dificuldade;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne
    @JoinColumn(name = "Dis_id")
    private DisciplinaModel disciplina;

    @Column(name = "Ati_notamax")
    private Double notaMax;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne
    @JoinColumn(name = "Tur_id")
    @JsonIgnore
    private TurmaModel turma;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToOne
    @JoinColumn(name = "Pro_id")
    private ProfessorModel professor;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "atividade", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<QuestaoModel> questoes;
}
