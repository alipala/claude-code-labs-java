# Lab 6 homework: Connect and delegate

**Time:** about 40 minutes, in your own time · Do the [three steps of the lab](README.md) first

Stay on your `lab6` branch. If you have time for one step only, do 1.

| Step | From the slides |
|---|---|
| [1](#1-a-tool-of-your-own) | Build your own server; Designing a good tool |
| [2](#2-the-connection-from-the-outside) | Add a server in one line; Where a server is registered; /mcp |
| [3](#3-the-whole-kit-as-a-plugin) | Plugins: ship the whole kit |

### 1. A tool of your own

> **Goal:** the server has a third tool, `cancelled_orders`, and Claude uses it without writing SQL.

**Example.** At the counter, the same question comes every morning: "How many cancelled orders yesterday?" After a week, the person behind the counter prepares a form for it. Nobody has to explain the question again.

`run_select` can do almost everything, and Claude has to write the SQL every time. A tool for one question always gives the same answer to it.

**A prompt you can use**

```
Read the three classes in tools/orders-mcp. Add a third
tool, cancelled_orders, with one input: date, such as
2026-12-03. It returns one JSON object with the fields
date, orders (how many orders of that day were cancelled)
and amount (quantity times unit price of these orders).
Check the input: if date is not a date, refuse, and say
which form you expect.
Use a PreparedStatement and the same guards as run_select.
Write the description so that Claude knows when to use it.
Then build it: ./mvnw -q -Plab6 -pl tools/orders-mcp package
```

**Try it.** The server that is running is still the old one. Leave Claude with `/exit`, start it again, and ask without naming the tool:

```
How many orders were cancelled on 3 December 2026, and
what were they worth?
```

> **You should see:** Claude calls `cancelled_orders`, and the number is the one from your notes. Then ask about "31 February 2026": the tool refuses and says why.

> **If not:** if Claude still writes SQL, improve the `description` of the new tool. That text is all Claude sees before it chooses.

### 2. The connection from the outside

> **Goal:** you can say which servers are connected, where that is written down, and how to switch one off.

**Example.** A colleague says: "Claude does not see my database." These are the three places you look at.

**Terminal**

```
$ claude mcp list
$ claude mcp get orders-db
```

Write down the scope that `get` shows, in one word, into `notes/lab6.md`:

```
scope: <local, project or user>
```

Then start Claude, type `/mcp`, choose `orders-db` and disable it. Ask your question from step 1 of the lab again. Afterwards, enable the server.

> **You should see:** without the server you get the old answer from the sample orders again. The connection was the only difference.

### 3. The whole kit as a plugin

> **Goal:** one folder holds your specialist and your connection, ready for a colleague.

**Example.** A new colleague starts on Monday. Instead of a page with ten steps, you give them one name to install.

**A prompt you can use**

```
Make a plugin called orders-kit in plugins/orders-kit/:
- .claude-plugin/plugin.json with name, description and
  version
- agents/api-reviewer.md, a copy of our agent
- .mcp.json, a copy of ours
Do not change the originals.
```

**Try it.**

**Terminal**

```
$ claude plugin validate plugins/orders-kit
$ claude --plugin-dir plugins/orders-kit
```

> **You should see:** `Validation passed` at the end. The remarks about a licence and an icon matter only if you want to publish the plugin. In Claude, `/mcp` now shows the server of the plugin too.

The path to the jar file works only inside this repository. For a real plugin, you would put the server into the plugin folder and write `${CLAUDE_PLUGIN_ROOT}` in front of its path.

## Check

**Terminal**

```
$ java labs/Check.java 6 homework
```

PASS means all three steps are done. The check starts your server and asks it itself.

## Clean up

`.mcp.json` is on your `lab6` branch. When you switch to another branch, the connection is gone, and that is fine. If you want to remove your approval too: `claude mcp reset-project-choices`.
