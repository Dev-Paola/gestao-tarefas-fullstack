package com.example.tarefas_api.dto;

import com.example.tarefas_api.model.StatusTarefa;

public record TarefaResponseDTO(Long id, String titulo, StatusTarefa status) {
}
