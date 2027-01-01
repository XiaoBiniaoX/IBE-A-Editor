package com.github.franckyi.ibeeditor;

import com.github.franckyi.guapi.api.util.Predicates;
import com.github.franckyi.ibeeditor.common.item.ModifierValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EditorDataTest {
    @Test void probabilityIsFiniteAndInclusive() {
        for (String value : new String[]{"0", "0.125", "1"}) assertTrue(Predicates.isValidProbabilityInput(value), value);
        for (String value : new String[]{"", "NaN", "Infinity", "-0.01", "1.01"}) assertFalse(Predicates.isValidProbabilityInput(value), value);
    }

    @Test void durationSupportsInfiniteEffects() {
        for (String value : new String[]{"-1", "1", "2400"}) assertTrue(Predicates.isValidDurationInput(value), value);
        for (String value : new String[]{"", "0", "-2", "0.5", "2147483648"}) assertFalse(Predicates.isValidDurationInput(value), value);
    }

    @Test void modifierFieldsRespectNativeValues() {
        assertEquals("minecraft:attack_damage", ModifierValidator.normalizeAttributeName(" attack_damage "));
        assertEquals("other:bonus", ModifierValidator.normalizeAttributeName("other:bonus"));
        assertTrue(ModifierValidator.isValidAmount(-2.4));
        assertFalse(ModifierValidator.isValidAmount(Double.NaN));
        assertTrue(ModifierValidator.isValidOperation(2));
        assertFalse(ModifierValidator.isValidOperation(3));
    }
}
