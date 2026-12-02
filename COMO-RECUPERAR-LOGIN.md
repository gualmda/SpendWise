# SpendWise Etapa II — recuperar login sem excluir dados

O banco é H2 persistente, com URL `jdbc:h2:file:./data/spendwise` relativa à pasta em que o projeto é executado. Se um usuário `admin` já existir, o `DataInitializer` **não** altera automaticamente sua senha. Por isso `admin/admin123` é uma credencial inicial, não uma garantia de acesso em bancos antigos.

## Recuperar a senha do admin (sem apagar o banco)

1. Faça uma cópia de segurança da pasta `data/` (com a aplicação parada).
2. Execute o projeto com a configuração de recuperação habilitada **apenas uma vez**:

   **Git Bash (Windows):**
   ```bash
   SPENDWISE_ADMIN_RESET_PASSWORD=admin123 mvn spring-boot:run
   ```

   **PowerShell:**
   ```powershell
   $env:SPENDWISE_ADMIN_RESET_PASSWORD = "admin123"
   mvn spring-boot:run
   ```

3. Acesse `http://localhost:8080/login`, entre com `admin` / `admin123`.
4. Pare a aplicação (Ctrl+C) e inicie normalmente, **sem** a variável de recuperação.

   **Git Bash:**
   ```bash
   mvn spring-boot:run
   ```

   **PowerShell:**
   ```powershell
   Remove-Item Env:SPENDWISE_ADMIN_RESET_PASSWORD
   mvn spring-boot:run
   ```

A propriedade `spendwise.admin.reset-password` só é usada quando fornecida explicitamente. Ela redefine a senha de **admin** com BCrypt, habilita seu perfil administrativo e desbloqueia essa conta. As demais contas, transações e comentários permanecem intactos. Use uma senha diferente da padrão fora do ambiente didático.

## Se o erro continuar

- **`/login?erro` (senha inválida):** confira se iniciou a **versão corrigida** na mesma pasta que contém a `data/` esperada, e se a variável chegou ao processo.
- **HTTP 403 ao clicar em Entrar:** pode indicar CSRF. O formulário corrigido envia o campo oculto `_csrf`; teste em janela anônima e observe o status HTTP no navegador.
- **404 / Whitelabel:** pode indicar que você abriu o endereço errado ou deixou outra instância antiga do SpendWise rodando na porta 8080.
- **Erro de inicialização:** envie as últimas linhas do terminal para identificar problema de conexão, schema ou porta.

A recuperação é opcional; não exclua os arquivos do banco para tentar recuperar a senha.
