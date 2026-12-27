# Lab 0: Setup

**When:** before the course · **Time:** 15 minutes, most of it waiting for downloads

Get your computer ready, so that Lab 1 can start on time. At the end, one command tells you whether everything is in place.

> **Do this at home or at your desk, not in the course room.** The first build downloads about a hundred libraries. A company proxy can block that, and then you want time to fix it.

A block marked **Terminal** is typed in a terminal. Type the line without the `$`.

## Steps

### 1. Get the project and build it

> **Goal:** the project builds on your machine, and its tests pass.

Pick a folder where you keep code, for example `~/code`. Not inside another git repository, and not in a folder that iCloud, OneDrive or Dropbox syncs.

**Terminal**

```
$ java -version
$ git clone https://github.com/alipala/claude-code-labs-java.git
$ cd claude-code-labs-java
$ ./mvnw -Plab6 verify
```

`./mvnw` is the Maven Wrapper: the same Maven as `mvn`, in the version that the project chose. It downloads that version the first time, so you do not have to install Maven. `-Plab6` also builds a small program for Lab 6, so that its libraries are on your machine before the course.

> **You should see:** Java 17 or newer, and `BUILD SUCCESS` at the end.

> **If not:** look at the table at the bottom of this page.

### 2. Install Claude Code and ask one question

> **Goal:** Claude Code runs in the project folder, and you are signed in.

| Your computer | Type |
|---|---|
| macOS | `brew install --cask claude-code` |
| Windows | `winget install Anthropic.ClaudeCode` |
| Linux, WSL, or macOS without Homebrew | `curl -fsSL https://claude.ai/install.sh \| bash` |

Open a new terminal in the `claude-code-labs-java` folder and type:

**Terminal**

```
$ claude
```

The first time, a browser opens so that you can sign in. If Claude asks whether you trust this folder, answer yes. Then ask:

**Claude**

```
What files are in this project?
```

Leave with `/exit`.

> **You should see:** a short description of the project.

You need a paid Claude plan or a Claude Console account. Other ways to install: https://code.claude.com/docs/en/setup

### 3. Connect IntelliJ IDEA

> **Goal:** Claude runs inside IntelliJ, and IntelliJ uses the right Java.

1. In IntelliJ, choose **File > Open** and pick the `claude-code-labs-java` folder. Trust the project.
2. Open **File > Project Structure > Project** and choose an **SDK** of version 17 or newer.
3. Open **Settings > Plugins > Marketplace**, search for **Claude Code**, and install the plugin by Anthropic. It is marked as beta. Restart IntelliJ.
4. Press `Cmd+Esc` (Windows and Linux: `Ctrl+Esc`).

> **You should see:** Claude Code starts in a terminal inside IntelliJ.

> **If not:** open the terminal of IntelliJ yourself and type `claude`. That works too.

## Check

**Terminal**

```
$ java labs/Check.java 0
```

PASS means: Java is new enough, Git knows your name, Claude Code is installed, and the project builds.

## If something fails

| You see | Do this |
|---|---|
| `java: command not found`, or a version below 17 | Install a JDK of version 17 or newer. IntelliJ can download one: **Project Structure > SDK > Download JDK**. Your terminal needs it too: check `java -version`. |
| `Could not resolve` or `Could not transfer` during the build | Maven cannot reach the internet. Your company may use a proxy or its own repository: ask a colleague for the `settings.xml` of your team. |
| `./mvnw` does not work on Windows | Type `mvnw.cmd -Plab6 verify`, or work in WSL or Git Bash. |
| `claude: command not found` | Open a new terminal and try again. |
| Git does not know your name | `git config --global user.name "Your Name"` and `git config --global user.email you@example.com` |
| `Esc` jumps to the editor instead of stopping Claude | **Settings > Tools > Terminal**: switch off "Move focus to the editor with Escape". |
| Anything else | Bring it to the first session. We start with a short round for setup problems. |
