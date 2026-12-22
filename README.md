# Board de Tarefas

Aplicação Java para gerenciamento de quadros e cartões de tarefas, desenvolvida como projeto de estudo e portfólio para praticar programação Java Back-end, JDBC, persistência em banco de dados e controle de versões.

## Tecnologias utilizadas

- Java 17
- Gradle 8.14.8
- Gradle Kotlin DSL
- JDBC
- MySQL 8.4
- Liquibase 4.29.1
- Lombok 1.18.34
- JUnit 5.11.4
- Git e GitHub

## Funcionalidades

- Criar quadros de tarefas.
- Consultar quadros e suas colunas.
- Criar cartões na coluna inicial.
- Movimentar cartões entre as colunas.
- Bloquear cartões informando o motivo.
- Impedir a movimentação de cartões bloqueados.
- Desbloquear cartões informando o motivo.
- Excluir quadros.

## Organização das colunas

Cada quadro é criado com quatro colunas:

1. A Fazer — INITIAL
2. Em andamento — PENDING
3. Concluído — FINAL
4. Cancelado — CANCEL

A movimentação sequencial permite avançar cartões pelas colunas, respeitando as regras de bloqueio e finalização.

## Estrutura do projeto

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
│   │   │   ├── Main.java
│   │   │   └── MainMenu.java
│   │   └── resources/
│   │       └── db/changelog/
│   └── test/
│       └── java/br/com/dio/
├── .gitignore
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── README.md
└── settings.gradle.kts
```

## Pré-requisitos

Antes de executar o projeto, tenha instalado:

- JDK 17.
- MySQL 8.4 ou compatível.
- Git.

O Gradle Wrapper já está incluído no projeto. Não é necessário instalar o Gradle globalmente.

## Configuração do banco de dados

Crie o banco de dados MySQL:

```
CREATE DATABASE board
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;
```

Crie um usuário para a aplicação, caso ainda não exista:

```
CREATE USER 'board'@'localhost' IDENTIFIED BY 'SUA_SENHA';

GRANT ALL PRIVILEGES ON board.* TO 'board'@'localhost';

FLUSH PRIVILEGES;
```

Substitua `SUA_SENHA` por uma senha definida localmente. Não coloque senhas reais neste README ou no código-fonte.

## Variáveis de ambiente

A aplicação utiliza variáveis de ambiente para configurar a conexão JDBC:

| Variável    | Descrição                            |
| ----------- | ------------------------------------ |
| DB_URL      | Endereço de conexão JDBC com o MySQL |
| DB_USER     | Usuário do banco                     |
| DB_PASSWORD | Senha do banco                       |

Exemplo para Ubuntu ou WSL:

```
export DB_USER=board

export DB_URL="jdbc:mysql://127.0.0.1:3306/board?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"

read -s -p "Senha do MySQL: " DB_PASSWORD
export DB_PASSWORD
echo
```

A senha deve ser informada somente no terminal, sem ser adicionada ao código-fonte ou ao repositório.

## Execução do projeto

Na raiz do projeto, execute:

```
./gradlew --no-daemon clean test
```

Para iniciar a aplicação:

```
./gradlew --no-daemon run
```

A aplicação executa as migrações do Liquibase e apresenta um menu interativo no terminal.

## Menu da aplicação

```
========== BOARD DE TAREFAS ==========
1 - Criar quadro
2 - Consultar quadro e cartões
3 - Criar cartão
4 - Mover cartão
5 - Bloquear cartão
6 - Desbloquear cartão
7 - Excluir quadro
0 - Sair
```

## Testes

Os testes automatizados utilizam JUnit 5 e verificam a conexão com o banco de dados, operações de persistência e serviços implementados.

Para executar todos os testes:

```
./gradlew --no-daemon clean test
```

## Migrações do banco de dados

O Liquibase controla a estrutura do banco de dados por meio de arquivos SQL localizados em:

```
src/main/resources/db/changelog/migrations/
```

As alterações são organizadas e registradas nas tabelas de controle do Liquibase.

## Observações

- As credenciais do banco de dados devem permanecer fora do repositório.
- O diretório `build/` contém arquivos gerados pelo Gradle e não deve ser versionado.
- O Gradle Wrapper permite executar o projeto utilizando a versão configurada do Gradle.
- Projeto desenvolvido para fins de estudo e portfólio profissional.

## Autor

Projeto de estudo Java Back-end — Board de Tarefas.