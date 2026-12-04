
package ru.yandex.concurrency;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParallelArraySummerTest {

    @Test
    void shouldReuseBarrierForTwoArrays() throws Exception {
        ParallelArraySummer summer = new ParallelArraySummer(3);

        int[] first = {1, 2, 3, 4, 5, 6};
        int[] second = {10, 20, 30, 40, 50};

        long firstResult = summer.sum(first);
        long secondResult = summer.sum(second);

        assertEquals(21L, firstResult);
        assertEquals(150L, secondResult);
    }

    @Test
    void shouldHandleEmptyArrayAfterNonEmptyArray() throws Exception {
        ParallelArraySummer summer = new ParallelArraySummer(3);

        assertEquals(60L,
                summer.sum(new int[]{10, 20, 30}));

        assertEquals(0L,
                summer.sum(new int[]{}));
    }

    @Test
    void shouldHandleMoreThreadsThanElements() throws Exception {
        ParallelArraySummer summer = new ParallelArraySummer(4);

        assertEquals(30L,
                summer.sum(new int[]{10, 20}));
    }

    @Test
    void shouldRejectInvalidThreadCount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ParallelArraySummer(0)
        );
    }
}
