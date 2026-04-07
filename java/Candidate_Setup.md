# Candidate Setup -- Java Project

Complete these steps **before** the interview begins.

---

### 1. Install JDK 17+

- Download from [adoptium.net](https://adoptium.net/) -- select the latest **Temurin JDK 17** (or newer) installer for your platform.
- Run the installer. Ensure the option to **set JAVA_HOME** is checked.
- Verify in a **new** terminal:
  ```
  java --version
  ```

### 2. Install Apache Maven

- Download from [maven.apache.org/download.cgi](https://maven.apache.org/download.cgi) -- get the binary zip/tar.gz archive.
- Extract it to a directory (e.g., `C:\Program Files\Maven` on Windows or `/opt/maven` on macOS/Linux).
- Add the `bin` directory to your `PATH` environment variable.
- Verify in a **new** terminal:
  ```
  mvn --version
  ```
- **Alternatively**, if you have SDKMAN! installed:
  ```
  sdk install maven
  ```

### 3. Install Visual Studio Code

- Download from [code.visualstudio.com](https://code.visualstudio.com/) and install.

### 4. Install Required VS Code Extensions

Open VS Code, go to the Extensions panel (`Ctrl+Shift+X`), and install these:

| Extension | Publisher | Purpose |
|-----------|-----------|---------|
| **Extension Pack for Java** | Microsoft | Java language support, debugging, IntelliSense, Maven integration, test runner |
| **GitHub Copilot** | GitHub | AI code completions (inline suggestions) |
| **GitHub Copilot Chat** | GitHub | AI chat panel for explaining code, asking questions, debugging help |

> **Tip:** The Extension Pack for Java from Microsoft bundles several extensions including Language Support for Java, Debugger for Java, Test Runner for Java, Maven for Java, and Project Manager for Java.

### 5. Set Up GitHub Copilot (Free License)

1. **Create a GitHub account** (if you don't have one) at [github.com/signup](https://github.com/signup).
2. **Activate Copilot Free** at [github.com/github-copilot/signup](https://github.com/github-copilot/signup) -- choose the **Free** plan (no credit card required; includes 2,000 completions and 50 chat messages per month).
3. **Sign in to VS Code** -- after installing the GitHub Copilot extensions, click the Copilot icon in the bottom-right status bar -> **Sign in to GitHub** -> authorize in your browser.
4. **Verify it's working:**
   - Open any `.java` file and start typing -- you should see ghost-text suggestions (press `Tab` to accept).
   - Open Copilot Chat with `Ctrl+Alt+I` (or click the chat icon in the sidebar) -- ask a question to confirm it responds (please do not overuse if using a free license to keep quota available for the interview).

### 6. Build the Project

1. Open the `java/` folder in VS Code (**File -> Open Folder**).
2. VS Code should detect the Maven project and offer to import it -- click **Yes**.
3. Open a terminal in VS Code and run:
   ```
   mvn compile
   ```
   This will download dependencies and compile the project. The first run may take a minute.

### 7. Verify Setup

Run the application and tests to confirm your environment is working:

```
mvn compile exec:java
mvn test
```

Both commands should execute without environment errors (the tests are expected to fail -- that's part of the exercise).
