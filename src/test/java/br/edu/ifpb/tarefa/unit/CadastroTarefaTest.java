package br.edu.ifpb.tarefa.unit;

import br.edu.ifpb.tarefa.StatusTarefa;
import br.edu.ifpb.tarefa.Tarefa;
import br.edu.ifpb.tarefa.TarefaInvalidaException;
import br.edu.ifpb.tarefa.TarefaRepository;
import br.edu.ifpb.tarefa.TarefaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class CadastroTarefaTest {

    private TarefaRepository repository;
    private TarefaService service;

    @BeforeEach
    public void init() {
        repository = Mockito.mock(TarefaRepository.class);
        when(repository.save(any(Tarefa.class))).thenAnswer(invocation -> invocation.getArgument(0));
        service = new TarefaService(repository);
    }

    @Test
    public void deveCadastrarTarefaComTituloValido() {
        Tarefa tarefa = new Tarefa("Estudar JUnit", "Revisar testes de unidade");

        Tarefa salva = service.cadastrar(tarefa);

        assertEquals("Estudar JUnit", salva.getTitulo());
    }

    @Test
    public void deveRemoverEspacosExtrasDoTituloAoCadastrar() {
        Tarefa tarefa = new Tarefa("  Estudar Mockito  ", "Criar mocks");

        Tarefa salva = service.cadastrar(tarefa);

        assertEquals("Estudar Mockito", salva.getTitulo());
    }

    @Test
    public void deveCadastrarTarefaComDescricaoInformada() {
        Tarefa tarefa = new Tarefa("Estudar testes", "Ler capitulo 8");

        Tarefa salva = service.cadastrar(tarefa);

        assertEquals("Ler capitulo 8", salva.getDescricao());
    }

    @Test
    public void deveCadastrarTarefaComStatusPendente() {
        Tarefa tarefa = new Tarefa("Implementar RF-01", "Cadastro de tarefa");

        Tarefa salva = service.cadastrar(tarefa);

        assertEquals(StatusTarefa.PENDENTE, salva.getStatus());
    }

    @Test
    public void deveCadastrarTarefaSemPrioridadePorPadrao() {
        Tarefa tarefa = new Tarefa("Implementar RF-01", "Cadastro de tarefa");

        Tarefa salva = service.cadastrar(tarefa);

        assertFalse(salva.isPrioridade());
    }

    @Test
    public void deveLancarExcecaoAoCadastrarTarefaNula() {
        assertThrows(TarefaInvalidaException.class, () -> {
            service.cadastrar(null);
        });
    }

    @Test
    public void deveLancarExcecaoAoCadastrarTarefaComTituloNulo() {
        Tarefa tarefa = new Tarefa(null, "Sem titulo");

        assertThrows(TarefaInvalidaException.class, () -> {
            service.cadastrar(tarefa);
        });
    }

    @Test
    public void deveLancarExcecaoAoCadastrarTarefaComTituloVazio() {
        Tarefa tarefa = new Tarefa("", "Titulo vazio");

        assertThrows(TarefaInvalidaException.class, () -> {
            service.cadastrar(tarefa);
        });
    }

    @Test
    public void deveLancarExcecaoAoCadastrarTarefaComTituloApenasEspacos() {
        Tarefa tarefa = new Tarefa("   ", "Apenas espacos");

        assertThrows(TarefaInvalidaException.class, () -> {
            service.cadastrar(tarefa);
        });
    }
}
