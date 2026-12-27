# Lab 2: Bug hunt

**Session:** 2, Prompt Engineering · **Time:** 30 minutes · Three steps together, then [homework](HOMEWORK.md)

Customers complain about wrong prices, and the daily report shows too much money. Some tests already show it: they fail. You fix the bugs with Claude, and then you find one more bug that no test shows.

| Step | You practise | You end with |
|---|---|---|
| [1](#1-fix-one-bug-with-one-good-prompt) | four techniques in one prompt | one failing test fixed |
| [2](#2-fix-until-green) | the loop: fix, test, repeat | every test green |
| [3](#3-find-the-hidden-bug-in-plan-mode) | plan mode, and a test before the fix | the hidden bug fixed, with a test |

## Before you start

**Terminal**

```
$ git switch main
$ git switch -c lab2
$ mkdir -p notes
$ ./mvnw -Plab2 test
```

> **You should see:** `BUILD FAILURE`, with 4 failing tests. That is the start of this lab.

| Command | Runs |
|---|---|
| `./mvnw test` | the unit tests of the project. They pass, and must keep passing. |
| `./mvnw -Plab2 test` | the same tests, and then the five tests of this lab, in `labs/lab2/tests/`. |

One rule for the whole lab: **never change a file in `labs/lab2/tests/`**. Fix the code, not the tests. What the shop agreed on is in `docs/business-rules.md`.

## Steps

### 1. Fix one bug with one good prompt

> **Goal:** fix the bug behind one test, with one prompt that leaves nothing to guess.

**Example.** "The price is wrong, can you look?" costs your colleague an hour. "An order of exactly 100.00 gets no discount, it should be 90.00" costs them five minutes.

The session showed four techniques. This prompt uses all of them:

| Technique | In the prompt |
|---|---|
| Narrow the target | which test, and what it says |
| Set the boundaries | what must not change |
| Point the way | where the right answer is written down |
| Define "done" | how you both know that it is finished |

Start Claude in the project folder.

**A prompt you can use**

```
The test anOrderOfExactly100GetsTheDiscount in
labs/lab2/tests fails: expected 90.00 but was 100.00.
Run it with ./mvnw -Plab2 test.
Fix only this bug. Do not change any test.
The rule is number 1 in docs/business-rules.md.
Done means: this test passes, and ./mvnw test
still passes. The other lab tests may still fail.
```

> **You should see:** a very small change, in a class of the package `rule`. Now 3 tests fail instead of 4.

> **If not:** if Claude changed more than this, say: "Only the bug behind this one test. Undo the rest."

### 2. Fix until green

> **Goal:** let Claude work in a loop until no test fails.

**Example.** You fix one thing, run the build, read the next error, fix that. Claude can do these rounds for you, because the tests tell it when it is done.

**A prompt you can use**

```
Run ./mvnw -Plab2 test and fix the failures one by one.
Fix the code, never a file in labs/lab2/tests.
After each fix, run the command again.
Stop when everything passes. Then tell me in one line
per bug what was wrong.
```

> **You should see:** `BUILD SUCCESS`, and two more bugs. Three tests failed, but there were only two causes: one bug can break more than one test.

> **If not:** check that no test was changed: `! git status labs`. If one was, undo it with `! git restore labs` and say it again: "Fix the code, not the tests."

### 3. Find the hidden bug, in plan mode

> **Goal:** find a bug that no test shows, and prove it with a test before you fix it.

**Example.** All tests are green, and still a customer calls: "I cancelled my order, but the parcel arrived." A green build only says that the things you test are fine.

1. Press `Shift+Tab` until you see **plan mode on** under the prompt box. Claude can read, but it waits for you before it changes a file.

   **A prompt you can use**

   ```
   Compare each rule in docs/business-rules.md with the code.
   Which rule does the code not follow? Show me the line.
   Do not plan a fix yet.
   ```

   > **You should see:** one rule, and the class that breaks it. Read both yourself: is Claude right?

2. Press `Shift+Tab` until **plan mode on** is gone. First the test:

   **A prompt you can use**

   ```
   Write one unit test that shows this bug, next to the
   tests that are already there. Run it and show me that
   it fails. Do not fix the code yet.
   ```

3. Then the fix:

   **A prompt you can use**

   ```
   Now fix the code. The new test and ./mvnw test must pass.
   ```

> **You should see:** the new test is red first, and green after the fix. A test that was never red proves nothing.

> **If not:** if Claude shows a plan and asks whether to start, choose the answer that keeps planning.

## Check

**Terminal**

```
$ java labs/Check.java 2
```

PASS means: the lab tests are unchanged and pass, the project's own tests pass, and the hidden bug is fixed and has a test.

**Save your work**

```
$ git add -A
$ git commit -m "Lab 2"
```

## Homework

[HOMEWORK.md](HOMEWORK.md) has four steps: a new endpoint with Context, Task and Format, a review with a role, the tests that are missing, and customer data that is safe to share.
