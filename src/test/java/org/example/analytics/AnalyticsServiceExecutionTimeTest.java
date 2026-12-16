package org.example.analytics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AnalyticsServiceExecutionTimeTest {
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService();
    }

    @Test
    void shouldReturnBigDecimalZero() {
        BigDecimal result = analyticsService.getMonthlySpendingByCategory(null, "FOOD");
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void shouldLogStartAndFinishForMonthlySpending() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try(PrintStream capturedOut = new PrintStream(output)) {
            System.setOut(capturedOut);
            analyticsService.getMonthlySpendingByCategory(null, "FOOD");
        } finally {
            System.setOut(originalOut);
        }
        String logs = output.toString();
        assertTrue(logs.contains("getMonthlySpendingByCategory started"));
        assertTrue(logs.contains("getMonthlySpendingByCategory finished, duration: "));
    }
}