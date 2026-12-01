package br.edu.ifpb.tarefa;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tarefas")
public class TarefaController {

    private final TarefaService service;

    public TarefaController(TarefaService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Tarefa cadastrar(@RequestBody Tarefa tarefa) {
        return service.cadastrar(tarefa);
    }

    @GetMapping
    public List<Tarefa> listarTodas() {
        return service.listarTodas();
    }

    @GetMapping("/finalizadas")
    public List<Tarefa> listarFinalizadas() {
        return service.listarFinalizadas();
    }

    @GetMapping("/pesquisar")
    public List<Tarefa> pesquisar(@RequestParam(required = false) String titulo,
                                  @RequestParam(required = false) String descricao,
                                  @RequestParam(required = false) Boolean prioridade,
                                  @RequestParam(required = false) StatusTarefa status) {
        return service.pesquisar(titulo, descricao, prioridade, status);
    }

    @GetMapping("/{id}")
    public Tarefa buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PatchMapping("/{id}/prioridade")
    public Tarefa assinalarPrioridade(@PathVariable Long id) {
        return service.assinalarPrioridade(id);
    }

    @PatchMapping("/{id}/cancelar")
    public Tarefa cancelar(@PathVariable Long id) {
        return service.cancelar(id);
    }

    @PatchMapping("/{id}/finalizar")
    public Tarefa finalizar(@PathVariable Long id) {
        return service.finalizar(id);
    }
}
