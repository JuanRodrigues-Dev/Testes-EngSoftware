package br.edu.ifpb.tarefa;

public class TarefaInvalidaException extends RuntimeException {

    public TarefaInvalidaException(String mensagem) {
        super(mensagem);
    }
}
