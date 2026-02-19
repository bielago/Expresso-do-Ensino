package com.Expresso.Ensino.service;

import com.Expresso.Ensino.model.AlunoModel;
import com.Expresso.Ensino.model.TurmaAlunoModel;
import com.Expresso.Ensino.repository.AlunoRepository;
import com.Expresso.Ensino.repository.TurmaAlunoRepository;
import com.Expresso.Ensino.rest.DTO.AlunoDTO;
import com.Expresso.Ensino.rest.DTO.DesempenhoDTO;
import com.Expresso.Ensino.rest.DTO.TurmaDTO;
import com.Expresso.Ensino.model.ProfessorModel;
import com.Expresso.Ensino.model.TurmaModel;
import com.Expresso.Ensino.repository.ProfessorRepository;
import com.Expresso.Ensino.repository.TurmaRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TurmaService {

    @Autowired
    private TurmaRepository turmaRepository;

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private TurmaAlunoRepository turmaAlunoRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @Transactional
    public TurmaDTO atualizar(Integer id, TurmaDTO dto) {
        if (!turmaRepository.existsById(id)) {
            throw new RuntimeException("Turma não encontrada!");
        }
        dto.setId(id);
        return salvar(dto);
    }

    @Transactional
    public TurmaDTO salvar(TurmaDTO dto) {
        if (dto.getProfessorId() == null) {
            throw new RuntimeException("Falha na requisição: O ID do professor não foi enviado.");
        }

        ProfessorModel professor = professorRepository.findById(dto.getProfessorId())
                .orElseThrow(() -> new RuntimeException("Professor não encontrado"));

        TurmaModel turma;

        // AQUI ESTÁ A CORREÇÃO:
        if (dto.getId() != null) {
            // Se tem ID, busca a existente para ATUALIZAR
            turma = turmaRepository.findById(dto.getId())
                    .orElse(new TurmaModel()); // Se não achar o ID, vira um novo
        } else {
            // Se não tem ID, é uma NOVA turma
            turma = new TurmaModel();
        }

        turma.setNome(dto.getNome());
        turma.setProfessor(professor);

        TurmaModel salvo = turmaRepository.save(turma);

        TurmaDTO resultado = modelMapper.map(salvo, TurmaDTO.class);
        resultado.setProfessorId(salvo.getProfessor().getId());

        return resultado;
    }

    // No método de listar alunos:
    public List<AlunoDTO> listarAlunosDaTurma(Integer turmaId) {
        // Buscamos na tabela associativa filtrando pelo ID da turma
        List<TurmaAlunoModel> associacoes = turmaAlunoRepository.findByTurmaId(turmaId);

        // Transformamos a lista de associações em uma lista de AlunoDTOs
        return associacoes.stream()
                .map(assoc -> {
                    // Pegamos o aluno de dentro da associação
                    AlunoModel aluno = assoc.getAluno();
                    // Convertemos para DTO
                    return modelMapper.map(aluno, AlunoDTO.class);
                })
                .collect(Collectors.toList());
    }

    public List<TurmaDTO> listarTodas() {
        return turmaRepository.findAll().stream()
                .map(t -> modelMapper.map(t, TurmaDTO.class))
                .collect(Collectors.toList());
    }

    // Útil para o painel do professor
    public List<TurmaDTO> listarPorProfessor(Integer professorId) {
        return turmaRepository.findByProfessorId(professorId).stream()
                .map(t -> modelMapper.map(t, TurmaDTO.class))
                .collect(Collectors.toList());
    }

    public TurmaDTO buscarPorId(Integer id) {
        TurmaModel turma = turmaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Turma não encontrada"));
        return modelMapper.map(turma, TurmaDTO.class);
    }

    @Transactional
    public void matricularAluno(Integer turmaId, Integer alunoId) {
        // 1. Evita duplicata
        if (turmaAlunoRepository.findByTurmaIdAndAlunoId(turmaId, alunoId).isPresent()) {
            throw new RuntimeException("Este aluno já faz parte desta turma!");
        }

        // 2. Busca as entidades com segurança
        TurmaModel turma = turmaRepository.findById(turmaId)
                .orElseThrow(() -> new RuntimeException("Turma não encontrada."));

        AlunoModel aluno = alunoRepository.findById(alunoId)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado."));

        // 3. Cria o vínculo
        TurmaAlunoModel novaMatricula = new TurmaAlunoModel();
        novaMatricula.setTurma(turma);
        novaMatricula.setAluno(aluno);

        turmaAlunoRepository.save(novaMatricula);
    }

    public List<DesempenhoDTO> calcularDesempenho(Integer turmaId, Integer atividadeId) {
        // 1. Verifica se a turma existe
        if (!turmaRepository.existsById(turmaId)) {
            throw new RuntimeException("Turma não encontrada");
        }

        // 2. Chama a query que cruza Alunos x Respostas x Questões
        return turmaAlunoRepository.consultarDesempenhoPorAtividade(turmaId, atividadeId);
    }

    public List<TurmaDTO> listarTurmasPorAluno(Integer alunoId) {
        // 1. Busca todas as matrículas do aluno
        List<TurmaAlunoModel> matriculas = turmaAlunoRepository.findByAlunoId(alunoId);

        // 2. Transforma cada matrícula na Turma correspondente convertida para DTO
        return matriculas.stream()
                .map(matricula -> {
                    TurmaModel turma = matricula.getTurma();
                    TurmaDTO dto = modelMapper.map(turma, TurmaDTO.class);

                    // Garantimos que o nome do professor seja enviado para o Card
                    if (turma.getProfessor() != null) {
                        dto.setProfessorNome(turma.getProfessor().getNome());
                        dto.setProfessorId(turma.getProfessor().getId());
                    }

                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public void removerAluno(Integer turmaId, Integer alunoId) {
        // 1. Tenta encontrar a matrícula (associação) entre aluno e turma
        TurmaAlunoModel matricula = turmaAlunoRepository.findByTurmaIdAndAlunoId(turmaId, alunoId)
                .orElseThrow(() -> new RuntimeException("Este aluno não está matriculado nesta turma."));

        // 2. Remove o registro da tabela Turma_aluno
        turmaAlunoRepository.delete(matricula);
    }

    public void deletar(Integer id) {
        try {
            if (!turmaRepository.existsById(id)) {
                throw new RuntimeException("A turma informada não existe.");
            }
            turmaRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            // Esta exceção ocorre quando há registros em outras tabelas apontando para esta turma
            throw new RuntimeException("Não é possível excluir esta turma pois existem atividades ou alunos vinculados a ela. Remova os vínculos primeiro.");
        }
    }
}