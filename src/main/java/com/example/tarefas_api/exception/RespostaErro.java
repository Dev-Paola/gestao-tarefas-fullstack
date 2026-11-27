package com.example.tarefas_api.exception;

import java.time.Instant;
import java.util.List;

public record RespostaErro(
        Instant timestamp,
        int status,
        String erro,
        String mensagem,
        List<CampoErro> detalhes
) {
}
