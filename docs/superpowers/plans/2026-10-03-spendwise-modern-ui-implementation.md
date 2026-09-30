# SpendWise Modern UI + Home Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Criar uma Home real em `/` e reformular todas as interfaces do SpendWise com visual simples, moderno, responsivo e coerente com as heurísticas de Nielsen, sem alterar o escopo funcional da Etapa I.

**Architecture:** Manter o backend existente e concentrar a mudança em Thymeleaf/Tailwind. `LoginController` passará a renderizar `home.html` em `/`; um `GlobalModelAttributes` exporá nome/perfil da sessão às views; os templates serão redesenhados de forma consistente e responsiva, preservando rotas, serviços, repositórios e regras de negócio.

**Tech Stack:** Spring Boot/MVC, Thymeleaf, Tailwind CDN, CSS complementar, HttpSession, HandlerInterceptor, JPA/H2.

**Spec:** `docs/superpowers/specs/2026-10-03-spendwise-modern-ui-design.md`

## Global Constraints

- Manter UC20, UC21, UC01, UC02, UC03, UC04, UC05, UC06 e PRG.
- Não adicionar Spring Security nem reintroduzir funcionalidades da Etapa II.
- Preservar rotas existentes e o login simples com `HttpSession` + `HandlerInterceptor`.
- Tailwind continua sendo o framework CSS principal.
- Interface mobile-first, sem dependência de JavaScript salvo confirmação nativa de exclusão.

## Review Focus

- Usuário não autenticado acessando `/` deve continuar sendo interceptado e enviado a `/login`.
- Admin e correntista devem ver navegação/atalhos diferentes sem alterar as regras de acesso existentes.
- Estados vazios de contas, correntistas e transações precisam continuar utilizáveis.
- Formulários de criação e edição devem manter os mesmos nomes de campos esperados pelos Controllers.
- Ações destrutivas de comentário devem pedir confirmação sem quebrar o POST/PRG.

---

### Task 1: Home e contexto global do usuário

**Files:**
- Create: `src/main/resources/templates/home.html`
- Create: `src/main/java/br/edu/ifpb/spendwise/controller/GlobalModelAttributes.java`
- Modify: `src/main/java/br/edu/ifpb/spendwise/controller/LoginController.java`
- Test: `src/test/java/br/edu/ifpb/spendwise/controller/LoginControllerTest.java`

**Interfaces:**
- Consumes: atributos de sessão `usuarioId`, `usuarioNome`, `usuarioAdmin`.
- Produces: `GET /` renderiza `home`; templates autenticados recebem `usuarioNome` e `usuarioAdmin`.

- [ ] Escrever/ajustar testes para `GET /` autenticado renderizar `home` e preservar redirecionamento de não autenticado via interceptor.
- [ ] Executar o teste e confirmar falha antes da implementação.
- [ ] Implementar `GlobalModelAttributes` e alterar `LoginController.inicio(...)` para renderizar `home`.
- [ ] Criar `home.html` com saudação, perfil e atalhos condicionais para admin/correntista.
- [ ] Executar novamente os testes da Home/login.
- [ ] Commit: `feat: adiciona home moderna do SpendWise`.

### Task 2: Navegação, feedback e identidade visual global

**Files:**
- Modify: `src/main/resources/templates/fragments/header.html`
- Modify: `src/main/resources/templates/fragments/footer.html`
- Modify: `src/main/resources/templates/fragments/mensagens.html`
- Modify: `src/main/resources/static/css/app.css`

**Interfaces:**
- Consumes: `usuarioNome`, `usuarioAdmin`.
- Produces: navegação consistente, foco visível, mensagens acessíveis e identidade visual compartilhada.

- [ ] Atualizar header com marca, Início, Contas, Correntistas condicional, usuário e Sair; incluir versão mobile nativa.
- [ ] Padronizar footer e mensagens com `role="status"`/`role="alert"`.
- [ ] Adicionar CSS complementar apenas para foco, detalhes responsivos e utilitários não cobertos pelo Tailwind CDN.
- [ ] Verificar templates HTML e ausência de links para funcionalidades removidas.
- [ ] Commit: `style: padroniza navegacao e feedback visual`.

### Task 3: Login e correntistas

**Files:**
- Modify: `src/main/resources/templates/login.html`
- Modify: `src/main/resources/templates/correntistas/list.html`
- Modify: `src/main/resources/templates/correntistas/form.html`

**Interfaces:**
- Consumes: rotas e nomes de campos existentes.
- Produces: login, listagem e cadastro responsivos sem mudança de backend.

- [ ] Reformular login com labels, erro claro, foco e credencial demo discreta.
- [ ] Reformular listagem de correntistas com cabeçalho de página, estado vazio e CTA consistente.
- [ ] Reformular formulário de correntista com Voltar/Cancelar e hierarquia visual clara.
- [ ] Verificar que `name`/`th:field` permanecem compatíveis com Controllers.
- [ ] Commit: `style: moderniza login e telas de correntistas`.

### Task 4: Contas e transações na tela operacional

**Files:**
- Modify: `src/main/resources/templates/contas/list.html`
- Modify: `src/main/resources/templates/contas/form.html`
- Modify: `src/main/resources/templates/transacoes/form.html`

**Interfaces:**
- Consumes: `contas`, `correntistas`, `conta`, `transacao`, `categorias`, `edicao` já fornecidos pelos Controllers.
- Produces: cards de conta responsivos e formulários consistentes.

- [ ] Reformular contas em cards com badge de tipo, proprietário e CTA `Nova transação`.
- [ ] Trocar a tabela larga de transações por estrutura responsiva que preserve todas as informações e ações.
- [ ] Adicionar confirmação nativa antes de excluir comentário.
- [ ] Reformular formulário de conta com contexto de proprietário e campos em grade responsiva.
- [ ] Reformular formulário de transação com título/botão contextual e microtexto de crédito/débito.
- [ ] Verificar estados vazios e ausência de rolagem horizontal obrigatória nas ações principais.
- [ ] Commit: `style: moderniza contas e transacoes`.

### Task 5: Comentários e verificação final

**Files:**
- Modify: `src/main/resources/templates/comentarios/form.html`
- Test: testes existentes em `src/test/java/br/edu/ifpb/spendwise/`

**Interfaces:**
- Consumes: fluxo de comentários existente.
- Produces: interface coerente para adicionar/editar comentário sem mudança de rota.

- [ ] Reformular formulário de comentário com contexto da transação, texto contextual e Cancelar.
- [ ] Rodar auditoria estática de rotas, Thymeleaf, Tailwind e funcionalidades da Etapa I.
- [ ] Rodar `mvn test` se Maven estiver disponível; se não estiver, registrar explicitamente a limitação.
- [ ] Verificar `git diff --check` e working tree.
- [ ] Commit: `style: finaliza experiencia moderna do SpendWise`.
