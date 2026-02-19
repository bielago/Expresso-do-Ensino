package com.Expresso.Ensino.repository;

import com.Expresso.Ensino.model.QuestaoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestaoRepository extends JpaRepository<QuestaoModel, Long> {

    // Busca todas as questões de uma atividade para o aluno responder
    List<QuestaoModel> findByAtividadeId(Integer atividadeId);

    boolean existsByEnunciadoAndAtividadeIsNull(String enunciado);

    List<QuestaoModel> findByAssuntoContainingIgnoreCaseOrDisciplinaContainingIgnoreCase(String assunto, String disciplina);
}
