package org.example.logging;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExecutionTimeLoggerTest {

    @Test
    void shouldLogFinishWhenActionThrows() throws NoSuchMethodException {
        Method method = ExecutionTimeLoggerTest.class.getDeclaredMethod("timedMethod");
        ExecutionTimeLogger logger = new ExecutionTimeLogger();
        IllegalStateException expected = new IllegalStateException("Ошибка расчёта");

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try (PrintStream capturedOut = new PrintStream(output)) {
            System.setOut(capturedOut);

            IllegalStateException actual = assertThrows(
                IllegalStateException.class,
                () -> logger.execute(method, () -> {
                    throw expected;
                })
            );

            assertSame(expected, actual);
        } finally {
            System.setOut(originalOut);
        }

        assertTrue(output.toString().contains("timedMethod finished, duration: "));
    }

    @LogExecutionTime
    private void timedMethod() {
    }
}