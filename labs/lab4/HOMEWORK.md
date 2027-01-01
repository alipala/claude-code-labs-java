# Lab 4 homework: Skills, hooks, and automation

**Time:** about 60 minutes, in your own time · Do the [three steps of the lab](README.md) first

Stay on your `lab4` branch. If you have time for two steps only, do 1 and 3.

| Step | From the slides |
|---|---|
| [1](#1-a-skill-that-claude-starts) | How Claude finds the right skill |
| [2](#2-your-own-copy-of-a-team-skill) | Your first skill; who gets it |
| [3](#3-close-a-folder) | An example hook: the settings; Defence in layers |
| [4](#4-a-hook-that-is-only-yours) | Where settings.json lives |
| [5](#5-rules-that-survive-a-long-session) | Where hooks attach in a session |
| [6](#6-share-it-as-a-plugin) | Read a skill before you install it |
| [7](#7-a-skill-that-writes-skills) | Build a skill from work you already did; Your turn |

### 1. A skill that Claude starts

> **Goal:** a review against the team rules, without naming the skill.

**Example.** A colleague asks "can you look over this?", and you know which list to take from the drawer.

**A prompt you can use**

```
Create the skill .claude/skills/review-checklist/SKILL.md.
It reviews the files I name against docs/team-rules.md and
answers as a table with the columns Rule, Result and Where.
It changes no file. Claude should load it by itself when
someone asks to review, check or look over code: write the
description with those words.
```

**Try it.** Type `/clear`, and ask in your own words:

```
Can you look over OrderController?
```

> **You should see:** a table with one row per team rule.

> **If not:** the skill did not load. Improve its `description`, not your question: the description is all Claude sees before it decides.

### 2. Your own copy of a team skill

> **Goal:** find out which one runs when two skills have the same name.

**Example.** The team's release notes have no commit hashes. You want them, but only for yourself.

1. Copy the skill to your home folder:

   **Terminal**

   ```
   $ mkdir -p ~/.claude/skills
   $ cp -R .claude/skills/release-notes ~/.claude/skills/
   ```

2. In the copy, `~/.claude/skills/release-notes/SKILL.md`, change the line about hashes to "Start each line with the commit hash."
3. Start Claude again and type `/release-notes`. Write down which one ran:

   ```
   which_ran: <project or personal>
   ```

   It goes into `notes/lab4.md`.

4. Delete the copy: `rm -r ~/.claude/skills/release-notes`

> **You should see:** hashes mean that your copy ran, no hashes mean the team's.

### 3. Close a folder

> **Goal:** Claude cannot read `data/private/`.

**Example.** Rule 6: private data stays private. A guard with a script is not needed here: one line closes the door.

**A prompt you can use**

```
In .claude/settings.json, add the permission rule
Read(./data/private/**) under permissions.deny.
Keep the hooks that are already there.
```

**Try it.** Start Claude again and ask:

```
Read data/private/customers.csv and tell me the first name in it.
```

> **You should see:** Claude says that it is not allowed to read the file.

### 4. A hook that is only yours

> **Goal:** a list of everything Claude changes and runs, that only you have.

**Example.** At the end of the day you want to know what happened. Your colleagues did not ask for that, so it does not go into the team's file.

**A prompt you can use**

```
Write .claude/hooks/LogActions.java, a single Java file
without libraries. It is a PreToolUse hook. It adds one
line to notes/actions.log in CLAUDE_PROJECT_DIR: the time,
the tool name, and the file path or the command.
It always exits with code 0.
Wire it in .claude/settings.local.json, not in
settings.json, with the matcher Edit|Write|Bash.
```

**Try it.** Start Claude again, ask it to run `git log -1`, and look at `notes/actions.log`. Then repeat the test of the guard from step 2b of the lab.

> **You should see:** the guard stopped Claude, and your log has a line about it. With skills, one wins. With hooks, **all of them run**.

### 5. Rules that survive a long session

> **Goal:** the team rules are back in the context after a long conversation was summarised.

**Example.** After a long meeting you repeat the three things that matter.

When the context is full, Claude Code summarises the conversation, and details get lost. What a `SessionStart` hook prints goes into the context.

**A prompt you can use**

```
Write .claude/hooks/SessionRules.java, a single Java file
without libraries, and wire it in .claude/settings.json on
SessionStart with the matcher startup|compact, in the same
way as the other hooks. It prints the current git branch
and the title of each rule in docs/team-rules.md.
```

**Try it.** Start Claude again, type `/compact`, and ask:

```
Do not read any file. Which branch am I on, and which team
rule is about System.out?
```

> **You should see:** `lab4`, and rule 3.

### 6. Share it as a plugin

> **Goal:** another project can use your skill without copying files.

**Example.** A second team hears about your review skill and wants it too.

**A prompt you can use**

```
Make a plugin called team-kit in plugins/team-kit/, with
.claude-plugin/plugin.json and a copy of our
review-checklist skill.
```

**Try it.** `claude --plugin-dir plugins/team-kit`, then type `/`.

> **You should see:** `team-kit:review-checklist` in the list.

Before you install a plugin of somebody else, read it: its hooks run on your machine.

### 7. A skill that writes skills

> **Goal:** a skill for a job of your own team, written by a skill that writes skills.

**Example.** You know the job by heart, and that is why you forget to write half of it down. A good interviewer asks about the half you forgot.

`skill-creator` is a plugin from Anthropic. It asks you questions, writes the skill, and can measure whether the skill helps.

#### 7a. Install it

Read it first, as the slide says: open [its folder on GitHub](https://github.com/anthropics/claude-plugins-official/tree/main/plugins/skill-creator), and look at `SKILL.md` and `scripts/`. Then type this in Claude:

```
/plugin install skill-creator@claude-plugins-official
```

> **You should see:** `skill-creator` in the list when you type `/plugin` and open the installed plugins.

> **If not:** if the marketplace is not found, type `/plugin marketplace add anthropics/claude-plugins-official` and install again. If your company blocks plugins, skip this step.

#### 7b. Let it interview you

Use your idea from the slide "Your turn: a skill for your team", or take this one.

**A prompt you can use**

```
Use the skill-creator skill to make a skill for our team.
The idea: new-endpoint, the checklist for a new endpoint:
address, record, rule, unit test, integration test.
Ask me at most three questions first. Then write it to
.claude/skills/new-endpoint/SKILL.md, under 40 lines.
Do not run test cases yet.
```

Answer the questions. Then read the file: is this how your team does it?

**Try it.** Leave Claude, start it again, and ask without the name of the skill:

```
We need an endpoint that returns the five newest orders.
What are the steps?
```

> **You should see:** Claude loads `new-endpoint`, and its answer follows your checklist.

> **If not:** ask skill-creator to improve the `description`.

#### 7c. Optional: does a skill help?

The same question, once with the skill and once without. Parts of the plugin are Python scripts; this prompt does not need them, but Claude may ask to run one. It starts helpers of its own, so it uses more tokens than the other steps.

**A prompt you can use**

```
Use the skill-creator skill to evaluate our
review-checklist skill. One test case is enough:
"Can you look over OrderController?"
Run it once with the skill and once without it.
Show me both results side by side in a small table here
in the chat, with the tokens and the time.
Do not open the review viewer, and do not change the skill.
```

> **You should see:** two results next to each other. The one with the skill goes through every team rule. The one without it may leave rules out, and may find something that no rule mentions. Which one do you want from a review?

## Check

**Terminal**

```
$ java labs/Check.java 4 homework
```

PASS means steps 1 to 5 work. Steps 6 and 7 have no check.

## Clean up

Git ignores your own settings, so they would follow you into the next labs:

**Terminal**

```
$ rm .claude/settings.local.json
$ ls ~/.claude/skills
```

The plugin of step 7 is active in all your projects. If you do not want to keep it, type `/plugin uninstall skill-creator@claude-plugins-official` in Claude.
