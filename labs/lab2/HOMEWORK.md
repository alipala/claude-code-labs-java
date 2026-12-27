# Lab 2 homework: Bug hunt

**Time:** about 40 minutes, in your own time · Do the [three steps of the lab](README.md) first

Stay on your `lab2` branch. If you have time for one step only, do step 1.

| Step | From the slides |
|---|---|
| [1](#1-a-new-endpoint-with-context-task-format) | Context · Task · Format; Show, Don't Just Tell; Let Claude Check Its Own Work |
| [2](#2-a-review-with-a-role) | Give Claude a Role |
| [3](#3-the-tests-that-are-missing) | Testing with AI |
| [4](#4-make-customer-data-safe-to-share) | Ground rules: no personal data in a prompt |

### 1. A new endpoint with Context, Task, Format

> **Goal:** ask for something new with a prompt in three parts, and get what you asked for in one go.

**Example.** The manager asks: "What part of yesterday's sales came from books?" The report has amounts, not percentages.

`GET /api/reports/daily-sales?date=2026-12-02` gives this today:

```
books 25.50   home 69.90   toys 18.40   total 113.80
```

The new endpoint gives the percentages:

```
GET /api/reports/category-share?date=2026-12-02
{"books": 22.4, "home": 61.4, "toys": 16.2}
```

**A prompt you can use**

```
Context: this is a Spring Boot orders API. ReportService
already works out the sales of a day per category.

Task: add GET /api/reports/category-share?date=...
It returns the percentage of each category in the sales of
that day, rounded to one decimal. For 2026-12-02 the
answer is {"books": 22.4, "home": 61.4, "toys": 16.2}.
For a day without orders it is {}.
Write the tests that rule 8 in docs/team-rules.md asks
for. Then start the application, call the endpoint with
curl, and stop the application again.

Format: list the changed files first, then one sentence
per file, then the JSON that curl returned.
```

Write your own version of the three parts into `notes/lab2.md`, one line each:

```
context: <what Claude cannot guess>
task: <what to build, and how you both know that it works>
format: <what the answer should look like>
```

> **You should see:** the same three numbers, and an answer in the shape of your Format part. Maven may print an error when the application is stopped; that is normal.

> **If not:** if the numbers differ, give Claude both: "I expected …, I got …".

### 2. A review with a role

> **Goal:** see how a role changes what Claude looks at.

**Example.** A security colleague and a database colleague read the same pull request and find different things.

Ask twice, with `/clear` in between.

```
Review OrderService.place. Give me your three most
important findings. Change nothing.
```

```
Review OrderService.place as the engineer who is on call
for this service at night. What happens when the stock
service is slow or down, or when two customers buy the
last piece at the same time? Give me your three most
important findings. Change nothing.
```

> **You should see:** the second answer talks about timeouts and about two requests at once. The first one is more general.

### 3. The tests that are missing

> **Goal:** find the edges that nobody tests, and add them in one small table.

**Example.** The bug of step 1 was at exactly 100.00. Nobody had tested that value.

**A prompt you can use**

```
Which boundary values of DiscountRule.percentFor are not
tested yet? Add them to DiscountRuleTest as one
@ParameterizedTest with a @CsvSource. Change no other file.
```

> **You should see:** a short table of amounts and percentages, with 99.99 and 100.00 in it. Read every line: a wrong test is worse than no test.

### 4. Make customer data safe to share

> **Goal:** let Claude help with customer data without showing it one real value.

**Example.** You want help with a customer file. The file has names and phone numbers, so it must not go into a prompt. The column names may.

1. Give Claude only the first line of the file.

   **A prompt you can use**

   ```
   The file data/private/customers.csv has personal data.
   Do not open it. Its first line is:
   customer_id,name,email,phone,city
   Write notes/Anonymise.java, a single Java file without
   libraries. It reads that file and writes
   notes/customers_anon.csv with the same columns and rows,
   but without any real name, email or phone. Keep
   customer_id and city. Do not run it.
   ```

2. Run it yourself.

   **Terminal**

   ```
   $ java notes/Anonymise.java
   ```

> **You should see:** `notes/customers_anon.csv` with invented names. This file you can share with Claude. The original it has never seen.

## Check

**Terminal**

```
$ java labs/Check.java 2 homework
```

PASS means: the endpoint gives the right percentages, your three parts are in the notes, the discount has its table of tests, and the new customer file has no real value in it. Step 2 has no check: you saw the difference yourself.
