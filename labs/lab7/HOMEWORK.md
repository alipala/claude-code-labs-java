# Lab 7 homework: One feature, end to end

**Time:** about 40 minutes, in your own time · Do the [three steps of the lab](README.md) first

Stay on your `lab7` branch. If you have time for one step only, do 1.

| Step | From the slides |
|---|---|
| [1](#1-in-the-same-moment) | Tests are how a spec is enforced; A test that cannot be talked into passing |
| [2](#2-an-order-that-was-refused) | Research: ask before you change; A spec that can be checked |
| [3](#3-a-finding-becomes-a-test) | Review before it ships |

Do steps 1 and 2 in the same order as in the lab: first the sentence in `SPEC.md`, then the test, then the code.

### 1. In the same moment

> **Goal:** two requests with the same key, sent at the same time, place one order.

**Example.** Two people reach for the last coat with the same ticket. If both look first and take later, both think that the coat is still there.

The tests of the lab send one request **after** the other. A phone on a train does not always wait.

**A prompt you can use**

```
What happens when two requests with the same
Idempotency-Key arrive at the same time? Do not answer
from the code: write an integration test that sends eight
at once, and run it. Exactly one order may exist
afterwards. Each answer is either 201 with the id of that
order, or 409. Never 500.
Add the criterion to SPEC.md first. If the test fails, fix
the code until ./mvnw verify passes.
```

> **You should see:** a test that sends eight requests and counts one order. Did it pass at once, or did it find something?

> **If not:** if Claude solves it with `synchronized`, ask: "What happens when two copies of our application are running?" The place where both meet is the database.

### 2. An order that was refused

> **Goal:** a refused order does not use up its key.

**Example.** The shop says "out of stock". Ten minutes later there is new stock, and the phone tries again with the same number. The customer should get the order now, not the old refusal.

**A prompt you can use**

```
Only read, change nothing yet: when an order is refused
because of the stock, do we remember its Idempotency-Key?
What happens when the same request comes again and there
is stock now?
```

Then decide, and let Claude do it:

**A prompt you can use**

```
Two more criteria, in SPEC.md first, then as tests, then
in the code if it is needed:
- An order that was refused does not use up its key: the
  same request can succeed later.
- A key longer than 100 characters is a bad request: 400.
Run ./mvnw verify.
```

> **You should see:** both lines in `SPEC.md`, each with a test. Were they in your spec already, because you talked about them in the interview? Then Claude says so and shows you the tests. That is the interview paying off.

### 3. A finding becomes a test

> **Goal:** a bug from a review is fixed after a test has shown it.

**Example.** The review says "this could go wrong". Before you repair something, you want to see it break. Otherwise you do not know whether you repaired it.

**Claude**

```
/code-review high
```

`high` looks longer than the default. Take one finding that is a real bug, not a matter of taste:

**A prompt you can use**

```
Take the first finding that is a real bug. Write a test
that fails because of it, and show me the failure. Only
then fix it. If none of the findings is a real bug, say so
and change nothing.
```

> **You should see:** red first, then green. If there is no real bug, that is a result too. Write one line into `notes/lab7.md`:

```
review: <the finding you fixed, or: no real bug>
```

## Check

**Terminal**

```
$ java labs/Check.java 7 homework
```

PASS means all three steps are done. The check sends eight requests at once, refuses an order, and tries a key that is too long.
