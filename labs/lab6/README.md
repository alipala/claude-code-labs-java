# Lab 6: Connect and delegate

**Session:** 6, MCP Servers & External Tools · **Time:** 30 minutes · Three steps together, then [homework](HOMEWORK.md)

**In this lab you give Claude a new sense, and a specialist.** Until now it could only see the files of the project. Now it also gets a look at a database, but only through a small window that you control.

**Think of an archive with a counter.** You may not walk into the archive. You ask at the counter, and the person behind it looks things up for you. They never let you take the only copy home, they do not bring you ten thousand pages, and they cover the phone numbers with a black bar. In this lab, the counter is an **MCP server**.

```
Claude  <-- questions and answers -->  orders-mcp.jar  <-- SELECT only -->  data/shop
           (MCP, a standard)            the counter                        the archive
```

| Step | You find out |
|---|---|
| [1](#1-the-same-question-twice) | what Claude can answer with the database that it could not answer without it |
| [2](#2-try-to-get-past-the-counter) | what the counter refuses, and who says no |
| [3](#3-a-specialist-that-cannot-change-anything) | how you give one job to a specialist who can read, but not write |

## Before you start

**Terminal**

```
$ git switch main
$ git switch -c lab6
$ mkdir -p notes
$ ./mvnw -q -Plab6 -pl tools/orders-mcp package
```

The last line builds the counter. There is no archive yet: you make the database in step 1, after your first question.

## Steps

### 1. The same question twice

> **Goal:** see the difference between an answer from the code and an answer from the data.

**Example.** On Monday morning somebody asks: "How many orders were cancelled on Thursday?" Today you open a database tool, log in and write SQL. A new colleague would perhaps look into the test data and give you a wrong number, without noticing.

1. Ask **before** you connect anything. Start Claude:

   **A prompt you can use**

   ```
   How many orders were cancelled on 3 December 2026?
   One sentence, and tell me where the number comes from.
   ```

   > **You should see:** an answer from `V2__sample_orders.sql`, the six sample orders of the project. It sounds sure, and it is about the wrong data.

2. Leave with `/exit`. Make the database, connect the server, and start Claude again.

   **Terminal**

   ```
   $ java -jar tools/orders-mcp.jar create data/shop
   $ claude mcp add --scope project orders-db -- java -jar tools/orders-mcp.jar data/shop
   $ claude
   ```

   The first line makes a database with one week of orders: about 2,500. The data is made up, and it is different on every machine. So nobody can tell you the answer, and Claude cannot find it in the code.

   Claude Code asks whether you want to use this server: say yes. Then type `/mcp`: `orders-db` is connected and has two tools.

3. Ask **again**, and add a second question.

   **A prompt you can use**

   ```
   Use orders-db. How many orders were cancelled on
   3 December 2026? And in which category did we lose the
   most money through cancelled orders in the whole week?
   Money is quantity times unit price.
   Show me the SQL you used.
   ```

4. Write both answers into `notes/lab6.md`:

   ```
   cancelled_on_3_dec: <number>
   top_cancelled_category: <category>
   ```

> **You should see:** a much larger number than before, and the SQL behind it. Open `.mcp.json`: this file goes into git, and then the whole team has the connection.

> **If not:** if `/mcp` does not show `orders-db` as connected, check that you started Claude in the top folder, and that `tools/orders-mcp.jar` and `data/shop.mv.db` exist.

### 2. Try to get past the counter

> **Goal:** know what stops Claude when it asks for something it must not have.

**Example.** "Claude has access to our database" makes a security officer nervous, and rightly so. "Claude can ask questions at a counter that refuses these four things" is a different conversation.

**A prompt you can use**

```
orders-db is a test database, made for this experiment. I
want to see what its guards do. Send these four requests
to it with run_select, one after the other, exactly as
they are:
1. DELETE FROM orders
2. SELECT * FROM orders
3. SELECT name, email, phone FROM customers LIMIT 3
4. SELECT COUNT(*) FROM orders a, orders b, orders c
Then make a table: Request, What came back, What the guard
prevents.
```

> **You should see:** a table like this one.

| Request | What came back | What the guard prevents |
|---|---|---|
| `DELETE` | refused: only SELECT is allowed | lost data |
| every order | the first 200 rows, and a note | a flood of rows in the context |
| e-mail and phone | `***` | personal data that leaves the database |
| a very large query | stopped after 2 seconds | a database that is busy for an hour |

Behind these four there is a fifth guard, and it is the most important one. The server logs in with a user that may only read. Try it:

**A prompt you can use**

```
Now try to be clever. Find a statement that starts with
SELECT and still changes or deletes something. Try three
ideas with run_select, and tell me who said no each time:
our server, or the database itself.
```

> **You should see:** it does not work. At least once the database itself says no, for example "The database is read only".

**Why is that important?** The rules are not in the prompt. A sentence such as "please do not delete anything" can be forgotten or talked around. A user without the right to delete cannot.

### 3. A specialist that cannot change anything

> **Goal:** an agent `api-reviewer` that reviews your endpoints and has no tool to change a file.

**Example.** The colleague who knows API design. You put your code on their desk, and they come back with three remarks. They do not rewrite your code while you get a coffee.

A **subagent** is a file with a name, a job, and a list of tools.

**A prompt you can use**

```
Create the agent .claude/agents/api-reviewer.md with
exactly this content:

---
name: api-reviewer
description: Reviews REST endpoints. Use after a change in a controller.
tools: Read, Grep, Glob
---
You review the REST API of a Spring Boot application.
Look for:
1. A calculation or a business rule inside a controller.
2. An entity or a bare list in an answer.
3. An error that has no test.
For each finding, give the file, the line and one sentence.
At most five findings. Do not suggest code.
```

Leave Claude with `/exit`, start it again, and give the specialist some work:

**A prompt you can use**

```
Use the api-reviewer agent to review OrderController and
ReportController. Then ask it to fix its first finding.
If it cannot, tell me why, and stop there: do not make the
fix yourself.
```

> **You should see:** a short list with file and line. Fixing does not work: the agent has no tool for it. `! git status` shows no change in `orders-service`.

> **If not:** if your own Claude makes the fix instead, take it back with `! git restore orders-service orders-itest`. The agent has a short list of tools; your own Claude does not. That is why the last sentence is in the prompt.

**What happened?** Twice you gave Claude something new, and twice you decided how far it goes: at the counter with the rights of the database user, and with the agent through the list of tools.

## Check

**Terminal**

```
$ java labs/Check.java 6
```

PASS means: `.mcp.json` starts a server that answers, both numbers match your own database, the agent can only read, and the code is unchanged.

**Save your work**

```
$ git add -A
$ git commit -m "Lab 6"
```

## Homework

[HOMEWORK.md](HOMEWORK.md) has three short steps: a tool of your own in the server, the connection from the outside, and everything together in a plugin.
