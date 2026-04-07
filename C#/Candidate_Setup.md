# Candidate Setup — C# Project

Complete these steps **before** the interview begins.

---

### 1. Install .NET 8 SDK

- Download from [dotnet.microsoft.com/download/dotnet/8.0](https://dotnet.microsoft.com/download/dotnet/8.0) — select the **SDK** installer for your operating system (Windows x64 recommended).
- Run the installer and follow the prompts.
- Verify in a **new** terminal:
  ```
  dotnet --version
  ```
  You should see a version starting with `8.0`.

### 2. Install Visual Studio Code

- Download from [code.visualstudio.com](https://code.visualstudio.com/) and install.

### 3. Install Required VS Code Extensions

Open VS Code, go to the Extensions panel (`Ctrl+Shift+X`), and install these:

| Extension | Publisher | Purpose |
|-----------|-----------|---------|
| **C# Dev Kit** | Microsoft | C# language support, solution explorer, debugging, IntelliSense |
| **GitHub Copilot** | GitHub | AI code completions (inline suggestions) |
| **GitHub Copilot Chat** | GitHub | AI chat panel for explaining code, asking questions, debugging help |

> **Tip:** The C# Dev Kit extension will automatically install the base **C#** extension and **IntelliCode for C# Dev Kit**. You just need to search "C# Dev Kit" and install the one by Microsoft.

### 4. Set Up GitHub Copilot (Free License)

1. **Create a GitHub account** (if you don't have one) at [github.com/signup](https://github.com/signup).
2. **Activate Copilot Free** at [github.com/github-copilot/signup](https://github.com/github-copilot/signup) — choose the **Free** plan (no credit card required; includes 2,000 completions and 50 chat messages per month).
3. **Sign in to VS Code** — after installing the GitHub Copilot extensions, click the Copilot icon in the bottom-right status bar → **Sign in to GitHub** → authorize in your browser.
4. **Verify it's working:**
   - Open any `.cs` file and start typing — you should see ghost-text suggestions (press `Tab` to accept).
   - Open Copilot Chat with `Ctrl+Alt+I` (or click the chat icon in the sidebar) — ask a question to confirm it responds (please do not overuse if using a free license to keep quota available for the interview).

### 5. Verify Setup

1. Open the `C#/` folder in VS Code (**File → Open Folder**).
2. Open a terminal in VS Code and run:
   ```
   dotnet build
   ```
   The solution should build successfully (warnings are OK, errors are not).
3. Run the application:
   ```
   dotnet run --project EventTicketing
   ```
   You should see output from the 5 scenarios (the values will be wrong — that's expected, the bugs are intentional).
4. Run the tests:
   ```
   dotnet test
   ```
   Some tests will fail — that's expected.
