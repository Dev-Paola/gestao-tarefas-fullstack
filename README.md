# Tarefas API

Eu desenvolvi esta API REST para cadastrar e gerenciar tarefas. A aplicação usa Java 21 e Spring Boot, persiste os dados em um banco H2 em memória e também serve o frontend estático incluído em `src/main/resources/static/`.

## Arquitetura

Eu organizei a aplicação em camadas para separar responsabilidades:

1. **Controller** (`TarefaController`): recebe as requisições HTTP, valida os dados de entrada e define os códigos de resposta.
2. **Service** (`TarefaService`): aplica as operações de negócio e controla as transações.
3. **Repository** (`TarefaRepository`): acessa a entidade com Spring Data JPA.
4. **Model** (`Tarefa`): representa a entidade persistida, incluindo `createdAt` e `updatedAt`.

O fluxo principal é `Controller -> Service -> Repository`. O controller não acessa o repositório diretamente.

## DTOs, status e validação

Eu uso Java `record` para os DTOs, evitando expor a entidade JPA na API:

- `TarefaRequestDTO` recebe os dados de criação e atualização.
- `TarefaResponseDTO` define os campos retornados ao cliente: `id`, `titulo` e `status`.

O status é representado pelo enum `StatusTarefa`, com os valores `PENDENTE`, `EM_ANDAMENTO` e `CONCLUIDA`. A API aceita esses valores como strings JSON, mantendo o formato utilizado pelo frontend. Quando o cliente omite ou envia `null` para o status, eu uso `PENDENTE` como padrão.

Eu valido o título com Bean Validation: `@NotBlank` exige um título preenchido e `@Size(min = 3, max = 150)` limita seu tamanho. A requisição também declara `@NotNull` para o status.

## Tratamento de erros

Eu centralizei o tratamento de exceções em `GlobalExceptionHandler`, usando `@RestControllerAdvice`. Os erros retornam JSON padronizado com `timestamp`, `status`, `erro`, `mensagem` e `detalhes`:

- `400 Bad Request`: dados que falham na validação ou corpo JSON inválido.
- `404 Not Found`: tarefa não encontrada.

## Endpoints

Base URL: `http://localhost:8080/api/tarefas`

| Método | Endpoint | Resultado |
|---|---|---|
| `GET` | `/api/tarefas` | Lista tarefas (`200 OK`) |
| `GET` | `/api/tarefas/{id}` | Busca por ID (`200 OK` ou `404 Not Found`) |
| `POST` | `/api/tarefas` | Cria tarefa (`201 Created`) |
| `PUT` | `/api/tarefas/{id}` | Atualiza tarefa (`200 OK` ou `404 Not Found`) |
| `DELETE` | `/api/tarefas/{id}` | Exclui tarefa (`204 No Content` ou `404 Not Found`) |

Exemplo de corpo para criar ou atualizar:

```json
{
  "titulo": "Preparar apresentação",
  "status": "PENDENTE"
}
```

## Executar localmente

Eu preciso do Java 21. No Windows, uso o Gradle Wrapper para iniciar a aplicação:

```powershell
.\gradlew.bat bootRun
```

Para executar os testes:

```powershell
.\gradlew.bat test
```

O projeto também pode gerar o JAR com `.\gradlew.bat bootJar`.

Depois de iniciar, eu acesso:

- Frontend estático: http://localhost:8080
- API: http://localhost:8080/api/tarefas
- Console H2: http://localhost:8080/h2-console

O banco H2 é em memória (`jdbc:h2:mem:tarefabanco`), então os dados não persistem após o encerramento da aplicação. No console, uso o usuário `sa` e senha vazia.

## Executar com Docker

Com Docker e Docker Compose instalados, eu construo a imagem e inicio o serviço em segundo plano:

```bash
docker compose up --build -d
```

Para encerrar:

```bash
docker compose down
```

## Testes

Eu testo os endpoints com `TarefaControllerTest`, usando `@SpringBootTest` e `MockMvc`. A suíte verifica criação, validação, listagem, atualização, exclusão e respostas para IDs inexistentes.
