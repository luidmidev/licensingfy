package com.peluware.licensingfy.utils;

import cz.jirutka.rsql.parser.ast.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * DSL declarativo para construir árboles RSQL (Node)
 * usando los operadores definidos en RSQLOperators.
 */
public final class RSQL {

    private RSQL() {
        throw new IllegalStateException("Utility class");
    }

    // -----------------------------
    // 🔹 Operadores de comparación
    // -----------------------------

    public static Node eq(String path, Object value) {
        return new ComparisonNode(RSQLOperators.EQUAL, path, List.of(value.toString()));
    }

    public static Node ne(String path, Object value) {
        return new ComparisonNode(RSQLOperators.NOT_EQUAL, path, List.of(value.toString()));
    }

    public static Node gt(String path, Object value) {
        return new ComparisonNode(RSQLOperators.GREATER_THAN, path, List.of(value.toString()));
    }

    public static Node ge(String path, Object value) {
        return new ComparisonNode(RSQLOperators.GREATER_THAN_OR_EQUAL, path, List.of(value.toString()));
    }

    public static Node lt(String path, Object value) {
        return new ComparisonNode(RSQLOperators.LESS_THAN, path, List.of(value.toString()));
    }

    public static Node le(String path, Object value) {
        return new ComparisonNode(RSQLOperators.LESS_THAN_OR_EQUAL, path, List.of(value.toString()));
    }

    public static Node in(String path, Object... values) {
        return new ComparisonNode(RSQLOperators.IN, path, toStringList(values));
    }

    public static Node out(String path, Object... values) {
        return new ComparisonNode(RSQLOperators.NOT_IN, path, toStringList(values));
    }

    // -----------------------------
    // 🔹 Operadores lógicos
    // -----------------------------

    public static Node and(Node... nodes) {
        return nodesOf(AndNode::new, nodes);
    }

    public static Node or(Node... nodes) {
        return nodesOf(OrNode::new, nodes);
    }

    // -----------------------------
    // 🔹 Utilidades
    // -----------------------------

    private static List<String> toStringList(Object... values) {
        return Arrays.stream(values)
                .map(Object::toString)
                .toList();
    }

    private static Node nodesOf(Function<List<? extends Node>, ? extends LogicalNode> logicalNode, Node... nodes) {
        var list = new ArrayList<Node>();
        for (var node : nodes) {
            if (node != null) {
                list.add(node);
            }
        }
        if (list.size() == 1) {
            return list.getFirst();
        }
        return logicalNode.apply(list);
    }
}
