package com.peluware.licensingfy.utils;


import com.peluware.domain.Page;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class PageUtils {
    private PageUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static <T, R> Page<R> map(Page<T> original, Function<T, R> mapper) {
        var result = mapContent(original, mapper);
        return new Page<>(result, original.getPagination(), original.getSort(), original.getTotalElements());
    }

    public static <T, R> List<R> mapContent(Page<T> original, Function<T, R> mapper) {
        return original.getContent().stream()
                .map(mapper)
                .toList();
    }

    public static <T> void forEach(Page<T> original, Consumer<T> consumer) {
        original.getContent().forEach(consumer);
    }
}
