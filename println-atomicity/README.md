# Can another thread interrupt System.out.println()?

[One thread](src/main/java/com/github/behaviorforge/javalab/printlnatomicity/LongLineWriter.java) prints 16 long lines, one call per line.

```java
String line = "[" + "A".repeat(256 * 1024) + "]";
System.out.println(line);
```

Why 256 KiB of A's? A line this long can take several OS writes, giving the other thread a chance to write between them.

A second thread writes `<MARKER>` followed by a newline 10,000 times to the same stdout.
The two runs differ in how this thread writes each marker.

- [PrintlnMarkerWriter](src/main/java/com/github/behaviorforge/javalab/printlnatomicity/PrintlnMarkerWriter.java) calls `System.out.println("<MARKER>")`.
- [FileOutputStreamMarkerWriter](src/main/java/com/github/behaviorforge/javalab/printlnatomicity/FileOutputStreamMarkerWriter.java) calls `stdout.write(marker)` on a `FileOutputStream` opened on `FileDescriptor.out`.

## Run with Docker

From `println-atomicity/` or the repository root on Linux or macOS, run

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

**YES** means a marker interrupted a line. **NO** means all 16 lines arrived
intact in this run. Thread scheduling and pipe buffering can change the result.

## Inspect the full output

To print every character from both writers (about 8 MiB), run

```bash
docker compose run --rm -T --build -e FULL_OUTPUT=true java21
```

Look for `A<MARKER>`. Here is a short excerpt from an actual run.

```text
AAAAAAAA<MARKER>
AAAAAAAA
```

The marker and its newline landed inside a single string. Your terminal may
wrap long lines or discard earlier output. To search the complete stream, add
`> /tmp/println-output.txt` to the command and open the file in an editor.
The verdicts stay on stderr and describe the exact bytes printed in this run.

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
Choose **Java Lab: Println atomicity (full stdout, 8 MiB)** for the full output.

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

For full output, add `FULL_OUTPUT=true` immediately after the pipe, before `java`.
