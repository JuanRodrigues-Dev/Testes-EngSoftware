package br.edu.ifpb.tarefa;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice(assignableTypes = TarefaController.class)
public class GlobalExceptionHandler {

    @ExceptionHandler(TarefaInvalidaException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleTarefaInvalida(TarefaInvalidaException ex) {
        return Map.of("erro", ex.getMessage());
    }

    @ExceptionHandler(TarefaNaoEncontradaException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> handleTarefaNaoEncontrada(TarefaNaoEncontradaException ex) {
        return Map.of("erro", ex.getMessage());
    }

    @ExceptionHandler(OperacaoInvalidaException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Map<String, String> handleOperacaoInvalida(OperacaoInvalidaException ex) {
        return Map.of("erro", ex.getMessage());
    }
}
