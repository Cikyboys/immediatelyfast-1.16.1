/*
 * ImmediatelyFast - https://github.com/RaphiMC/ImmediatelyFast
 * Copyright (C) 2023 RK_01/RaphiMC and contributors
 * Modified in December 2026: backported to Minecraft 1.16.1.
 * Licensed under the GNU LGPL, version 3 or later. See LICENSE.
 */
package net.raphimc.immediatelyfast.feature;

import net.minecraft.client.render.BufferBuilder;

import java.util.ArrayList;
import java.util.List;

public final class BufferBuilderPool {

    private static final List<Entry> POOL = new ArrayList<>();
    private static long lastCleanup = 0;

    private BufferBuilderPool() {
    }

    public static BufferBuilder get() {
        final long now = System.currentTimeMillis();
        if (now - lastCleanup > 5_000) {
            lastCleanup = now;
            // Dropped builders are freed by the garbage collector
            POOL.removeIf(e -> now - e.lastUsed > 120_000);
        }

        for (Entry entry : POOL) {
            if (!entry.builder.isBuilding()) {
                entry.lastUsed = now;
                return entry.builder;
            }
        }

        final Entry entry = new Entry(new BufferBuilder(256), now);
        POOL.add(entry);
        return entry.builder;
    }

    public static int getAllocatedSize() {
        return POOL.size();
    }

    private static final class Entry {
        private final BufferBuilder builder;
        private long lastUsed;

        private Entry(final BufferBuilder builder, final long lastUsed) {
            this.builder = builder;
            this.lastUsed = lastUsed;
        }
    }

}
