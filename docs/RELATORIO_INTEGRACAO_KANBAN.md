# Relatório de integração do Kanban com a API

Este documento descreve o que foi implementado no backend e como o frontend deve consumir a API para manter quadros, colunas, cards e subtarefas persistidos no PostgreSQL.

## 1. Pré-requisitos

Todas as rotas abaixo, exceto login, exigem autenticação:

```http
Authorization: Bearer <accessToken>
Content-Type: application/json
```

URL base local:

```text
http://localhost:8080/api/v1
```

Todos os IDs são UUIDs gerados pelo backend.

## 2. Carregar um quadro completo

### Requisição

```http
GET /boards/{boardId}
```

### Resposta

O endpoint retorna o quadro com suas colunas, cards e subtarefas já ordenados por `position`:

```json
{
  "id": "8a8b2d0f-3d22-4e4a-9b85-2e5ccf18b4a1",
  "name": "Produto",
  "projectId": "3f8e1d10-2d1e-4be2-9df8-123456789abc",
  "hexColor": "#ebecf0",
  "isArchived": false,
  "columns": [
    {
      "id": "7b28f2b1-7cc0-4e2d-aeb8-0123456789ab",
      "boardId": "8a8b2d0f-3d22-4e4a-9b85-2e5ccf18b4a1",
      "name": "A fazer",
      "position": 0,
      "isArchived": false,
      "tasks": [
        {
          "id": "d3b07384-d9a8-4f1e-8f04-abcdef123456",
          "taskGroupId": "7b28f2b1-7cc0-4e2d-aeb8-0123456789ab",
          "creatorId": "b6d09472-9a75-4b02-91f7-e7df2ad293e3",
          "assigneeId": null,
          "title": "Implementar tela inicial",
          "description": "Criar a primeira versão da tela",
          "priority": "HIGH",
          "position": 0,
          "dueDate": "2026-12-10T17:00:00",
          "isArchived": false,
          "createdAt": "2026-12-02T19:00:00",
          "subtasks": [
            {
              "id": "b4c7c6e4-6e7b-4407-ae12-abcdef987654",
              "taskId": "d3b07384-d9a8-4f1e-8f04-abcdef123456",
              "description": "Criar componente",
              "position": 0,
              "completed": false,
              "createdAt": "2026-12-02T19:05:00-03:00"
            }
          ]
        }
      ]
    }
  ]
}
```

No carregamento inicial do Kanban, prefira esse endpoint. Assim o frontend não precisa fazer uma chamada para cada coluna ou card.

## 3. Carregar o quadro por partes

Quando necessário, a API também oferece:

```http
GET /task-groups/board/{boardId}
```

Retorna as colunas:

```json
[
  {
    "id": "7b28f2b1-7cc0-4e2d-aeb8-0123456789ab",
    "boardId": "8a8b2d0f-3d22-4e4a-9b85-2e5ccf18b4a1",
    "name": "A fazer",
    "position": 0,
    "isArchived": false
  }
]
```

Para carregar os cards de uma coluna:

```http
GET /tasks?taskGroupId={taskGroupId}
```

Também é aceito:

```http
GET /tasks/task-groups/{taskGroupId}
```

Para carregar um card específico:

```http
GET /tasks/{taskId}
```

## 4. Criar um card

### Requisição

```http
POST /tasks
```

```json
{
  "taskGroupId": "7b28f2b1-7cc0-4e2d-aeb8-0123456789ab",
  "title": "Implementar autenticação",
  "description": "Adicionar login e refresh token",
  "priority": "HIGH",
  "position": 0,
  "assigneeId": "b6d09472-9a75-4b02-91f7-e7df2ad293e3",
  "dueDate": "2026-12-10T17:00:00"
}
```

Campos obrigatórios: `taskGroupId` e `title`.

Valores válidos para `priority`: `LOW`, `MEDIUM` e `HIGH`. Se a prioridade não for enviada, o backend usa `MEDIUM`. Se `position` não for enviada, o card será colocado no final da coluna.

O `creatorId` não deve ser enviado pelo frontend. Ele é obtido do usuário autenticado.

### Resposta

```http
201 Created
```

A resposta contém o card salvo, incluindo o ID definitivo:

```json
{
  "id": "d3b07384-d9a8-4f1e-8f04-abcdef123456",
  "taskGroupId": "7b28f2b1-7cc0-4e2d-aeb8-0123456789ab",
  "creatorId": "b6d09472-9a75-4b02-91f7-e7df2ad293e3",
  "assigneeId": "b6d09472-9a75-4b02-91f7-e7df2ad293e3",
  "title": "Implementar autenticação",
  "description": "Adicionar login e refresh token",
  "priority": "HIGH",
  "position": 0,
  "dueDate": "2026-12-10T17:00:00",
  "isArchived": false,
  "createdAt": "2026-12-02T19:00:00"
}
```

O frontend deve substituir o card temporário pelo objeto retornado. Não use `crypto.randomUUID()` como ID definitivo.

## 5. Atualizar um card

```http
PUT /tasks/{taskId}
```

```json
{
  "title": "Implementar autenticação OAuth",
  "description": "Atualizar o fluxo de login",
  "priority": "MEDIUM",
  "assigneeId": "b6d09472-9a75-4b02-91f7-e7df2ad293e3",
  "dueDate": "2026-12-15T18:00:00"
}
```

O endpoint retorna o card atualizado. O frontend deve atualizar o estado usando o `id` do card, sem recriar a coluna inteira.

Na implementação atual, valores `null` não substituem os valores existentes para `assigneeId` e `dueDate`; eles são ignorados. Para atualizações comuns, envie o objeto completo dos campos editáveis. A limpeza explícita desses campos exige uma alteração futura do contrato para diferenciar “campo ausente” de “campo nulo”.

## 6. Mover e reordenar cards

```http
PATCH /tasks/{taskId}/move
```

```json
{
  "taskGroupId": "9c1f7f20-0f9c-45b1-8c6e-abcdef654321",
  "newPosition": 2
}
```

O backend:

- move o card para outra coluna do mesmo quadro;
- reordena os cards da coluna de origem;
- abre espaço na coluna de destino;
- reordena cards dentro da mesma coluna;
- executa todas as alterações em uma transação.

A resposta é o card atualizado. O exemplo abaixo é abreviado; a API também retorna `creatorId`, `title`, `description`, `priority`, `dueDate`, `isArchived` e `createdAt`:

```json
{
  "id": "d3b07384-d9a8-4f1e-8f04-abcdef123456",
  "taskGroupId": "9c1f7f20-0f9c-45b1-8c6e-abcdef654321",
  "position": 2
}
```

No frontend, faça o movimento de forma otimista para uma resposta rápida, mas use a resposta da API para confirmar `taskGroupId` e `position`. Em caso de erro, recarregue o quadro ou restaure o estado anterior.

## 7. Arquivar e restaurar cards

Arquivar:

```http
PATCH /tasks/{taskId}/archived
```

Restaurar:

```http
PATCH /tasks/{taskId}/activate
```

Ambos retornam `204 No Content`. Após a operação, atualize `isArchived` localmente ou recarregue o card.

## 8. Criar e gerenciar colunas

Criar coluna:

```http
POST /task-groups
```

```json
{
  "name": "Em andamento",
  "position": 1,
  "boardId": "8a8b2d0f-3d22-4e4a-9b85-2e5ccf18b4a1"
}
```

Renomear:

```http
PATCH /task-groups/{taskGroupId}/rename
```

```json
{ "name": "Em revisão" }
```

Mover/reordenar coluna:

```http
PATCH /task-groups/{taskGroupId}/move
```

```json
{
  "boardId": "8a8b2d0f-3d22-4e4a-9b85-2e5ccf18b4a1",
  "newPosition": 0
}
```

Arquivar coluna:

```http
PATCH /task-groups/{taskGroupId}/archive
```

Excluir coluna:

```http
DELETE /task-groups/{taskGroupId}
```

A exclusão da coluna também remove os cards relacionados por causa da regra de cascata do banco.

## 9. Subtarefas/checklist

Criar:

```http
POST /subtasks
```

```json
{
  "taskId": "d3b07384-d9a8-4f1e-8f04-abcdef123456",
  "description": "Criar componente",
  "position": 0
}
```

Listar:

```http
GET /subtasks/task-groups/{taskId}
```

Atualizar descrição:

```http
PATCH /subtasks/{subtaskId}/description
```

```json
{ "description": "Criar componente de login" }
```

Atualizar conclusão:

```http
PATCH /subtasks/{subtaskId}/completion
```

```json
{ "completed": true }
```

Alternar conclusão sem corpo:

```http
PATCH /subtasks/{subtaskId}/toggle
```

Excluir:

```http
DELETE /subtasks/{subtaskId}
```

As operações de alteração de descrição, conclusão e exclusão retornam `204 No Content`. Atualize o item localmente após sucesso.

## 10. Fluxo recomendado no frontend

1. Ao abrir a página, chame `GET /boards/{boardId}`.
2. Guarde `board.id`, `column.id` e `task.id` no estado; nunca use o nome como identificador.
3. Ao criar um card, envie o `taskGroupId` real da coluna e substitua o item temporário pela resposta `201`.
4. Ao editar título, descrição, prioridade, responsável ou prazo, chame `PUT /tasks/{taskId}`.
5. Ao arrastar um card, chame `PATCH /tasks/{taskId}/move` com a coluna de destino e a posição final.
6. Ao abrir o modal de um card, use `task.id` para listar e alterar subtarefas.
7. Após erro de rede ou resposta `409`, `422` ou `500`, restaure o estado otimista e recarregue o quadro.

## 11. Mapeamento de responsável

`assigneeId` deve receber o UUID do usuário membro do projeto, e não o username.

Exemplo correto:

```json
{
  "assigneeId": "b6d09472-9a75-4b02-91f7-e7df2ad293e3"
}
```

O username pode ser usado apenas para exibição no card ou no seletor de responsáveis.

## 12. Tratamento de erros

A API usa um formato padronizado:

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Dados inválidos",
  "timestamp": "2026-12-02T22:00:00Z",
  "fields": {
    "title": "O título da tarefa é obrigatório"
  }
}
```

Status mais comuns:

| Status | Uso |
|---|---|
| `400` | Payload inválido ou campo ausente |
| `401` | Token ausente, inválido ou expirado |
| `404` | Quadro, coluna, card ou subtarefa inexistente |
| `409` | Violação de referência ou registro duplicado |
| `422` | Operação de negócio inválida, como mover card para outro quadro |
| `500` | Erro inesperado no servidor |

## 13. Observação sobre datas

Envie `dueDate` em formato ISO-8601, preferencialmente:

```text
2026-12-10T17:00:00
```

Ao renderizar, o frontend deve tratar a data como data/hora e aplicar a regra de timezone definida pelo produto. Não envie datas formatadas para exibição, como `10/12/2026`.
