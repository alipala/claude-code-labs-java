# Lab 5: A gate and two parallel changes

**Session:** 5, Agentic Workflows · **Time:** 35 minutes · Three steps together, then [homework](HOMEWORK.md)

**In this lab, Claude works while you are not watching.** So far you sat next to it and answered its questions. Now a program starts Claude, and later two Claudes work at the same time.

**Think of a parcel service.** At the door stands a person who looks at every parcel: may it go out, yes or no? Behind the door two colleagues pack at two separate tables, so that they do not mix up their things. At the end, both parcels go past the person at the door.

| Step | In the parcel service | In the lab |
|---|---|---|
| [1](#1-the-gate) | the person at the door | `Gate.java`: Claude judges a change, your program decides |
| [2](#2-two-changes-at-the-same-time) | two tables | two **worktrees**: two copies of the project, one Claude in each |
| [3](#3-merge-and-through-the-gate) | both parcels go to the door | merge both changes and send them through the gate |

## Before you start

**Terminal**

```
$ git switch main
$ git switch -c lab5
$ mkdir -p notes
```

## Steps

### 1. The gate

> **Goal:** a program asks Claude for a verdict, and stops a change that breaks a team rule.

**Example.** A pull request arrives at eleven in the evening. Nobody is there to read it. The build server can start Claude, but then something must decide what happens with the answer. That is your program, not Claude.

```
a change --> Gate.java --> claude -p (reads the team rules)
                 |<------- ALLOW or BLOCK, with reasons
                 |
                 |-- ALLOW ----------> exit code 0: go on
                 `-- anything else --> exit code 1: stop
```

`claude -p` runs Claude once, without the screen you know: a question in, an answer out. The program is almost finished. Three parts are open, and each one replaces something that you do when you sit next to Claude:

| Open part | It replaces |
|---|---|
| the form of the answer | you, understanding a long text |
| the tools | you, saying No to a change |
| the limit | you, pressing `Esc` when it takes too long |

1. Start Claude and let it fill in the three parts.

   **A prompt you can use**

   ```
   Fill in the three open parts in labs/lab5/Gate.java.
   SCHEMA: an object with "verdict", which is exactly ALLOW
   or BLOCK, and "reasons", a list of strings. Both are
   required, and nothing else is allowed.
   TOOLS: Read, Grep and Glob. A reviewer changes nothing.
   MAX_TURNS: 10.
   Remove the TODO comments, and change nothing else.
   Do not run the gate.
   ```

2. Leave Claude with `/exit`. Look at the command first, then run the gate on a prepared change, a new class that calculates shipping costs.

   **Terminal**

   ```
   $ java labs/lab5/Gate.java --dry-run
   $ java labs/lab5/Gate.java labs/lab5/sample.diff
   $ echo $?
   ```

   In the command you see your three parts, and one more flag at the end: `--strict-mcp-config` leaves out your connections to other systems, such as mail or tickets. A reviewer does not need them.

   `echo $?` shows the exit code of the last command. In PowerShell, type `echo $LASTEXITCODE`.

> **You should see:** `Verdict:  BLOCK` after about ten seconds, with a reason for each broken rule, and exit code 1. Open `labs/lab5/sample.diff` and find the two lines yourself.

> **If not:** with `Verdict:  none`, open the file behind `Saved:`. It holds the whole answer of Claude, also when something went wrong.

### 2. Two changes at the same time

> **Goal:** two Claudes build two endpoints at the same time and do not get in each other's way.

**Example.** Two colleagues never work in the same folder on the same laptop. Each has their own copy of the project and their own branch. A **worktree** gives every Claude the same: a second folder of the same repository, on its own branch.

This works because the two changes have nothing to do with each other: one is about reports, the other about customers.

1. Open two terminals in the project folder. In IntelliJ, press **+** in the terminal window.

   **Terminal 1**

   ```
   $ claude --worktree top-products
   ```

   **A prompt you can use**

   ```
   Add GET /api/reports/top-products?date=...&limit=...
   It returns the products with the highest revenue of that
   day, highest first, as a JSON list of objects with the
   fields product and revenue. Revenue is quantity times
   unit price.
   Follow docs/team-rules.md, with a unit test and an
   integration test. Run ./mvnw verify. When it passes,
   commit your change.
   ```

2. Do not wait. Go to the second terminal.

   **Terminal 2**

   ```
   $ claude --worktree customer-orders
   ```

   **A prompt you can use**

   ```
   Add GET /api/customers/{customerId}/orders.
   It returns the orders of one customer as a JSON list, the
   newest first, each in the same form as GET /api/orders/{id}.
   Put it in a new class, CustomerController.
   Follow docs/team-rules.md, with a unit test and an
   integration test. Run ./mvnw verify. When it passes,
   commit your change.
   ```

3. While they work, look at the two copies from a third terminal, in the project folder.

   **Terminal 3**

   ```
   $ git worktree list
   $ git status
   ```

> **You should see:** three folders with three branches, and nothing new in your own folder. After a few minutes both Claudes report that the tests pass and that they made a commit.

Leave both with `/exit`. If Claude asks about the worktree, **keep it**: you need the branch in step 3.

> **If not:** "you must trust this folder" means that you should start `claude` once without `--worktree` and answer yes.

### 3. Merge, and through the gate

> **Goal:** both changes are on your branch, and the gate has judged them.

**Example.** Both parcels are packed. Now they go past the person at the door, like every other parcel. It does not matter who packed them.

1. Merge both branches and run all tests.

   **Terminal**

   ```
   $ git merge --no-edit worktree-top-products
   $ git merge --no-edit worktree-customer-orders
   $ ./mvnw verify
   ```

2. Now the gate. Without a file name, it judges everything on your branch that is not on `main`.

   **Terminal**

   ```
   $ java labs/lab5/Gate.java
   $ echo $?
   ```

> **You should see:** a verdict on your own work. **BLOCK is a good result too**, if the reason is right. Read the reasons and decide: is the gate right?

> **If not:** with a merge conflict, start Claude and say: `Resolve the merge conflict. Keep both changes. Then run ./mvnw verify and commit.`

**What happened?** You were not needed while the work was done. You were needed before it, to choose two changes that do not touch each other, and after it, to judge the verdict. In between, a limit, a short list of tools and a clear yes or no did your job.

## Check

**Terminal**

```
$ java labs/Check.java 5
```

PASS means: the gate has a fixed form of answer, reading tools only and a limit; it has given a verdict at least once; both endpoints work, and all unit tests pass.

**Save your work**

```
$ git add -A
$ git commit -m "Lab 5"
```

## Homework

[HOMEWORK.md](HOMEWORK.md) has four short steps: Claude in a pipe, a helper that reads for you, a gate without an answer, and a security check.
