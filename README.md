# Atividade Engenharia — Lista de Tarefas

Aplicação web para organizar tarefas com **atributos** (etiquetas), **prioridade** e **filtros**.
O back-end é uma API em Spring Boot e o front-end é uma página simples servida pela própria aplicação.

# Membros da Equipe
- José Henrique Abílio Lacerda
- João Dantas Soares (jppgmx)
- Millena Kelly
- Danilo de Oliveira (MulekePro)

---

## O que a aplicação oferece

### Tarefas
- **Criar tarefa** com um texto e, opcionalmente, vários atributos.
- **Finalizar / reabrir** uma tarefa.
- **Priorizar / tirar prioridade** de uma tarefa.
- **Excluir** uma tarefa (com confirmação).
- **Lista ordenada automaticamente:** tarefas pendentes primeiro, finalizadas por último; dentro de cada grupo, as prioritárias aparecem no topo.
- **Paginação** de 10 em 10 tarefas.

### Atributos
- **Criar atributo** (ex.: "Trabalho", "Estudos"). Os nomes são únicos, sem diferenciar maiúsculas de minúsculas.
- O modal de criação **continua aberto** após salvar, para cadastrar vários atributos em sequência.
- **Excluir atributo:** ele é removido de todas as tarefas que o usavam.

### Filtros
- Por padrão, mostra só as tarefas **pendentes**; basta marcar "Mostrar tarefas finalizadas" para ver todas.
- **Filtrar por atributos:** mostra apenas tarefas que tenham **todos** os atributos marcados.
- Botão **Limpar filtros**.

### Feedback
- Todo resultado (tarefa criada, atributo criado, atributo excluído, erros etc.) aparece como **notificação (toast)** no canto da tela.

---

## Como executar na sua máquina

### 1. Pré-requisitos

| Ferramenta | Versão | Para quê |
|---|---|---|
| **Java (JDK)** | 17 ou superior | Rodar a aplicação |
| **Docker** com Docker Compose | qualquer recente | Subir o banco PostgreSQL |
| **Internet** | — | Carregar a biblioteca de notificações (Toastify) via CDN |

> Não precisa instalar o Maven: o projeto já inclui o Maven Wrapper (`mvnw`).

### 2. Suba o banco de dados

Na pasta do projeto (onde está o `docker-compose.yaml`):

```bash
docker compose up -d
```

Isso inicia um PostgreSQL 16 com estas configurações (já iguais às do `application.properties`):

| Item | Valor |
|---|---|
| Banco | `atividadeengenharia` |
| Usuário / Senha | `postgres` / `postgres` |
| Porta no seu computador | `1432` |

As tabelas são criadas automaticamente na primeira execução.

### 3. Inicie a aplicação

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

**Windows (PowerShell ou CMD):**
```bash
mvnw.cmd spring-boot:run
```

Na primeira vez o Maven baixa as dependências, então pode demorar um pouco.

### 4. Acesse

Abra no navegador: **http://localhost:8080**

Pronto! A tela de tarefas já está funcionando.

---

## Como parar

- **Aplicação:** pressione `Ctrl + C` no terminal.
- **Banco:**
  ```bash
  docker compose down        # para o banco e mantém os dados
  docker compose down -v     # para o banco e APAGA todos os dados
  ```

---

## Problemas comuns

| Sintoma | Provável causa / solução |
|---|---|
| Erro de conexão com o banco ao iniciar | O banco não está rodando. Execute `docker compose up -d` e aguarde alguns segundos. |
| `Port 8080 was already in use` | Outra aplicação usa a porta 8080. Feche-a ou mude `server.port` em `src/main/resources/application.properties` (e `API_URL` em `static/app.js`). |
| Porta `1432` ocupada ao subir o Docker | Mude a porta à esquerda em `docker-compose.yaml` (`"1432:5432"`) e ajuste a URL em `application.properties`. |
| A página abre, mas não aparecem notificações | Sem internet, a biblioteca Toastify não carrega. Conecte-se e recarregue a página. |
| `JAVA_HOME` não definido / versão do Java antiga | Instale o JDK 17+ e confira com `java -version`. |

---

## Tecnologias

- **Back-end:** Java 17, Spring Boot 4.2, Spring Data JPA, PostgreSQL
- **Front-end:** HTML, CSS e JavaScript puro (sem framework), Toastify para notificações
- **Infra:** Docker Compose (banco de dados)

---

## Estrutura do projeto

```
atividadeengenharia/
├── docker-compose.yaml            # Banco PostgreSQL
├── pom.xml                        # Dependências Maven
└── src/main/
    ├── java/.../atividadeengenharia/
    │   ├── controllers/           # Endpoints da API (Tarefa, Atributo)
    │   ├── services/              # Regras de negócio
    │   ├── repositories/          # Acesso ao banco
    │   ├── models/                # Entidades Tarefa e Atributo
    │   └── dto/                   # Objeto de requisição de nova tarefa
    └── resources/
        ├── application.properties # Configuração (banco e porta)
        └── static/                # Front-end (index.html, app.js, style.css)
```

---

## Referência rápida da API

A interface usa estes endpoints; você também pode chamá-los diretamente (Postman, curl etc.).

### Tarefas — `/tarefa`

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/tarefa?concluida=false&prioridade=true&atributos=<id>&pagina=0` | Lista tarefas (todos os parâmetros são opcionais; 10 por página) |
| `POST` | `/tarefa` | Cria tarefa. Corpo JSON: `{ "conteudo": "texto", "atributosIds": ["<id>"] }` |
| `PATCH` | `/tarefa/{id}/finalizar` | Alterna entre finalizada e pendente |
| `PATCH` | `/tarefa/{id}/prioridade` | Alterna a prioridade |
| `DELETE` | `/tarefa/{id}` | Exclui a tarefa |

### Atributos — `/atributo`

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/atributo` | Lista todos os atributos |
| `POST` | `/atributo?nome=Trabalho` | Cria atributo (retorna erro 409 se o nome já existir) |
| `DELETE` | `/atributo/{id}` | Exclui o atributo e o remove das tarefas |
