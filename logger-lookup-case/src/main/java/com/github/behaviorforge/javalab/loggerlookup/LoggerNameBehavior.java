package com.github.behaviorforge.javalab.loggerlookup;

import org.slf4j.Logger;

public final class LoggerNameBehavior {
    public static void main(String[] args) {
        System.err.println("Java " + System.getProperty("java.runtime.version"));
        System.err.println("Does lookupClass() return the runtime class or the class calling MethodHandles.lookup()?");

        NormalLoggerCase normal = new NormalLoggerCase();
        check(normal, "logger", normal.logger, NormalLoggerCase.class);

        DerivedLoggerCase derived = new DerivedLoggerCase();
        check(derived, "baseLogger", derived.baseLogger, BaseLoggerCase.class);
        check(derived, "implementationLogger", derived.implementationLogger, DerivedLoggerCase.class);

        System.err.println("PASS 3/3. The same DerivedLoggerCase instance has two logger names.");
    }

    private static void check(Object instance, String field, Logger logger, Class<?> declaredIn) {
        String expected = declaredIn.getName();
        String actual = logger.getName();
        System.err.printf("%n%s.%s declared in %s%n",
                instance.getClass().getSimpleName(), field, declaredIn.getSimpleName());
        System.err.println("  Expected  " + expected);
        System.err.println("  Actual    " + actual);
        logger.info("Message from {}.{}", instance.getClass().getSimpleName(), field);
        if (!expected.equals(actual)) {
            throw new AssertionError(field + " expected " + expected + ", got " + actual);
        }
    }
}
