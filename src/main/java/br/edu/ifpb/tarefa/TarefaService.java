package br.edu.ifpb.tarefa;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class TarefaService {

    private final TarefaRepository repository;

    public TarefaService(TarefaRepository repository) {
        this.repository = repository;
    }

    public Tarefa cadastrar(Tarefa tarefa) {
        if (tarefa == null) {
            throw new TarefaInvalidaException("Tarefa nao pode ser nula");
        }
        if (tarefa.getTitulo() == null || tarefa.getTitulo().trim().isEmpty()) {
            throw new TarefaInvalidaException("Titulo da tarefa e obrigatorio");
        }
        tarefa.setTitulo(tarefa.getTitulo().trim());
        tarefa.setStatus(StatusTarefa.PENDENTE);
        tarefa.setPrioridade(false);
        return repository.save(tarefa);
    }

    public Tarefa assinalarPrioridade(Long id) {
        Tarefa tarefa = buscarPorId(id);
        tarefa.marcarComoPrioridade();
        return repository.save(tarefa);
    }

    public Tarefa cancelar(Long id) {
        Tarefa tarefa = buscarPorId(id);
        tarefa.cancelar();
        return repository.save(tarefa);
    }

    public Tarefa finalizar(Long id) {
        Tarefa tarefa = buscarPorId(id);
        tarefa.finalizar();
        return repository.save(tarefa);
    }

    public Tarefa buscarPorId(Long id) {
        if (id == null) {
            throw new TarefaInvalidaException("Id da tarefa e obrigatorio");
        }
        return repository.findById(id)
                .orElseThrow(() -> new TarefaNaoEncontradaException("Tarefa nao encontrada"));
    }

    public List<Tarefa> listarTodas() {
        return repository.findAll();
    }

    public List<Tarefa> listarFinalizadas() {
        return repository.findByStatus(StatusTarefa.FINALIZADA);
    }

    public List<Tarefa> pesquisar(String titulo, String descricao, Boolean prioridade, StatusTarefa status) {
        String termoTitulo = titulo != null ? titulo.trim().toLowerCase(Locale.ROOT) : "";
        String termoDescricao = descricao != null ? descricao.trim().toLowerCase(Locale.ROOT) : "";

        return repository.findAll().stream()
                .filter(tarefa -> termoTitulo.isEmpty() ||
                        (tarefa.getTitulo() != null && tarefa.getTitulo().toLowerCase(Locale.ROOT).contains(termoTitulo)))
                .filter(tarefa -> termoDescricao.isEmpty() ||
                        (tarefa.getDescricao() != null && tarefa.getDescricao().toLowerCase(Locale.ROOT).contains(termoDescricao)))
                .filter(tarefa -> prioridade == null || tarefa.isPrioridade() == prioridade)
                .filter(tarefa -> status == null || tarefa.getStatus() == status)
                .collect(Collectors.toList());
    }
}
