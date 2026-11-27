package com.example.tarefas_api.dto;

import com.example.tarefas_api.model.StatusTarefa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TarefaRequestDTO(
        @NotBlank(message = "O título é obrigatório")
        @Size(min = 3, max = 150)
        String titulo,
        @NotNull
        StatusTarefa status
) {
    public TarefaRequestDTO {
        if (status == null) {
            status = StatusTarefa.PENDENTE;
        }
    }
}
