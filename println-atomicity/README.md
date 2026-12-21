# Can another thread interrupt System.out.println()?

[One thread](src/main/java/com/github/behaviorforge/javalab/printlnatomicity/LongLineWriter.java) prints 16 long lines, one call per line.

```java
String line = "[" + "A".repeat(262144) + "]";
System.out.println(line);
```

A second thread writes `<MARKER>` followed by a newline 10,000 times to the same stdout.
The two runs differ in how this thread writes each marker.

- [PrintlnMarkerWriter](src/main/java/com/github/behaviorforge/javalab/printlnatomicity/PrintlnMarkerWriter.java) calls `System.out.println("<MARKER>")`.
- [FileOutputStreamMarkerWriter](src/main/java/com/github/behaviorforge/javalab/printlnatomicity/FileOutputStreamMarkerWriter.java) calls `stdout.write(marker)` on a `FileOutputStream` opened on `FileDescriptor.out`.

## Run with Docker

From the repository root on Linux or macOS with Docker Compose, run

```bash
docker compose run --rm --build java21
```

Replace `21` with `11`, `17` or `25`, or run `docker compose up --build` for all four.
No local JDK is required.

## Example output

One run on macOS arm64 with Zulu JDK 21 produced this output.

```text
Java 21.0.9+10-LTS | Marker writer: System.out.println
Line interruption detected: NO
Java 21.0.9+10-LTS | Marker writer: FileOutputStream.write
Line interruption detected: YES
```

**YES** means a marker interrupted a line. The checker prints only the verdict
for each writer. Here is a short excerpt captured directly from the pipe.

```text
AAAAAAAA<MARKER>
AAAAAAAA
```

**NO** means all 16 lines arrived intact in this run. Try again. Thread scheduling
and pipe buffering can change the result.

## Why can this happen?

OpenJDK 21 serializes writes through the same [PrintStream](https://github.com/openjdk/jdk/blob/jdk-21%2B35/src/java.base/share/classes/java/io/PrintStream.java)
with a per-instance lock. A long `println()` can take several OS writes.
The separate `FileOutputStream` bypasses that lock, so it can write between chunks.

The [Java API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/io/PrintStream.html#println(java.lang.String))
does not guarantee atomicity against other writers to the descriptor.

<details>
<summary>How the check works and which locks OpenJDK uses</summary>

[OutputChecker](src/main/java/com/github/behaviorforge/javalab/printlnatomicity/OutputChecker.java) reads stdout through a pipe.
It compares each line with the original string, including the brackets.
A marker just before the final newline also breaks the match. The checker
verifies all 10,000 markers and removes them to confirm the original data is intact.
A write failure, damaged output or an interruption with two calls through the same
`System.out` fails the experiment.

A plain OpenJDK 21 PrintStream normally uses [InternalLock](https://github.com/openjdk/jdk/blob/jdk-21%2B35/src/java.base/share/classes/jdk/internal/misc/InternalLock.java),
backed by ReentrantLock. Subclasses can behave differently. The corresponding
String paths in [11](https://github.com/openjdk/jdk11u/blob/master/src/java.base/share/classes/java/io/PrintStream.java),
[17](https://github.com/openjdk/jdk17u/blob/master/src/java.base/share/classes/java/io/PrintStream.java)
and [25](https://github.com/openjdk/jdk25u/blob/master/src/java.base/share/classes/java/io/PrintStream.java)
use the instance monitor.

</details>

## Run in your browser

[Open in GitHub Codespaces](https://codespaces.new/BehaviorForge/java-lab).
Choose **Terminal → Run Task → Java Lab: Println atomicity** and select a JDK.

## Run locally

From the repository root in Bash or Zsh on Linux or macOS with JDK 11+, run

```bash
cd println-atomicity
classes=$(mktemp -d)
pkg=com.github.behaviorforge.javalab.printlnatomicity
javac -d "$classes" src/main/java/com/github/behaviorforge/javalab/printlnatomicity/*.java
set -o pipefail
java -cp "$classes" $pkg.PrintlnMarkerWriter | java -cp "$classes" $pkg.OutputChecker System.out.println
java -cp "$classes" $pkg.FileOutputStreamMarkerWriter | java -cp "$classes" $pkg.OutputChecker FileOutputStream.write
```
