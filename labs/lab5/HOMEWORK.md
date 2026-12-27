# Lab 5 homework: Agentic workflows

**Time:** about 30 minutes, in your own time · Do the [three steps of the lab](README.md) first

Stay on your `lab5` branch. If you have time for two steps only, do 1 and 3.

| Step | From the slides |
|---|---|
| [1](#1-claude-in-a-pipe) | Headless mode; Claude as a Unix tool |
| [2](#2-a-helper-that-reads-for-you) | Subagents: delegate, and keep your context clean |
| [3](#3-a-gate-without-an-answer) | Flags that keep an unattended run in bounds; Cost and speed |
| [4](#4-a-security-check) | Quality gates before AI-written code ships |

### 1. Claude in a pipe

> **Goal:** one line in the terminal turns fifteen commits into three sentences.

**Example.** Your manager asks on Friday: "What did the team do in the last two weeks?" The answer is in the git log, but nobody wants to read that.

**Terminal**

```
$ git log --oneline -15 origin/release-history | claude -p "Summarise these commits in three sentences for a manager who does not read code." > notes/commits.md
```

`|` gives the output of the first command to Claude. `>` writes the answer of Claude into a file. That is all it takes to put Claude into a script.

> **You should see:** three plain sentences in `notes/commits.md`.

> **If not:** with "unknown revision", type `git fetch` and try again. Read the answer in that case too: Claude got nothing through the pipe, looked for something itself, and summarised other commits. A script has to notice that; Claude does not stop by itself.

### 2. A helper that reads for you

> **Goal:** Claude answers a question about the whole project, and your conversation stays short.

**Example.** You ask a colleague: "Find out where we round money." You do not want to hear about all the files they opened. You want the answer.

A **subagent** is that colleague: a second Claude with its own memory. It reads twenty files, and only its answer comes back to you.

**A prompt you can use**

```
Use a subagent for this: which class rounds the amount
that a customer pays, and which classes use it?
Answer in two sentences.
```

Write the name of the class that rounds into `notes/lab5.md`:

```
rounding_class: <name>
```

> **You should see:** a line for the subagent while it works, and then two sentences. Type `/context`: the files that it read are not in your conversation.

### 3. A gate without an answer

> **Goal:** see what your gate does when Claude does not come to a verdict, and what one run costs.

**Example.** The person at the door is ill. Do the parcels go out unchecked, or do they wait?

1. In `labs/lab5/Gate.java`, set `MAX_TURNS` to `1`. One turn is not enough: Claude has to read the rules first.
2. Run the gate again.

   **Terminal**

   ```
   $ java labs/lab5/Gate.java labs/lab5/sample.diff
   $ echo $?
   ```

3. Set `MAX_TURNS` back to `10`.
4. Open the newest file in `notes/gate/` from a run that worked, and look for `total_cost_usd`. Write both down in `notes/lab5.md`:

   ```
   exit_code_without_verdict: <0 or 1>
   cost_of_one_run: <the number>
   ```

> **You should see:** `Verdict:  none`, and the gate stays closed. No answer is not a yes.

The cost is an estimate. With a Claude plan you do not pay it separately; it counts towards your limits.

### 4. A security check

> **Goal:** a second look at your branch, with different eyes.

**Example.** The gate knows your team rules. It does not look for security problems, because nobody asked it to.

**Claude**

```
/security-review
```

> **You should see:** a short report about the changes on your branch. Two small read-only endpoints may well give an empty report. One question is still worth asking: should everybody be able to see the orders of every customer?

## Check

**Terminal**

```
$ java labs/Check.java 5 homework
```

PASS means steps 1 to 3 are done. Step 4 has no check.

## Clean up

The two worktrees are still on your disk. Your work is merged, so you can remove them:

**Terminal**

```
$ git worktree list
$ git worktree remove .claude/worktrees/top-products
$ git worktree remove .claude/worktrees/customer-orders
```

> **If not:** with "cannot remove a locked working tree", a Claude session still holds the folder, or ended without letting go. Leave that session, then type `git worktree unlock .claude/worktrees/top-products` and try again.
