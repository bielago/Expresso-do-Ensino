package com.Expresso.Ensino.repository;

import com.Expresso.Ensino.model.TurmaAlunoModel;
import com.Expresso.Ensino.rest.DTO.DesempenhoDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TurmaAlunoRepository extends JpaRepository<TurmaAlunoModel, Integer> {

    // Mostra em quais turmas o aluno está matriculado (Tela Principal do Aluno)
    List<TurmaAlunoModel> findByAlunoId(Integer alunoId);

    // Lista todos os alunos de uma turma (Chamada/Notas)
    List<TurmaAlunoModel> findByTurmaId(Integer turmaId);

    Optional<TurmaAlunoModel> findByTurmaIdAndAlunoId(Integer turmaId, Integer alunoId);

    /**
     * Esta Query faz o seguinte:
     * 1. Pega todos os alunos da turma (ta)
     * 2. Tenta somar os pontos das questões onde o aluno tem uma resposta
     * 3. Retorna o nome e a soma (nota)
     */
    @Query("SELECT new com.Expresso.Ensino.rest.DTO.DesempenhoDTO(ta.aluno.nome, SUM(q.pontos)) " +
            "FROM TurmaAlunoModel ta " +
            "LEFT JOIN ta.aluno.respostas r ON r.questao.atividade.id = :atividadeId " +
            "LEFT JOIN r.questao q " +
            "WHERE ta.turma.id = :turmaId " +
            "GROUP BY ta.aluno.id, ta.aluno.nome")
    List<DesempenhoDTO> consultarDesempenhoPorAtividade(
            @Param("turmaId") Integer turmaId,
            @Param("atividadeId") Integer atividadeId
    );

    }