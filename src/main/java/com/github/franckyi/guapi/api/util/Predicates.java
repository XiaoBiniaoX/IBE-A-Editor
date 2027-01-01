package com.github.franckyi.guapi.api.util;

import java.util.function.Consumer;
import java.util.function.Predicate;

public final class Predicates {
    public static final Predicate<String> IS_BYTE = tryPredicate(Byte::parseByte);
    public static final Predicate<String> IS_SHORT = tryPredicate(Short::parseShort);
    public static final Predicate<String> IS_INT = tryPredicate(Integer::parseInt);
    public static final Predicate<String> IS_LONG = tryPredicate(Long::parseLong);
    public static final Predicate<String> IS_FLOAT = tryPredicate(Float::parseFloat);
    public static final Predicate<String> IS_DOUBLE = tryPredicate(Double::parseDouble);

    public static Predicate<String> range(int min, int max) {
        return s -> {
            try {
                int i = Integer.parseInt(s);
                return i >= min && i < max;
            } catch (Exception e) {
                return false;
            }
        };
    }

    public static Predicate<String> tryPredicate(Consumer<String> action) {
        return s -> {
            try {
                action.accept(s);
                return true;
            } catch (Exception e) {
                return false;
            }
        };
    }

    public static boolean isValidProbabilityInput(String value) {
        try {
            float probability = Float.parseFloat(value);
            return Float.isFinite(probability) && probability >= 0.0F && probability <= 1.0F;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean isValidDurationInput(String value) {
        try {
            int duration = Integer.parseInt(value);
            return duration == -1 || duration > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
