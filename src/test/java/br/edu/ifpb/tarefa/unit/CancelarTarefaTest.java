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

public class CancelarTarefaTest {

    private TarefaRepository repository;
    private TarefaService service;

    @BeforeEach
    public void init() {
        repository = Mockito.mock(TarefaRepository.class);
        when(repository.save(any(Tarefa.class))).thenAnswer(invocation -> invocation.getArgument(0));
        service = new TarefaService(repository);
    }

    @Test
    public void deveCancelarTarefaPendente() {
        Tarefa tarefa = new Tarefa("Reuniao adiada", "Cancelar reuniao");
        tarefa.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(tarefa));

        Tarefa cancelada = service.cancelar(1L);

        assertEquals(StatusTarefa.CANCELADA, cancelada.getStatus());
    }

    @Test
    public void deveCancelarTarefaPrioritariaPendente() {
        Tarefa tarefa = new Tarefa("Tarefa urgente", "Mudanca de escopo");
        tarefa.setId(2L);
        tarefa.setPrioridade(true);
        when(repository.findById(2L)).thenReturn(Optional.of(tarefa));

        Tarefa cancelada = service.cancelar(2L);

        assertEquals(StatusTarefa.CANCELADA, cancelada.getStatus());
    }

    @Test
    public void deveLancarExcecaoAoCancelarComIdNulo() {
        assertThrows(TarefaInvalidaException.class, () -> {
            service.cancelar(null);
        });
    }

    @Test
    public void deveLancarExcecaoAoCancelarTarefaInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TarefaNaoEncontradaException.class, () -> {
            service.cancelar(99L);
        });
    }

    @Test
    public void deveLancarExcecaoAoCancelarTarefaJaFinalizada() {
        Tarefa tarefa = new Tarefa("Entrega realizada", "Ja foi entregue");
        tarefa.setId(3L);
        tarefa.setStatus(StatusTarefa.FINALIZADA);
        when(repository.findById(3L)).thenReturn(Optional.of(tarefa));

        assertThrows(OperacaoInvalidaException.class, () -> {
            service.cancelar(3L);
        });
    }

    @Test
    public void deveLancarExcecaoAoCancelarTarefaJaCancelada() {
        Tarefa tarefa = new Tarefa("Tarefa antiga", "Ja cancelada");
        tarefa.setId(4L);
        tarefa.setStatus(StatusTarefa.CANCELADA);
        when(repository.findById(4L)).thenReturn(Optional.of(tarefa));

        assertThrows(OperacaoInvalidaException.class, () -> {
            service.cancelar(4L);
        });
    }
}
