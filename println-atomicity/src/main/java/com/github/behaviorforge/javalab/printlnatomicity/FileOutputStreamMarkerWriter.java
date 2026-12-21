package com.github.behaviorforge.javalab.printlnatomicity;

import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;

class FileOutputStreamMarkerWriter {
    public static void main(String[] args) throws Exception {
        var stdout = new FileOutputStream(FileDescriptor.out);
        byte[] marker = "<MARKER>\n".getBytes(StandardCharsets.US_ASCII);

        var lines = new LongLineWriter();
        lines.start();

        for (int i = 0; i < 10_000; i++) {
            stdout.write(marker);
        }

        lines.join();
        if (System.out.checkError()) throw new IllegalStateException("stdout failed");
    }
}
