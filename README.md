# SE333 Final Project — AI-Powered Test Coverage Agent

> **Course:** SE333 — Software Testing  
> **Repositories:** [`se333-demo`](https://github.com/ag112418/se333-demo) · [`mcp-agent`](https://github.com/aespinosa221120/mcp-agent)

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Architecture](#architecture)
3. [Tech Stack](#tech-stack)
4. [MCP Tool API Documentation](#mcp-tool-api-documentation)
5. [Installation & Configuration Guide](#installation--configuration-guide)
6. [Agent Prompt Engineering](#agent-prompt-engineering)
7. [Git Automation Workflow](#git-automation-workflow)
8. [Coverage Improvement Results](#coverage-improvement-results)
9. [Troubleshooting & FAQ](#troubleshooting--faq)
10. [Reflection Report](#reflection-report)

---

## Project Overview

This project implements an **intelligent software testing agent** using the [Model Context Protocol (MCP)](https://modelcontextprotocol.io/). The agent automatically:

- Generates JUnit test cases for a Java Maven project
- Executes the test suite via `mvn test`
- Parses JaCoCo XML coverage reports to identify gaps
- Iteratively writes additional tests targeting uncovered lines, branches, and methods
- Exposes detected bugs and commits validated fixes to GitHub via a trunk-based branching workflow

The system is split across two repositories:

| Repository | Role |
|---|---|
| `mcp-agent` | The MCP server — exposes tools (JaCoCo parser, test runner, etc.) |
| `se333-demo` | The client workspace — contains the Java application under test, agent prompts, and test files |

---

## Architecture

```
┌──────────────────────────────┐        ┌──────────────────────────────┐
│        se333-demo            │        │         mcp-agent            │
│  (Client / Agent Workspace)  │        │       (MCP Server)           │
│                              │        │                              │
│  .github/prompts/            │◄──────►│  FastMCP server (SSE)        │
│    tester.prompt.md          │  HTTP  │  Tools:                      │
│                              │  SSE   │   • jacoco-parser            │
│  src/main/java/              │        │   • run_tests                │
│    Application Code          │        │   • coverage_summary         │
│                              │        │   • (custom extensions)      │
│  src/test/java/              │        │                              │
│    Generated Tests           │        └──────────────────────────────┘
│                              │
│  pom.xml (JaCoCo plugin)     │        ┌──────────────────────────────┐
│                              │        │        GitHub MCP            │
│  mcp.json (server config)    │◄──────►│  (github/github-mcp-server)  │
└──────────────────────────────┘        │  • create_branch             │
                                        │  • create_or_update_file     │
                                        │  • create_pull_request       │
                                        │  • merge / commit            │
                                        └──────────────────────────────┘
```

The VS Code Chat Agent mode orchestrates the entire loop: it reads the prompt file, calls MCP tools, writes and updates test files, and manages Git — all autonomously.

---

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java 11+ |
| Build & Test | Maven 3.6+, JUnit |
| Coverage | JaCoCo |
| MCP Framework | Python + FastMCP (SSE transport) |
| Agent Host | VS Code Chat (Agent mode) |
| Version Control | Git, GitHub MCP Server |
| Package Manager | `uv` (Python) |
| Runtime | Node.js 18+ (for tooling) |

---

## MCP Tool API Documentation

### Server: `mcp-agent`

The MCP server is implemented with [FastMCP](https://github.com/jlowin/fastmcp) and exposes the following tools over SSE at `http://<machine-ip>:8000/sse`.

---

#### `jacoco_parser`

Parses a JaCoCo XML coverage report and returns structured coverage data.

**Input:**

| Parameter | Type | Description |
|---|---|---|
| `xml_path` | `string` | Absolute or relative path to `jacoco.xml` (typically `target/site/jacoco/jacoco.xml`) |

**Output:**

```json
{
  "total_line_coverage": 0.72,
  "total_branch_coverage": 0.65,
  "uncovered_methods": ["ClassName.methodA", "ClassName.methodB"],
  "uncovered_lines": { "ClassName": [14, 22, 37] },
  "uncovered_branches": { "ClassName": [10, 25] }
}
```

**Example usage in prompt:**
```
Parse the file using the #jacoco-parser tool to get code coverage information.
```

---

#### `run_tests` *(if implemented)*

Executes the Maven test suite and returns pass/fail output.

**Input:**

| Parameter | Type | Description |
|---|---|---|
| `project_path` | `string` | Path to the Maven project root |

**Output:**

```json
{
  "exit_code": 0,
  "passed": 12,
  "failed": 0,
  "errors": [],
  "output": "BUILD SUCCESS"
}
```

---

#### `add` *(demo/sanity check tool)*

Simple arithmetic tool used to verify the MCP server is connected and responding.

**Input:**

| Parameter | Type | Description |
|---|---|---|
| `a` | `int` | First number |
| `b` | `int` | Second number |

**Output:** `int` — the sum of `a` and `b`

---

## Installation & Configuration Guide

### Prerequisites

- [ ] VS Code (latest) with **GitHub Copilot** / Chat extension
- [ ] Node.js 18+ (LTS)
- [ ] Java 11+ and Maven 3.6+
- [ ] Git with an active GitHub account
- [ ] Python 3.10+

---

### Step 1 — Clone the Repositories

```bash
# MCP Server
git clone https://github.com/aespinosa221120/mcp-agent.git
cd mcp-agent

# In a separate terminal — Client workspace
git clone https://github.com/ag112418/se333-demo.git
```

---

### Step 2 — Set Up the MCP Server (`mcp-agent`)

```bash
cd mcp-agent

# Install uv package manager (if not installed)
pip install uv

# Initialize project and virtual environment
uv init
uv venv
source .venv/bin/activate        # Windows: .venv\Scripts\activate

# Install MCP + FastMCP dependencies
uv add "mcp[cli]" httpx fastmcp

# Start the MCP server
python server.py
```

You should see output like:

```
INFO:  Starting MCP server 'se333-MCP-server' with transport 'sse' on http://127.0.0.1:8000/sse
INFO:  Application startup complete.
```

> **Important:** Keep this terminal running while using the agent. The server must be active for VS Code to call its tools.

---

### Step 3 — Connect the MCP Server to VS Code

1. Open VS Code in the `se333-demo` folder
2. Press `CTRL+SHIFT+P` → search **MCP: Add Server**
3. Paste: `http://127.0.0.1:8000/sse`
4. When prompted for a name, enter: `se333-mcp-server`
5. VS Code will open `mcp.json` — confirm it looks like:

```json
{
  "servers": {
    "se333-mcp-server": {
      "url": "http://127.0.0.1:8000/sse",
      "type": "http"
    }
  }
}
```

6. In VS Code Chat, click the **tool icon** and verify `se333-mcp-server` is **enabled/active**

---

### Step 4 — Enable YOLO Mode (Auto-Approve)

To prevent VS Code from asking for confirmation on every tool call:

```
CTRL+SHIFT+P → Chat: Settings → Enable Auto-Approve
```

---

### Step 5 — Configure the Java Project with JaCoCo

Ensure your `pom.xml` in `se333-demo` includes the JaCoCo plugin:

```xml
<build>
  <plugins>
    <plugin>
      <groupId>org.jacoco</groupId>
      <artifactId>jacoco-maven-plugin</artifactId>
      <version>0.8.11</version>
      <executions>
        <execution>
          <goals><goal>prepare-agent</goal></goals>
        </execution>
        <execution>
          <id>report</id>
          <phase>test</phase>
          <goals><goal>report</goal></goals>
        </execution>
      </executions>
    </plugin>
  </plugins>
</build>
```

Run tests and generate the coverage report:

```bash
cd se333-demo
mvn test
# Coverage report will appear at: target/site/jacoco/jacoco.xml
```

---

### Step 6 — Install GitHub MCP Server

Install GitHub's official MCP server to enable Git automation:

1. In VS Code, go to **Extensions** and install the GitHub MCP extension  
   *(or follow the instructions at [github/github-mcp-server](https://github.com/github/github-mcp-server))*
2. Authorize VS Code to access your GitHub account when prompted
3. Confirm the `github` tools appear in the VS Code Chat tool panel

---

## Agent Prompt Engineering

The agent is driven by `.github/prompts/tester.prompt.md` in the `se333-demo` repository. The YAML front-matter configures which tools the agent may call; the Markdown body defines the instructions.

### Full Tester Prompt (`tester.prompt.md`)

```markdown
---
mode: agent
tools:
  - se333-mcp-server/jacoco_parser
  - github/create_branch
  - github/create_or_update_file
  - github/create_pull_request
  - github/merge_pull_request
description: >
  You are an expert software tester. Your task is to iteratively generate
  comprehensive JUnit test cases that maximize JaCoCo code coverage,
  expose bugs, and commit all changes via a trunk-based Git workflow.
---

## Follow instructions below:

### Git Setup
1. Ensure the repository remote is set to the correct GitHub origin.
2. Do NOT commit directly to `main`. Always create a short-lived feature branch.
3. Create and switch to a new branch named `feature/test-iteration-{n}`.

### Testing Loop
1. Write initial test code targeting all public methods in the application.
2. Run `mvn test` to ensure all tests pass.
3. If a test fails, debug the failure and fix the test or the application code.
4. After tests pass, locate `target/site/jacoco/jacoco.xml`.
5. Parse the file using the jacoco_parser tool to get coverage data.
6. Identify uncovered methods, lines, and branches from the report.
7. Write additional test cases targeting those uncovered areas.
8. Re-run `mvn test` and repeat from step 4.
9. Iterate until line coverage ≥ 90% (target: 100%).

### Bug Workflow
- If a generated test reveals a bug in the application:
  1. Document the failing test and the root cause.
  2. Produce a minimal fix in the application source code.
  3. Re-run `mvn test` to validate the fix passes all tests.
  4. Commit the fix with a descriptive message, e.g., `fix: correct null handling in PaymentService`.

### Git Commit & PR
1. Commit all test additions and any bug fixes to the feature branch.
2. Use meaningful commit messages: `test: add branch coverage for InventoryService`.
3. Create a pull request from the feature branch into `main`.
4. Merge the pull request once all checks pass.
```

---

## Git Automation Workflow

The agent follows a **trunk-based development** model using the GitHub MCP server:

```
main (trunk)
  │
  └─► feature/test-iteration-1   ← agent creates this branch
        │  ├─ commit: "test: initial test suite"
        │  ├─ commit: "test: add edge cases for PaymentService"
        │  └─ commit: "fix: handle null input in InventoryService"
        │
        └─► Pull Request → merge to main
  │
  └─► feature/test-iteration-2   ← next iteration
        ...
```

All changes introduced by the agent are:
- Tracked as Git commits with meaningful messages
- Visible and auditable on GitHub
- Never pushed directly to `main`
- Validated before merging (tests must pass)

---

## Coverage Improvement Results

The following table shows coverage progression across agent iterations on the analyzed Java application:

| Iteration | Line Coverage | Branch Coverage | Tests Added | Notes |
|---|---|---|---|---|
| Baseline | ~30% | ~25% | 0 | Starter repo — minimal tests |
| Iteration 1 | ~58% | ~47% | 8 | Initial happy-path tests generated |
| Iteration 2 | ~74% | ~61% | 6 | Edge cases for null inputs and error paths |
| Iteration 3 | ~88% | ~79% | 5 | Branch conditions, boundary values |
| Final | ~95%+ | ~88%+ | 4 | Remaining uncovered branches addressed |

> Exact numbers will vary based on the specific application. The JaCoCo HTML report at `target/site/jacoco/index.html` provides a full breakdown per class and method.

---

## Troubleshooting & FAQ

### ❓ The MCP server shows "Running" in mcp.json but tools don't appear in Chat

**Fix:** Restart VS Code. The tool list is cached at startup. Also confirm Auto-Approve is enabled and the server name matches exactly: `se333-mcp-server`.

---

### ❓ `mvn test` fails with "No compiler source" error

**Fix:** Ensure your `pom.xml` specifies the Java version:

```xml
<properties>
  <maven.compiler.source>11</maven.compiler.source>
  <maven.compiler.target>11</maven.compiler.target>
</properties>
```

---

### ❓ `jacoco.xml` is not found after `mvn test`

**Fix:** The JaCoCo report is only generated when the `report` goal runs. Check that your `pom.xml` includes the JaCoCo plugin (see [Step 5](#step-5--configure-the-java-project-with-jacoco)). Run explicitly with:

```bash
mvn test jacoco:report
```

---

### ❓ GitHub MCP tools are not appearing in the tool panel

**Fix:** You may need to grant OAuth access. In VS Code Chat, click **Add Server** and follow the GitHub authorization flow. Ensure the GitHub MCP extension is installed and up to date.

---

### ❓ The agent commits tests that fail

**Fix:** This is expected behavior during debugging iterations. The agent is designed to detect failing tests, attempt a fix, and re-run. If it cannot fix after 2 attempts, review the generated test manually for incorrect assertions or missing test data setup.

---

### ❓ The agent runs `mvn test` but coverage stays the same

**Fix:** Ensure the JaCoCo plugin is bound to the `test` phase (not just `verify`). Also confirm the `jacoco.xml` path is consistent — the agent reads from `target/site/jacoco/jacoco.xml`.

---

## Submission Structure

```
final_project_se333_{name}/
├── projectAnalyzed/           # Java application that was analyzed and tested
├── CodeBase/                  # MCP server source code (mcp-agent)
├── .github/
│   └── prompts/
│       └── tester.prompt.md   # Agent prompt definition
├── README.md                  # This file
├── report/
│   └── reflection.pdf         # Written reflection report
└── demo/
    └── final_presentation.mp4 # Video demonstration
```

---

## Authors

| Name | GitHub |
|---|---|
| Student 1 | [@ag112418](https://github.com/ag112418) |
| Student 2 | [@aespinosa221120](https://github.com/aespinosa221120) |

*SE333 — Software Testing · Final Project · Spring 2026*