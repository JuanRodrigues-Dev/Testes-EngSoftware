package br.edu.ifpb.tarefa.unit;

import br.edu.ifpb.tarefa.StatusTarefa;
import br.edu.ifpb.tarefa.Tarefa;
import br.edu.ifpb.tarefa.TarefaRepository;
import br.edu.ifpb.tarefa.TarefaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

public class PesquisarTarefasTest {

    private TarefaRepository repository;
    private TarefaService service;
    private Tarefa t1;
    private Tarefa t2;
    private Tarefa t3;

    @BeforeEach
    public void init() {
        repository = Mockito.mock(TarefaRepository.class);
        service = new TarefaService(repository);

        t1 = new Tarefa("Estudar JUnit", "Escrever testes de unidade");
        t1.setPrioridade(true);
        t1.setStatus(StatusTarefa.PENDENTE);

        t2 = new Tarefa("Configurar Playwright", "Criar testes E2E da interface web");
        t2.setPrioridade(false);
        t2.setStatus(StatusTarefa.FINALIZADA);

        t3 = new Tarefa("Reuniao de alinhamento", null);
        t3.setPrioridade(true);
        t3.setStatus(StatusTarefa.CANCELADA);

        when(repository.findAll()).thenReturn(List.of(t1, t2, t3));
    }

    @Test
    public void devePesquisarTarefasPorTituloIgnorandoMaiusculasEMinusculas() {
        List<Tarefa> resultado = service.pesquisar("junit", null, null, null);

        assertEquals(1, resultado.size());
        assertEquals("Estudar JUnit", resultado.get(0).getTitulo());
    }

    @Test
    public void devePesquisarTarefasPorDescricaoIgnorandoMaiusculasEMinusculas() {
        List<Tarefa> resultado = service.pesquisar(null, "INTERFACE WEB", null, null);

        assertEquals(1, resultado.size());
        assertEquals("Configurar Playwright", resultado.get(0).getTitulo());
    }

    @Test
    public void devePesquisarTarefasPorPrioridadeAlta() {
        List<Tarefa> resultado = service.pesquisar(null, null, true, null);

        assertEquals(2, resultado.size());
    }

    @Test
    public void devePesquisarTarefasPorPrioridadeNormal() {
        List<Tarefa> resultado = service.pesquisar(null, null, false, null);

        assertEquals(1, resultado.size());
        assertEquals("Configurar Playwright", resultado.get(0).getTitulo());
    }

    @Test
    public void devePesquisarTarefasPorStatus() {
        List<Tarefa> resultado = service.pesquisar(null, null, null, StatusTarefa.FINALIZADA);

        assertEquals(1, resultado.size());
        assertEquals(StatusTarefa.FINALIZADA, resultado.get(0).getStatus());
    }

    @Test
    public void devePesquisarTarefasCombinandoMultiplosAtributos() {
        List<Tarefa> resultado = service.pesquisar("Estudar", "unidade", true, StatusTarefa.PENDENTE);

        assertEquals(1, resultado.size());
        assertEquals("Estudar JUnit", resultado.get(0).getTitulo());
    }

    @Test
    public void deveRetornarListaVaziaQuandoNenhumaTarefaCorresponderAoFiltro() {
        List<Tarefa> resultado = service.pesquisar("Inexistente", null, null, null);

        assertTrue(resultado.isEmpty());
    }

    @Test
    public void deveRetornarTodasAsTarefasQuandoNenhumFiltroForInformado() {
        List<Tarefa> resultado = service.pesquisar(null, null, null, null);

        assertEquals(3, resultado.size());
    }

    @Test
    public void deveIgnorarFiltrosDeTextoEmBrancoNaPesquisa() {
        List<Tarefa> resultado = service.pesquisar("   ", "   ", null, null);

        assertEquals(3, resultado.size());
    }

    @Test
    public void deveTratarTarefaComDescricaoNulaAoPesquisarPorDescricao() {
        List<Tarefa> resultado = service.pesquisar(null, "alinhamento", null, null);

        assertTrue(resultado.isEmpty());
    }
}
