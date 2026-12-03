package com.sevenxair.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Solves two primary bottlenecks in custom Minecraft HUD clients:
 * 1. Per-module immediate draw calls + redundant GL blend/scissor state flips.
 * 2. Per-frame heap allocations (ByteBuffer / vertex arrays) triggering young-gen GC spikes.
 */
public final class RenderPipelineOptimizer {
    private static final int POOL_CAPACITY = 16;
    private static final int BUFFER_BYTES = 256 * 1024; // 256 KB off-heap vertex scratch
    private static final Deque<ByteBuffer> DIRECT_BUFFER_POOL = new ArrayDeque<>(POOL_CAPACITY);

    private static long lastHudFboTimestampNs = 0L;
    private static boolean hudDirty = true;
    private static final long HUD_CACHE_INTERVAL_NS = 16_666_667L; // 60Hz HUD FBO refresh while game renders 240+ FPS

    static {
        for (int i = 0; i < POOL_CAPACITY; i++) {
            DIRECT_BUFFER_POOL.push(ByteBuffer.allocateDirect(BUFFER_BYTES).order(ByteOrder.nativeOrder()));
        }
    }

    public static ByteBuffer acquireScratchBuffer() {
        ByteBuffer buf = DIRECT_BUFFER_POOL.pollFirst();
        if (buf == null) {
            return ByteBuffer.allocateDirect(BUFFER_BYTES).order(ByteOrder.nativeOrder());
        }
        buf.clear();
        return buf;
    }

    public static void releaseScratchBuffer(ByteBuffer buffer) {
        if (buffer != null && buffer.isDirect() && DIRECT_BUFFER_POOL.size() < POOL_CAPACITY) {
            buffer.clear();
            DIRECT_BUFFER_POOL.offerFirst(buffer);
        }
    }

    public static void markHudDirty() {
        hudDirty = true;
    }

    public static boolean shouldRedrawHudFbo(long nowNs) {
        if (hudDirty || (nowNs - lastHudFboTimestampNs) >= HUD_CACHE_INTERVAL_NS) {
            hudDirty = false;
            lastHudFboTimestampNs = nowNs;
            return true;
        }
        return false;
    }
}
