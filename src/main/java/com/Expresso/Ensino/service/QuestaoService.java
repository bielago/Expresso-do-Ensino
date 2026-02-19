package com.Expresso.Ensino.service;

import com.Expresso.Ensino.model.AlternativaModel;
import com.Expresso.Ensino.model.AtividadeModel;
import com.Expresso.Ensino.model.QuestaoModel;
import com.Expresso.Ensino.model.ProfessorModel;
import com.Expresso.Ensino.repository.AtividadeRepository;
import com.Expresso.Ensino.repository.QuestaoRepository;
import com.Expresso.Ensino.repository.ProfessorRepository;
import com.Expresso.Ensino.rest.DTO.QuestaoDTO;
import com.Expresso.Ensino.rest.DTO.QuestaoIADTO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuestaoService {

    @Autowired
    private QuestaoRepository questaoRepository;

    @Autowired
    private AtividadeRepository atividadeRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private QuestaoIAService questaoIAService;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional
    public QuestaoDTO gerarESalvarQuestaoIA(String assunto, String disciplina, Integer professorId) {
        QuestaoIADTO dadosIA = questaoIAService.gerarQuestao(assunto, disciplina);

        QuestaoModel questao = new QuestaoModel();
        questao.setEnunciado(dadosIA.enunciado());
        questao.setAssunto(assunto);
        questao.setDisciplina(disciplina);
        questao.setOrigem("IA");
        questao.setGeradaPorIA(true);
        questao.setTipoQuestao(true); // Geralmente IA gera múltipla escolha

        ProfessorModel professor = professorRepository.findById(professorId)
                .orElseThrow(() -> new RuntimeException("Professor não encontrado"));
        questao.setProfessor(professor);

        List<AlternativaModel> alternativas = dadosIA.alternativas().stream().map(altDTO -> {
            AlternativaModel alt = new AlternativaModel();
            alt.setDescricao(altDTO.descricao());
            alt.setCorreta(altDTO.correta());
            alt.setQuestao(questao);
            return alt;
        }).collect(Collectors.toList());

        questao.setAlternativas(alternativas);

        QuestaoModel salva = questaoRepository.save(questao);
        return modelMapper.map(salva, QuestaoDTO.class);
    }

    @Transactional
    public QuestaoDTO salvar(QuestaoDTO dto) {
        // 1. Mapeia o básico
        QuestaoModel questao = modelMapper.map(dto, QuestaoModel.class);

        // Se o ID vier como 0 ou nulo, garantimos que o Hibernate trate como novo registro
        if (dto.getId() == null || dto.getId() == 0) {
            questao.setId(null);
        }

        // 2. Vincula a Atividade se existir
        if (dto.getAtividadeId() != null) {
            AtividadeModel atividade = atividadeRepository.findById(dto.getAtividadeId())
                    .orElseThrow(() -> new RuntimeException("Atividade não encontrada"));
            questao.setAtividade(atividade);
        }

        // 3. Vincula cada alternativa à questão pai
        if (questao.getAlternativas() != null) {
            questao.getAlternativas().forEach(alt -> {
                alt.setQuestao(questao);
                // IMPORTANTE: Se o ID da alternativa vier como 0, resete para null também
                if (alt.getId() != null && alt.getId() == 0) {
                    alt.setId(null);
                }
            });
        }

        if (questao.getOrigem() == null) {
            questao.setOrigem("MANUAL");
        }

        QuestaoModel questaoSalva = questaoRepository.save(questao);
        return modelMapper.map(questaoSalva, QuestaoDTO.class);
    }

    public List<QuestaoDTO> buscarNoBanco(String termo) {
        // Se o termo for muito curto ou nulo, podemos retornar uma lista vazia ou as últimas 20 questões
        if (termo == null || termo.trim().isEmpty()) {
            return questaoRepository.findAll().stream()
                    .limit(20) // Limita para não sobrecarregar a tela inicialmente
                    .map(q -> modelMapper.map(q, QuestaoDTO.class))
                    .collect(Collectors.toList());
        }

        // Chama o método que criamos no Repository (passando o termo para os dois campos)
        return questaoRepository.findByAssuntoContainingIgnoreCaseOrDisciplinaContainingIgnoreCase(termo, termo)
                .stream()
                .map(q -> modelMapper.map(q, QuestaoDTO.class))
                .collect(Collectors.toList());
    }

    @Transactional
    public QuestaoDTO atualizar(Long id, QuestaoDTO dto) {
        // 1. Verifica se a questão realmente existe no banco antes de tentar "atualizar"
        if (!questaoRepository.existsById(id)) {
            throw new RuntimeException("Questão não encontrada!");
        }

        // 2. Garante que o ID do DTO seja o ID que veio na URL da requisição
        // Isso evita que alguém envie um ID no JSON diferente do ID da rota
        dto.setId(id);

        // 3. Reutiliza a lógica do método salvar
        // Como o ID agora não é mais zero e existe no banco, o JPA fará um UPDATE em vez de INSERT
        return salvar(dto);
    }

    public List<QuestaoDTO> listarPorAtividade(Integer atividadeId) {
        // Certifique-se que seu Repository tenha este método: findByAtividadeId
        return questaoRepository.findByAtividadeId(atividadeId).stream()
                .map(q -> modelMapper.map(q, QuestaoDTO.class))
                .collect(Collectors.toList());
    }

    public QuestaoDTO buscarPorId(Long id) {
        QuestaoModel questao = questaoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Questão não encontrada!"));
        return modelMapper.map(questao, QuestaoDTO.class);
    }

    @Transactional
    public void deletar(Long id) {
        if (!questaoRepository.existsById(id)) {
            throw new RuntimeException("Questão não encontrada!");
        }
        questaoRepository.deleteById(id);
    }
}