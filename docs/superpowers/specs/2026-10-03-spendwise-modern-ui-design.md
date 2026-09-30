# SpendWise — Modern UI + Home Design

**Data:** 2026-10-03  
**Escopo:** Reformulação visual e de navegação do SpendWise mantendo os casos de uso da Etapa I e o login simples existente.

## 1. Objetivo

Criar uma interface simples, moderna, responsiva e consistente para o SpendWise, com uma página inicial real em `/`, sem alterar o escopo funcional já implementado. A experiência deve facilitar a demonstração acadêmica do projeto e seguir as 10 heurísticas de Nielsen de forma visível no desenho das telas.

## 2. Restrições do projeto

- Manter Spring Boot/MVC, Thymeleaf, Tailwind via CDN, JPA e H2.
- Manter o login simples atual com `HttpSession` e `HandlerInterceptor`; não adicionar Spring Security.
- Manter UC20, UC21, UC01, UC02, UC03, UC04, UC05, UC06 e PRG.
- Não reintroduzir extrato, orçamento, gráfico, CRUD administrativo de categorias, paginação ou outras funcionalidades da Etapa II.
- Manter as categorias predefinidas já utilizadas pelas transações.
- Evitar JavaScript quando HTML/CSS/Thymeleaf forem suficientes.
- Preservar as rotas existentes; a única nova experiência de navegação será a Home renderizada em `/`.

## 3. Identidade visual

A interface usará um estilo financeiro contemporâneo e minimalista:

- Cor principal: teal/emerald escuro, com foco em legibilidade e contraste.
- Fundo geral neutro claro (`slate-50`/branco).
- Cards brancos com borda leve e sombra discreta.
- Cantos arredondados moderados, sem excesso de efeitos.
- Títulos em `slate-900`, textos auxiliares em `slate-500/600`.
- Verde para ações primárias; vermelho somente para ações destrutivas/erros.
- Largura de conteúdo padronizada em torno de `max-w-6xl` e formulários em `max-w-2xl`.
- Estados de foco visíveis e consistentes em links, botões, inputs e selects.

## 4. Nova página `/`

`LoginController.inicio(...)` deixará de redirecionar imediatamente para `/contas` ou `/correntistas` e passará a renderizar `home.html`.

A Home terá:

- saudação com `usuarioNome`;
- identificação visual do perfil (`Administrador` ou `Correntista`);
- texto curto explicando o propósito da área;
- ação principal para acessar contas;
- ação rápida para criar conta;
- para administrador, atalhos adicionais para listar e cadastrar correntistas;
- painel de “Acesso rápido” sem métricas inventadas nem dados agregados não existentes no backend.

A Home não adicionará novas regras de negócio nem dashboards financeiros.

## 5. Navegação global

O `fragments/header.html` será reformulado para incluir:

- marca SpendWise com link para `/`;
- link `Início`;
- link `Contas`;
- links `Correntistas` apenas para administrador;
- identificação compacta do usuário logado;
- botão `Sair` visualmente secundário;
- navegação desktop horizontal;
- navegação móvel compacta usando HTML nativo quando possível, evitando dependência de JavaScript.

Para evitar que cada Controller tenha de repetir nome/perfil do usuário, será criado um `GlobalModelAttributes` simples com `@ControllerAdvice` para expor `usuarioNome` e `usuarioAdmin` vindos da sessão às views autenticadas.

## 6. Login

`login.html` continuará com login e senha, mas receberá:

- hierarquia visual clara da marca;
- explicação curta do acesso;
- labels persistentes acima dos campos;
- foco evidente;
- mensagem de erro em componente com semântica visual clara;
- botão `Entrar` como única ação primária;
- credencial inicial de demonstração exibida discretamente, sem competir com o formulário.

O fluxo de autenticação não será alterado.

## 7. Correntistas

### Listagem

`correntistas/list.html` terá:

- breadcrumb/retorno contextual para Início;
- título, descrição e ação `Novo correntista` agrupados;
- tabela simples no desktop e apresentação legível em telas estreitas;
- estado vazio claro com ação para cadastrar o primeiro correntista;
- nome e login com hierarquia visual distinta.

### Cadastro

`correntistas/form.html` terá:

- link `Voltar para correntistas`;
- título e texto explicativo;
- campos Nome, Login e Senha com labels claras;
- ajuda curta apenas quando necessária;
- botões `Cancelar` e `Salvar correntista` com hierarquia consistente.

## 8. Contas

### Listagem

`contas/list.html` será a tela operacional principal.

Cada conta será apresentada como card com:

- descrição como título;
- número, tipo e proprietário como metadados;
- badge de tipo (`CORRENTE`/`CARTAO`);
- ação primária `Nova transação`;
- transações exibidas em estrutura responsiva, evitando uma tabela larga difícil de usar em celular;
- movimento e valor fáceis de escanear visualmente;
- comentário exibido sem competir com descrição e categoria;
- ações secundárias agrupadas e nomeadas claramente;
- exclusão de comentário com confirmação nativa antes do POST.

No estado vazio, a tela explicará que nenhuma conta foi cadastrada e oferecerá `Nova conta`.

### Cadastro

`contas/form.html` terá:

- contexto de quem será o proprietário;
- campos organizados em uma grade responsiva;
- Dia de fechamento apresentado como informação pertinente a cartão, sem criar nova regra de negócio;
- para administrador, seleção do correntista claramente identificada;
- para correntista, mensagem explícita de que a conta será vinculada ao usuário logado;
- `Cancelar` e `Salvar conta`.

## 9. Transações

`transacoes/form.html` será reutilizado para criação e edição, mantendo o comportamento atual.

A nova interface terá:

- título dinâmico `Nova transação` / `Editar transação`;
- link de retorno a Contas;
- conta e categoria com seletores claros;
- Data e Valor lado a lado no desktop;
- Movimento e Categoria lado a lado no desktop;
- comentário opcional apenas na criação, como já ocorre;
- microtexto explicando crédito/débito sem alterar regras;
- botão principal com texto contextual (`Salvar transação` ou `Salvar alterações`).

## 10. Comentários

`comentarios/form.html` terá:

- contexto da transação relacionada;
- diferenciação clara entre adicionar e editar;
- textarea ampla;
- botão contextual (`Adicionar comentário` / `Salvar alterações`);
- cancelamento voltando para Contas.

Na listagem de contas, a exclusão de comentário deve exigir confirmação do usuário antes do envio do formulário.

## 11. Mensagens e feedback

`fragments/mensagens.html` será padronizado para:

- sucesso: feedback positivo discreto e facilmente identificável;
- erro: feedback com contraste e texto direto;
- `role="status"`/`role="alert"` quando adequado;
- posicionamento consistente no início do conteúdo da página.

Nenhum novo mecanismo de validação de backend será introduzido.

## 12. Heurísticas de Nielsen

1. **Visibilidade do status do sistema:** mensagens de sucesso/erro, identificação do usuário e feedback visual de estados.
2. **Correspondência entre sistema e mundo real:** nomes como Conta, Cartão, Crédito, Débito, Nova transação e Comentário; evitar jargão técnico na interface.
3. **Controle e liberdade:** ações de Cancelar/Voltar e confirmação antes de excluir comentário.
4. **Consistência e padrões:** mesma estrutura de cabeçalho, títulos, cards, formulários, botões, espaçamento e cores em todas as telas.
5. **Prevenção de erros:** contexto da conta/transação, confirmação de exclusão e instruções curtas nos campos ambíguos.
6. **Reconhecimento em vez de memorização:** ações colocadas junto ao objeto correspondente; atalhos claros na Home; labels sempre visíveis.
7. **Flexibilidade e eficiência:** Home e atalhos reduzem passos para tarefas frequentes sem criar fluxos paralelos.
8. **Estética e design minimalista:** priorização da informação essencial; menos bordas/ações concorrentes; whitespace consistente.
9. **Ajudar a reconhecer, diagnosticar e recuperar de erros:** mensagens diretas e visualmente distinguíveis, preservando o login informado quando a autenticação falha.
10. **Ajuda e documentação:** microtextos contextuais apenas onde reduzem ambiguidade; sem páginas longas de ajuda.

## 13. Responsividade e acessibilidade

- Layout mobile-first e sem largura fixa.
- Áreas clicáveis confortáveis em botões e links.
- Contraste suficiente entre texto e fundo.
- `focus-visible` perceptível.
- Labels associadas aos controles por `for`/`id` ou `th:field`.
- Conteúdo não deve depender apenas de cor para comunicar tipo/estado.
- Tabelas largas serão evitadas ou transformadas em estruturas responsivas.
- Hierarquia semântica de `h1`, `h2` e landmarks (`header`, `nav`, `main`, `footer`).

## 14. Arquivos previstos

### Criar

- `src/main/resources/templates/home.html`
- `src/main/java/br/edu/ifpb/spendwise/controller/GlobalModelAttributes.java`

### Modificar

- `src/main/java/br/edu/ifpb/spendwise/controller/LoginController.java`
- `src/main/resources/templates/login.html`
- `src/main/resources/templates/fragments/header.html`
- `src/main/resources/templates/fragments/footer.html`
- `src/main/resources/templates/fragments/mensagens.html`
- `src/main/resources/templates/correntistas/list.html`
- `src/main/resources/templates/correntistas/form.html`
- `src/main/resources/templates/contas/list.html`
- `src/main/resources/templates/contas/form.html`
- `src/main/resources/templates/transacoes/form.html`
- `src/main/resources/templates/comentarios/form.html`
- `src/main/resources/static/css/app.css`

## 15. Critérios de aceite

- `/` renderiza uma Home para usuário autenticado.
- Usuário não autenticado continua sendo redirecionado pelo interceptor para `/login`.
- Admin vê atalhos e navegação de correntistas; correntista não vê essas opções.
- Todas as telas existentes continuam acessíveis pelas mesmas rotas.
- UC20, UC21, UC01, UC02, UC03, UC04, UC05, UC06 e PRG continuam funcionais.
- Nenhuma funcionalidade da Etapa II removida anteriormente é reintroduzida.
- Interface é utilizável em desktop e celular sem rolagem horizontal obrigatória para ações principais.
- Elementos interativos têm foco visível e textos de ação claros.
- Tailwind continua sendo o framework CSS principal.
