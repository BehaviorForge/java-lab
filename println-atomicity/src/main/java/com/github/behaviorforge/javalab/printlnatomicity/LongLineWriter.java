package com.github.behaviorforge.javalab.printlnatomicity;

class LongLineWriter extends Thread {
    static final String LINE = "[" + "A".repeat(262144) + "]";
    static final int LINE_COUNT = 16;

    @Override
    public void run() {
        for (int i = 0; i < LINE_COUNT; i++) {
            System.out.println(LINE);
        }
    }
}
