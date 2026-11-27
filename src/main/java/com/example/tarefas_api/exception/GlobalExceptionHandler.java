package com.example.tarefas_api.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<RespostaErro> tratarRecursoNaoEncontrado(
            RecursoNaoEncontradoException exception
    ) {
        return resposta(HttpStatus.NOT_FOUND, exception.getMessage(), List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<RespostaErro> tratarArgumentoInvalido(
            MethodArgumentNotValidException exception
    ) {
        List<CampoErro> detalhes = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new CampoErro(error.getField(), error.getDefaultMessage()))
                .toList();
        return resposta(HttpStatus.BAD_REQUEST, "Um ou mais campos são inválidos.", detalhes);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<RespostaErro> tratarCorpoInvalido(
            HttpMessageNotReadableException exception
    ) {
        List<CampoErro> detalhes = List.of(new CampoErro(
                "request",
                "O corpo da requisição está inválido ou contém um valor não reconhecido."
        ));
        return resposta(HttpStatus.BAD_REQUEST, "Não foi possível interpretar o corpo da requisição.", detalhes);
    }

    private ResponseEntity<RespostaErro> resposta(
            HttpStatus status,
            String mensagem,
            List<CampoErro> detalhes
    ) {
        RespostaErro body = new RespostaErro(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                mensagem,
                detalhes
        );
        return ResponseEntity.status(status).body(body);
    }
}
