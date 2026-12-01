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
