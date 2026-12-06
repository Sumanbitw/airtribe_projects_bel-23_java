# Task Manager (Core Java, Low-Level Design practice)

A console-only Task Management System: CRUD, validation, AI-assisted task creation, subtasks and breakdown,
idempotent creation, querying and events. Everything is in memory. No frameworks, no libraries, no HTTP.
`TaskApi` plays the role of the HTTP layer by returning `ApiResponse` objects (status code + JSON body).

## Java version

Java 17 or newer. The scripts compile with `--release 17`.

## Package structure

Source root is `Basics/src`; Java package prefix is `airtribe.projects.task_manager`.

```text
task_manager/
├── model/       Task (immutable, Builder), Priority, TaskRequest, ParsedTask
├── repository/  TaskRepository, InMemoryTaskRepository (Singleton), IdempotencyStore (Singleton), IdempotencyRecord
├── service/     TaskService, BreakdownStrategy (+ Llm / RuleBased), TaskQuery (Builder),
│                TaskFilter (+ Completed / Priority / Search), SortStrategy (+ Title / DueDate / Priority)
├── parser/      TaskParser, LlmTaskParser, RuleBasedTaskParser, ParserFactory, LlmClient, SimpleJson
├── event/       TaskEventListener, ConsoleLogListener, AuditTrailListener
├── exception/   ApiException, ValidationException, NotFoundException, ConflictException,
│                BadGatewayException, ServiceUnavailableException, FieldError
├── api/         TaskApi, ApiResponse, ErrorResponseFactory
├── app/         Main, TestRunner, FakeLlmClient, FaultyLlmClient
├── run.sh / run.bat
└── .gitignore
```

## Compile and run

Only relative paths are used, so you can zip this folder (leave out `out/`), unzip it on any machine with a JDK 17+
and run the same commands.

```bash
# macOS / Linux (from inside the task_manager folder)
sh run.sh          # compiles, then runs Main (demo of every step)
sh run.sh test     # compiles, then runs TestRunner

# Windows
run.bat
run.bat test
```

Or by hand:

```bash
mkdir -p out
find . -name "*.java" > out/sources.txt
javac --release 17 -d out @out/sources.txt
java -cp out airtribe.projects.task_manager.app.Main
java -cp out airtribe.projects.task_manager.app.TestRunner
```

## LLM_API_KEY and running without it

```bash
export LLM_API_KEY=your-key        # Windows: set LLM_API_KEY=your-key
```

`ParserFactory.create("LLM", client)` reads `System.getenv("LLM_API_KEY")`. If it is missing the factory throws
`ServiceUnavailableException` (503, standard error body).

You do not need a key for anything in this project:

- `ParserFactory.create("RULE", null)` gives the offline `RuleBasedTaskParser`.
- `LlmTaskParser` / `LlmBreakdownStrategy` can be given a `FakeLlmClient` (used by `Main` and `TestRunner`).

**Instructor-provided helpers were not available** (`LlmClient`, `SimpleJson`, `ApiResponse`, `ApiException`).
I wrote small compatible versions: `LlmClient` is `String complete(String prompt)`, `SimpleJson` reads one flat JSON
object and quotes strings. No HTTP client or provider integration was written, so with a key set there is still no real
model to call. To use the real one, drop in the instructor's `LlmClient` and pass it to `ParserFactory.create("LLM", client)`
and `new LlmBreakdownStrategy(client)`.

## TaskApi operations

| Operation | Parameters | Success |
|---|---|---|
| `createTask` | `TaskRequest request`, optional `String idempotencyKey` | 201 |
| `createTaskFromText` | `String text`, optional `String idempotencyKey` | 201 |
| `getTask` | `int id` | 200 |
| `listTasks` | none | 200 |
| `updateTask` | `int id`, `TaskRequest request` | 200 |
| `completeTask` | `int id` | 200 |
| `deleteTask` | `int id` (also deletes subtasks) | 200 |
| `createSubtask` | `int parentId`, `TaskRequest request` | 201 |
| `listSubtasks` | `int parentId` | 200 |
| `breakDownTask` | `int id`, optional `String idempotencyKey` | 201 |
| `queryTasks` | `TaskQuery query` | 200 |

Error statuses: 400 validation (including bad nesting and bad paging), 404 unknown id, 422 idempotency conflict,
502 bad AI output, 503 LLM not configured, 500 anything unexpected. Details are in `API_CONTRACT.md`.

### Example: create

```java
api.createTask(new TaskRequest("Buy milk", "Two litres", "false", "2026-12-25", "LOW"));
```
```json
{"status":201,"body":{"id":1,"title":"Buy milk","description":"Two litres","completed":false,"dueDate":"2026-12-25","priority":"LOW","parentId":null,"recurrence":null}}
```

### Example: AI task creation (rule-based)

```java
api.createTaskFromText("Remind me to pay rent on the 1st of every month.", "key-1");
```
```json
{"status":201,"body":{"id":1,"title":"Pay rent","description":"Remind me to pay rent on the 1st of every month.","completed":false,"dueDate":"2027-01-01","priority":null,"parentId":null,"recurrence":"MONTHLY"}}
```

### Example: breakdown

```java
api.createTask(new TaskRequest("Buy milk, eggs and bread", "Groceries", "false", null, null));
api.breakDownTask(1, "bd-1");
```
```json
{"status":201,"body":[{"id":2,"title":"Buy milk","description":"Part of: Buy milk, eggs and bread","completed":false,"dueDate":null,"priority":null,"parentId":1,"recurrence":null}, "... 'eggs' and 'bread' follow"]}
```

### Example: validation error

```java
api.createTask(new TaskRequest("", " ", "yes", null, null));
```
```json
{"status":400,"body":{"error":{"code":"VALIDATION_ERROR","message":"Validation failed","details":[{"field":"title","issue":"must not be empty"},{"field":"description","issue":"must not be blank"},{"field":"completed","issue":"must be \"true\" or \"false\""}]}}}
```

## Design patterns and where they are used

| Pattern | Where | Why |
|---|---|---|
| Builder | `Task`, `TaskQuery` | Many optional fields; readable construction; `Task` stays immutable |
| Singleton | `InMemoryTaskRepository`, `IdempotencyStore` | One shared in-memory store / one shared key registry |
| Factory | `ParserFactory`, `ErrorResponseFactory` | One place decides which parser to use / how an error looks |
| Strategy | `TaskParser`, `BreakdownStrategy`, `SortStrategy` | Swap behaviour without changing the caller |
| Observer | `TaskEventListener` (subject is `TaskService`) | The service notifies without knowing who listens |

### Plugging in another parser

```java
public class MyParser implements TaskParser {
    public ParsedTask parse(String text, String today) {
        return new ParsedTask("title", "description", null, null);
    }
}
TaskService service = new TaskService(InMemoryTaskRepository.getInstance(), new MyParser(), new RuleBasedBreakdownStrategy());
```

`TaskService` only knows the `TaskParser` interface, so nothing else changes. A new filter or sort works the same
way: add a class implementing `TaskFilter` / `SortStrategy`; `TaskService` is untouched.

## Prompts used

**Task creation (`LlmTaskParser`)**

```text
You turn a sentence into a task. Today's date is <today>.
Return ONLY a JSON object with these keys: title, description, dueDate (YYYY-MM-DD or null), recurrence (for example MONTHLY, or null).
Do not add any other text.
Sentence: <text>
```

**Breakdown (`LlmBreakdownStrategy`)**

```text
Break the following task into 3 to 5 small subtasks.
Reply with one subtask per line in exactly this format: title|description
No numbering, no bullets, no extra text.
Task title: <title>
Task description: <description>
```

Why they look like this:

- Today's date is included because the model cannot know what "tomorrow" or "the 1st" means otherwise.
- "ONLY JSON" and the fixed key names make the answer easy to read with `SimpleJson`.
- `null` is allowed for dueDate/recurrence so the model is not tempted to invent values.
- The breakdown uses `title|description` lines because plain `String` splitting is enough; no JSON schema is needed.
- Both prompts are short on purpose. The output is never trusted anyway: it is validated with the same rules as user
  input, and any problem becomes a 502 with nothing saved.

## What the first AI-written tests missed

The first version of `TestRunner` covered the checklist (74 checks, all passing), but a review found gaps. These
were added in the group "Edge cases added after review" (117 checks in total):

- No test that **failed operations send no events**, or that a **cascading delete sends DELETED for each child**.
- Idempotency: nothing for a **key reused across different operations**, a **blank key**, or a **failed AI call not being stored**
  (so the retry must call the model again).
- AI output: no **wrong field type** (`"title": 42`), JSON with **extra text around it**, **blank API key**, or an API key with no client.
- Breakdown: no **model exception**, **line without `|`**, **empty response**, or **unknown task id**.
- Queries: no **invalid page / pageSize**, **page without pageSize**, **huge page numbers**, **case-insensitive search**.
- Model: nothing proving **update creates a new Task**, **ids are not reused**, **subtask keeps parentId on update**.

## Step-by-step implementation order (study in this order)

1. **Setup**: packages, `Main`, `.gitignore`, `run.sh`.
2. **CRUD**: `Task` + Builder, `Priority`, `TaskRequest`, `TaskRepository`, `InMemoryTaskRepository`, `TaskService`, `TaskApi`, `ApiResponse`.
   A subtask is a `Task` with a `parentId`, so no `Subtask` class is needed.
3. **Validation**: `validate()` in `TaskService` collects every field error; exception hierarchy; `ErrorResponseFactory`.
4. **AI creation**: `ParsedTask`, `TaskParser`, `LlmTaskParser`, `RuleBasedTaskParser`, `ParserFactory`; parser output is validated and failures are 502.
5. **Subtasks**: `createSubtask`, `listSubtasks`, `breakDownTask`, `BreakdownStrategy`; validate all generated subtasks before saving any.
6. **Idempotency**: `IdempotencyStore`, fingerprint = operation + inputs; checked in `TaskApi` before the service runs.
7. **Queries**: `TaskQuery`, `TaskFilter`s, `SortStrategy`s, pagination; order is filter, search, sort, paginate.
8. **Events**: `TaskEventListener`, listeners list in `TaskService`, `ConsoleLogListener`, `AuditTrailListener`.
9. **Tests**: `TestRunner`, `FakeLlmClient`, `FaultyLlmClient`.
10. **Docs**: this file and `API_CONTRACT.md`.

## Small decisions where the assignment was silent

- `dueDate` is stored as a `String` (YYYY-MM-DD sorts correctly as text); `parentId` is `Integer` (null = top-level).
- `deleteTask` returns 200 with a message body, not 204.
- Rule-based `1st` means the 1st of next month; `every month` sets recurrence `MONTHLY`. Recurrence is only stored, never executed.
- `ParserFactory` is called at wiring time, so the missing-key 503 is produced there (see `Main` and `TestRunner`) and converted with `ErrorResponseFactory`.
- Idempotency is applied in `TaskApi` (the layer that returns responses). Keys that are `null` or blank mean "no key".
- `page` and `pageSize` must be at least 1 (else 400). If only one is given, page defaults to 1 and pageSize to 10.
- The repository and idempotency store are Singletons, so `Main` and `TestRunner` call `clear()` to start from a clean state.
