package com.github.behaviorforge.javalab.printlnatomicity;

import java.nio.charset.StandardCharsets;

class Check {
    public static void main(String[] args) throws Exception {
        System.out.println("Java " + System.getProperty("java.runtime.version"));
        for (String mode : new String[]{"shared", "raw"}) {
            var child = new ProcessBuilder(System.getProperty("java.home") + "/bin/java",
                    "-cp", System.getProperty("java.class.path"), Mix.class.getName(), mode)
                    .redirectError(ProcessBuilder.Redirect.INHERIT).start();
            var data = new String(child.getInputStream().readAllBytes(), StandardCharsets.US_ASCII);
            if (child.waitFor() != 0) throw new IllegalStateException(mode + " writer failed");
            check(mode, data);
        }
    }

    static void check(String mode, String data) {
        String newline = System.lineSeparator();
        String marker = Mix.MARKER + newline;
        String line = Mix.LINE + newline;
        String clean = data.replace(marker, "");
        int markers = (data.length() - clean.length()) / marker.length();
        if (markers != Mix.MARKERS || !clean.equals(line.repeat(Mix.LINES))) {
            throw new AssertionError(mode + ": invalid output (" + markers + " markers)");
        }
        int intact = 0;
        int offset = 0;
        int firstSplit = -1;
        for (int i = 0; i < Mix.LINES; i++) {
            int start = data.indexOf('[', offset);
            if (data.startsWith(line, start)) intact++;
            else if (firstSplit < 0) firstSplit = data.indexOf(marker, start);
            offset = data.indexOf(']', start) + 1;
        }
        System.out.printf("%n%s%nIntact lines: %d/%d%nSplit lines: %d/%d%nMarkers: %d%n",
                mode.toUpperCase(java.util.Locale.ROOT), intact, Mix.LINES,
                Mix.LINES - intact, Mix.LINES, markers);
        if (intact < Mix.LINES) {
            int end = firstSplit;
            while (data.startsWith(marker, end)) end += marker.length();
            int count = (end - firstSplit) / marker.length();
            String excerpt = data.substring(Math.max(0, firstSplit - 8), firstSplit)
                    + (count == 1 ? marker : "(<RAW>\\n x " + count + ")")
                    + data.substring(end, Math.min(data.length(), end + 8));
            System.out.println("First interruption:\n" + excerpt);
            if (mode.equals("shared")) throw new AssertionError("Shared println was split");
        } else if (mode.equals("raw")) {
            System.out.println("No split observed this run. Try again.");
        }
    }
}
