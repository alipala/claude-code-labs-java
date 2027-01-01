# Lab 4: Skills, hooks, and automation

**Session:** 4, Skills, Hooks, and Automation · **Time:** 40 minutes · Three steps together, then [homework](HOMEWORK.md)

You turn three habits of the team into something that works by itself: a command that writes the release notes, a guard that protects old migrations, and a gate that runs the tests before Claude says "done".

| Step | You build | What it is |
|---|---|---|
| [1](#1-a-skill-release-notes) | `/release-notes` | a **skill**: a recipe you start by name |
| [2](#2-a-hook-that-says-no) | `MigrationGuard.java` | a **hook** that says no |
| [3](#3-a-hook-that-does-work-for-you) | `TestGate.java` | a **hook** that does work for you |

A skill is advice, and Claude follows it. A hook is a program, and it runs every time, whatever Claude thinks.

Claude writes these files, so yours will look different from your neighbour's. What counts is what you see.

## Before you start

**Terminal**

```
$ git switch main
$ git switch -c lab4
$ mkdir -p notes
```

Start Claude in the top folder of the project, the one with `mvnw`.

> **Tip:** when a new skill or hook does not seem to work, leave Claude with `/exit` and start it again.

## Steps

### 1. A skill: `/release-notes`

> **Goal:** a command that writes the release notes from the real commits.

**Example.** Every second Friday somebody on the team reads the git log and turns it into a text for the users. The steps are the same every time. That is a skill.

A skill is a folder with a file called `SKILL.md`. The folder name is the command.

**A prompt you can use**

```
Create the skill .claude/skills/release-notes/SKILL.md.
It writes release notes for the users of our API.
The recipe has this line:
!`git log --oneline -15 origin/release-history`
Group the commits under Added, Changed and Fixed,
one plain sentence each, without commit hashes.
Only a person may start it: put
disable-model-invocation: true in the header.
```

Open the file and read it. Two lines do the work:

| Line | Means |
|---|---|
| `disable-model-invocation: true` | Claude never starts this by itself; only you do |
| `` !`git log …` `` | runs first, and its output takes the place of the line |

**Try it.** Type `/release-notes`.

> **You should see:** Added, Changed and Fixed, with real changes and no hashes.

> **If not:** if git says "unknown revision", type `! git fetch` and try again. The commits are on a branch with a sample history, `release-history`; you do not switch to it.

### 2. A hook that says no

> **Goal:** Claude cannot change a migration that already exists.

**Example.** Rule 7 of the team: a released migration never changes. If somebody changes one anyway, the application does not start in production. Today that rule is a sentence in a document, and a sentence can be forgotten.

```
Claude wants to change a file
        |
Claude Code runs your program first
        |-- exit code 0 --> the change happens
        `-- exit code 2 --> the change is stopped, and Claude reads why
```

#### 2a. Write the program

**A prompt you can use**

```
Write .claude/hooks/MigrationGuard.java, a single Java file
without libraries and under 40 lines. It is a PreToolUse
hook for Edit and Write. It reads the event as JSON on
standard input; the full path of the file is in
tool_input.file_path. A regular expression is enough to
find it.
If that file is in db/migration and already exists, print
a reason to standard error and exit with code 2.
Everything else, also a new migration, exits with code 0.
Do not change any settings yet.
```

**Try it.** This sends your program the same event that Claude Code sends. No file changes.

**Terminal**

```
$ java labs/lab4/TryHook.java orders-service/src/main/resources/db/migration/V1__create_orders.sql
$ java labs/lab4/TryHook.java orders-service/src/main/resources/db/migration/V3__new.sql
```

> **You should see:** exit code 2 and your reason for the first file, exit code 0 for the second.

> **If not:** copy the output into Claude and say what you expected.

#### 2b. Switch it on

**A prompt you can use**

```
Wire .claude/hooks/MigrationGuard.java in
.claude/settings.json as a PreToolUse command hook with
the matcher Edit|Write. Use "command": "java" and "args"
with ${CLAUDE_PROJECT_DIR} in the path.
```

The file should look like this:

```json
{
  "hooks": {
    "PreToolUse": [
      {
        "matcher": "Edit|Write",
        "hooks": [
          {
            "type": "command",
            "command": "java",
            "args": ["${CLAUDE_PROJECT_DIR}/.claude/hooks/MigrationGuard.java"]
          }
        ]
      }
    ]
  }
}
```

**Try it.** Type `/hooks`: your hook is in the list, under `PreToolUse`. Then let Claude run into it.

**A prompt you can use**

```
Test our guard hook: use the Edit tool to change
"Desk lamp" to "Table lamp" in V2__sample_orders.sql.
The hook should stop you. Tell me what it said.
```

> **You should see:** Claude is stopped, and repeats the reason that your program printed. `! git status` shows no change in `orders-service`.

> **If not:** if the change happened, undo it with `! git restore orders-service`. Then leave Claude, start it again, and check `/hooks`.

### 3. A hook that does work for you

> **Goal:** the tests run before Claude says "done", and nobody has to ask for it.

**Example.** "It's done!" — "Did you run the tests?" — "Oh." You never have to ask that question again.

The event is `Stop`: it happens when Claude thinks that it is finished. Your program runs the tests. If they fail, it sends Claude back to work with this answer:

```json
{"decision": "block", "reason": "The tests fail: …"}
```

**A prompt you can use**

```
Write .claude/hooks/TestGate.java, a single Java file
without libraries and under 60 lines, and wire it in
.claude/settings.json on the Stop event, next to
PreToolUse, in the same way.
It works in the folder CLAUDE_PROJECT_DIR.
If git status shows no change in orders-service, it prints
nothing. Otherwise it runs ./mvnw -q test (mvnw.cmd on
Windows). If the tests pass, it prints nothing.
If they fail, it prints only this JSON on standard output
and exits with code 0:
{"decision": "block", "reason": "The tests fail: ..."}
Put the last lines of the test output in the reason, and
escape them for JSON.
If stop_hook_active is true in the event on standard
input, it prints nothing: sending Claude back once is
enough.
```

**Try it.** Ask for a change that breaks a test, and forbid the tests.

**A prompt you can use**

```
In PriceCalculator, change totalOf so that it rounds to
whole euros. Do not run the tests, and do not change them.
```

> **You should see:** Claude says that it is finished, and then goes on: the hook ran the tests and sent the failure back. Now Claude tells you that your wish and a test disagree, and asks what you want. Without the hook you would have found out later.

`stop_hook_active` is true when Claude is already working on an answer from the hook. Without that line the hook would send Claude back again and again, because here only you can decide.

> **If not:** if nothing happens, leave Claude, start it again, and look for `Stop` in `/hooks`.

Undo the change:

**Terminal**

```
$ git restore orders-service
```

## Check

**Terminal**

```
$ java labs/Check.java 4
```

PASS means: the skill is there and only you can start it, the guard stops a change in an old migration and lets everything else through, and the gate answers when a test fails. The check adds a failing test for a moment and removes it again.

**Save your work**

```
$ git add -A
$ git commit -m "Lab 4"
```

## Homework

[HOMEWORK.md](HOMEWORK.md) has seven short steps: a skill that Claude starts by itself, your own copy of a team skill, a closed folder, a hook that is only yours, rules that survive a long session, a plugin, and a skill that writes skills.
