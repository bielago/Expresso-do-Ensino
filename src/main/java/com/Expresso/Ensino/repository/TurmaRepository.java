package com.Expresso.Ensino.repository;

import com.Expresso.Ensino.model.TurmaModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TurmaRepository extends JpaRepository<TurmaModel, Integer> {

    // Lista todas as turmas de um professor específico (Tela Principal do Professor)
    List<TurmaModel> findByProfessorId(Integer professorId);
}
