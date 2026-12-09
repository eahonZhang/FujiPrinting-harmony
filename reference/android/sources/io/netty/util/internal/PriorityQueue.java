package io.netty.util.internal;

import java.util.Queue;

/* loaded from: classes2.dex */
public interface PriorityQueue<T> extends Queue<T> {
    boolean containsTyped(T t);

    void priorityChanged(T t);

    boolean removeTyped(T t);
}
