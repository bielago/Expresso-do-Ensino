package com.Expresso.Ensino.repository;

import com.Expresso.Ensino.model.AlunoModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AlunoRepository extends JpaRepository<AlunoModel, Integer> {
    Optional<AlunoModel> findByLogin(String login);
    Optional<AlunoModel> findByEmail(String email);
    boolean existsByLogin(String login);
    boolean existsByEmail(String email);
    boolean existsByDocumento(String documento);
}