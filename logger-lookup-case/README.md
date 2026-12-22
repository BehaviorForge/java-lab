# Which class gives an inherited logger its name?

A single `DerivedLoggerCase` object has two logger fields. One is initialized
in its abstract superclass, the other in the subclass. Both use the same expression.

```java
LoggerFactory.getLogger(MethodHandles.lookup().lookupClass())
```

## Run the experiment

[Open in GitHub Codespaces](https://codespaces.new/BehaviorForge/java-lab)
and select **Terminal → Run Task → Java Lab: Logger lookup**.
Pick Java 11, 17, 21 or 25. Use **Tasks: Rerun Last Task** to repeat the run
on the same JDK after saving changes.

Inside `logger-lookup-case/`, run one JDK or all four with Docker Compose.

```bash
docker compose run --rm --build java21
docker compose up --build
```

From the repository root, use the logger service name instead.

```bash
docker compose run --rm --build logger21
```

Choose `logger11`, `logger17`, `logger21` or `logger25`. The original `logger`
service also runs Java 21. Docker caches the SLF4J dependencies separately
and uses the selected JDK to compile and run the example.

With JDK 11+ and Maven, run from the repository root

```bash
mvn -pl logger-lookup-case test
```

Maven runs the same [main method](src/main/java/com/github/behaviorforge/javalab/loggerlookup/LoggerNameBehavior.java)
during the test phase. You can also run it directly from your IDE. It compares
each logger's name with the expected class name and exits with an error on a mismatch.

## What to look for

The first check uses a standalone `NormalLoggerCase` as a control.
Compare the next two checks from a Docker run on Temurin 21.0.13.1+2-LTS.

```text
DerivedLoggerCase.baseLogger declared in BaseLoggerCase
  Expected  com.github.behaviorforge.javalab.loggerlookup.BaseLoggerCase
  Actual    com.github.behaviorforge.javalab.loggerlookup.BaseLoggerCase
[main] INFO com.github.behaviorforge.javalab.loggerlookup.BaseLoggerCase - Message from DerivedLoggerCase.baseLogger

DerivedLoggerCase.implementationLogger declared in DerivedLoggerCase
  Expected  com.github.behaviorforge.javalab.loggerlookup.DerivedLoggerCase
  Actual    com.github.behaviorforge.javalab.loggerlookup.DerivedLoggerCase
[main] INFO com.github.behaviorforge.javalab.loggerlookup.DerivedLoggerCase - Message from DerivedLoggerCase.implementationLogger
PASS 3/3. The same DerivedLoggerCase instance has two logger names.

Answer: lookupClass() returns the class that called MethodHandles.lookup().
For baseLogger, that class is BaseLoggerCase even though the object is a DerivedLoggerCase.
```

[MethodHandles.lookup()](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/invoke/MethodHandles.html#lookup())
identifies its caller. The inherited field's initializer executes in
`BaseLoggerCase`, even when constructing a `DerivedLoggerCase`. Moving the
lookup into a helper would change the caller to that helper.

SLF4J uses the supplied class to name the logger. The log prefix depends on
the backend and thread. This example uses SLF4J Simple and checks `getName()`
directly, so it also works when Maven changes the thread name.
