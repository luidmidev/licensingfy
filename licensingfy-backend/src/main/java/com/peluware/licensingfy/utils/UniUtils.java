package com.peluware.licensingfy.utils;

import io.smallrye.mutiny.Uni;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public final class UniUtils {

    private UniUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    @SafeVarargs
    public static Uni<Void> chained(Supplier<? extends Uni<?>>... suppliers) {
        return chained(Arrays.asList(suppliers));
    }

    public static Uni<Void> chained(List<? extends Supplier<? extends Uni<?>>> suppliers) {
        Uni<Void> sequence = Uni.createFrom().voidItem();

        for (Supplier<? extends Uni<?>> supplier : suppliers) {
            sequence = sequence.chain(() -> supplier.get().replaceWithVoid());
        }

        return sequence;
    }


    @SafeVarargs
    public static Uni<Void> parallel(Supplier<? extends Uni<?>>... suppliers) {
        return parallel(Arrays.asList(suppliers));
    }

    public static Uni<Void> parallel(List<? extends Supplier<? extends Uni<?>>> suppliers) {
        var unis = suppliers.stream()
                .map(supplier -> supplier.get().replaceWithVoid())
                .toArray(Uni[]::new);

        // Combinamos todos en paralelo
        return Uni.combine().all().unis(unis)
                .discardItems(); // descartamos resultados, solo interesa la finalización
    }
}
