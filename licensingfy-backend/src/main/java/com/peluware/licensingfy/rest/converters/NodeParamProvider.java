package com.peluware.licensingfy.rest.converters;

import cz.jirutka.rsql.parser.RSQLParser;
import cz.jirutka.rsql.parser.ast.Node;
import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;
import jakarta.ws.rs.ext.Provider;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

@Provider
public class NodeParamProvider implements ParamConverterProvider {

    private final RSQLParser rsqlParser;

    public NodeParamProvider(RSQLParser rsqlParser) {
        this.rsqlParser = rsqlParser;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> ParamConverter<T> getConverter(Class<T> rawType, Type genericType, Annotation[] annotations) {
        if (rawType.equals(Node.class)) {
            return (ParamConverter<T>) new NodeParamConverter(rsqlParser);
        }
        return null;
    }
}
