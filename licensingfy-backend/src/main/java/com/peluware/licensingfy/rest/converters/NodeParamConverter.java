package com.peluware.licensingfy.rest.converters;

import cz.jirutka.rsql.parser.RSQLParser;
import cz.jirutka.rsql.parser.ast.Node;
import jakarta.ws.rs.ext.ParamConverter;

public record NodeParamConverter(RSQLParser rsqlParser) implements ParamConverter<Node> {

    @Override
    public Node fromString(String value) {
        return rsqlParser.parse(value);
    }

    @Override
    public String toString(Node value) {
        return value.toString();
    }
}
