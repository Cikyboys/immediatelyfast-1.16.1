/*
 * ImmediatelyFast - https://github.com/RaphiMC/ImmediatelyFast
 * Copyright (C) 2023 RK_01/RaphiMC and contributors
 * Modified in December 2026: backported to Minecraft 1.16.1.
 * Licensed under the GNU LGPL, version 3 or later. See LICENSE.
 */
package net.raphimc.immediatelyfast.feature;

import it.unimi.dsi.fastutil.objects.Reference2ObjectLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import it.unimi.dsi.fastutil.objects.ReferenceSet;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class BatchableImmediate extends VertexConsumerProvider.Immediate {

    private static final BufferBuilder FALLBACK_BUFFER = new BufferBuilder(0);

    private final Reference2ObjectMap<RenderLayer, ReferenceSet<BufferBuilder>> fallbackBuffers = new Reference2ObjectLinkedOpenHashMap<>();
    private final ReferenceSet<RenderLayer> activeLayers = new ReferenceLinkedOpenHashSet<>();

    private boolean drawFallbackLayersFirst = false;

    public BatchableImmediate(final Map<RenderLayer, BufferBuilder> layerBuffers) {
        super(FALLBACK_BUFFER, layerBuffers);
    }

    @Override
    public VertexConsumer getBuffer(final RenderLayer layer) {
        final BufferBuilder bufferBuilder = this.getOrCreateBufferBuilder(layer);

        if (!this.drawFallbackLayersFirst) {
            final Optional<RenderLayer> newLayer = layer.asOptional();
            if (!this.currentLayer.equals(newLayer)) {
                if (this.currentLayer.isPresent() && !this.layerBuffers.containsKey(this.currentLayer.get())) {
                    this.drawFallbackLayersFirst = true;
                }
            }
            this.currentLayer = newLayer;
        }

        if (!bufferBuilder.isBuilding()) {
            bufferBuilder.begin(layer.getDrawMode(), layer.getVertexFormat());
            this.activeLayers.add(layer);
        }
        return bufferBuilder;
    }

    private void drawFallbackLayers() {
        this.currentLayer = Optional.empty();
        this.drawFallbackLayersFirst = false;

        final List<RenderLayer> layers = new ArrayList<>();
        for (RenderLayer layer : this.activeLayers) {
            if (!this.layerBuffers.containsKey(layer)) layers.add(layer);
        }
        // Stable sort: opaque layers first, translucent layers last
        layers.sort((a, b) -> Boolean.compare(a.translucent, b.translucent));
        for (RenderLayer layer : layers) {
            this.draw(layer);
        }
    }

    @Override
    public void draw() {
        if (this.activeLayers.isEmpty()) {
            this.currentLayer = Optional.empty();
            this.drawFallbackLayersFirst = false;
            return;
        }

        this.drawFallbackLayers();
        for (RenderLayer layer : this.layerBuffers.keySet()) {
            this.draw(layer);
        }
    }

    @Override
    public void draw(final RenderLayer layer) {
        if (this.drawFallbackLayersFirst) {
            this.drawFallbackLayers();
        }

        this.activeLayers.remove(layer);
        for (BufferBuilder bufferBuilder : this.getBufferBuilders(layer)) {
            layer.draw(bufferBuilder, 0, 0, 0);
        }
        this.fallbackBuffers.remove(layer);
    }

    private BufferBuilder getOrCreateBufferBuilder(final RenderLayer layer) {
        if (!sharesVertices(layer.getDrawMode())) {
            final BufferBuilder dedicated = this.layerBuffers.get(layer);
            if (dedicated != null) return dedicated;

            final ReferenceSet<BufferBuilder> existing = this.fallbackBuffers.get(layer);
            if (existing != null) return existing.iterator().next();
        }

        // Strips, loops and fans can't be appended to each other, so each gets its own buffer
        final BufferBuilder bufferBuilder = BufferBuilderPool.get();
        this.fallbackBuffers.computeIfAbsent(layer, k -> new ReferenceLinkedOpenHashSet<>()).add(bufferBuilder);
        return bufferBuilder;
    }

    private Set<BufferBuilder> getBufferBuilders(final RenderLayer layer) {
        final ReferenceSet<BufferBuilder> fallback = this.fallbackBuffers.get(layer);
        if (fallback != null) return fallback;

        final BufferBuilder dedicated = this.layerBuffers.get(layer);
        return dedicated != null ? Collections.singleton(dedicated) : Collections.<BufferBuilder>emptySet();
    }

    private static boolean sharesVertices(final int drawMode) {
        return drawMode == GL11.GL_LINE_LOOP || drawMode == GL11.GL_LINE_STRIP || drawMode == GL11.GL_TRIANGLE_STRIP
                || drawMode == GL11.GL_TRIANGLE_FAN || drawMode == GL11.GL_QUAD_STRIP || drawMode == GL11.GL_POLYGON;
    }

}
