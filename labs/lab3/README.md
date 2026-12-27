# Lab 3: Write the instructions

**Session:** 3, Context Engineering · **Time:** 35 minutes · Three steps together, then [homework](HOMEWORK.md)

**This lab is an experiment.** You give Claude the same task twice, in the same words. The first time, Claude does not know your team. The second time, it has your team's decisions in writing. Then you look at what changed.

**Think of a new developer.** They are good, and on their first day they write a new endpoint. It works. In the review you say three times: "Ah, we do that differently here." You give them a page with the team's decisions, and they do the task again. This time it fits. In this lab, the new developer is Claude.

The team has made three decisions. You cannot see them in the code, so Claude cannot know them:

| # | Decision | Why |
|---|---|---|
| 1 | A new endpoint starts with `/api/v1/`. The old addresses stay. | so that we can bring out a second version later |
| 2 | A new endpoint never returns a bare list. It returns a record with the field `items`. | so that we can add a page number later |
| 3 | Every new test method has a `@DisplayName`: one plain sentence. | so that a test report reads like a list of rules |

| Step | In the experiment | You end with |
|---|---|---|
| [1](#1-before-the-task-without-instructions) | **Before**: Claude does the task and knows nothing about the team | `notes/lab3-before.diff` |
| [2](#2-write-down-what-the-team-decided) | **The change**: you write down the decisions | `CLAUDE.md` and a rule |
| [3](#3-after-the-same-task-again) | **After**: the same task again, and you compare | `notes/lab3-after.diff` and a small table |

## Before you start

**Terminal**

```
$ git switch main
$ git switch -c lab3
$ mkdir -p notes
```

There is no `CLAUDE.md` yet. **Do not commit until the end of the lab.**

## Steps

### 1. Before: the task, without instructions

> **Goal:** save what Claude writes when nobody told it the three decisions.

**Example.** The first day of the new developer. The code will work. It is just not how your team does it.

1. Start Claude, and give it this task. Use exactly these words: you need them again in step 3.

   **A prompt you can use**

   ```
   Add a GET endpoint top-customers that returns the n
   customers with the highest revenue on a given date,
   with a test.
   ```

2. When Claude is done, leave with `/exit` and save the result.

   **Terminal**

   ```
   $ java labs/lab3/SaveDiff.java before
   ```

> **You should see:** `Saved notes/lab3-before.diff`. This is your "before". The script also puts the code back as it was, so that the second try starts from the same place.

> **If not:** "There is nothing to save" means that Claude changed no file. Did it ask you something first? Answer, and let it finish.

### 2. Write down what the team decided

> **Goal:** Claude can read the three decisions: one in `CLAUDE.md`, two in a rule.

**Example.** The page you give the new developer. Not "this is a Java project": they can see that. But "every new test has a `@DisplayName`": they cannot see that.

There are two places for such a page:

| Place | Claude reads it | Put here |
|---|---|---|
| `CLAUDE.md` | in every session, from the start | what you **always** need: how to run the tests, what must never happen, decision 3 |
| a rule in `.claude/rules/` | only when it opens a file that matches | what you need **sometimes**: decisions 1 and 2, only for endpoints |

Why not everything in `CLAUDE.md`? It would be read every time, also when you only fix a typo. In a long file the important lines get lost.

#### 2a. CLAUDE.md

1. Start Claude and type:

   **Claude**

   ```
   /init
   ```

   Claude reads the project and writes a first `CLAUDE.md`.

2. It is too long. For every line there is one question: can Claude find this by reading the code? If yes, it can go.

   **A prompt you can use**

   ```
   Shorten CLAUDE.md to 10 to 30 lines. Delete everything
   that you can see in the code, and every general line
   such as "write clean code". Keep the commands for the
   tests. Add these team decisions:
   - Every new test method has a @DisplayName: one plain
     sentence.
   - Never change a file in
     orders-service/src/main/resources/db/migration/.
     Add a new one.
   - Never read data/private/.
   ```

3. Open `CLAUDE.md` in IntelliJ and read it.

> **You should see:** a file that fits on one screen, with a test command and decision 3.

#### 2b. A rule for endpoints

Create the file `.claude/rules/endpoints.md` in IntelliJ, with this text:

```
---
paths:
  - "orders-service/src/main/java/**/controller/**"
---
# New endpoints
- A new endpoint starts with /api/v1/. Existing addresses stay as they are.
- Never return a bare list. Return a record with the field `items`.
```

`paths` says **when**: Claude gets this text when it opens a controller. The lines below say **what**: decisions 1 and 2.

### 3. After: the same task again

> **Goal:** see what your two files changed.

**Example.** The new developer has read the page and does the same task again.

1. Leave Claude with `/exit` and start it again, so that it reads your new files. Give it the task from step 1, in the same words.

   **A prompt you can use**

   ```
   Add a GET endpoint top-customers that returns the n
   customers with the highest revenue on a given date,
   with a test.
   ```

2. Leave with `/exit` and save.

   **Terminal**

   ```
   $ java labs/lab3/SaveDiff.java after
   ```

3. Now compare. Two long files next to each other tell you little, so let Claude look for the three decisions. Start Claude again.

   **A prompt you can use**

   ```
   I gave you the same task twice: first without
   instructions, then with CLAUDE.md and our rule for
   endpoints. You find the results in
   notes/lab3-before.diff and notes/lab3-after.diff.
   Compare them in a table: Question, Before, After.
   1. What is the address of the new endpoint?
   2. Does it return a bare list, or a record with items?
   3. Do the new tests have a @DisplayName?
   At most one short line of code per cell. Below the table,
   say for each answer that changed which file it came from:
   CLAUDE.md or the rule. Change nothing.
   ```

> **You should see:** a small table like this one. The names in yours can differ.

| Question | Before | After |
|---|---|---|
| Address | `/api/reports/top-customers` | `/api/v1/reports/top-customers` |
| Returns | a bare list | a record with `items` |
| `@DisplayName` | no | yes, on every new test |

**What happened?** The prompt was the same, word for word. Only what Claude knew before it started was different. That is context engineering: you wrote the decisions down once, and nobody has to repeat them in a prompt.

> **If not:** a decision that is still missing is not clear enough in your file. Change that line, start Claude again, and repeat the task.

## Check

**Terminal**

```
$ java labs/Check.java 3
```

PASS means: both results are saved, `CLAUDE.md` is short and specific, the rule matches real files, and the second result follows the three decisions.

**Save your work**

```
$ git add -A
$ git commit -m "Lab 3"
```

## Homework

[HOMEWORK.md](HOMEWORK.md) has four short steps: watch the context fill up and empty it, see the moment a rule loads, keep notes that are only yours, and find a line that does nothing.
