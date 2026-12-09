package io.netty.buffer;

/* loaded from: classes.dex */
public interface ByteBufAllocatorMetric {
    long usedDirectMemory();

    long usedHeapMemory();
}
