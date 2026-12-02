# Etapa II — mapa dos códigos

Diretório Java: `src/main/java/br/edu/ifpb/spendwise/`  
Diretório de templates: `src/main/resources/templates/`

## Ana Rita — sugestão de apresentação

**UC22, UC23, UC24 e RNF04:**
- `controller/CategoriaController.java` e `service/CategoriaService.java` — tabela, CRUD sem excluir categoria, campos natureza e ordem.
- `controller/CorrentistaController.java`, `service/CorrentistaService.java` — bloqueio, edição e exclusão administrativa.
- `service/SpendWiseUserDetailsService.java` — correntista bloqueado fica `disabled` para login.
- `model/{Categoria,Conta,Correntista,Transacao,Comentario}.java` — Bean Validation.
- `templates/categorias/{form,list}.html`, `templates/correntistas/{form,list}.html` — formulários e feedback de erros.

## Gustavo — sugestão de apresentação

**UC07, UC08, RNF07, RNF08 e RNF09:**
- `controller/ExtratoController.java`, `service/ExtratoService.java` e `repository/TransacaoRepository.java` — datas, filtros e paginação.
- `controller/OrcamentoController.java` e `service/OrcamentoService.java` — ano, meses, totais e ordenação de categorias.
- `config/SecurityConfig.java` — rotas públicas, sessão Spring Security e permissões.
- `service/UsuarioAtualService.java`, `service/ContaService.java`, `service/TransacaoService.java`, `service/ComentarioService.java` — proteção de propriedade.
- `repository/{Categoria,Correntista,Conta,Transacao}Repository.java` — consultas com `Pageable`/`Page`.
- `templates/extrato/list.html`, `templates/orcamento/anual.html`, `templates/login.html` — telas.

## O que demonstrar

1. Login `admin` (BCrypt) e menus de administrador.
2. Listar/criar/editar/desativar categoria; histórico preservado.
3. Bloquear um correntista e comprovar login recusado.
4. Cadastro e listagem paginados com erros de validação.
5. Extrato de uma conta com mês atual e intervalo selecionável; destacar comentários.
6. Orçamento anual no ano corrente e outro ano; 12 meses, natureza e total.
7. Login de correntista: área administrativa negada e acesso somente às próprias contas.

## Observação importante

**UC09 não foi implementado**, conforme decisão anterior. A tabela do PDF o oferece como opcional, mas o cronograma com UC09 totaliza 115 pontos.
