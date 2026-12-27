# Lab 8 homework: A feature, specified

**Time:** about 60 minutes, much of it waiting · Do the [three steps of the lab](README.md) first

Stay on your `lab8` branch. Do the steps in this order.

| Step | From the slides |
|---|---|
| [1](#1-principles-for-every-feature) | The workflow, step by step: constitution |
| [2](#2-do-the-papers-agree) | The workflow, step by step: analyze; Read what it wrote |
| [3](#3-build-it) | The workflow, step by step: implement; Where it helps, and where it hurts |

### 1. Principles for every feature

> **Goal:** the team rules apply to every plan from now on.

**Example.** A town has building rules: no house higher than four floors. They are not written again in every permit. They always apply.

In Spec Kit this is the **constitution**. You write it once per project, normally before the first feature. The team already has rules, so nobody has to invent any.

**Claude**

```
/speckit-constitution Take our eight rules from docs/team-rules.md as the principles. Do not add any.
```

> **You should see:** `.specify/memory/constitution.md` with your team's rules, and no text in square brackets left.

### 2. Do the papers agree?

> **Goal:** the spec, the plan and the tasks say the same, and they follow the principles.

**Example.** The permit says three windows, the drawing shows four, and the glazier has ordered two.

**Claude**

```
/speckit-analyze
```

It changes nothing. It gives you a list. Compare it with your own list from the lab:

```
analyze_found: <how many findings>
analyze_missed: <something from your own list that it did not find, or: nothing>
```

Both lines go into `notes/lab8.md`. Then let Claude correct the papers:

**A prompt you can use**

```
Correct spec.md, plan.md and tasks.md: fix the findings of
the analysis, and these differences that I found myself in
notes/lab8.md. Ask me when a decision is mine.
Do not write code yet.
```

> **You should see:** changes only in `specs/`.

### 3. Build it

> **Goal:** the feature works, and it does what the papers say.

**Example.** The papers are right. Now building is the easy part.

**Claude**

```
/speckit-implement
```

This takes a while. When it is done, look at the result with the question of Lab 7: does each criterion in `spec.md` have a test?

**Terminal**

```
$ ./mvnw verify
$ git diff --stat main -- orders-service orders-itest
```

> **You should see:** `BUILD SUCCESS`, checked boxes in `tasks.md`, and new code with tests.

One last question, for you and your team: for which work would you do all of this again, and for which would you just write a test and fix it?

## Check

**Terminal**

```
$ java labs/Check.java 8 homework
```

PASS means: the constitution is filled in, your notes have the two lines about the analysis, and the feature is built, with tests that pass.
