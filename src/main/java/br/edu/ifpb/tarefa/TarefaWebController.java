package br.edu.ifpb.tarefa;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TarefaWebController {

    private final TarefaService service;

    public TarefaWebController(TarefaService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("tarefas", service.listarTodas());
        model.addAttribute("modoAtivo", "todas");
        return "tarefas";
    }

    @GetMapping("/tarefas/finalizadas")
    public String listarFinalizadas(Model model) {
        model.addAttribute("tarefas", service.listarFinalizadas());
        model.addAttribute("modoAtivo", "finalizadas");
        return "tarefas";
    }

    @GetMapping("/tarefas/pesquisar")
    public String pesquisar(@RequestParam(required = false) String titulo,
                            @RequestParam(required = false) String descricao,
                            @RequestParam(required = false) String prioridade,
                            @RequestParam(required = false) String status,
                            Model model) {
        Boolean prioridadeFiltro = (prioridade != null && !prioridade.isBlank())
                ? Boolean.valueOf(prioridade)
                : null;
        StatusTarefa statusFiltro = (status != null && !status.isBlank())
                ? StatusTarefa.valueOf(status)
                : null;

        model.addAttribute("tarefas", service.pesquisar(titulo, descricao, prioridadeFiltro, statusFiltro));
        model.addAttribute("modoAtivo", "pesquisa");
        model.addAttribute("tituloFiltro", titulo);
        model.addAttribute("descricaoFiltro", descricao);
        model.addAttribute("prioridadeFiltro", prioridade);
        model.addAttribute("statusFiltro", status);
        return "tarefas";
    }

    @PostMapping("/tarefas")
    public String cadastrar(@RequestParam(defaultValue = "") String titulo,
                            @RequestParam(required = false) String descricao,
                            RedirectAttributes redirectAttributes) {
        try {
            service.cadastrar(new Tarefa(titulo, descricao));
        } catch (TarefaInvalidaException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/tarefas/{id}/prioridade")
    public String assinalarPrioridade(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.assinalarPrioridade(id);
        } catch (TarefaInvalidaException | TarefaNaoEncontradaException | OperacaoInvalidaException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/tarefas/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.cancelar(id);
        } catch (TarefaInvalidaException | TarefaNaoEncontradaException | OperacaoInvalidaException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/tarefas/{id}/finalizar")
    public String finalizar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            service.finalizar(id);
        } catch (TarefaInvalidaException | TarefaNaoEncontradaException | OperacaoInvalidaException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/";
    }
}
