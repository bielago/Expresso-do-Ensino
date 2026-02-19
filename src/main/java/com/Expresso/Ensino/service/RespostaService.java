package com.Expresso.Ensino.service;

import com.Expresso.Ensino.rest.DTO.RespostaDTO;
import com.Expresso.Ensino.model.AlunoModel;
import com.Expresso.Ensino.model.QuestaoModel;
import com.Expresso.Ensino.model.RespostaModel;
import com.Expresso.Ensino.repository.AlunoRepository;
import com.Expresso.Ensino.repository.QuestaoRepository;
import com.Expresso.Ensino.repository.RespostaRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RespostaService {

    @Autowired
    private RespostaRepository respostaRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private QuestaoRepository questaoRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public RespostaDTO salvar(RespostaDTO dto) {
        // Verifica se já respondeu para evitar duplicidade (regra de negócio opcional)
        var respostaExistente = respostaRepository.findByAlunoIdAndQuestaoId(dto.getAlunoId(), dto.getQuestaoId());
        if (respostaExistente.isPresent()) {
            throw new RuntimeException("O aluno já respondeu esta questão!");
        }

        RespostaModel resposta = modelMapper.map(dto, RespostaModel.class);

        // Se a data não vier do front, coloca a data de agora (Servidor)
        if (resposta.getDataHoraEnvio() == null) {
            resposta.setDataHoraEnvio(LocalDateTime.now());
        }

        // Vincula Aluno
        AlunoModel aluno = alunoRepository.findById(dto.getAlunoId())
                .orElseThrow(() -> new RuntimeException("Aluno não identificado!"));
        resposta.setAluno(aluno);

        // Vincula Questão
        QuestaoModel questao = questaoRepository.findById(dto.getQuestaoId())
                .orElseThrow(() -> new RuntimeException("Questão não encontrada!"));
        resposta.setQuestao(questao);

        RespostaModel salvo = respostaRepository.save(resposta);
        return modelMapper.map(salvo, RespostaDTO.class);
    }

    public List<RespostaDTO> listarPorAluno(Integer alunoId) {
        return respostaRepository.findByAlunoId(alunoId).stream()
                .map(r -> modelMapper.map(r, RespostaDTO.class))
                .collect(Collectors.toList());
    }
}