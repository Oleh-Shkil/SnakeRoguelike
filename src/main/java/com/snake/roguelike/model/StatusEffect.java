package com.snake.roguelike.model;

import java.util.Objects;

public record StatusEffect(EffectType type, int remainingTicks) {
    public StatusEffect(EffectType type, int remainingTicks) {
        this.type = Objects.requireNonNull(type);

        if (remainingTicks < 0) {
            throw new IllegalArgumentException("remainingTicks must be equal or more than 0");
        }

        this.remainingTicks = remainingTicks;
    }

    public StatusEffect decrement() {
        if (remainingTicks <= 0)
            return this;

        return new StatusEffect(this.type, this.remainingTicks - 1);
    }

    public boolean isExpired() {
        return remainingTicks <= 0;
    }

    public StatusEffect extend(int extraTicks) {
        return new StatusEffect(this.type, this.remainingTicks + extraTicks);
    }
}