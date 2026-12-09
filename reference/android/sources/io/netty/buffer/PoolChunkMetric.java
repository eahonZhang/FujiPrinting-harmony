package io.netty.buffer;

/* loaded from: classes.dex */
public interface PoolChunkMetric {
    int chunkSize();

    int freeBytes();

    int usage();
}
