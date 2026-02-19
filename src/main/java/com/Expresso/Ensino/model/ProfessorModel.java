package com.Expresso.Ensino.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
@Entity
@Table(name = "Professor")
public class ProfessorModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Pro_id")
    private Integer id;

    @Column(name = "Pro_nome", length = 50)
    private String nome;

    @Column(name = "Pro_login", length = 20, unique = true, nullable = false)
    private String login;

    @Column(name = "Pro_senha", length = 11)
    private String senha;

    @Column(name = "Pro_email", length = 30, unique = true, nullable = false)
    private String email;

    @Column(name = "Pro_documento", length = 11, nullable = false)
    private String documento;

    @Column(name = "Pro_Nascimento")
    private LocalDate dataNascimento;

    // Relacionamentos Inversos (O professor tem várias...)
    @OneToMany(mappedBy = "professor")
    private List<TurmaModel> turmas;

    @OneToMany(mappedBy = "professor")
    private List<AtividadeModel> atividades;

}
