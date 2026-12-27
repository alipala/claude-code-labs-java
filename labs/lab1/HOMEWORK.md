# Lab 1 homework: First conversations

**Time:** about 25 minutes, in your own time · Do the [three steps of the lab](README.md) first

Stay on your `lab1` branch, and start `claude` in the project folder.

| Step | From the slides |
|---|---|
| [1](#1-check-do-not-guess) | Checking AI Output Carefully |
| [2](#2-follow-one-request) | Referencing Files |
| [3](#3-four-everyday-prompts) | Four Everyday Prompt Types |
| [4](#4-what-claude-knows-without-your-project) | Knowledge and Context |

### 1. Check, do not guess

> **Goal:** get an answer that comes from running the application, not from reading it.

**Example.** "It should return 200" and "I called it, it returned 200" are two different sentences.

**A prompt you can use**

```
What total does GET /api/orders/1 return? Do not work it out
from the code: start the application, call the endpoint,
show me the JSON, and stop the application again.
```

Write the total into `notes/lab1.md`:

```
order_1_total: <the total in the JSON>
```

> **You should see:** Claude starts the application and calls it before it answers.

> **If not:** if Claude answers at once, it did the sum itself. Say: "You did not call it. Run it and show me the response."

### 2. Follow one request

> **Goal:** know which classes a request passes, in the right order.

**Example.** A customer cannot cancel an order. Before you search for the cause, you want to know where the request goes.

**A prompt you can use**

```
Follow POST /api/orders/2/cancel through the code, from the
controller to the database. List the classes in the order in
which they are called, one line each.
```

Open each class and check it. Then write the three classes that do the work into your notes:

```
cancel_path: <first class>, <second class>, <third class>
```

> **You should see:** a list that starts with a controller, a service and a repository: those are your three. After them come the classes of the rule check, such as `CancellationRules`, and `OrderMapper`, which builds the answer.

> **If not:** if the three are hard to find in a long list, ask for "only the controller, the service and the repository".

### 3. Four everyday prompts

> **Goal:** use each of the four prompt types once, and see how the answers differ.

**Example.** Most of what you ask in a week is one of these four.

| Type | A prompt you can use |
|---|---|
| Explain | `Explain what OrderMapper does, for someone who is new to MapStruct.` |
| Fix | `GET /api/orders without a date answers 400. Is that a bug? Explain why it happens. Change nothing.` |
| Generate | `Write a unit test for OrderLineEntity.amount with a quantity of 1. Show it to me, do not save it.` |
| Refactor | `How would you split OrderService.place into two methods? Show the code, do not change the file.` |

> **You should see:** four answers, and no changed file. Check with `! git status`.

> **If not:** if Claude changed a file, undo it with `! git restore orders-service`. Next time, say first what must not change.

### 4. What Claude knows without your project

> **Goal:** see the difference between what the model knows and what it reads.

**Example.** A new colleague knows Java. They do not know your discount rule.

1. Start Claude in an empty folder.

   **Terminal**

   ```
   $ mkdir -p ~/empty-folder && cd ~/empty-folder && claude
   ```

2. Ask both questions:

   ```
   What does @Transactional do in Spring?
   ```

   ```
   From which amount does our shop give a discount?
   ```

3. Leave with `/exit`, go back to the project folder, start Claude there, and ask the second question again.

> **You should see:** the first question is answered anywhere. The second is answered only where Claude can read `docs/business-rules.md`.

The empty folder has done its job: `rmdir ~/empty-folder`.

## Check

**Terminal**

```
$ java labs/Check.java 1 homework
```

PASS means: the total and the path in your notes are right, and the code is unchanged. Steps 3 and 4 have no check: you saw the result yourself.
