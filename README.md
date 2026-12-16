# Sistema de Gerenciamento de Farmacia

Sistema desktop completo para gerenciamento de uma farmacia, desenvolvido em **Java 17 + JavaFX 21 + MySQL 8**, seguindo arquitetura **MVC** com separacao entre interface, regras de negocio e acesso a dados.

---

## 1. Tecnologias

| Tecnologia | Versao |
|---|---|
| Java | 17 |
| JavaFX | 21.0.2 |
| MySQL | 8.0 |
| JDBC | mysql-connector-j 8.4.0 |
| BCrypt | jbcrypt 0.4 |
| Build | Maven 3.9.9 |

---

## 2. Funcionalidades por perfil (RBAC)

### Funcionario
- Login no sistema
- Visualizar seu proprio perfil
- Consultar produtos disponiveis no estoque
- Cadastrar pedidos de clientes
- Consultar os pedidos cadastrados e ver detalhes

### Gerente (tudo do funcionario +)
- Cadastrar / editar / consultar funcionarios
- Ativar e desativar funcionarios
- Cadastrar / editar turnos de trabalho
- Associar funcionarios aos turnos
- Consultar distribuicao de funcionarios por turno

### Dono (acesso completo)
- Tudo do funcionario e do gerente
- Cadastrar / editar / consultar gerentes
- Cadastrar / editar / desativar produtos
- Cadastrar fornecedores e consultar
- Registrar pedidos de compra (fornecedores), acompanhar historico
- Dashboard com informacoes gerais da operacao

> As permissoes sao validadas na **camada de servico** (RBAC), nao apenas na interface.

---

## 3. Estrutura do projeto

```
src/main/java/com/farmacia/
├── Main.java              # ponto de entrada JavaFX
├── config/                # DatabaseConfig (conexao JDBC)
├── model/                 # entidades de dominio (Usuario, Produto, Pedido, ...)
├── dao/                   # acesso ao banco (PreparedStatement, transacoes)
├── service/               # regras de negocio, validacoes e RBAC
├── security/              # PasswordUtil (BCrypt), Sessao
├── controller/            # (reservado)
├── view/                  # telas JavaFX (LoginView, MainView, DashboardView, ...)
└── util/                  # Validacoes, Alertas, SeedInicial, SeedDados
src/main/resources/
├── db.properties          # configuracao da conexao MySQL
├── db/schema.sql          # script de criacao do banco
└── css/app.css            # estilos da interface
```

---

## 4. Banco de dados

Tabelas criadas pelo script `src/main/resources/db/schema.sql`:

`usuarios`, `funcionarios`, `gerentes`, `turnos`, `funcionarios_turnos`, `categorias`, `produtos`, `pedidos`, `itens_pedido`, `fornecedores`, `pedidos_fornecedores`, `itens_pedido_fornecedor`, `auditoria`.

- Chaves primarias, estrangeiras, indices e restricoes de integridade (UNIQUE, CHECK).
- Todas as consultas usam **PreparedStatement** (protecao contra SQL Injection).
- Operacoes que envolvem multiplas tabelas usam **transacoes**.

### Configuracao da conexao

Arquivo `src/main/resources/db.properties`:

```properties
db.host=localhost
db.port=3306
db.name=farmacia
db.user=root
db.password=root123
```

> O datadir do MySQL (`mysql-data/`) e os dados **nao** sao versionados. O banco e
> recriado a partir do `schema.sql` e dos scripts de seed (ver secao 5).

---

## 5. Instalacao e execucao

### Pre-requisitos
- **JDK 17** instalado e acessivel via `JAVA_HOME` (ou em `C:\Program Files\Java\jdk-17`).
- **Maven 3.9+** — **nao e obrigatorio ter o `mvn` instalado**: o projeto inclui o
  **Maven Wrapper** (`mvnw.cmd`), que baixa o Maven 3.9.9 automaticamente na primeira
  execucao. Os scripts `.bat` usam o wrapper como fallback caso o `mvn` nao esteja no `PATH`.
- **MySQL 8** rodando em `localhost:3306` (servico oficial `MySQL80` ou instancia portatil).

### Passo a passo (clone limpo)

1. **Subir o MySQL**:
   ```bat
   start-mysql.bat
   ```
   O script tenta iniciar o servico oficial `MySQL80`; se nao houver privilegio de
   administrador, sobe uma instancia portatil (datadir em `mysql-data\`, criado
   automaticamente na primeira execucao). Mantenha a janela aberta.

2. **Criar o banco e o usuario dono**:
   ```bat
   setup-db.bat
   ```
   Roda o `schema.sql` e chama `seed-owner.bat` para criar o dono inicial.

3. **Executar o sistema**:
   ```bat
   run.bat
   ```

> Se o MySQL ja estiver rodando como servico (ou em outro host), pule o passo 1 e
> ajuste o `db.properties` conforme necessario.

### (Opcional) Popular dados ficticios para testes

```bat
mvn -q compile
mvn -q dependency:build-classpath "-Dmdep.outputFile=cp.txt"
set /p DEPS=<cp.txt
java -cp "target\classes;%DEPS%" com.farmacia.util.SeedDados
```

Isso cria 10 produtos, 3 funcionarios, 2 gerentes, 3 turnos, 5 categorias,
3 fornecedores e pedidos de exemplo. **Senha padrao dos usuarios de teste: `123456`**
(ex.: `maria@farmacia.com` / `123456` — gerente).

### Credenciais iniciais do usuario dono

| Campo | Valor |
|---|---|
| E-mail | `dono@farmacia.com` |
| Senha | `dono123` |

> A senha e armazenada com hash **BCrypt**. Recomenda-se altera-la apos o primeiro acesso.

---

## 6. Seguranca e regras de negocio

- Senhas com hash **BCrypt** (jbcrypt).
- **RBAC** validado na camada de servico.
- Validacao de campos obrigatorios, CPF, e-mail e duplicidade (CPF/e-mail/codigo).
- Transacoes em operacoes multi-tabela (cadastro de usuario+perfil, pedidos, compras).
- Tratamento de excecoes sem expor detalhes tecnicos ao usuario final.
- **Auditoria** de acoes administrativas (cadastros, alteracoes de status, compras).

---

## 7. Interface (UI/UX)

- Design limpo e minimalista, com tons de **verde, branco e azul**.
- Menu lateral para navegacao entre modulos.
- Dashboard com **cards informativos** adaptados ao perfil.
- Tabelas organizadas, formularios com campos identificados.
- **Feedback visual** (alertas de sucesso/erro) e confirmacao antes de operacoes importantes.
- Layout adaptavel ao redimensionamento da janela.

---

## 8. Observacoes

- O sistema **nao cria registros ficticios** automaticamente. Apenas o usuario dono
  inicial e criado pelo `SeedInicial`. Os dados de teste do `SeedDados` sao opcionais.
- O `mysql-data/`, `tools/`, `target/` e `cp.txt` **nao sao versionados** (ver `.gitignore`).
- Para subir o MySQL como servico oficial do Windows (`MySQL80`), e necessario privilegio de administrador.
- A versao do banco em `db.properties` deve corresponder a configuracao do seu MySQL local.
