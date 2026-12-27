# Lab 1: First conversations

**Session:** 1, Fundamentals · **Time:** 25 minutes · Three steps together, then [homework](HOMEWORK.md)

You are new on a team, and this is their project. Nobody has time to explain it, so you ask Claude. You practise three habits: show Claude the right code, let it see real output, and decide yourself which changes to keep.

| Step | You practise | You end with |
|---|---|---|
| [1](#1-show-claude-the-code-you-mean) | selecting code before you ask | two answers to compare |
| [2](#2-find-the-start-and-run-the-tests) | pointing with `@`, running with `!` | two lines in `notes/lab1.md` |
| [3](#3-say-no) | saying No to a change | unchanged code |

## Before you start

**Terminal**

```
$ git switch main
$ git switch -c lab1
$ mkdir notes
```

Open the project in IntelliJ and start Claude with `Cmd+Esc` (Windows and Linux: `Ctrl+Esc`).

## Steps

### 1. Show Claude the code you mean

> **Goal:** see that Claude answers about the code you show it.

**Example.** You ask a colleague "what does this do?" and point at the screen. Without the pointing, the question means nothing. Selecting code is how you point.

1. Open `OrderService.java` (press `Shift` twice and type the name). Select nothing, and ask about the whole class.

   **A prompt you can use**

   ```
   What does
   @orders-service/src/main/java/com/example/orders/service/OrderService.java
   do? Answer in three sentences.
   ```

2. Now select only the method `cancel` in the editor. The plugin sends your selection to Claude.

   **A prompt you can use**

   ```
   Explain the code I selected, step by step.
   ```

> **You should see:** the first answer is about the class: placing, finding and cancelling orders. The second is only about `cancel`: it finds the order, checks the rules, and changes the status. Read the method yourself: is the answer right?

> **If not:** if Claude asks which code you mean, it did not get your selection. Name the method instead: "Explain the method cancel in OrderService".

### 2. Find the start, and run the tests

> **Goal:** get two facts about the project, one from the code and one from a command.

**Example.** Two questions on every first day: "where does this thing start?" and "do the tests pass?"

1. Ask where the application starts.

   **A prompt you can use**

   ```
   Which class starts this application, and which command do I
   type to run it? Name the class first.
   ```

2. Run the tests yourself, without leaving Claude. A line that starts with `!` runs in your shell, and Claude sees the output too.

   **Claude**

   ```
   ! ./mvnw test
   ```

3. Ask about that output.

   **A prompt you can use**

   ```
   How many tests ran in total, and did they all pass?
   ```

4. Create the file `notes/lab1.md` with the two facts:

   ```
   entry_point: <the class that starts the application>
   test_count: <the number of tests>
   ```

> **You should see:** Claude answers the last question from the output, without running the tests again.

These are the unit tests. The project also has integration tests, which start the whole application; they run with `./mvnw verify`.

> **If not:** if `!` does nothing, it was not the first character of the line.

### 3. Say No

> **Goal:** see that in Manual mode nothing changes without your Yes, and that a No with a reason makes Claude try again.

**Example.** A pull request that is almost right: you do not merge it, and you do not throw it away. You say what to change.

1. Leave Claude with `/exit`. Start it in Manual mode, where it asks before every change.

   **Terminal**

   ```
   $ claude --permission-mode manual
   ```

2. Ask for a small change.

   **A prompt you can use**

   ```
   Add a Javadoc comment to the method placedOn in
   @orders-service/src/main/java/com/example/orders/service/OrderService.java
   Change nothing else.
   ```

3. Claude shows the change and waits. Choose **No**, and say what you want instead.

   **A prompt you can use**

   ```
   One sentence only, and say that the list can be empty.
   ```

4. Claude tries again. Read the second version, and choose **No** again: today the code stays as it was.

> **You should see:** a second version that follows your remark. Then type `! git status`: no file has changed.

> **If not:** if the file did change, you were not in Manual mode. Undo it with `! git restore orders-service`, and look at the mode name under the prompt box.

## Check

**Terminal**

```
$ java labs/Check.java 1
```

PASS means: both facts in your notes are true, the tests pass, and the code is unchanged.

There is nothing to commit: your notes are in `notes/`, which git ignores.

## Homework

[HOMEWORK.md](HOMEWORK.md) has four short steps on the rest of the session: check instead of guess, follow a request through the code, four everyday prompts, and what Claude knows without your project.
