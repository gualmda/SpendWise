# SpendWise — Etapa II integrada

Esta versão parte da interface moderna da Etapa I e acrescenta os recursos do PDF **Projeto SpendWise** (Programação para Web II, IFPB). As telas seguem Tailwind, e os UCs da Etapa I foram preservados.

## Execução

Requisitos: Java 17 ou superior, Maven 3.9+, acesso à Internet na primeira instalação das dependências Java e do Tailwind via CDN.

```bash
mvn clean test
mvn spring-boot:run
```

Acesse `http://localhost:8080/login` e use o administrador inicial de **demonstração** `admin` / `admin123`. Troque a senha antes de qualquer uso fora do ambiente acadêmico. **Não exponha esta aplicação na Internet com a senha padrão.**

O banco H2 persistente usa `jdbc:h2:file:./data/spendwise`, a partir do diretório em que a aplicação é executada. Faça backup da pasta `data/` antes de experimentar mudanças estruturais. `spring.jpa.hibernate.ddl-auto=update` mantém dados existentes no ambiente de desenvolvimento, não substitui um mecanismo de migração de produção.

## Compatibilidade de senhas

A Etapa I mantinha senhas em texto puro. No primeiro início desta Etapa II, o `DataInitializer` as converte para BCrypt, preservando as senhas dos usuários existentes. Não redefine um administrador já cadastrado. Depois, novos cadastros e alterações de senha já usam BCrypt.

## Funcionalidades da Etapa II

| Item | Pontos | Onde está |
|---|---:|---|
| UC22 — Listar categorias | 10 | `CategoriaController`, `CategoriaService`, `categorias/list.html` |
| UC23 — Criar/editar categorias | 10 | `CategoriaController`, `CategoriaService`, `categorias/form.html` |
| UC24 — Bloquear correntista | 10 | `CorrentistaController`, `CorrentistaService`, `SpendWiseUserDetailsService` |
| UC07 — Extrato | 15 | `ExtratoController`, `ExtratoService`, `TransacaoRepository`, `extrato/list.html` |
| UC08 — Orçamento anual | 15 | `OrcamentoController`, `OrcamentoService`, `orcamento/anual.html` |
| RNF04 — Validação e erros | 5 | Anotações `jakarta.validation` nos Models; `@Valid` e `BindingResult` nos Controllers e `th:errors` nos formulários |
| RNF07 — Paginação no banco | 10 | `Pageable`, `Page<T>` nos Repositories/Services/Controllers de correntistas, contas, categorias e extrato |
| RNF08 — Autenticação Spring Security | 15 | `SecurityConfig`, `SpendWiseUserDetailsService`, BCrypt, `login.html` |
| RNF09 — Autorização Spring Security | 10 | `SecurityConfig` e verificações de proprietário nos Services |
| UC09 — Gráfico de linhas | 15 | **Não incluído**, conforme o recorte anterior. O PDF o marca como opcional `[PARA NINJAS]` |

Pontuação correspondente às funcionalidades presentes: **100 dos 115 pontos possíveis da tabela com UC09**. Avaliação e pontuação efetivas dependem do professor e da execução dos testes.

## Navegação

- `/` — Home moderna
- `/login` — formulário de autenticação; POST processado pelo Spring Security
- `/correntistas` — listagem de correntistas, admin
- `/categorias` — listagem/cadastro/edição/desativação, admin
- `/contas` — listagem paginada e transações de cada conta
- `/extrato/{contaId}` — extrato do mês, com filtro opcional `dataInicial` e `dataFinal`
- `/orcamento?ano=2026` — orçamento por natureza/categoria/mês para o usuário autenticado

## Escolhas de negócio

- Categoria desativada **não é excluída** e permanece nas transações anteriores.
- O extrato usa o mês corrente quando nenhuma data é informada; em filtro customizado exige as duas datas.
- O orçamento soma os valores de cada categoria e mês de **todas as contas do usuário autenticado**. Não aplica sinal positivo/negativo por movimento, porque o PDF solicita a soma dos valores registrados.
- O orçamento aparece na ordem `ENTRADA`, `SAIDA`, `INVESTIMENTO`, com `ordem` dentro de cada natureza.
- Usuários comuns podem atuar apenas sobre suas contas e transações. As rotas de administração exigem `ROLE_ADMIN`.
- A edição de correntista exige uma nova senha de pelo menos 6 caracteres (versão didática simplificada).
- A exclusão de conta/correntista utiliza `CascadeType.ALL` e remove transações/comentários associados; categorias nunca são excluídas.
- Após POST bem-sucedido, ocorre redirect (PRG). Validação inválida exibe o formulário com erros.

## Aviso de verificação

Os testes Java foram escritos/atualizados, mas não puderam ser executados no ambiente de geração porque `mvn` não está instalado. Portanto, verifique `mvn clean test` e o funcionamento no navegador antes de apresentar ou publicar.

## Login com banco já existente

Caso `admin` / `admin123` não funcione porque o banco já tinha um administrador cadastrado, **não apague `data/`**. Siga o procedimento de recuperação local em [`COMO-RECUPERAR-LOGIN.md`](COMO-RECUPERAR-LOGIN.md).
