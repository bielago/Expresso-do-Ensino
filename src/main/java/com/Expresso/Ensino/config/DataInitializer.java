package com.Expresso.Ensino.config;

import com.Expresso.Ensino.model.DisciplinaModel;
import com.Expresso.Ensino.repository.DisciplinaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(DisciplinaRepository repository) {
        return args -> {
            // Verifica se o banco já tem dados para não duplicar
            if (repository.count() == 0) {
                List<String> nomes = Arrays.asList(
                        "Matemática", "Português", "Física", "Química",
                        "Biologia", "História", "Geografia", "Filosofia",
                        "Sociologia", "Inglês", "Artes", "Educação Física"
                );

                nomes.forEach(nome -> {
                    DisciplinaModel d = new DisciplinaModel();
                    d.setDescricao(nome);
                    repository.save(d);
                });

                System.out.println("✨ Disciplinas carregadas ");
            }
        };
    }
}