# Lab 3 homework: Write the instructions

**Time:** about 25 minutes, in your own time · Do the [three steps of the lab](README.md) first

Stay on your `lab3` branch, and commit the lab before you start.

| Step | From the slides |
|---|---|
| [1](#1-fill-the-context-and-empty-it) | Your Context Toolkit; Anti-Patterns: the kitchen sink session |
| [2](#2-see-the-moment-a-rule-loads) | Progressive Disclosure; When Rules Load |
| [3](#3-notes-that-are-only-yours) | CLAUDE.md Hierarchy |
| [4](#4-find-a-line-that-does-nothing) | What Belongs in CLAUDE.md; Size: Lean Beats Large |

### 1. Fill the context, and empty it

> **Goal:** see that everything you ask stays in the context, until you clear it.

**Example.** Your desk after a day with five small jobs. The papers of the first job are still there, and you search between them for the last one.

1. Start Claude and ask three things that have nothing to do with each other:

   ```
   What does CorrelationIdFilter do?
   ```

   ```
   Summarise docs/team-rules.md in three bullet points.
   ```

   ```
   Which test class has the most tests? Count them all.
   ```

2. Type `/context`, and write the number of used tokens into `notes/lab3.md`. Then type `/clear` and `/context` again, and write the second number:

   ```
   tokens_kitchen_sink: <the first number>
   tokens_after_clear: <the second number>
   ```

> **You should see:** the second number is smaller. It is not zero: Claude Code's own instructions and your `CLAUDE.md` are always there.

**From now on:** `/clear` between two jobs that have nothing to do with each other.

### 2. See the moment a rule loads

> **Goal:** watch your rule for endpoints arrive when it is needed, and not before.

**Example.** A manual that opens itself at the right page.

1. Start Claude again and ask:

   ```
   Which rules about endpoints do you have, and from which
   file? Do not open any file.
   ```

2. Then ask:

   ```
   Read ReportController.java. Which rules about endpoints
   do you have now, and from which file?
   ```

> **You should see:** the first answer does not know `endpoints.md`. The second one names it: opening a controller loaded the rule.

### 3. Notes that are only yours

> **Goal:** instructions for Claude that nobody else on the team gets.

**Example.** You want short answers. Your colleague wants long ones. That does not belong in the team's file.

1. Create `CLAUDE.local.md` in the top folder, with one or two lines, for example:

   ```
   Answer in at most five sentences, unless I ask for more.
   ```

2. Start Claude again and type `/memory`.
3. Look at what git sees: `! git status`.

> **You should see:** both files in the list of `/memory`. Git does not show `CLAUDE.local.md`, because `.gitignore` names it.

| File | Who gets it |
|---|---|
| `CLAUDE.md` | the team, in this project |
| `CLAUDE.local.md` | only you, in this project |
| `~/.claude/CLAUDE.md` | only you, in every project |

### 4. Find a line that does nothing

> **Goal:** a `CLAUDE.md` in which every line earns its place.

**Example.** A rule nobody would break anyway is only noise between the rules that matter.

**A prompt you can use**

```
Read CLAUDE.md line by line. For each line, tell me: would
you do anything differently without it? Answer as a table.
Change nothing.
```

Delete a line that gets a "no", if you agree.

> **You should see:** a few candidates. Claude can be wrong about this: you decide.

## Check

**Terminal**

```
$ java labs/Check.java 3 homework
```

PASS means: `/clear` made the context smaller, and your private notes exist and stay out of git.

Delete the private notes when you are done, or they follow you into the next lab: `rm CLAUDE.local.md`.
