package com.Expresso.Ensino.repository;

import com.Expresso.Ensino.model.RespostaModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RespostaRepository extends JpaRepository<RespostaModel, Integer> {

    // Verifica se o aluno já respondeu aquela questão específica
    Optional<RespostaModel> findByAlunoIdAndQuestaoId(Integer alunoId, Long questaoId);

    // Lista todo o histórico de respostas de um aluno
    List<RespostaModel> findByAlunoId(Integer alunoId);

    boolean existsByQuestaoId(Long questaoId);

    @Query("SELECT r FROM RespostaModel r WHERE r.aluno.id = :alunoId AND r.questao.atividade.id = :atividadeId")
    List<RespostaModel> buscarRespostasDoAlunoNaAtividade(
            @Param("alunoId") Integer alunoId,
            @Param("atividadeId") Integer atividadeId
    );
}