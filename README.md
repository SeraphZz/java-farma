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
└── util/                  # Validacoes, Alertas, SeedInicial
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

---

## 5. Instalacao e execucao

### Pre-requisitos
- JDK 17 (este projeto inclui um JDK portatil em `tools/jdk-17.0.2`)
- Maven 3.9+ (incluido em `tools/apache-maven-3.9.9`)
- MySQL 8 rodando na porta 3306

### Passo a passo

1. **Subir o MySQL** (instancia portatil, sem administrador):
   ```bat
   start-mysql.bat
   ```
   (Mantenha esta janela aberta enquanto usa o sistema.)

2. **Criar o banco** (uma vez):
   ```bat
   "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -proot123 < src\main\resources\db\schema.sql
   ```

3. **Criar o usuario dono inicial** (uma vez):
   ```bat
   seed-owner.bat
   ```

4. **Executar o sistema**:
   ```bat
   run.bat
   ```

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

- O sistema **nao cria registros ficticios** automaticamente. Apenas o usuario dono inicial e criado pelo `SeedInicial`.
- Para subir o MySQL como servico oficial do Windows (MySQL80), e necessario privilegio de administrador.
