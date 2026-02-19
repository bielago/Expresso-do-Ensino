package com.Expresso.Ensino.config;

import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        // 1. Configuração Global
        // Pula atributos nulos (evita erros se um campo opcional estiver vazio)
        modelMapper.getConfiguration().setSkipNullEnabled(true);

        // O pulo do gato: A estratégia LOOSE (Relaxada) ajuda o mapper a entender hierarquias.
        // Ele entende que getProfessor().getId() combina com setProfessorId()
        modelMapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.LOOSE);

        return modelMapper;
    }
}
