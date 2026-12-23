package com.snake.roguelike.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public class StatusEffectTest {
    @Test
    void testDecrementAndExpiration() {
        StatusEffect effect = new StatusEffect(EffectType.ICE_DRIFT, 10);

        assertEquals(EffectType.ICE_DRIFT, effect.type());
        assertEquals(10, effect.remainingTicks());
        assertFalse(effect.isExpired());

        assertThrows(IllegalArgumentException.class, () -> new StatusEffect(EffectType.ICE_DRIFT, -1));
        assertThrows(NullPointerException.class, () -> new StatusEffect(null, 5));
    }

    @Test
    void testDecayAndExpiration() {
        StatusEffect effect = new StatusEffect(EffectType.GHOST_MODE, 2);
        StatusEffect dec1 = effect.decrement();

        assertEquals(1, dec1.remainingTicks());
        assertFalse(dec1.isExpired());

        StatusEffect dec2 = dec1.decrement();

        assertEquals(0, dec2.remainingTicks());
        assertTrue(dec2.isExpired());
    }

    @Test
    void durationExtensionTest() {
        StatusEffect effect = new StatusEffect(EffectType.CHRONO_SLOW, 10);
        StatusEffect extended = effect.extend(20);

        assertEquals(30, extended.remainingTicks());
    }

    @Test
    void converterTest() {
        assertEquals(EffectType.INVERTED_CONTROLS, EffectType.fromDebuff(DebuffType.INVERTED_CONTROLS));
        assertEquals(EffectType.GHOST_MODE, EffectType.fromBonus(BonusType.GHOST_MODE));
        assertTrue(EffectType.INVERTED_CONTROLS.isDebuff());
        assertFalse(EffectType.GHOST_MODE.isDebuff());
    }
}