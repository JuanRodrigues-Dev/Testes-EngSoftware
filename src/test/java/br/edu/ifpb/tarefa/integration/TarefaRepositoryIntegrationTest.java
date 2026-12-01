package br.edu.ifpb.tarefa.integration;

import br.edu.ifpb.tarefa.StatusTarefa;
import br.edu.ifpb.tarefa.Tarefa;
import br.edu.ifpb.tarefa.TarefaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
public class TarefaRepositoryIntegrationTest {

    @Autowired
    private TarefaRepository repository;

    @Test
    public void deveSalvarERecuperarTarefaNoBanco() {
        Tarefa tarefa = new Tarefa("Estudar Spring Data JPA", "Criar testes de integracao");

        Tarefa salva = repository.save(tarefa);

        assertNotNull(salva.getId());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    public void devePersistirPrioridadeEStatusAtualizadosNoBanco() {
        Tarefa tarefa = repository.save(new Tarefa("Revisar trabalho", "Conferir requisitos"));
        tarefa.marcarComoPrioridade();
        tarefa.finalizar();

        repository.save(tarefa);
        Tarefa encontrada = repository.findById(tarefa.getId()).orElseThrow();

        assertTrue(encontrada.isPrioridade());
        assertEquals(StatusTarefa.FINALIZADA, encontrada.getStatus());
    }
}
