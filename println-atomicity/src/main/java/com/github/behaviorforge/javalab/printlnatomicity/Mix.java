package com.github.behaviorforge.javalab.printlnatomicity;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;

class Mix {
    static final String LINE = "[" + "A".repeat(262144) + "]";
    static final String MARKER = "<RAW>";
    static final int LINES = 16;
    static final int MARKERS = 10_000;

    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !(args[0].equals("shared") || args[0].equals("raw"))) {
            throw new IllegalArgumentException("Expected shared or raw");
        }
        boolean shared = args[0].equals("shared");
        var stdout = new FileOutputStream(FileDescriptor.out);
        byte[] marker = (MARKER + System.lineSeparator()).getBytes(StandardCharsets.US_ASCII);
        var ready = new CountDownLatch(1);
        var task = new FutureTask<Void>(() -> {
            try {
                for (int i = 0; i < MARKERS; i++) {
                    if (shared) System.out.println(MARKER);
                    else stdout.write(marker);
                    if (i == 0) ready.countDown();
                }
            } finally {
                ready.countDown(); // Also unblock main if the first write fails.
            }
            return null;
        });
        var writer = new Thread(task);
        writer.start();
        ready.await();
        for (int i = 0; i < LINES; i++) System.out.println(LINE);
        task.get();
        if (System.out.checkError()) throw new IllegalStateException("stdout failed");
    }
}
