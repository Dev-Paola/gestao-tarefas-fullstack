package com.example.tarefas_api.service;

import com.example.tarefas_api.dto.TarefaRequestDTO;
import com.example.tarefas_api.dto.TarefaResponseDTO;
import com.example.tarefas_api.exception.RecursoNaoEncontradoException;
import com.example.tarefas_api.model.Tarefa;
import com.example.tarefas_api.repository.TarefaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TarefaService {
    private final TarefaRepository repository;

    public TarefaService(TarefaRepository repository) {
        this.repository = repository;
    }

    public List<TarefaResponseDTO> listarTodas() {
        return repository.findAll().stream()
                .map(this::paraResponseDTO)
                .toList();
    }

    public TarefaResponseDTO buscarPorId(Long id) {
        return paraResponseDTO(encontrarTarefa(id));
    }

    @Transactional
    public TarefaResponseDTO criar(TarefaRequestDTO request) {
        Tarefa tarefa = new Tarefa();
        tarefa.setTitulo(request.titulo());
        tarefa.setStatus(request.status());
        return paraResponseDTO(repository.save(tarefa));
    }

    @Transactional
    public TarefaResponseDTO atualizar(Long id, TarefaRequestDTO request) {
        Tarefa tarefa = encontrarTarefa(id);
        tarefa.setTitulo(request.titulo());
        tarefa.setStatus(request.status());
        return paraResponseDTO(repository.save(tarefa));
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(encontrarTarefa(id));
    }

    private Tarefa encontrarTarefa(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Tarefa não encontrada para o ID " + id));
    }

    private TarefaResponseDTO paraResponseDTO(Tarefa tarefa) {
        return new TarefaResponseDTO(tarefa.getId(), tarefa.getTitulo(), tarefa.getStatus());
    }
}
