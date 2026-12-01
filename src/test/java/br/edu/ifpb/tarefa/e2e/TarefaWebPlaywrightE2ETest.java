package br.edu.ifpb.tarefa.e2e;

import br.edu.ifpb.tarefa.TarefaRepository;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TarefaWebPlaywrightE2ETest {

    @LocalServerPort
    private int port;

    @Autowired
    private TarefaRepository repository;

    private static Playwright playwright;
    private static Browser browser;
    private Page page;

    @BeforeAll
    public static void setupBrowser() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions().setHeadless(true)
        );
    }

    @AfterAll
    public static void closeBrowser() {
        browser.close();
        playwright.close();
    }

    @BeforeEach
    public void setupPage() {
        repository.deleteAll();
        page = browser.newPage();
    }

    @AfterEach
    public void closePage() {
        page.close();
    }

    @Test
    public void deveExibirTituloDaPaginaInicial() {
        page.navigate("http://localhost:" + port + "/");

        String titulo = page.locator("#page-title").textContent();

        assertEquals("Gerenciador de Tarefas", titulo);
    }

    @Test
    public void deveCadastrarNovaTarefaPelaInterfaceWeb() {
        page.navigate("http://localhost:" + port + "/");
        page.locator("[data-cy=titulo-input]").fill("Trabalho Pratico 02");
        page.locator("[data-cy=descricao-input]").fill("Implementar testes automatizados");
        page.locator("[data-cy=cadastrar-btn]").click();

        Locator linhas = page.locator("#tarefa-list tr");

        assertEquals(1, linhas.count());
        assertEquals("Trabalho Pratico 02", page.locator(".tarefa-titulo").first().textContent());
        assertEquals("PENDENTE", page.locator(".tarefa-status").first().textContent());
    }

    @Test
    public void deveAssinalarTarefaComoPrioridadePelaInterfaceWeb() {
        page.navigate("http://localhost:" + port + "/");
        page.locator("[data-cy=titulo-input]").fill("Tarefa Prioritaria");
        page.locator("[data-cy=descricao-input]").fill("Marcar como alta prioridade");
        page.locator("[data-cy=cadastrar-btn]").click();

        page.locator("[data-cy=prioridade-btn]").first().click();

        assertEquals("Alta", page.locator(".tarefa-prioridade").first().textContent());
    }

    @Test
    public void deveCancelarTarefaPelaInterfaceWeb() {
        page.navigate("http://localhost:" + port + "/");
        page.locator("[data-cy=titulo-input]").fill("Tarefa para cancelar");
        page.locator("[data-cy=descricao-input]").fill("Sera cancelada");
        page.locator("[data-cy=cadastrar-btn]").click();

        page.locator("[data-cy=cancelar-btn]").first().click();

        assertEquals("CANCELADA", page.locator(".tarefa-status").first().textContent());
    }

    @Test
    public void deveFinalizarTarefaPelaInterfaceWeb() {
        page.navigate("http://localhost:" + port + "/");
        page.locator("[data-cy=titulo-input]").fill("Tarefa para finalizar");
        page.locator("[data-cy=descricao-input]").fill("Concluir atividade");
        page.locator("[data-cy=cadastrar-btn]").click();

        page.locator("[data-cy=finalizar-btn]").first().click();

        assertEquals("FINALIZADA", page.locator(".tarefa-status").first().textContent());
    }

    @Test
    public void deveExibirMensagemDeErroAoCadastrarTarefaSemTitulo() {
        page.navigate("http://localhost:" + port + "/");
        page.locator("[data-cy=descricao-input]").fill("Sem titulo");
        page.locator("[data-cy=cadastrar-btn]").click();

        String erro = page.locator("[data-cy=mensagem-erro]").textContent();

        assertTrue(erro.contains("Titulo da tarefa e obrigatorio"));
    }

    @Test
    public void deveListarTodasAsTarefasExistentesPelaInterfaceWeb() {
        page.navigate("http://localhost:" + port + "/");
        page.locator("[data-cy=titulo-input]").fill("Primeira tarefa");
        page.locator("[data-cy=descricao-input]").fill("Descricao 1");
        page.locator("[data-cy=cadastrar-btn]").click();

        page.locator("[data-cy=titulo-input]").fill("Segunda tarefa");
        page.locator("[data-cy=descricao-input]").fill("Descricao 2");
        page.locator("[data-cy=cadastrar-btn]").click();

        page.locator("[data-cy=listar-todas-link]").click();

        assertEquals(2, page.locator("#tarefa-list tr").count());
    }

    @Test
    public void deveListarApenasTarefasFinalizadasPelaInterfaceWeb() {
        page.navigate("http://localhost:" + port + "/");
        page.locator("[data-cy=titulo-input]").fill("Tarefa concluida");
        page.locator("[data-cy=descricao-input]").fill("Ja finalizada");
        page.locator("[data-cy=cadastrar-btn]").click();

        page.locator("[data-cy=titulo-input]").fill("Tarefa pendente");
        page.locator("[data-cy=descricao-input]").fill("Ainda em aberto");
        page.locator("[data-cy=cadastrar-btn]").click();

        page.locator("[data-cy=finalizar-btn]").first().click();
        page.locator("[data-cy=listar-finalizadas-link]").click();

        assertEquals(1, page.locator("#tarefa-list tr").count());
        assertEquals("Tarefa concluida", page.locator(".tarefa-titulo").first().textContent());
        assertEquals("FINALIZADA", page.locator(".tarefa-status").first().textContent());
    }

    @Test
    public void devePesquisarTarefasPorAtributosPelaInterfaceWeb() {
        page.navigate("http://localhost:" + port + "/");
        page.locator("[data-cy=titulo-input]").fill("Estudar Testes E2E");
        page.locator("[data-cy=descricao-input]").fill("Usar Playwright no projeto");
        page.locator("[data-cy=cadastrar-btn]").click();
        page.locator("[data-cy=prioridade-btn]").first().click();

        page.locator("[data-cy=titulo-input]").fill("Escrever relatorio");
        page.locator("[data-cy=descricao-input]").fill("Descrever dificuldades");
        page.locator("[data-cy=cadastrar-btn]").click();

        page.locator("[data-cy=pesquisa-titulo-input]").fill("Playwright");
        page.locator("[data-cy=pesquisar-btn]").click();
        assertEquals(0, page.locator("#tarefa-list tr").count());

        page.locator("[data-cy=pesquisa-titulo-input]").fill("Testes");
        page.locator("[data-cy=pesquisa-descricao-input]").fill("Playwright");
        page.locator("[data-cy=pesquisa-prioridade-select]").selectOption("true");
        page.locator("[data-cy=pesquisa-status-select]").selectOption("PENDENTE");
        page.locator("[data-cy=pesquisar-btn]").click();

        assertEquals(1, page.locator("#tarefa-list tr").count());
        assertEquals("Estudar Testes E2E", page.locator(".tarefa-titulo").first().textContent());

        page.locator("[data-cy=limpar-pesquisa-link]").click();
        assertEquals(2, page.locator("#tarefa-list tr").count());
    }
}
