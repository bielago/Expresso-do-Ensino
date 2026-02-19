package com.Expresso.Ensino.service;

import com.Expresso.Ensino.model.*;
import com.Expresso.Ensino.repository.*;
import com.Expresso.Ensino.rest.DTO.AtividadeDTO;
import com.Expresso.Ensino.rest.DTO.AtividadeRespostaDTO;
import com.Expresso.Ensino.rest.DTO.DesempenhoDTO;
import com.Expresso.Ensino.rest.DTO.QuestaoDTO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AtividadeService {

    @Autowired
    private AtividadeRepository atividadeRepository;

    @Autowired
    private QuestaoRepository questaoRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private TurmaRepository turmaRepository;

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private RespostaRepository respostaRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Autowired
    private TurmaAlunoRepository turmaAlunoRepository;


    @Transactional
    public AtividadeDTO atualizar(Integer id, AtividadeDTO dto) {
        if (!atividadeRepository.existsById(id)) {
            throw new RuntimeException("Atividade não encontrada!");
        }
        dto.setId(id);
        return salvar(dto);
    }

    @Transactional
    public AtividadeDTO salvar(AtividadeDTO dto) {
        // 1. Validação de data
        if (dto.getPrazo() != null && dto.getPrazo().isBefore(LocalDateTime.now().withHour(0).withMinute(0))) {
            throw new RuntimeException("O prazo da atividade não pode ser uma data passada.");
        }

        // 2. Buscamos ou instanciamos a Atividade
        AtividadeModel atividade = (dto.getId() != null)
                ? atividadeRepository.findById(dto.getId()).orElse(new AtividadeModel())
                : new AtividadeModel();

        atividade.setTitulo(dto.getTitulo());
        atividade.setPrazo(dto.getPrazo());
        atividade.setDificuldade(dto.getDificuldade());
        atividade.setNotaMax(dto.getNotaMax());

        // 3. Relacionamentos obrigatórios
        ProfessorModel professor = professorRepository.findById(dto.getProfessorId())
                .orElseThrow(() -> new RuntimeException("Professor não encontrado"));
        TurmaModel turma = turmaRepository.findById(dto.getTurmaId())
                .orElseThrow(() -> new RuntimeException("Turma não encontrada"));
        DisciplinaModel disciplina = disciplinaRepository.findById(dto.getDisciplinaId())
                .orElseThrow(() -> new RuntimeException("Disciplina não encontrada"));

        atividade.setProfessor(professor);
        atividade.setTurma(turma);
        atividade.setDisciplina(disciplina);

        if (atividade.getId() != null && atividade.getQuestoes() != null) {
            // Pegamos os IDs das questões que vieram no DTO (as que devem ficar)
            List<Long> idsDasQuestoesQueFicam = dto.getQuestoes().stream()
                    .map(QuestaoDTO::getId)
                    .filter(id -> id != null)
                    .collect(Collectors.toList());

            // Para cada questão que já estava na atividade no banco...
            for (QuestaoModel qExistente : atividade.getQuestoes()) {
                // Se a questão atual não está na lista das que devem ficar
                if (!idsDasQuestoesQueFicam.contains(qExistente.getId())) {
                    // Desvinculamos ela da atividade no banco de dados
                    qExistente.setAtividade(null);
                    questaoRepository.save(qExistente);
                }
            }
        }

        // --- MUDANÇA ESSENCIAL AQUI ---
        // 4. Salvar a Atividade primeiro para garantir que ela tenha um ID no banco
        // Isso evita o erro "TransientObjectException"
        final AtividadeModel atividadeSalvaNoBanco = atividadeRepository.saveAndFlush(atividade);

        // 5. Processamos as questões vinculando-as ao objeto já persistido
        if (dto.getQuestoes() != null) {
            List<QuestaoModel> questoesProcessadas = dto.getQuestoes().stream().map(qDto -> {

                QuestaoModel questao;
                if (qDto.getId() != null) {
                    questao = questaoRepository.findById(qDto.getId()).orElse(new QuestaoModel());
                } else {
                    questao = new QuestaoModel();
                }

                questao.setEnunciado(qDto.getEnunciado());
                questao.setAssunto(qDto.getAssunto() != null ? qDto.getAssunto() : "Geral");
                questao.setProfessor(professor);
                questao.setDisciplina(disciplina.getDescricao());
                questao.setPontos(qDto.getPontos() != null ? qDto.getPontos() : 0.0);

                // Vincula à atividade que salvamos no passo 4
                questao.setAtividade(atividadeSalvaNoBanco);

                boolean ehIA = qDto.getGeradaPorIA() != null && qDto.getGeradaPorIA();
                questao.setGeradaPorIA(ehIA);
                questao.setOrigem(ehIA ? "IA" : "MANUAL");
                questao.setTipoQuestao(true);

                // --- PROCESSAMENTO DE ALTERNATIVAS ---
                if (qDto.getAlternativas() != null) {
                    questao.getAlternativas().clear();
                    for (var altDto : qDto.getAlternativas()) {
                        AlternativaModel alt = new AlternativaModel();
                        if (altDto.getId() != null) alt.setId(altDto.getId());
                        alt.setDescricao(altDto.getDescricao());
                        alt.setCorreta(altDto.getCorreta() != null ? altDto.getCorreta() : false);
                        alt.setQuestao(questao);
                        questao.getAlternativas().add(alt);
                    }
                }

                // --- LÓGICA DE SALVAMENTO NO ACERVO ---
                if (qDto.isSalvarNoAcervo()) {
                    boolean jaExisteNoAcervo = questaoRepository.existsByEnunciadoAndAtividadeIsNull(questao.getEnunciado());

                    if (!jaExisteNoAcervo) {
                        QuestaoModel questaoAcervo = new QuestaoModel();
                        questaoAcervo.setEnunciado(questao.getEnunciado());
                        questaoAcervo.setAssunto(questao.getAssunto());
                        questaoAcervo.setProfessor(professor);
                        questaoAcervo.setDisciplina(questao.getDisciplina());
                        questaoAcervo.setOrigem(questao.getOrigem());
                        questaoAcervo.setGeradaPorIA(questao.getGeradaPorIA());
                        questaoAcervo.setTipoQuestao(true);
                        questaoAcervo.setPontos(0.0);
                        questaoAcervo.setAtividade(null);

                        List<AlternativaModel> altsAcervo = questao.getAlternativas().stream().map(a -> {
                            AlternativaModel novaAlt = new AlternativaModel();
                            novaAlt.setDescricao(a.getDescricao());
                            novaAlt.setCorreta(a.getCorreta());
                            novaAlt.setQuestao(questaoAcervo);
                            return novaAlt;
                        }).collect(Collectors.toList());
                        questaoAcervo.setAlternativas(altsAcervo);

                        questaoRepository.save(questaoAcervo);
                    }
                }
                return questao;
            }).collect(Collectors.toList());

            // Validação matemática
            double totalQuestoes = questoesProcessadas.stream().mapToDouble(q -> q.getPontos() != null ? q.getPontos() : 0.0).sum();
            if (totalQuestoes > (dto.getNotaMax() + 0.01)) {
                throw new RuntimeException("A soma dos pontos (" + totalQuestoes + ") excede o máximo (" + dto.getNotaMax() + ")");
            }

            // 6. Salvamos as questões manualmente (já que não há Cascade ALL)
            questaoRepository.saveAll(questoesProcessadas);

            // Atualiza a lista na atividade para o retorno do DTO estar completo
            atividadeSalvaNoBanco.setQuestoes(questoesProcessadas);
        }

        // 7. Preparação do Retorno DTO
        AtividadeDTO responseDTO = new AtividadeDTO();
        responseDTO.setId(atividadeSalvaNoBanco.getId());
        responseDTO.setTitulo(atividadeSalvaNoBanco.getTitulo());
        responseDTO.setPrazo(atividadeSalvaNoBanco.getPrazo());
        responseDTO.setDificuldade(atividadeSalvaNoBanco.getDificuldade());
        responseDTO.setNotaMax(atividadeSalvaNoBanco.getNotaMax());
        responseDTO.setProfessorId(atividadeSalvaNoBanco.getProfessor().getId());
        responseDTO.setTurmaId(atividadeSalvaNoBanco.getTurma().getId());
        responseDTO.setDisciplinaId(atividadeSalvaNoBanco.getDisciplina().getId());
        responseDTO.setLabelTurma(atividadeSalvaNoBanco.getTurma().getNome());
        responseDTO.setLabelDisciplina(atividadeSalvaNoBanco.getDisciplina().getDescricao());

        if (atividadeSalvaNoBanco.getQuestoes() != null) {
            responseDTO.setQuestoes(atividadeSalvaNoBanco.getQuestoes().stream()
                    .map(q -> modelMapper.map(q, QuestaoDTO.class))
                    .collect(Collectors.toList()));
        }

        return responseDTO;
    }

    public Double calcularNotaFinal(Integer alunoId, Integer atividadeId) {
        AtividadeModel atividade = atividadeRepository.findById(atividadeId)
                .orElseThrow(() -> new RuntimeException("Atividade não encontrada"));

        double notaObtida = 0.0;

        for (QuestaoModel questao : atividade.getQuestoes()) {
            Integer respostaId = buscarRespostaDoAluno(alunoId, questao.getId());

            if (respostaId != null && questao.getAlternativas() != null) {
                boolean acertou = questao.getAlternativas().stream()
                        .anyMatch(alt -> alt.getId().equals(respostaId) && alt.getCorreta());

                if (acertou) {
                    notaObtida += (questao.getPontos() != null ? questao.getPontos() : 0.0);
                }
            }
        }
        return notaObtida;
    }

    private void aplicarRelacionamentos(AtividadeDTO dto, AtividadeModel atividade) {
        ProfessorModel professor = professorRepository.findById(dto.getProfessorId())
                .orElseThrow(() -> new RuntimeException("Professor não encontrado com ID: " + dto.getProfessorId()));

        TurmaModel turma = turmaRepository.findById(dto.getTurmaId())
                .orElseThrow(() -> new RuntimeException("Turma não encontrada com ID: " + dto.getTurmaId()));

        DisciplinaModel disciplina = disciplinaRepository.findById(dto.getDisciplinaId())
                .orElseThrow(() -> new RuntimeException("Disciplina não encontrada com ID: " + dto.getDisciplinaId()));

        atividade.setProfessor(professor);
        atividade.setTurma(turma);
        atividade.setDisciplina(disciplina);
    }

    public List<AtividadeDTO> listarPorTurma(Integer turmaId) {
        // Aqui chamamos o Repository passando o ID numérico
        List<AtividadeModel> atividades = atividadeRepository.findByTurma_Id(turmaId);

        return atividades.stream()
                .map(ati -> modelMapper.map(ati, AtividadeDTO.class))
                .collect(Collectors.toList());
    }

    public AtividadeDTO buscarPorId(Integer id) {
        AtividadeModel ati = atividadeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Atividade não encontrada!"));

        AtividadeDTO dto = modelMapper.map(ati, AtividadeDTO.class);

        // Garante que as labels apareçam no modal
        if (ati.getTurma() != null) dto.setLabelTurma(ati.getTurma().getNome());
        if (ati.getDisciplina() != null) dto.setLabelDisciplina(ati.getDisciplina().getDescricao());

        return dto;
    }

    public List<AtividadeDTO> listarTodas() {
        return atividadeRepository.findAll().stream()
                .map(a -> modelMapper.map(a, AtividadeDTO.class))
                .collect(Collectors.toList());
    }

    public List<AtividadeDTO> listarPorProfessor(Integer professorId) {
        return atividadeRepository.findByProfessorId(professorId).stream()
                .map(ati -> {
                    AtividadeDTO dto = new AtividadeDTO();

                    // Mapeamento Manual dos campos básicos
                    dto.setId(ati.getId());
                    dto.setTitulo(ati.getTitulo());
                    dto.setPrazo(ati.getPrazo());
                    dto.setDificuldade(ati.getDificuldade());

                    // Mapeamento dos IDs de relacionamento
                    dto.setProfessorId(ati.getProfessor().getId());
                    dto.setTurmaId(ati.getTurma().getId());
                    dto.setDisciplinaId(ati.getDisciplina().getId());

                    // Mapeamento dos nomes (Labels) para o JavaScript ler
                    // É aqui que o "N/A" e "Geral" morrem e os nomes reais aparecem
                    if (ati.getTurma() != null) {
                        dto.setLabelTurma(ati.getTurma().getNome());
                    }

                    if (ati.getDisciplina() != null) {
                        dto.setLabelDisciplina(ati.getDisciplina().getDescricao());
                    }

                    return dto;
                })
                .collect(Collectors.toList());
    }

    public List<AtividadeDTO> listarTodasAsAtividadesDoAluno(Integer alunoId) {
        // 1. Busca as matrículas do aluno
        List<TurmaAlunoModel> matriculas = turmaAlunoRepository.findByAlunoId(alunoId);

        // 2. Extrai os IDs das turmas
        List<Integer> turmaIds = matriculas.stream()
                .map(m -> m.getTurma().getId())
                .collect(Collectors.toList());

        // 3. Busca atividades das turmas do aluno
        List<AtividadeModel> atividades = atividadeRepository.findAll().stream()
                .filter(a -> turmaIds.contains(a.getTurma().getId()))
                .collect(Collectors.toList());

        // 4. Converte para DTO com dados completos para o Desempenho
        return atividades.stream().map(ati -> {
            AtividadeDTO dto = modelMapper.map(ati, AtividadeDTO.class);

            // Lógica de conclusão: verifica se há ao menos uma resposta para as questões dessa atividade
            boolean concluida = ati.getQuestoes().stream().anyMatch(q ->
                    respostaRepository.findByAlunoIdAndQuestaoId(alunoId, q.getId()).isPresent()
            );

            dto.setConcluida(concluida);

            // Labels fundamentais para os Cards e Gráficos
            if (ati.getTurma() != null) dto.setLabelTurma(ati.getTurma().getNome());
            if (ati.getDisciplina() != null) dto.setLabelDisciplina(ati.getDisciplina().getDescricao());
            if (ati.getProfessor() != null) dto.setLabelProfessor(ati.getProfessor().getNome());

            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void finalizarAtividade(Integer alunoId, List<RespostaModel> respostas) {
        AlunoModel aluno = alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        for (RespostaModel resp : respostas) {
            resp.setAluno(aluno);
            resp.setDataHoraEnvio(LocalDateTime.now());
            // Se a resposta for um ID de alternativa, o conteúdo será o ID em String
            respostaRepository.save(resp);
        }
    }

    @Transactional
    public void processarRespostas(AtividadeRespostaDTO dto) {
        AlunoModel aluno = alunoRepository.findById(dto.getAlunoId())
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado"));

        for (AtividadeRespostaDTO.ItemRespostaDTO item : dto.getRespostas()) {
            QuestaoModel questao = questaoRepository.findById(item.getQuestaoId())
                    .orElseThrow(() -> new RuntimeException("Questão não encontrada"));

            RespostaModel resposta = new RespostaModel();
            resposta.setAluno(aluno);
            resposta.setQuestao(questao);
            resposta.setDataHoraEnvio(LocalDateTime.now());

            // Salvamos o ID da alternativa como String no seu campo conteudoResposta
            resposta.setConteudoResposta(item.getAlternativaId().toString());

            respostaRepository.save(resposta);
        }
    }

    public Integer buscarRespostaDoAluno(Integer alunoId, Long questaoId) {
        return respostaRepository.findByAlunoIdAndQuestaoId(alunoId, questaoId)
                .map(res -> {
                    try {
                        // Tenta converter o conteúdo da String para Integer (ID da Alternativa)
                        return Integer.parseInt(res.getConteudoResposta());
                    } catch (NumberFormatException e) {
                        // Caso o conteúdo não seja um número (ex: resposta dissertativa), retorna null
                        return null;
                    }
                })
                .orElse(null); // Retorna null se o aluno não respondeu a essa questão
    }

    public List<DesempenhoDTO> buscarDesempenhoDaTurma(Integer turmaId, Integer atividadeId) {
        // Busca os alunos matriculados na turma
        List<TurmaAlunoModel> matriculas = turmaAlunoRepository.findByTurmaId(turmaId);

        return matriculas.stream().map(m -> {
            DesempenhoDTO dto = new DesempenhoDTO();
            dto.setAlunoNome(m.getAluno().getNome());

            // CHAMA O CÁLCULO REAL
            Double notaReal = calcularNotaFinal(m.getAluno().getId(), atividadeId);
            dto.setNota(notaReal);

            return dto;
        }).collect(Collectors.toList());
    }

    public Double calcularMediaTurmaAtividade(Integer turmaId, Integer atividadeId) {
        // Busca o desempenho de todos os alunos daquela turma na atividade
        List<DesempenhoDTO> desempenhoAlunos = buscarDesempenhoDaTurma(turmaId, atividadeId);

        // Calcula a média das notas usando Stream
        return desempenhoAlunos.stream()
                .mapToDouble(DesempenhoDTO::getNota)
                .average()
                .orElse(0.0);
    }

    @Transactional
    public void deletar(Integer id) {
        AtividadeModel atividade = atividadeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Atividade não encontrada!"));

        if (atividade.getQuestoes() != null) {
            List<QuestaoModel> copiarQuestoes = new ArrayList<>(atividade.getQuestoes());

            for (QuestaoModel questao : copiarQuestoes) {
                boolean temRespostas = respostaRepository.existsByQuestaoId(questao.getId());

                if (temRespostas) {
                    // Se tem resposta, apenas desvinculamos.
                    // Ela vira uma questão "histórica" (não duplica no acervo pois está sem label de acervo)
                    questao.setAtividade(null);
                    questaoRepository.save(questao);
                } else {
                    // Se NÃO tem resposta, vamos apagar para não poluir/duplicar
                    // Mas antes, precisamos desvincular da atividade
                    atividade.getQuestoes().remove(questao);
                    questao.setAtividade(null);

                    // IMPORTANTE: O banco reclama das alternativas.
                    // Se sua Model não tiver CascadeType.ALL nas alternativas, delete-as aqui:
                    // alternativaRepository.deleteByQuestaoId(questao.getId());

                    questaoRepository.delete(questao);
                }
            }
        }
        atividadeRepository.delete(atividade);
    }
}