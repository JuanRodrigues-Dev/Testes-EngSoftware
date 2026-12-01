package br.edu.ifpb.tarefa.integration;

import br.edu.ifpb.tarefa.Tarefa;
import br.edu.ifpb.tarefa.TarefaRepository;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class TarefaBackendIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TarefaRepository repository;

    @BeforeEach
    public void init() {
        RestAssured.port = port;
        repository.deleteAll();
    }

    @Test
    public void deveCadastrarTarefaAtravesDaApi() {
        String body = "{ \"titulo\": \"Estudar RestAssured\", \"descricao\": \"Integracao com Spring\" }";

        given()
                .contentType("application/json")
                .body(body)
        .when()
                .post("/api/tarefas")
        .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("titulo", equalTo("Estudar RestAssured"))
                .body("prioridade", equalTo(false))
                .body("status", equalTo("PENDENTE"));
    }

    @Test
    public void deveRetornarBadRequestAoCadastrarTarefaSemTitulo() {
        String body = "{ \"titulo\": \"\", \"descricao\": \"Sem titulo\" }";

        given()
                .contentType("application/json")
                .body(body)
        .when()
                .post("/api/tarefas")
        .then()
                .statusCode(400)
                .body("erro", equalTo("Titulo da tarefa e obrigatorio"));
    }

    @Test
    public void deveAssinalarPrioridadeAtravesDaApi() {
        Tarefa salva = repository.save(new Tarefa("Fazer relatorio", "Relatorio de testes"));

        given()
        .when()
                .patch("/api/tarefas/" + salva.getId() + "/prioridade")
        .then()
                .statusCode(200)
                .body("prioridade", equalTo(true))
                .body("status", equalTo("PENDENTE"));
    }

    @Test
    public void deveCancelarTarefaAtravesDaApi() {
        Tarefa salva = repository.save(new Tarefa("Reuniao cancelada", "Remarcar depois"));

        given()
        .when()
                .patch("/api/tarefas/" + salva.getId() + "/cancelar")
        .then()
                .statusCode(200)
                .body("status", equalTo("CANCELADA"));
    }

    @Test
    public void deveFinalizarTarefaAtravesDaApi() {
        Tarefa salva = repository.save(new Tarefa("Implementar RF-04", "Finalizar tarefa"));

        given()
        .when()
                .patch("/api/tarefas/" + salva.getId() + "/finalizar")
        .then()
                .statusCode(200)
                .body("status", equalTo("FINALIZADA"));
    }

    @Test
    public void deveRetornarConflitoAoFinalizarTarefaJaCancelada() {
        Tarefa tarefa = new Tarefa("Tarefa cancelada", "Nao pode finalizar");
        tarefa.cancelar();
        Tarefa salva = repository.save(tarefa);

        given()
        .when()
                .patch("/api/tarefas/" + salva.getId() + "/finalizar")
        .then()
                .statusCode(409)
                .body("erro", equalTo("Nao e possivel finalizar tarefa cancelada"));
    }

    @Test
    public void deveRetornarNotFoundParaTarefaInexistente() {
        given()
        .when()
                .patch("/api/tarefas/999/prioridade")
        .then()
                .statusCode(404)
                .body("erro", equalTo("Tarefa nao encontrada"));
    }
}
