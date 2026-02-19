package com.Expresso.Ensino.repository;

import com.Expresso.Ensino.model.DisciplinaModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DisciplinaRepository extends JpaRepository<DisciplinaModel, Integer> {

    List<DisciplinaModel> findByDescricaoContainingIgnoreCase(String descricao);

}