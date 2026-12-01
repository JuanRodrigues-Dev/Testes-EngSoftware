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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class PrioridadeTarefaTest {

    private TarefaRepository repository;
    private TarefaService service;

    @BeforeEach
    public void init() {
        repository = Mockito.mock(TarefaRepository.class);
        when(repository.save(any(Tarefa.class))).thenAnswer(invocation -> invocation.getArgument(0));
        service = new TarefaService(repository);
    }

    @Test
    public void deveAssinalarTarefaPendenteComoPrioridade() {
        Tarefa tarefa = new Tarefa("Entregar trabalho", "Trabalho pratico 02");
        tarefa.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(tarefa));

        Tarefa atualizada = service.assinalarPrioridade(1L);

        assertTrue(atualizada.isPrioridade());
    }

    @Test
    public void deveManterStatusPendenteAoAssinalarPrioridade() {
        Tarefa tarefa = new Tarefa("Entregar trabalho", "Trabalho pratico 02");
        tarefa.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(tarefa));

        Tarefa atualizada = service.assinalarPrioridade(1L);

        assertEquals(StatusTarefa.PENDENTE, atualizada.getStatus());
    }

    @Test
    public void deveManterPrioridadeQuandoTarefaJaForPrioritaria() {
        Tarefa tarefa = new Tarefa("Revisar codigo", "Fazer revisao final");
        tarefa.setId(2L);
        tarefa.setPrioridade(true);
        when(repository.findById(2L)).thenReturn(Optional.of(tarefa));

        Tarefa atualizada = service.assinalarPrioridade(2L);

        assertTrue(atualizada.isPrioridade());
    }

    @Test
    public void deveLancarExcecaoAoAssinalarPrioridadeComIdNulo() {
        assertThrows(TarefaInvalidaException.class, () -> {
            service.assinalarPrioridade(null);
        });
    }

    @Test
    public void deveLancarExcecaoAoAssinalarPrioridadeEmTarefaInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TarefaNaoEncontradaException.class, () -> {
            service.assinalarPrioridade(99L);
        });
    }

    @Test
    public void deveLancarExcecaoAoAssinalarPrioridadeEmTarefaCancelada() {
        Tarefa tarefa = new Tarefa("Tarefa cancelada", "Nao pode ser prioridade");
        tarefa.setId(3L);
        tarefa.setStatus(StatusTarefa.CANCELADA);
        when(repository.findById(3L)).thenReturn(Optional.of(tarefa));

        assertThrows(OperacaoInvalidaException.class, () -> {
            service.assinalarPrioridade(3L);
        });
    }

    @Test
    public void deveLancarExcecaoAoAssinalarPrioridadeEmTarefaFinalizada() {
        Tarefa tarefa = new Tarefa("Tarefa finalizada", "Ja concluida");
        tarefa.setId(4L);
        tarefa.setStatus(StatusTarefa.FINALIZADA);
        when(repository.findById(4L)).thenReturn(Optional.of(tarefa));

        assertThrows(OperacaoInvalidaException.class, () -> {
            service.assinalarPrioridade(4L);
        });
    }
}
