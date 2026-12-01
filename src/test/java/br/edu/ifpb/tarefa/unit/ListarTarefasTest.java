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
import static org.mockito.Mockito.when;

public class ListarTarefasTest {

    private TarefaRepository repository;
    private TarefaService service;

    @BeforeEach
    public void init() {
        repository = Mockito.mock(TarefaRepository.class);
        service = new TarefaService(repository);
    }

    @Test
    public void deveRetornarListaVaziaQuandoNaoExistiremTarefas() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<Tarefa> tarefas = service.listarTodas();

        assertTrue(tarefas.isEmpty());
    }

    @Test
    public void deveListarTodasAsTarefasExistentes() {
        Tarefa t1 = new Tarefa("Estudar JUnit", "Revisar testes de unidade");
        Tarefa t2 = new Tarefa("Estudar Mockito", "Praticar mocks");
        when(repository.findAll()).thenReturn(List.of(t1, t2));

        List<Tarefa> tarefas = service.listarTodas();

        assertEquals(2, tarefas.size());
    }

    @Test
    public void deveListarTarefasDeTodosOsStatus() {
        Tarefa pendente = new Tarefa("Tarefa pendente", "Em aberto");
        Tarefa finalizada = new Tarefa("Tarefa finalizada", "Concluida");
        finalizada.setStatus(StatusTarefa.FINALIZADA);
        Tarefa cancelada = new Tarefa("Tarefa cancelada", "Descartada");
        cancelada.setStatus(StatusTarefa.CANCELADA);
        when(repository.findAll()).thenReturn(List.of(pendente, finalizada, cancelada));

        List<Tarefa> tarefas = service.listarTodas();

        assertEquals(3, tarefas.size());
    }

    @Test
    public void devePreservarOrdemDasTarefasRetornadasPeloRepositorio() {
        Tarefa primeira = new Tarefa("Primeira tarefa", "Desc 1");
        Tarefa segunda = new Tarefa("Segunda tarefa", "Desc 2");
        when(repository.findAll()).thenReturn(List.of(primeira, segunda));

        List<Tarefa> tarefas = service.listarTodas();

        assertEquals("Primeira tarefa", tarefas.get(0).getTitulo());
        assertEquals("Segunda tarefa", tarefas.get(1).getTitulo());
    }

    @Test
    public void devePreservarAtributosDasTarefasListadas() {
        Tarefa tarefa = new Tarefa("Revisar relatorio", "Conferir pontos fortes");
        tarefa.setId(10L);
        tarefa.setPrioridade(true);
        when(repository.findAll()).thenReturn(List.of(tarefa));

        Tarefa encontrada = service.listarTodas().get(0);

        assertEquals(10L, encontrada.getId());
        assertEquals("Revisar relatorio", encontrada.getTitulo());
        assertTrue(encontrada.isPrioridade());
    }
}
