# Claude Code labs for Java engineers

The hands-on part of a two-day Claude Code seminar: one lab per session, done on your own machine. Every lab ends with a check that tells you whether you are done.

All labs work on the same small project, an **orders API**: a Spring Boot application that places, finds and cancels orders, and reports the sales of a day. It uses an in-memory database, so there is nothing to install next to Java: no Docker, no database server. It is small, but it is laid out like a larger back end, with the layers you know from work. It has a few bugs on purpose. Finding them is part of the work.

## Setup

You need Java 17 or newer, Git, IntelliJ IDEA, and [Claude Code](https://code.claude.com/docs/en/setup) with a paid Claude plan or a Console account. Do [Lab 0](labs/lab0/README.md) before the course: the first build downloads the libraries.

```
$ git clone https://github.com/alipala/claude-code-labs-java.git
$ cd claude-code-labs-java
$ java labs/Check.java 0
```

## The labs

| Lab | Session | Title | Together | Homework |
|---|---|---|---|---|
| [0](labs/lab0/README.md) | Before the course | Setup | 15 min | |
| [1](labs/lab1/README.md) | Fundamentals | First conversations | 25 min | [4 steps](labs/lab1/HOMEWORK.md) |
| [2](labs/lab2/README.md) | Prompt Engineering | Bug hunt | 30 min | [4 steps](labs/lab2/HOMEWORK.md) |
| [3](labs/lab3/README.md) | Context Engineering | Write the instructions | 35 min | [4 steps](labs/lab3/HOMEWORK.md) |
| [4](labs/lab4/README.md) | Skills, Hooks, and Automation | Skills, hooks, and automation | 40 min | [6 steps](labs/lab4/HOMEWORK.md) |
| [5](labs/lab5/README.md) | Agentic Workflows | A gate and two parallel changes | 35 min | [4 steps](labs/lab5/HOMEWORK.md) |
| [6](labs/lab6/README.md) | MCP Servers & External Tools | Connect and delegate | 30 min | [3 steps](labs/lab6/HOMEWORK.md) |
| [7](labs/lab7/README.md) | Development Workflows | One feature, end to end | 40 min | [3 steps](labs/lab7/HOMEWORK.md) |
| [8](labs/lab8/README.md) | SDD with GitHub Spec Kit | A feature, specified | 40 min | [3 steps](labs/lab8/HOMEWORK.md) |


## How a lab works

Each lab has two files:

- **`README.md`**: at most three steps. We do them together in the session.
- **`HOMEWORK.md`**: the rest of what the slides showed. You do it afterwards, in your own time.

Every step looks the same:

| Part | What it is |
|---|---|
| **Goal** | one sentence: what is true when the step is done |
| **Example** | the same thing in everyday work |
| **A prompt you can use** | paste it, or write your own |
| **You should see** | how you know that it worked |
| **If not** | what to try |

Every lab starts from a clean `main`, on its own branch:

```
$ git switch main
$ git switch -c lab1
  ... do the steps ...
$ java labs/Check.java 1              PASS, or a list of what is still open
$ java labs/Check.java 1 homework     the same for the homework
```

- **Where to type.** A block marked **Terminal** is typed in a terminal, without the `$`. A block marked **Claude** is typed into Claude Code.
- **Notes.** Your answers go into `notes/labN.md`, one `key: value` per line. Git ignores the `notes/` folder.
- **Nothing is pushed.** Your work stays on your machine.
- **Something broke.** Commit or throw away your changes, `git switch main`, and start a new branch.

## Where things are

```
orders-service/            the application
  STRUCTURE.md             the map of the code: read this one first
  src/main/java/           controller, service, rule, integration, repository, domain, core, config
  src/main/resources/      settings per environment, discount rules, database migrations (Flyway)
  src/test/                the unit tests: *Test.java
orders-itest/              the integration tests: *It.java
docs/business-rules.md     what the shop agreed on
docs/team-rules.md         the team's rules for code changes
docs/openapi.yaml          the API for its consumers (OpenAPI); IntelliJ shows it as a Swagger page
data/private/              made-up customer data; the application never reads it
tools/orders-mcp/          a small MCP server for Lab 6; it is built only with -Plab6
labs/                      Check.java, and one folder per lab
notes/                     your answers (you create it; git ignores it)
```

Run the project:

```
$ ./mvnw test                     the unit tests
$ ./mvnw verify                   the unit tests and the integration tests
$ ./mvnw -Plab2 test              the unit tests and the tests of Lab 2
$ ./mvnw -Plab6 -pl tools/orders-mcp package    builds the server of Lab 6
$ ./mvnw spring-boot:run          starts the API; stop it with Ctrl+C
$ curl localhost:8080/api/orders/1
```

To place an order, the application asks a stock service. On your machine a stub answers in its place, because `./mvnw spring-boot:run` uses the profile `local`. If you start `OrdersApplication` with the green arrow in IntelliJ, set **Active profiles** to `local` in the run configuration.

On Windows, type `mvnw.cmd` instead of `./mvnw`, or work in WSL or Git Bash.

| Request | Does |
|---|---|
| `POST /api/orders` | places an order |
| `GET /api/orders/{id}` | returns one order |
| `GET /api/orders?date=2026-12-01` | lists the orders of a day |
| `POST /api/orders/{id}/cancel` | cancels an order |
| `GET /api/reports/daily-sales?date=2026-12-01` | the sales of a day, per category |

Not affiliated with Anthropic. If a lab text disagrees with the official documentation at https://code.claude.com/docs, the documentation is right.
