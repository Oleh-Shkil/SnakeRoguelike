package com.snake.roguelike.model;

public enum EffectType {
    INVERTED_CONTROLS,
    ICE_DRIFT,
    GHOST_MODE,
    CHRONO_SLOW;

    public static EffectType fromDebuff(DebuffType debuff) {
        return switch (debuff) {
            case INVERTED_CONTROLS -> INVERTED_CONTROLS;
            case ICE_DRIFT ->  ICE_DRIFT;
        };
    }

    public static EffectType fromBonus(BonusType bonus) {
        return switch (bonus) {
            case GHOST_MODE -> GHOST_MODE;
            case CHRONO_SLOW -> CHRONO_SLOW;
        };
    }

    boolean isDebuff() {
        return switch (this) {
            case INVERTED_CONTROLS, ICE_DRIFT -> true;
            case GHOST_MODE, CHRONO_SLOW -> false;
        };
    }
}
