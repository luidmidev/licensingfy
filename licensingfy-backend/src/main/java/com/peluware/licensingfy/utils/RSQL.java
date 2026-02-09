package com.peluware.licensingfy.utils;

import cz.jirutka.rsql.parser.ast.RSQLOperators;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * DSL declarativo para construir expresiones RSQL como String.
 */
public final class RSQL {

    private RSQL() {
        throw new IllegalStateException("Utility class");
    }

    // -----------------------------
    // 🔹 Operadores de comparación
    // -----------------------------

    public static String eq(String path, Object value) {
        return path + RSQLOperators.EQUAL + value;
    }

    public static String ne(String path, Object value) {
        return path + RSQLOperators.NOT_EQUAL + value;
    }

    public static String gt(String path, Object value) {
        return path + RSQLOperators.GREATER_THAN + value;
    }

    public static String ge(String path, Object value) {
        return path + RSQLOperators.GREATER_THAN_OR_EQUAL + value;
    }

    public static String lt(String path, Object value) {
        return path + RSQLOperators.LESS_THAN + value;
    }

    public static String le(String path, Object value) {
        return path + RSQLOperators.LESS_THAN_OR_EQUAL + value;
    }

    public static String in(String path, Object... values) {
        return path + RSQLOperators.IN + "(" + join(values) + ")";
    }

    public static String out(String path, Object... values) {
        return path + RSQLOperators.NOT_IN + "(" + join(values) + ")";
    }

    // -----------------------------
    // 🔹 Operadores lógicos
    // -----------------------------

    public static String and(String... expressions) {
        var expr = joinNonNull(expressions, ";");
        return wrapIfMany(expr);
    }

    public static String or(String... expressions) {
        var expr = joinNonNull(expressions, ",");
        return wrapIfMany(expr);
    }

    // -----------------------------
    // 🔹 Utilidades
    // -----------------------------

    private static String join(Object... values) {
        return Arrays.stream(values)
                .map(Object::toString)
                .collect(Collectors.joining(","));
    }

    private static String joinNonNull(String[] values, String delimiter) {
        return Arrays.stream(values)
                .filter(s -> s != null && !s.isBlank())
                .collect(Collectors.joining(delimiter));
    }

    private static String wrapIfMany(String expr) {
        return expr.contains(";") || expr.contains(",")
                ? "(" + expr + ")"
                : expr;
    }
}
