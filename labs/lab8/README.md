# Lab 8: A feature, specified

**Session:** 8, SDD with GitHub Spec Kit · **Time:** 40 minutes · Three steps together, then [homework](HOMEWORK.md)

**In this lab you write no code.** Claude writes three documents about a new feature, and you find what is wrong with them. They will look professional. That is exactly why somebody has to read them.

**Think of a building permit.** Before anybody builds, there is a file: what do you want, how will it be built, who does what and when. Each paper is based on the one before it. If the first paper says "two floors" and nobody notices, you get two floors.

In Lab 7 you did this with your own prompts. **Spec Kit** gives you the same way of working as a fixed set of steps, so that everybody on a team does it in the same way.

| Step | The paper | Your job |
|---|---|---|
| [1](#1-what-do-we-want) | `spec.md`: what and why | find what was guessed |
| [2](#2-how-will-we-build-it) | `plan.md`: how | compare it with the real code |
| [3](#3-who-does-what) | `tasks.md`: the steps, in order | check what may be done at the same time |

**The feature:**

> A weekly sales summary per category, with the change against the week before.

## Before you start

This lab needs one tool that is not written in Java: [uv](https://docs.astral.sh/uv/getting-started/installation/), which installs Spec Kit.

**Terminal**

```
$ uv tool install specify-cli
$ git switch main
$ git switch -c lab8
$ mkdir -p notes
$ specify init --here --force --integration claude
$ git status
```

On Windows without PowerShell 7, add `--script py` to the `specify init` line.

`git status` shows what came in: a folder `.specify/`, and new skills in `.claude/skills/`. Save that first, so that you can see your own work afterwards:

```
$ git add -A
$ git commit -m "Add Spec Kit"
```

## Steps

### 1. What do we want?

> **Goal:** a spec in which every guess is marked as a guess.

**Example.** "A weekly summary, please." Does a week start on Monday or on Sunday? Do cancelled orders count? If you do not say it, somebody will decide it for you. Claude too.

1. Before you start Claude: what will be missing in the spec? Write down two things in `notes/lab8.md`:

   ```
   prediction_1: <something the feature text does not say>
   prediction_2: <another one>
   ```

2. Start Claude. The text after the command is all it gets.

   **Claude**

   ```
   /speckit-specify A weekly sales summary per category, with the change against the week before.
   ```

3. Open `spec.md` in the new folder under `specs/`. Look for the part about assumptions. Those are the guesses.

4. Now let Claude ask you.

   **Claude**

   ```
   /speckit-clarify
   ```

   Answer the questions. When you do not know the answer, write the word **guess** next to it, for example `Monday (guess)`.

> **You should see:** your answers in `spec.md`. Was one of your predictions among the questions?

> **If not:** if the commands are unknown, leave Claude with `/exit` and start it again in the top folder.

**Why mark a guess?** In three weeks, a guess looks exactly like a decision.

### 2. How will we build it?

> **Goal:** you know where the plan and the real project do not fit together.

**Example.** The architect draws a door. You walk through the house and see: there is a pipe in that wall. The drawing is fine. The house is different.

1. Let Claude write the plan.

   **Claude**

   ```
   /speckit-plan
   ```

2. Read `plan.md` yourself for three minutes. Then let a fresh Claude check it: type `/clear` first, so that it does not defend its own work.

   **A prompt you can use**

   ```
   Read the newest plan.md under specs/, and the other files
   next to it. Compare them with the real code, with
   docs/business-rules.md and with docs/team-rules.md.
   Make a table with at most six rows: What the plan says,
   What is really there, Does it fit?
   Look at class names, paths, the database, the form of the
   answer, and which orders count.
   Change nothing.
   ```

3. Open two of the files from the table and check them yourself. Write what you found into `notes/lab8.md`, two lines or more:

   ```
   difference: <what the plan says> / <what is really there>
   difference: <the next one>
   ```

> **You should see:** a table. If everything fits, look for what the plan decided **without telling you**: that is a difference between the paper and what you asked for.

**One thing to look for:** the summary is about the same sales as the daily report. Does the plan use `ReportService`? And does `ReportService` do what `docs/business-rules.md` says about cancelled orders? A plan that builds on a bug makes the bug weekly.

### 3. Who does what?

> **Goal:** you know whether the tasks that are marked as parallel can really be done at the same time.

**Example.** Two painters can work at the same time in two rooms. In one room they stand in each other's way, whatever the schedule says.

1. Let Claude write the tasks.

   **Claude**

   ```
   /speckit-tasks
   ```

2. A task with `[P]` may run at the same time as others. Check that.

   **A prompt you can use**

   ```
   Read the newest tasks.md under specs/. List the tasks
   that are marked [P] in groups that could run at the same
   time, with the files each task changes. Do two tasks in
   the same group change the same file? Answer as a table.
   Change nothing.
   ```

3. Write one line into `notes/lab8.md`:

   ```
   parallel: <two tasks that are safe together, or two that are not>
   ```

> **You should see:** groups of tasks with their files. You have seen this in Lab 5: the two worktrees worked because they did not touch the same files.

**Stop here.** Do not build the feature. That is the last step of the homework.

**What happened?** You have three papers, and you know what is wrong with them. Correcting a line in a plan takes a minute. The same mistake in finished code takes an afternoon.

## Check

**Terminal**

```
$ java labs/Check.java 8
```

PASS means: the three documents exist, your notes have two predictions, two differences and the line about parallel tasks, and no application code has changed.

**Save your work**

```
$ git add -A
$ git commit -m "Lab 8"
```

## Homework

[HOMEWORK.md](HOMEWORK.md) has three steps: principles for every feature, a check of the papers against each other, and at last the code.
