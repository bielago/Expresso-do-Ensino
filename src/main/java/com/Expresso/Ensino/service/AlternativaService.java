package com.Expresso.Ensino.service;

import com.Expresso.Ensino.rest.DTO.AlternativaDTO;
import com.Expresso.Ensino.model.AlternativaModel;
import com.Expresso.Ensino.model.QuestaoModel;
import com.Expresso.Ensino.repository.AlternativaRepository;
import com.Expresso.Ensino.repository.QuestaoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlternativaService {

    @Autowired
    private AlternativaRepository alternativaRepository;

    @Autowired
    private QuestaoRepository questaoRepository; // Necessário para vincular a alternativa

    @Autowired
    private ModelMapper modelMapper;

    /**
     * Salva uma alternativa vinculada a uma questão.
     */
    @Transactional
    public AlternativaDTO atualizar(Integer id, AlternativaDTO dto) {
        if (!alternativaRepository.existsById(id)) {
            throw new RuntimeException("Alternativa não encontrada!");
        }
        dto.setId(id);
        return salvar(dto);
    }

    public AlternativaDTO salvar(AlternativaDTO dto) {
        AlternativaModel alternativa = modelMapper.map(dto, AlternativaModel.class);

        // Vincula à Questão Pai
        if (dto.getQuestaoId() != null) {
            QuestaoModel questao = questaoRepository.findById(dto.getQuestaoId())
                    .orElseThrow(() -> new RuntimeException("Questão não encontrada com ID: " + dto.getQuestaoId()));
            alternativa.setQuestao(questao);
        } else {
            throw new RuntimeException("ID da questão é obrigatório!");
        }

        AlternativaModel salva = alternativaRepository.save(alternativa);
        return modelMapper.map(salva, AlternativaDTO.class);
    }

    /**
     * Lista as alternativas de uma questão.
     */
    public List<AlternativaDTO> listarPorQuestao(Integer questaoId) {
        return alternativaRepository.findByQuestaoId(questaoId)
                .stream()
                .map(alt -> modelMapper.map(alt, AlternativaDTO.class))
                .collect(Collectors.toList());
    }

    public void deletar(Integer id) {
        alternativaRepository.deleteById(id);
    }
}