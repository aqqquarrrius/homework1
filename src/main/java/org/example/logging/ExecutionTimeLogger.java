package org.example.logging;

import java.lang.reflect.Method;
import java.util.function.Supplier;

public class ExecutionTimeLogger {

    public <T> T execute(Method method, Supplier<T> action) {
        if (!method.isAnnotationPresent(LogExecutionTime.class)) {
            return action.get();
        }

        String methodName = method.getName();
        System.out.println(methodName + " started");
        long startedAt = System.nanoTime();

        try {
            return action.get();
        } finally {
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            System.out.println(methodName + " finished, duration: " + durationMs + " ms");
        }
    }
}