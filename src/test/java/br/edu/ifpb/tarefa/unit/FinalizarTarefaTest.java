package br.edu.ifpb.tarefa.unit;

import br.edu.ifpb.tarefa.OperacaoInvalidaException;
import br.edu.ifpb.tarefa.StatusTarefa;
import br.edu.ifpb.tarefa.Tarefa;
import br.edu.ifpb.tarefa.TarefaInvalidaException;
import br.edu.ifpb.tarefa.TarefaNaoEncontradaException;
import br.edu.ifpb.tarefa.TarefaRepository;
import br.edu.ifpb.tarefa.TarefaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class FinalizarTarefaTest {

    private TarefaRepository repository;
    private TarefaService service;

    @BeforeEach
    public void init() {
        repository = Mockito.mock(TarefaRepository.class);
        when(repository.save(any(Tarefa.class))).thenAnswer(invocation -> invocation.getArgument(0));
        service = new TarefaService(repository);
    }

    @Test
    public void deveFinalizarTarefaPendente() {
        Tarefa tarefa = new Tarefa("Escrever testes", "Criar testes unitarios");
        tarefa.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(tarefa));

        Tarefa finalizada = service.finalizar(1L);

        assertEquals(StatusTarefa.FINALIZADA, finalizada.getStatus());
    }

    @Test
    public void deveFinalizarTarefaPrioritariaPendente() {
        Tarefa tarefa = new Tarefa("Entregar atividade", "Subir no repositorio");
        tarefa.setId(2L);
        tarefa.setPrioridade(true);
        when(repository.findById(2L)).thenReturn(Optional.of(tarefa));

        Tarefa finalizada = service.finalizar(2L);

        assertEquals(StatusTarefa.FINALIZADA, finalizada.getStatus());
    }

    @Test
    public void deveLancarExcecaoAoFinalizarComIdNulo() {
        assertThrows(TarefaInvalidaException.class, () -> {
            service.finalizar(null);
        });
    }

    @Test
    public void deveLancarExcecaoAoFinalizarTarefaInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TarefaNaoEncontradaException.class, () -> {
            service.finalizar(99L);
        });
    }

    @Test
    public void deveLancarExcecaoAoFinalizarTarefaCancelada() {
        Tarefa tarefa = new Tarefa("Tarefa cancelada", "Nao pode finalizar");
        tarefa.setId(3L);
        tarefa.setStatus(StatusTarefa.CANCELADA);
        when(repository.findById(3L)).thenReturn(Optional.of(tarefa));

        assertThrows(OperacaoInvalidaException.class, () -> {
            service.finalizar(3L);
        });
    }

    @Test
    public void deveLancarExcecaoAoFinalizarTarefaJaFinalizada() {
        Tarefa tarefa = new Tarefa("Tarefa concluida", "Ja finalizada");
        tarefa.setId(4L);
        tarefa.setStatus(StatusTarefa.FINALIZADA);
        when(repository.findById(4L)).thenReturn(Optional.of(tarefa));

        assertThrows(OperacaoInvalidaException.class, () -> {
            service.finalizar(4L);
        });
    }
}
