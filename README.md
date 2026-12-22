<div align="center">
  <img src="docs/java-lab.svg" width="82" height="82" alt="">
  <h1>Java Lab</h1>
  <p>Small, reproducible experiments in how Java behaves.</p>
  <p><a href="#predict-the-result">Predict the result</a> · <a href="#run-in-your-browser">Codespaces</a> · <a href="#run-with-docker">Docker</a> · <a href="#run-locally">Local JDK</a></p>
</div>

## Predict the result

### [Logger lookup](logger-lookup-case/README.md)

An abstract class and its subclass each create an SLF4J logger with the same expression.

```java
LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())
```

You create one `DerivedLoggerCase` and read both loggers. Does the inherited logger get the name of the base class or the subclass?

<details>
<summary>Reveal the two names and the reason</summary>

| Field on the same instance | Class used to name the logger |
| --- | --- |
| `baseLogger` | `BaseLoggerCase` |
| `implementationLogger` | `DerivedLoggerCase` |

`MethodHandles.lookup()` captures the class that calls it. Each field initializer calls it in its own declaring class. [The program](logger-lookup-case/src/main/java/com/github/behaviorforge/javalab/loggerlookup/LoggerNameBehavior.java) compares both fully qualified names and checks a standalone class as a control.

**Try a variation.** In [BaseLoggerCase](logger-lookup-case/src/main/java/com/github/behaviorforge/javalab/loggerlookup/BaseLoggerCase.java), replace `MethodHandles.lookup().lookupClass()` with `getClass()`. Predict which check will fail, rerun the example, then undo the change.

</details>

### [Println atomicity](println-atomicity/README.md)

One thread prints a long line in a single `System.out.println(line)` call. Another writes short markers to the same output. Can a marker appear inside the line? What changes if the second writer bypasses `System.out`?

<details>
<summary>Compare the two writers</summary>

With `System.out.println`, both threads use the same print stream. With `FileOutputStream.write`, the second thread writes directly to stdout and can interrupt a line.

Look for `Line interruption detected: YES` in the [output](println-atomicity/README.md#example-output). A `NO` only describes this run. You can also [inspect the full stdout](println-atomicity/README.md#inspect-the-full-output).

</details>

## Run in your browser

[![Open in GitHub Codespaces](https://github.com/codespaces/badge.svg)](https://codespaces.new/BehaviorForge/java-lab)

1. Create a codespace and select **Terminal → Run Build Task** to run both examples.
2. Choose JDK **11**, **17**, **21** or **25**. The first run downloads the Docker images.
3. Edit and save the sources. Use **Tasks: Rerun Last Task** in the Command Palette to reuse the selected JDK.

For a single experiment, use **Terminal → Run Task** and pick **Java Lab: Logger lookup** or **Java Lab: Println atomicity**.

## Run with Docker

Each experiment has its own `compose.yaml`. Inside either `logger-lookup-case/` or
`println-atomicity/`, use the same commands to run one JDK or all four.

```sh
docker compose run --rm --build java21
docker compose up --build
```

From the repository root, choose the experiment by service name. Replace `21` with `11`, `17` or `25` to compare runtimes.

```sh
docker compose run --rm --build logger21
docker compose run --rm --build java21
```

Use `docker compose up --build` for println on all four JDKs or `docker compose --profile logger up --build` for all eight combinations.

## Run locally

With JDK 11 or newer, run the logger checks from a fresh checkout.

```sh
git clone https://github.com/BehaviorForge/java-lab.git
cd java-lab
./mvnw test
```

The Maven Wrapper downloads Maven and dependencies on first use. On Windows, use `mvnw.cmd test` from Command Prompt. With Maven installed, `mvn test` also works. Look for `PASS 3/3` and `BUILD SUCCESS`.

The [println experiment](println-atomicity/README.md#run-locally) uses only `javac` and `java`. Run it separately from Maven.

## Add an experiment

1. Open an issue with one question and your prediction.
2. Create a top-level directory with a runnable example under `com.github.behaviorforge.javalab`. Register Maven modules in [pom.xml](pom.xml).
3. Document the command, observed results and limits. Use a named Compose profile for optional services.
4. Link the experiment here and open a pull request that closes the issue.
