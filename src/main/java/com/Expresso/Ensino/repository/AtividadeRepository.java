package com.Expresso.Ensino.repository;

import com.Expresso.Ensino.model.AtividadeModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AtividadeRepository extends JpaRepository<AtividadeModel, Integer> {

    // Lista as atividades pendentes de uma turma
    List<AtividadeModel> findByTurma_Id(Integer turmaId);

    // Lista atividades criadas por um professor
    List<AtividadeModel> findByProfessorId(Integer professorId);
}
