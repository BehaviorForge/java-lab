# Can another thread split a println() line?

[Mix](src/main/java/com/github/behaviorforge/javalab/printlnatomicity/Mix.java)
starts two writers in one JVM. The main thread prints 16 lines with one
`System.out.println(line)` per line. Each string contains 262,144 A's between
`[` and `]`. A second thread writes 10,000 `<RAW>` markers with line endings.

- **Shared** uses `System.out.println("<RAW>")` for each marker.
- **Raw** writes the marker bytes through a `FileOutputStream` on `FileDescriptor.out`.

The main thread waits for the first marker. Scheduling determines how much the writers overlap.

## Run in your browser

[Open in GitHub Codespaces](https://codespaces.new/BehaviorForge/java-lab)
and select **Terminal → Run Task → Java Lab: Println atomicity**.
Choose a JDK version and read the report in the terminal.
Use **Tasks: Rerun Last Task** to repeat the run on the same JDK.

## Run with Docker

Use Docker Compose on Linux or Docker Desktop on macOS, including Apple Silicon.
From the repository root, choose one service or run all four.

```bash
docker compose run --rm java21
docker compose run --rm java17
docker compose up
```

The other services are `java11` and `java25`. The first run downloads the
Temurin JDK images and compiles inside Docker. After editing the sources,
use `docker compose up --build`. No host JDK is required.

## Run locally

From the repository root on Linux or macOS with JDK 11+ on PATH, run

```bash
cd println-atomicity
classes=$(mktemp -d)
javac -d "$classes" src/main/java/com/github/behaviorforge/javalab/printlnatomicity/*.java &&
  java -cp "$classes" com.github.behaviorforge.javalab.printlnatomicity.Check
```

[Check](src/main/java/com/github/behaviorforge/javalab/printlnatomicity/Check.java)
starts a fresh JVM for each mode using the same Java installation and classpath.
It drains the child's stdout pipe before waiting for its exit. Stderr stays separate.
Only the report reaches the terminal.

## Observations

One Docker run on Linux arm64 under Colima produced this report.

```text
Java 21.0.13.1+2-LTS

SHARED
Intact lines: 16/16
Split lines: 0/16
Markers: 10000

RAW
Intact lines: 13/16
Split lines: 3/16
Markers: 10000
First interruption:
AAAAAAAA(<RAW>\n x 574)AAAAAAAA
```

The excerpt groups 574 consecutive markers. Each interrupted line counts once,
even if it contains several groups. Here are split counts from three runs per JDK.
The first Docker run also ran the logger case.

| Environment | Java runtime | Shared splits out of 16 | Raw splits out of 16 |
| --- | --- | --- | --- |
| Linux arm64, Temurin | 11.0.33.1+1 | 0, 0, 0 | 2, 1, 1 |
| Linux arm64, Temurin | 17.0.21.1+2 | 0, 0, 0 | 1, 4, 1 |
| Linux arm64, Temurin | 21.0.13.1+2-LTS | 0, 0, 0 | 2, 2, 2 |
| Linux arm64, Temurin | 25.0.5.1+2-LTS | 0, 0, 0 | 1, 2, 1 |
| macOS arm64, Corretto | 11.0.26+4-LTS | 0, 0, 0 | 3, 3, 5 |
| macOS arm64, Homebrew | 11.0.29+0 | 0, 0, 0 | 3, 7, 5 |
| macOS arm64, Homebrew | 17.0.17+0 | 0, 0, 0 | 12, 5, 6 |
| macOS arm64, Zulu | 21.0.9+10-LTS | 0, 0, 0 | 12, 16, 4 |
| macOS arm64, Homebrew | 25.0.1 | 0, 0, 0 | 5, 4, 5 |

## What the checker measures

The checker removes complete markers from a copy and verifies the marker count
and the entire remaining payload. It then checks each bracketed string **in the
original data**, including the line ending. A marker between `]` and the newline
counts as a split. A marker after the newline does not.

A failed child, a write error, missing markers, damaged data or a shared split
fails the run. A raw run with zero splits succeeds and reports that none were
observed. Try again to sample a different schedule.

## Why this can happen

OpenJDK 21 serializes writes through the same PrintStream with a per-instance lock.
For a plain [PrintStream in JDK 21](https://github.com/openjdk/jdk/blob/jdk-21%2B35/src/java.base/share/classes/java/io/PrintStream.java),
the default path uses [InternalLock](https://github.com/openjdk/jdk/blob/jdk-21%2B35/src/java.base/share/classes/jdk/internal/misc/InternalLock.java),
backed by a ReentrantLock. Subclasses can take a different path.
The corresponding String paths in [JDK 11](https://github.com/openjdk/jdk11u/blob/master/src/java.base/share/classes/java/io/PrintStream.java),
[JDK 17](https://github.com/openjdk/jdk17u/blob/master/src/java.base/share/classes/java/io/PrintStream.java)
and [JDK 25](https://github.com/openjdk/jdk25u/blob/master/src/java.base/share/classes/java/io/PrintStream.java)
use the instance monitor.

A single call can involve several OS writes as Java encodes and flushes the text.
A separate FileOutputStream can write to the same descriptor without acquiring
the PrintStream lock. The pipe can therefore receive marker bytes between chunks.

The [println(String) contract](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/io/PrintStream.html#println(java.lang.String))
does not guarantee one OS write or isolation from other writers to the descriptor.
The reader's speed, buffering, pipe capacity and scheduling all affect interleaving.
These counts neither prove atomicity nor predict behavior on a terminal or file.
