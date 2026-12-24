# Board de Tarefas

Aplicação Java para gerenciamento de quadros e cartões de tarefas, desenvolvida como projeto de estudo e portfólio com foco em desenvolvimento Back-end, persistência de dados e organização de código.

O projeto utiliza JDBC para comunicação direta com o banco de dados MySQL e Liquibase para controle e execução de migrações do banco.

## Tecnologias utilizadas

- **Java 17**
- **Gradle 8.14.8**
- **Gradle Kotlin DSL**
- **JDBC**
- **MySQL 8.4**
- **Liquibase 4.29.1**
- **Lombok 1.18.34**
- **JUnit 5.11.4**
- **Git e GitHub**

## Funcionalidades

- Criar quadros de tarefas.
- Consultar quadros e suas colunas.
- Criar cartões na coluna inicial.
- Movimentar cartões entre as colunas.
- Bloquear cartões informando o motivo.
- Impedir a movimentação de cartões bloqueados.
- Desbloquear cartões informando o motivo.
- Excluir quadros.

## Fluxo de gerenciamento das tarefas

Cada quadro é criado com quatro colunas:

1. **A Fazer** — INITIAL
2. **Em andamento** — PENDING
3. **Concluído** — FINAL
4. **Cancelado** — CANCEL

Os cartões podem ser movimentados entre as colunas conforme as regras implementadas no projeto. Cartões bloqueados não podem ser movimentados até que sejam desbloqueados.

## Organização do projeto

O projeto está organizado em pacotes com responsabilidades separadas:

- `dto`: objetos utilizados para transferência de dados.
- `exception`: exceções específicas da aplicação.
- `persistence.config`: configuração da conexão com o banco de dados.
- `persistence.converter`: conversores de dados.
- `persistence.dao`: acesso e operações de persistência.
- `persistence.entity`: entidades utilizadas na persistência.
- `persistence.migration`: estratégia de migração do banco.
- `service`: regras de negócio.
- `ui`: interface de interação pelo terminal.

### Estrutura de diretórios

```
board-tarefas/
├── gradle/
│   └── wrapper/
├── src/
│   ├── main/
│   │   ├── java/br/com/dio/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── persistence/
│   │   │   │   ├── config/
│   │   │   │   ├── converter/
│   │   │   │   ├── dao/
│   │   │   │   ├── entity/
│   │   │   │   └── migration/
│   │   │   ├── service/
│   │   │   ├── ui/
│   │   │   │   └── MainMenu.java
│   │   │   └── Main.java
│   │   └── resources/
│   │       └── db/changelog/
│   │           └── migrations/
│   └── test/
│       └── java/br/com/dio/
│           ├── persistence/
│           │   ├── config/
│           │   └── dao/
│           └── service/
├── .gitignore
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── README.md
└── settings.gradle.kts
```

## Pré-requisitos

Para executar o projeto, é necessário ter:

- JDK 17.
- MySQL 8.4 ou versão compatível.
- Git.

O Gradle Wrapper já está incluído no repositório. Não é necessário instalar o Gradle globalmente.

## Configuração do banco de dados

Crie o banco de dados MySQL:

```
CREATE DATABASE board
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;
```

Crie um usuário para a aplicação, caso ainda não exista:

```
CREATE USER 'board'@'localhost'
IDENTIFIED BY 'SUA_SENHA';

GRANT ALL PRIVILEGES ON board.* TO 'board'@'localhost';
```

Substitua `SUA_SENHA` por uma senha de sua escolha.

### Configuração das variáveis de ambiente

A aplicação utiliza variáveis de ambiente para configurar a conexão com o banco de dados.

No terminal Ubuntu/Linux, configure:

```bash
export DB_URL="jdbc:mysql://127.0.0.1:3306/board?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
export DB_USER="board"
read -s -p "Senha do MySQL: " DB_PASSWORD
export DB_PASSWORD
echo
```

A senha será solicitada diretamente no terminal e não ficará escrita no código-fonte ou no README.

**Importante:** não publique senhas ou credenciais no GitHub.

## Executando o projeto

Clone o repositório:

```
git clone https://github.com/Mauro-Queiroz/board-tarefas.git
```

Acesse o diretório:

```
cd board-tarefas
```

Execute a aplicação:

```
./gradlew --no-daemon run
```

O menu interativo será apresentado no terminal.

Na primeira execução, as migrações do banco de dados são gerenciadas pelo Liquibase.

## Testes automatizados

Para executar os testes:

```
./gradlew --no-daemon test
```

Os testes cobrem componentes de conexão, persistência e regras de negócio.

## Objetivos de aprendizado

Este projeto foi desenvolvido para praticar conceitos importantes do desenvolvimento Java Back-end:

- Programação orientada a objetos.
- Organização em camadas e separação de responsabilidades.
- Persistência de dados utilizando JDBC.
- Operações com banco de dados MySQL.
- Controle de transações.
- Migrações de banco de dados com Liquibase.
- Tratamento de exceções.
- Testes automatizados com JUnit.
- Gerenciamento de dependências e execução com Gradle.
- Controle de versões com Git e GitHub.

## Repositório

[GitHub — Board de Tarefas](https://github.com/Mauro-Queiroz/board-tarefas)

---

**Projeto de estudo e portfólio — Java Back-end.**
