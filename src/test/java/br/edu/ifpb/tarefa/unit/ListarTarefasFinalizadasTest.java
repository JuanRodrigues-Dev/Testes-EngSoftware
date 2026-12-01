package br.edu.ifpb.tarefa.unit;

import br.edu.ifpb.tarefa.StatusTarefa;
import br.edu.ifpb.tarefa.Tarefa;
import br.edu.ifpb.tarefa.TarefaRepository;
import br.edu.ifpb.tarefa.TarefaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ListarTarefasFinalizadasTest {

    private TarefaRepository repository;
    private TarefaService service;

    @BeforeEach
    public void init() {
        repository = Mockito.mock(TarefaRepository.class);
        service = new TarefaService(repository);
    }

    @Test
    public void deveRetornarListaVaziaQuandoNaoExistiremTarefasFinalizadas() {
        when(repository.findByStatus(StatusTarefa.FINALIZADA)).thenReturn(Collections.emptyList());

        List<Tarefa> tarefas = service.listarFinalizadas();

        assertTrue(tarefas.isEmpty());
    }

    @Test
    public void deveListarApenasTarefasFinalizadas() {
        Tarefa finalizada = new Tarefa("Entregar TP02", "Finalizar todos os testes");
        finalizada.setStatus(StatusTarefa.FINALIZADA);
        when(repository.findByStatus(StatusTarefa.FINALIZADA)).thenReturn(List.of(finalizada));

        List<Tarefa> tarefas = service.listarFinalizadas();

        assertEquals(1, tarefas.size());
        assertEquals(StatusTarefa.FINALIZADA, tarefas.get(0).getStatus());
    }

    @Test
    public void deveConsultarRepositorioComStatusFinalizada() {
        when(repository.findByStatus(StatusTarefa.FINALIZADA)).thenReturn(Collections.emptyList());

        service.listarFinalizadas();

        verify(repository).findByStatus(StatusTarefa.FINALIZADA);
    }

    @Test
    public void deveRetornarMultiplasTarefasFinalizadas() {
        Tarefa t1 = new Tarefa("Tarefa 1", "Desc 1");
        t1.setStatus(StatusTarefa.FINALIZADA);
        Tarefa t2 = new Tarefa("Tarefa 2", "Desc 2");
        t2.setStatus(StatusTarefa.FINALIZADA);
        when(repository.findByStatus(StatusTarefa.FINALIZADA)).thenReturn(List.of(t1, t2));

        List<Tarefa> tarefas = service.listarFinalizadas();

        assertEquals(2, tarefas.size());
    }

    @Test
    public void devePreservarPrioridadeDasTarefasFinalizadas() {
        Tarefa finalizadaPrioritaria = new Tarefa("Entrega urgente", "Concluida no prazo");
        finalizadaPrioritaria.setPrioridade(true);
        finalizadaPrioritaria.setStatus(StatusTarefa.FINALIZADA);
        when(repository.findByStatus(StatusTarefa.FINALIZADA)).thenReturn(List.of(finalizadaPrioritaria));

        List<Tarefa> tarefas = service.listarFinalizadas();

        assertTrue(tarefas.get(0).isPrioridade());
    }
}
