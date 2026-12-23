package com.snake.roguelike.model;

import java.util.ArrayDeque;
import java.util.Deque;

public class InputBuffer {
    private final Deque<Direction> buffer = new ArrayDeque<>(CAPACITY);
    public static final int CAPACITY = 2;
    private long droppedInputsCounter = 0;

    public boolean offer(Direction input, Direction snakeCurrentDirection){
        if (input == null)
            return false;

        Direction baseDirection = buffer.isEmpty() ? snakeCurrentDirection : buffer.peekLast();

        if (input.isOpposite(baseDirection) || input == baseDirection)
            return false;

        if (buffer.size() < 2){
            buffer.addLast(input);
            return true;
        }

        droppedInputsCounter++;
        return false;
    }

    public Direction poll(Direction fallback){
        if (!buffer.isEmpty())
            return buffer.pollFirst();
        else
            return fallback;
    }

    public long getDroppedInputsCounter() {
        return droppedInputsCounter;
    }

    public void clear() {
        buffer.clear();
        droppedInputsCounter = 0;
    }
}