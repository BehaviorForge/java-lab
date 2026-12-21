package com.github.behaviorforge.javalab.printlnatomicity;

class PrintlnMarkerWriter {
    public static void main(String[] args) throws InterruptedException {
        var lines = new LongLineWriter();
        lines.start();

        for (int i = 0; i < 10_000; i++) {
            System.out.println("<MARKER>");
        }

        lines.join();
        if (System.out.checkError()) throw new IllegalStateException("stdout failed");
    }
}
