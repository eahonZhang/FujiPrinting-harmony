package io.netty.handler.codec.http2;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.handler.codec.http.EmptyHttpHeaders;
import io.netty.handler.codec.http.FullHttpMessage;
import io.netty.handler.codec.http.HttpContent;
import io.netty.handler.codec.http.HttpHeaders;
import io.netty.handler.codec.http.HttpMessage;
import io.netty.handler.codec.http.LastHttpContent;
import io.netty.handler.codec.http2.Http2CodecUtil;
import io.netty.handler.codec.http2.HttpConversionUtil;
import io.netty.util.ReferenceCountUtil;

/* loaded from: classes2.dex */
public class HttpToHttp2ConnectionHandler extends Http2ConnectionHandler {
    private int currentStreamId;
    private final boolean validateHeaders;

    /* JADX INFO: Access modifiers changed from: protected */
    public HttpToHttp2ConnectionHandler(Http2ConnectionDecoder http2ConnectionDecoder, Http2ConnectionEncoder http2ConnectionEncoder, Http2Settings http2Settings, boolean z) {
        super(http2ConnectionDecoder, http2ConnectionEncoder, http2Settings);
        this.validateHeaders = z;
    }

    private int getStreamId(HttpHeaders httpHeaders) throws Exception {
        return httpHeaders.getInt(HttpConversionUtil.ExtensionHeaderNames.STREAM_ID.text(), connection().local().incrementAndGetNextStreamId());
    }

    /* JADX WARN: Code restructure failed: missing block: B:42:0x00c1, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:52:0x00af, code lost:
    
        if (r15 != false) goto L43;
     */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:32:0x009f A[Catch: all -> 0x00ac, TRY_LEAVE, TryCatch #2 {all -> 0x00ac, blocks: (B:30:0x008d, B:32:0x009f), top: B:29:0x008d }] */
    /* JADX WARN: Type inference failed for: r1v14, types: [io.netty.handler.codec.http.HttpHeaders] */
    /* JADX WARN: Type inference failed for: r2v7, types: [io.netty.handler.codec.http2.Http2Headers] */
    @Override // io.netty.handler.codec.http2.Http2ConnectionHandler, io.netty.channel.ChannelOutboundHandler
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void write(ChannelHandlerContext channelHandlerContext, Object obj, ChannelPromise channelPromise) {
        boolean z;
        EmptyHttpHeaders emptyHttpHeaders;
        EmptyHttp2Headers emptyHttp2Headers;
        boolean z2;
        boolean z3;
        if (!(obj instanceof HttpMessage) && !(obj instanceof HttpContent)) {
            channelHandlerContext.write(obj, channelPromise);
            return;
        }
        Http2CodecUtil.SimpleChannelPromiseAggregator simpleChannelPromiseAggregator = new Http2CodecUtil.SimpleChannelPromiseAggregator(channelPromise, channelHandlerContext.channel(), channelHandlerContext.executor());
        boolean z4 = true;
        try {
            Http2ConnectionEncoder encoder = encoder();
            if (obj instanceof HttpMessage) {
                HttpMessage httpMessage = (HttpMessage) obj;
                this.currentStreamId = getStreamId(httpMessage.headers());
                Http2Headers http2Headers = HttpConversionUtil.toHttp2Headers(httpMessage, this.validateHeaders);
                z = (obj instanceof FullHttpMessage) && !((FullHttpMessage) obj).content().isReadable();
                writeHeaders(channelHandlerContext, encoder, this.currentStreamId, httpMessage.headers(), http2Headers, z, simpleChannelPromiseAggregator);
            } else {
                z = false;
            }
            if (!z && (obj instanceof HttpContent)) {
                EmptyHttpHeaders emptyHttpHeaders2 = EmptyHttpHeaders.INSTANCE;
                EmptyHttp2Headers emptyHttp2Headers2 = EmptyHttp2Headers.INSTANCE;
                if (obj instanceof LastHttpContent) {
                    ?? trailingHeaders = ((LastHttpContent) obj).trailingHeaders();
                    emptyHttpHeaders = trailingHeaders;
                    emptyHttp2Headers = HttpConversionUtil.toHttp2Headers((HttpHeaders) trailingHeaders, this.validateHeaders);
                    z2 = true;
                } else {
                    emptyHttpHeaders = emptyHttpHeaders2;
                    emptyHttp2Headers = emptyHttp2Headers2;
                    z2 = false;
                }
                ByteBuf content = ((HttpContent) obj).content();
                try {
                    if (z2) {
                        if (emptyHttpHeaders.isEmpty()) {
                            z3 = true;
                            encoder.writeData(channelHandlerContext, this.currentStreamId, content, 0, z3, simpleChannelPromiseAggregator.newPromise());
                            if (!emptyHttpHeaders.isEmpty()) {
                                writeHeaders(channelHandlerContext, encoder, this.currentStreamId, emptyHttpHeaders, emptyHttp2Headers, true, simpleChannelPromiseAggregator);
                            }
                            z4 = false;
                        }
                    }
                    encoder.writeData(channelHandlerContext, this.currentStreamId, content, 0, z3, simpleChannelPromiseAggregator.newPromise());
                    if (!emptyHttpHeaders.isEmpty()) {
                    }
                    z4 = false;
                } catch (Throwable th) {
                    th = th;
                    z4 = false;
                    try {
                        onError(channelHandlerContext, th);
                        simpleChannelPromiseAggregator.setFailure(th);
                    } finally {
                        if (z4) {
                            ReferenceCountUtil.release(obj);
                        }
                        simpleChannelPromiseAggregator.doneAllocatingPromises();
                    }
                }
                z3 = false;
            }
        } catch (Throwable th2) {
            th = th2;
        }
    }

    private static void writeHeaders(ChannelHandlerContext channelHandlerContext, Http2ConnectionEncoder http2ConnectionEncoder, int i, HttpHeaders httpHeaders, Http2Headers http2Headers, boolean z, Http2CodecUtil.SimpleChannelPromiseAggregator simpleChannelPromiseAggregator) {
        http2ConnectionEncoder.writeHeaders(channelHandlerContext, i, http2Headers, httpHeaders.getInt(HttpConversionUtil.ExtensionHeaderNames.STREAM_DEPENDENCY_ID.text(), 0), httpHeaders.getShort(HttpConversionUtil.ExtensionHeaderNames.STREAM_WEIGHT.text(), (short) 16), false, 0, z, simpleChannelPromiseAggregator.newPromise());
    }
}
