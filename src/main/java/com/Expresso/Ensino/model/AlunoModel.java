package com.Expresso.Ensino.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate; // Note que nascimento é apenas Data
import java.util.List;

@Data
@Entity
@Table(name = "Aluno")
public class AlunoModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Alu_id")
    private Integer id;

    @Column(name = "Alu_nome", length = 50)
    private String nome;

    @Column(name = "Alu_login", length = 20, unique = true, nullable = false)
    private String login;

    @Column(name = "Alu_senha", length = 11)
    private String senha;

    @Column(name = "Alu_documento", length = 11, nullable = false)
    private String documento;

    @Column(name = "Alu_email", length = 30, unique = true, nullable = false)
    private String email;

    @Column(name = "Alu_data_Nascimento")
    private LocalDate dataNascimento;

    // Relacionamento com a tabela intermediária
    @OneToMany(mappedBy = "aluno")
    @JsonIgnoreProperties("aluno")
    private List<TurmaAlunoModel> matriculas;

    @OneToMany(mappedBy = "aluno")
    @JsonIgnoreProperties("aluno")
    private List<RespostaModel> respostas;

}
