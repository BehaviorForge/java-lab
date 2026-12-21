package com.github.behaviorforge.javalab.printlnatomicity;

import java.nio.charset.StandardCharsets;
import java.util.Set;

class OutputChecker {
    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !Set.of("System.out.println", "FileOutputStream.write").contains(args[0])) {
            throw new IllegalArgumentException("Expected System.out.println or FileOutputStream.write");
        }
        String writer = args[0];
        String output = new String(System.in.readAllBytes(), StandardCharsets.US_ASCII);
        verifyOutput(output);

        long intact = output.lines().filter(LongLineWriter.LINE::equals).count();
        boolean interrupted = intact < LongLineWriter.LINE_COUNT;

        System.out.println("Java " + Runtime.version() + " | Marker writer: " + writer);
        System.out.println("Line interruption detected: " + (interrupted ? "YES" : "NO"));
        if (interrupted && writer.equals("System.out.println")) {
            throw new AssertionError("Two calls through System.out interleaved");
        }
    }

    private static void verifyOutput(String output) {
        long markers = output.lines().filter(line -> line.endsWith("<MARKER>")).count();
        String expected = (LongLineWriter.LINE + "\n").repeat(LongLineWriter.LINE_COUNT);
        if (markers != 10_000 || !output.replace("<MARKER>\n", "").equals(expected)) {
            throw new IllegalStateException("Missing markers or damaged output");
        }
    }
}
