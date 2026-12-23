package com.snake.roguelike.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class InputBufferTest {
    @Test
    void testOfferNullAndSameDirection() {
        InputBuffer buffer = new InputBuffer();

        assertFalse(buffer.offer(null, Direction.RIGHT));
        assertFalse(buffer.offer(Direction.RIGHT, Direction.RIGHT));
        assertEquals(Direction.DOWN, buffer.poll(Direction.DOWN));
    }

    @Test
    void testRejectImmediateOppositeDirection() {
        InputBuffer buffer = new InputBuffer();

        assertFalse(buffer.offer(Direction.UP, Direction.DOWN));
    }

    @Test
    void testRejectOppositeToLastQueuedDirection() {
        InputBuffer buffer = new InputBuffer();

        assertTrue(buffer.offer(Direction.UP, Direction.RIGHT));
        assertFalse(buffer.offer(Direction.DOWN, Direction.RIGHT));
        assertEquals(Direction.UP, buffer.poll(Direction.RIGHT));
    }

    @Test
    void testDropNewestWhenFull() {
        InputBuffer buffer = new InputBuffer();

        assertTrue(buffer.offer(Direction.UP, Direction.RIGHT));
        assertTrue(buffer.offer(Direction.LEFT, Direction.RIGHT));
        assertFalse(buffer.offer(Direction.DOWN, Direction.RIGHT));
        assertEquals(1, buffer.getDroppedInputsCounter());
    }

    @Test
    void testClear() {
        InputBuffer buffer = new InputBuffer();

        buffer.offer(Direction.DOWN, Direction.RIGHT);
        buffer.offer(Direction.LEFT, Direction.RIGHT);
        buffer.offer(Direction.DOWN, Direction.LEFT);

        buffer.clear();

        assertEquals(0, buffer.getDroppedInputsCounter());
        assertEquals(Direction.RIGHT, buffer.poll(Direction.RIGHT));
    }
}