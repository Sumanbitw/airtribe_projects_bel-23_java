# API Contract

Every `TaskApi` method returns an `ApiResponse` with a status code and a JSON body.
`response.toJson()` gives `{"status":<code>,"body":<body>}`.

## Data shapes

**TaskRequest** (all fields are Strings):

| Field | Rule |
|---|---|
| `title` | required, not null / empty / blank |
| `description` | required, not null / empty / blank |
| `completed` | required, exactly `"true"` or `"false"` |
| `dueDate` | optional, `YYYY-MM-DD`, must be a real date (`2026-02-30` is rejected, leap years handled) |
| `priority` | optional, `LOW`, `MEDIUM` or `HIGH` |

**Task** (response body):

```json
{"id":1,"title":"Buy milk","description":"Two litres","completed":false,"dueDate":"2026-12-25","priority":"LOW","parentId":null,"recurrence":null}
```

## Error response

All errors use this structure. `code` and `message` are always Strings; `details` is always a list (empty when
there are no field problems).

```json
{
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Validation failed",
    "details": [ { "field": "title", "issue": "must not be empty" } ]
  }
}
```

| Status | Code | When |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Invalid input (all invalid fields listed together), invalid nesting, invalid paging |
| 404 | `NOT_FOUND` | Unknown task id or parent id |
| 422 | `CONFLICT` | Idempotency key reused for a different request |
| 502 | `BAD_GATEWAY` | The LLM failed, timed out or returned unusable output (nothing is saved) |
| 503 | `SERVICE_UNAVAILABLE` | LLM mode requested but `LLM_API_KEY` or the LlmClient is missing |
| 500 | `INTERNAL_ERROR` | Any unexpected exception |

## Operations

### createTask
`ApiResponse createTask(TaskRequest request, String idempotencyKey)` (the key is optional; an overload without it exists)

- Success: **201**, the created Task.
- Errors: 400, 422 (key conflict).
- Idempotency: yes (see below). Fingerprint = `createTask` + all five request fields.

### createTaskFromText
`ApiResponse createTaskFromText(String text, String idempotencyKey)`

- Turns natural language into a task using the configured `TaskParser`, then validates it with the same rules as `createTask`.
  The task is created with `completed=false`; recurrence (e.g. `MONTHLY`) is stored when the parser provides it.
- Success: **201**, the created Task.
- Errors: 400 (blank text), 422 (key conflict), 502 (parser failed or its output is invalid; nothing saved).
- Idempotency: yes. Fingerprint = `createTaskFromText` + text. A repeat with the same key does not call the parser.

### getTask
`ApiResponse getTask(int id)` - Success **200**, the Task. Errors: 404.

### listTasks
`ApiResponse listTasks()` - Success **200**, a JSON array of all Tasks (including subtasks). No errors expected.

### updateTask
`ApiResponse updateTask(int id, TaskRequest request)` - Success **200**, the updated Task (same id, parentId and
recurrence are kept). Errors: 404, 400.

### completeTask
`ApiResponse completeTask(int id)` - Success **200**, the Task with `completed=true`. Errors: 404.

### deleteTask
`ApiResponse deleteTask(int id)` - Success **200**, `{"message":"Task <id> deleted"}`. Deleting a parent also deletes
its subtasks. Errors: 404.

### createSubtask
`ApiResponse createSubtask(int parentId, TaskRequest request)`

- Success: **201**, the Task with `parentId` set.
- Errors: 404 (parent not found), 400 (invalid request, or the parent is itself a subtask: field `parentId`).

### listSubtasks
`ApiResponse listSubtasks(int parentId)` - Success **200**, a JSON array of the subtasks. Errors: 404.

### breakDownTask
`ApiResponse breakDownTask(int id, String idempotencyKey)`

- Splits a task into subtasks using the configured `BreakdownStrategy`. Every generated subtask is validated first;
  if any is invalid none are saved.
- Success: **201**, a JSON array of the created subtasks.
- Errors: 404 (unknown id), 400 (the task is a subtask: field `id`), 422 (key conflict), 502 (bad model output).
- Idempotency: yes. Fingerprint = `breakDownTask` + id. A repeat with the same key creates no new subtasks.

### queryTasks
`ApiResponse queryTasks(TaskQuery query)`

`TaskQuery` is built with `new TaskQuery.Builder()...build()`. Every part is optional:

| Builder method | Meaning |
|---|---|
| `completed(boolean)` | only tasks with this completed value |
| `priority(Priority)` | only tasks with this priority |
| `search(String)` | text in title or description, ignoring case (blank = ignored) |
| `sortBy(SortStrategy)` | `SortByTitle` (A-Z), `SortByDueDate` (earliest first, no date last), `SortByPriority` (HIGH first, none last) |
| `page(int)`, `pageSize(int)` | pagination, both at least 1. Defaults when only one is given: page 1, pageSize 10 |

Order of execution: filters, search, sort, pagination.

- Success: **200**, a JSON array (empty if nothing matches or the page is past the last page).
- Errors: 400 (page or pageSize below 1).

## Idempotency behaviour

Applies to `createTask`, `createTaskFromText` and `breakDownTask`.

| Scenario | Behaviour |
|---|---|
| No key (null or blank) | Executes normally every time |
| New key | Executes, and the successful response is stored |
| Same key, same request | The stored response is returned; nothing is executed (no parser call, no new task) |
| Same key, different request (or different operation) | **422** `CONFLICT` |
| Failed request | The response is not stored, so a corrected retry with the same key works |

The check happens before the service (and so before any parser) is called.
