package io.netty.handler.codec.http2;

/* loaded from: classes2.dex */
public interface Http2StreamFrame extends Http2Frame {
    int streamId();

    Http2StreamFrame streamId(int i);
}
