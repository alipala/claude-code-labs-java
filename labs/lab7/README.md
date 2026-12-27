# Lab 7: One feature, end to end

**Session:** 7, Development Workflows · **Time:** 40 minutes · Three steps together, then [homework](HOMEWORK.md)

**In this lab you build one feature the way you would at work.** You start with one vague sentence from a customer and end with reviewed code. Most of the thinking happens before the first line of code.

**Think of building a kitchen.** Nobody starts by drilling holes. First somebody asks questions: where is the water, who cooks, how tall are you? Then there is a drawing, and you correct it with a pencil. Only then comes the drill. A mistake in the drawing costs a pencil line. The same mistake in the wall costs a weekend.

**The request.** This came from customer service:

> Customers sometimes get the same order twice.

**What is behind it.** A customer presses "Order" on a train. The connection is bad, no answer comes, and the phone sends the request again. The first request did arrive. Now there are two orders. The server cannot see the difference between "again, please" and "one more, please".

**The usual solution.** The phone invents a number for each purchase, the `Idempotency-Key`, and sends it along. If the same number comes twice, it is the same purchase. You know this from a coat check: with ticket 17 you get coat 17, however often you ask.

| Step | In the kitchen | You end with |
|---|---|---|
| [1](#1-questions-first) | the questions | `SPEC.md` |
| [2](#2-a-plan-you-correct) | the drawing, and your pencil | `PLAN.md` |
| [3](#3-build-and-review) | the drill, and a look by somebody else | code, tests, a review |

## What is already decided

So that we can compare our results, four points are fixed. Everything else is up to you.

| `POST /api/orders` with … | … does this |
|---|---|
| no `Idempotency-Key` header | works as today |
| a new key | places the order: 201 |
| the same key and the same order again | places nothing; the answer is the first order again: 201 and the same `id` |
| the same key, but a different order | places nothing: 409, with the code `IDEMPOTENCY_KEY_REUSED` |

## Before you start

**Terminal**

```
$ git switch main
$ git switch -c lab7
$ mkdir -p notes
```

## Steps

### 1. Questions first

> **Goal:** a file `SPEC.md` that says what "done" means, before any code exists.

**Example.** "Can you make sure that customers do not get two orders?" If you say yes and start, you will hear "Ah, but what about …" four times. Ask first.

1. Take one minute without Claude. Which question does the table above **not** answer? Write it down:

   ```
   my_question: <your question>
   ```

   It goes into `notes/lab7.md`.

2. Start Claude and let it ask you.

   **A prompt you can use**

   ```
   Read "The request" and "What is already decided" in
   labs/lab7/README.md, and look at how an order is placed
   today. Then interview me: ask me the open questions, one
   at a time, at most five, each with your recommendation.
   When you are done, write SPEC.md with the headings Goal,
   Acceptance criteria and Out of scope. At most ten
   acceptance criteria, each one line that a test can check.
   Do not write code.
   ```

   You decide the answers. When you have no opinion, take the recommendation.

3. Read `SPEC.md`. Is your own question answered in it? If not, tell Claude.

> **You should see:** one page. The four fixed points are in the acceptance criteria, and so are your own decisions.

> **If not:** a criterion such as "works reliably" cannot be tested. Say: `Rewrite this criterion so that a test can check it.` More than ten criteria? Say: `Keep the ten that matter most, and move the rest to Out of scope.` A long spec makes step 3 long.

### 2. A plan you correct

> **Goal:** a plan that you have changed at least once.

**Example.** The drawing of the kitchen is on the table. You take the pencil and say: "The oven goes over there."

1. Type `/clear`. The interview is in `SPEC.md` now; Claude does not need the conversation any more. Then start plan mode:

   **A prompt you can use**

   ```
   /plan Implement SPEC.md. Follow docs/team-rules.md. List
   the files you will change, the new migration, and the
   test for each acceptance criterion. Keep it short.
   When I approve the plan, do only one thing: save it as
   PLAN.md, with a line "Changed after review:" that says
   what I changed. Then stop.
   ```

2. Read the plan. Press `Ctrl+G` to open it in an editor, or choose to keep planning and say what you want. **Change at least one thing.** Good places to look:

   | Look at | Ask yourself |
   |---|---|
   | the database | Is it a new file, `V3__…`? What happens when the same key arrives twice in the same millisecond? |
   | the layers | Is the decision in `service` or `rule`, and not in the controller? |
   | the size | Is there anything in the plan that nobody asked for? |

3. Approve the plan.

> **You should see:** `PLAN.md` in the project folder, with your change in it.

> **If not:** if Claude starts to build right away, press `Esc` and say: `First save the plan as PLAN.md.`

### 3. Build, and review

> **Goal:** the tests prove every acceptance criterion, and a fresh pair of eyes has looked at the code.

**Example.** The kitchen is finished. The person who built it says that it is perfect. You still ask somebody else to open every drawer.

1. Let Claude build it.

   **A prompt you can use**

   ```
   Implement PLAN.md. Write the tests for the acceptance
   criteria first and see them fail. Then build until
   ./mvnw verify passes. At the end, show me a table: each
   acceptance criterion, and the name of the test that
   proves it.
   ```

2. When the table is there, ask for the review.

   **Claude**

   ```
   /code-review
   ```

   It looks at your change with a fresh context: it has not seen your conversation, so it does not know what you *wanted* to build. It only sees what is there.

3. Decide for each finding: fix it now, or leave it and say why.

> **You should see:** `BUILD SUCCESS`, a table without empty cells, and a review with a few findings, or none.

> **If not:** a criterion without a test is not done. Say: `Write the missing test first.`

**What happened?** You typed perhaps ten sentences. None of them was about Java. You decided what the customer gets, you corrected a plan, and you judged a review. That is the part of the work that stays yours.

## Check

**Terminal**

```
$ java labs/Check.java 7
```

PASS means: the spec has acceptance criteria, the plan is saved, the four fixed points work, the old migrations are unchanged, and all tests pass. The check places its own orders. It tests your code, not your notes.

**Save your work**

```
$ git add -A
$ git commit -m "Lab 7"
```

## Homework

[HOMEWORK.md](HOMEWORK.md) has three short steps: two requests in the same moment, an order that was refused, and a bug that starts with a test.
