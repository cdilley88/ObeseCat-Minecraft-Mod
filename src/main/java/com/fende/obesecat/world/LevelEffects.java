package com.fende.obesecat.world;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;

/** Register each static effect list once. Only the server thread mutates its entries. */
public final class LevelEffects<L> {
    public static final LevelEffects<ServerLevel> SERVER = new LevelEffects<>();

    private final List<Consumer<L>> unloaders = new ArrayList<>();

    LevelEffects() {}

    public synchronized <T> List<T> createList(Function<T, L> owner) {
        List<T> entries = new ArrayList<>();
        unloaders.add(level -> entries.removeIf(entry -> owner.apply(entry) == level));
        return entries;
    }

    public synchronized void unload(L level) {
        unloaders.forEach(remove -> remove.accept(level));
    }
}
