# Relatório — Trabalho Prático 02: Testes de Software (T02)

**Instituição:** Instituto Federal de Educação, Ciência e Tecnologia da Paraíba (IFPB) — Campus Cajazeiras  
**Curso:** Tecnologia em Análise e Desenvolvimento de Sistemas  
**Disciplina:** Laboratório de Engenharia de Software  
**Professor:** Ricardo de Sousa Job  
**Equipe:** *João Victor Batista de Abrantes e Juan Rodrigues Gomes*

---

## 1. Visão Geral do Sistema e Arquitetura

O sistema desenvolvido consiste em uma aplicação web para gerenciamento de tarefas que contempla todos os requisitos funcionais propostos (**RF-01** a **RF-07**): cadastro de nova tarefa, marcação de prioridade, cancelamento, finalização, listagem de tarefas existentes, listagem de tarefas finalizadas e pesquisa por atributos (`titulo`, `descricao`, `prioridade` e `status`).

A aplicação foi implementada em **Java 17** com **Spring Boot 3.3.5**, **Spring Data JPA**, **Thymeleaf** e banco em memória **H2**, estruturada em camadas (`Tarefa`, `TarefaRepository`, `TarefaService`, `TarefaController` e `TarefaWebController`) com foco em **testabilidade**, separando as regras de domínio e negócio da camada web e de persistência.

---

## 2. Estratégia de Testes Adotada

A estratégia seguiu os princípios da **Pirâmide de Testes**, o padrão **AAA (Arrange, Act, Assert)** e os princípios **FIRST** (testes rápidos, independentes, determinísticos, auto-verificáveis e escritos em conjunto com as funcionalidades):

| Nível de Teste | Ferramentas | Suítes | Quantidade | Foco Principal |
| :--- | :--- | :---: | :---: | :--- |
| **Unidade** | JUnit 5 + Mockito | 7 (1 por RF) | 48 | Regras de negócio e domínio isolados do banco via mock do `TarefaRepository` |
| **Integração** | `@DataJpaTest` + RestAssured + H2 | 2 | 13 | Persistência JPA no banco H2 e fluxo completo HTTP/JSON da API REST |
| **Sistema (E2E)** | Playwright + Chromium (headless) | 1 | 9 | Fluxos reais do usuário pela interface web (`tarefas.html`) |
| **Total** | **Maven Surefire + JaCoCo** | **10** | **70** | **0 falhas, 0 erros, 0 ignorados** |

### Cobertura de Código (JaCoCo)
- **Instruções:** 94,8% (570/601)
- **Linhas:** 95,9% (139/145)
- **Branches:** 94,2% (49/52) — com `Tarefa` em **100%** e `TarefaService` em **100% de linhas / 96,9% de branches**.

---

## 3. Experiências e Pontos Fortes

- **Isolamento e velocidade nos testes de unidade:** o uso de **Mockito** para simular o `TarefaRepository` permitiu executar as 7 suítes de unidade (48 testes) em menos de 1 segundo, facilitando o feedback rápido a cada alteração.
- **Testabilidade pela separação de responsabilidades:** concentrar as transições de estado na entidade `Tarefa` e as validações/filtros no `TarefaService` permitiu testar casos de borda e exceções (`TarefaInvalidaException`, `TarefaNaoEncontradaException`, `OperacaoInvalidaException`) sem depender de servidor HTTP ou banco de dados.
- **Confiabilidade da cobertura de branches:** a análise com **JaCoCo** ajudou a identificar caminhos de decisão pouco explorados (como entradas em branco, valores nulos na pesquisa por descrição e tentativas de transições inválidas de status).
- **Estabilidade dos testes E2E:** a adoção de seletores semânticos dedicados (`data-cy`) no template Thymeleaf e a limpeza da base no `@BeforeEach` garantiram testes ponta a ponta independentes e sem comportamento *flaky*.
- **Detecção real de regressões:** ao expandir o sistema de `RF-01..RF-04` para `RF-05..RF-07`, a suíte automatizada garantiu imediatamente que nenhum comportamento anterior foi quebrado.

---

## 4. Dificuldades Encontradas

- **Conflito de rota com o template `index.html`:** inicialmente a página web foi nomeada como `index.html`, o que gerou conflito com o `WelcomePageHandlerMapping` do Spring Boot. A solução foi renomear o template para `tarefas.html` e servir a rota `/` explicitamente pelo `TarefaWebController`.
- **Redirecionamento e atributos *flash* nos testes E2E:** durante os testes com Playwright, o rastreamento padrão de sessão via URL interferia nos redirecionamentos com `RedirectAttributes`. A configuração explícita de rastreamento por cookie (`server.servlet.session.tracking-modes=cookie`) resolveu o problema de forma definitiva.
- **Tratamento de filtros vazios na pesquisa web (`RF-07`):** campos `<select>` enviados vazios pelo formulário HTML podem gerar erro de conversão de tipo para `Boolean` e `StatusTarefa` no Spring MVC. Foi necessário tratar strings vazias na camada web antes de acionar o serviço de pesquisa.
- **Custo de configuração e execução dos testes E2E:** em comparação aos testes de unidade (milissegundos), os testes com Playwright e Spring Boot em porta aleatória exigiram mais tempo de execução e cuidado com inicialização/encerramento do navegador (`@BeforeAll` / `@AfterAll`).

---

## 5. Conclusão

A realização prática dos três níveis de teste evidenciou na prática o valor da Pirâmide de Testes: testes de unidade cobrem com rapidez e precisão as regras de negócio, testes de integração validam o contrato HTTP e o mapeamento JPA, e testes E2E confirmam que todas as camadas funcionam juntas na perspectiva do usuário final. Como resultado, o sistema atende integralmente aos requisitos do T02 com 70 testes automatizados e cobertura acima de 94%.
