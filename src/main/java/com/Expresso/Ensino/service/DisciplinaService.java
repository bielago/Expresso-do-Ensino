package com.Expresso.Ensino.service;

import com.Expresso.Ensino.rest.DTO.DisciplinaDTO;
import com.Expresso.Ensino.model.DisciplinaModel;
import com.Expresso.Ensino.repository.DisciplinaRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DisciplinaService {

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    @Autowired
    private ModelMapper modelMapper;

    // CREATE
    @Transactional
    public DisciplinaDTO salvar(DisciplinaDTO dto) {

        DisciplinaModel disciplina = new DisciplinaModel();
        modelMapper.map(dto, disciplina);

        DisciplinaModel salvo = disciplinaRepository.save(disciplina);
        return modelMapper.map(salvo, DisciplinaDTO.class);
    }

    // UPDATE
    @Transactional
    public DisciplinaDTO atualizar(Integer id, DisciplinaDTO dto) {

        DisciplinaModel disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Disciplina não encontrada!"));

        modelMapper.map(dto, disciplina);

        DisciplinaModel salvo = disciplinaRepository.save(disciplina);
        return modelMapper.map(salvo, DisciplinaDTO.class);
    }

    // READ
    public List<DisciplinaDTO> listarTodas() {
        return disciplinaRepository.findAll()
                .stream()
                .map(d -> modelMapper.map(d, DisciplinaDTO.class))
                .collect(Collectors.toList());
    }

    public DisciplinaDTO buscarPorId(Integer id) {
        DisciplinaModel disciplina = disciplinaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Disciplina não encontrada!"));
        return modelMapper.map(disciplina, DisciplinaDTO.class);
    }

    public List<DisciplinaDTO> buscarPorNome(String nome) {
        return disciplinaRepository.findByDescricaoContainingIgnoreCase(nome)
                .stream()
                .map(d -> modelMapper.map(d, DisciplinaDTO.class))
                .collect(Collectors.toList());
    }

    // DELETE
    public void deletar(Integer id) {
        if (!disciplinaRepository.existsById(id)) {
            throw new RuntimeException("Disciplina não encontrada para exclusão!");
        }
        disciplinaRepository.deleteById(id);
    }
}