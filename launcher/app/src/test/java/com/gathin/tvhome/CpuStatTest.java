package com.gathin.tvhome;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for MainActivity.parseProcStatLine - the pure /proc/stat delta parser.
 *
 * The 200 ms wait that used to force a second sample on resume landed in the system draw-burst and
 * produced falsely high CPU figures on idle devices. The first sample now omits CPU until the next
 * ten-second poll provides a real delta.
 */
public class CpuStatTest {
    private static final String IDLE_LINE = "cpu  100 10 50 9000 20 5 5 0";

    @Test
    public void firstSampleReturnsMinus1_notABusyFigure() {
        long[] r = MainActivity.parseProcStatLine(IDLE_LINE, -1, -1);
        assertNotNull(r);
        assertEquals(-1L, r[2]);
    }

    @Test
    public void secondSampleComputesCorrectBusyPercent() {
        long[] first = MainActivity.parseProcStatLine(IDLE_LINE, -1, -1);
        String line2 = "cpu  110 10 55 9900 20 5 5 0";
        long[] second = MainActivity.parseProcStatLine(line2, first[0], first[1]);
        assertNotNull(second);
        assertEquals(2L, second[2]);
    }

    @Test
    public void fullWindowBusyPercent_highLoad() {
        String line1 = "cpu  1000 0 0 1000 0 0 0 0";
        String line2 = "cpu  2000 0 0 2000 0 0 0 0";
        long[] first = MainActivity.parseProcStatLine(line1, -1, -1);
        long[] second = MainActivity.parseProcStatLine(line2, first[0], first[1]);
        assertNotNull(second);
        assertEquals(50L, second[2]);
    }

    @Test
    public void returnsNullOnShortLine() {
        assertNull(MainActivity.parseProcStatLine("cpu  100 50", -1, -1));
    }

    @Test
    public void returnsNullOnNonNumericFields() {
        assertNull(MainActivity.parseProcStatLine("cpu  abc 10 50 9000 0 0 0 0", -1, -1));
    }

    @Test
    public void clampsBusyPercentTo0_100() {
        String line1 = "cpu  1000 0 0 5000 0 0 0 0";
        String line2 = "cpu  2000 0 0 4000 0 0 0 0";
        long[] first = MainActivity.parseProcStatLine(line1, -1, -1);
        long[] second = MainActivity.parseProcStatLine(line2, first[0], first[1]);
        assertNotNull(second);
        assertTrue(second[2] >= 0 && second[2] <= 100);
    }
}
