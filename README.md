<div align="center">
  <img src="docs/java-lab.svg" width="82" height="82" alt="">
  <h1>Java Lab</h1>
  <p>Small, reproducible experiments in how Java behaves.</p>
  <p><a href="#predict-the-result">Predict the result</a> · <a href="#run-the-tests">Run the tests</a> · <a href="#add-an-experiment">Add an experiment</a></p>
</div>

## Predict the result

An abstract class and its subclass each create an SLF4J logger with the same expression.

```java
LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())
```

You create one `DerivedLoggerCase` and read both loggers. Does the inherited logger get the name of the base class or the subclass?

<details>
<summary>Reveal the two names and the reason</summary>

| Field on the same instance | Value returned by `getName()` |
| --- | --- |
| `baseLogger` | `lab.lookup.cases.BaseLoggerCase` |
| `implementationLogger` | `lab.lookup.cases.DerivedLoggerCase` |

`MethodHandles.lookup()` captures the class that calls it. Each field initializer calls it in its own declaring class. Reading the inherited field through a subclass leaves that lookup unchanged.

</details>

[Explore the logger experiment](logger-lookup-case/README.md) · [Read the assertions](logger-lookup-case/src/test/java/lab/lookup/cases/LoggerNameBehaviorTest.java)

## Run the tests

Use JDK 17 or newer. The included Maven Wrapper downloads Maven on first use. The first build also needs network access for dependencies.

```sh
git clone https://github.com/BehaviorForge/java-lab.git
cd java-lab
./mvnw test
```

On Windows, run `mvnw.cmd test` from Command Prompt. With Maven installed, you can also run `mvn test`.

The two JUnit tests check the inherited and directly declared loggers, plus a standalone class. A passing run ends with `BUILD SUCCESS`. The assertions check the names without printing them.

**Try a variation.** In [BaseLoggerCase](logger-lookup-case/src/test/java/lab/lookup/cases/BaseLoggerCase.java), replace `MethodHandles.lookup().lookupClass()` with `getClass()`. Predict which assertion will fail, then run `./mvnw -pl logger-lookup-case test`. Undo the change when you finish.

## Add an experiment

1. Open an issue with one question and your prediction.
2. Create a top-level Maven module and register it in [pom.xml](pom.xml).
3. Add a runnable test and a short README explaining the result and any JDK assumptions.
4. Link the experiment here and open a pull request that closes the issue.
