package com.Expresso.Ensino.repository;

import com.Expresso.Ensino.model.AlternativaModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlternativaRepository extends JpaRepository<AlternativaModel, Integer> {

    // Carrega as alternativas de uma questão
    List<AlternativaModel> findByQuestaoId(Integer questaoId);
}
