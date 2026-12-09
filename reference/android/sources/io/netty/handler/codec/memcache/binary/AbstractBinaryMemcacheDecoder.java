package io.netty.handler.codec.memcache.binary;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.DecoderResult;
import io.netty.handler.codec.memcache.AbstractMemcacheObjectDecoder;
import io.netty.handler.codec.memcache.DefaultLastMemcacheContent;
import io.netty.handler.codec.memcache.DefaultMemcacheContent;
import io.netty.handler.codec.memcache.LastMemcacheContent;
import io.netty.handler.codec.memcache.MemcacheContent;
import io.netty.handler.codec.memcache.binary.BinaryMemcacheMessage;
import java.util.List;

/* loaded from: classes2.dex */
public abstract class AbstractBinaryMemcacheDecoder<M extends BinaryMemcacheMessage> extends AbstractMemcacheObjectDecoder {
    public static final int DEFAULT_MAX_CHUNK_SIZE = 8192;
    private int alreadyReadChunkSize;
    private final int chunkSize;
    private M currentMessage;
    private State state;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes2.dex */
    public enum State {
        READ_HEADER,
        READ_EXTRAS,
        READ_KEY,
        READ_CONTENT,
        BAD_MESSAGE
    }

    protected abstract M buildInvalidMessage();

    protected abstract M decodeHeader(ByteBuf byteBuf);

    protected AbstractBinaryMemcacheDecoder() {
        this(8192);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractBinaryMemcacheDecoder(int i) {
        this.state = State.READ_HEADER;
        if (i < 0) {
            throw new IllegalArgumentException("chunkSize must be a positive integer: " + i);
        }
        this.chunkSize = i;
    }

    /* renamed from: io.netty.handler.codec.memcache.binary.AbstractBinaryMemcacheDecoder$1, reason: invalid class name */
    /* loaded from: classes2.dex */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$io$netty$handler$codec$memcache$binary$AbstractBinaryMemcacheDecoder$State;

        static {
            int[] iArr = new int[State.values().length];
            $SwitchMap$io$netty$handler$codec$memcache$binary$AbstractBinaryMemcacheDecoder$State = iArr;
            try {
                iArr[State.READ_HEADER.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$memcache$binary$AbstractBinaryMemcacheDecoder$State[State.READ_EXTRAS.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$memcache$binary$AbstractBinaryMemcacheDecoder$State[State.READ_KEY.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$memcache$binary$AbstractBinaryMemcacheDecoder$State[State.READ_CONTENT.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$memcache$binary$AbstractBinaryMemcacheDecoder$State[State.BAD_MESSAGE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Removed duplicated region for block: B:19:0x00a8  */
    /* JADX WARN: Removed duplicated region for block: B:37:0x00d5 A[Catch: Exception -> 0x00e2, TryCatch #3 {Exception -> 0x00e2, blocks: (B:17:0x008e, B:21:0x00ab, B:24:0x00b0, B:27:0x00b7, B:29:0x00c2, B:30:0x00cd, B:33:0x00da, B:36:0x00c8, B:37:0x00d5), top: B:16:0x008e }] */
    /* JADX WARN: Removed duplicated region for block: B:44:0x0071 A[Catch: Exception -> 0x00ee, TryCatch #0 {Exception -> 0x00ee, blocks: (B:42:0x0069, B:44:0x0071, B:47:0x0078, B:48:0x0081), top: B:41:0x0069 }] */
    @Override // io.netty.handler.codec.ByteToMessageDecoder
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        short keyLength;
        int keyLength2;
        Object defaultMemcacheContent;
        int i = AnonymousClass1.$SwitchMap$io$netty$handler$codec$memcache$binary$AbstractBinaryMemcacheDecoder$State[this.state.ordinal()];
        try {
            try {
                try {
                    if (i == 1) {
                        try {
                            if (byteBuf.readableBytes() < 24) {
                                return;
                            }
                            resetDecoder();
                            this.currentMessage = decodeHeader(byteBuf);
                            this.state = State.READ_EXTRAS;
                        } catch (Exception e) {
                            resetDecoder();
                            list.add(invalidMessage(e));
                            return;
                        }
                    } else if (i != 2) {
                        if (i != 3) {
                            if (i != 4) {
                                if (i == 5) {
                                    byteBuf.skipBytes(actualReadableBytes());
                                    return;
                                } else {
                                    throw new Error("Unknown state reached: " + this.state);
                                }
                            }
                            keyLength2 = (this.currentMessage.totalBodyLength() - this.currentMessage.keyLength()) - this.currentMessage.extrasLength();
                            int readableBytes = byteBuf.readableBytes();
                            if (keyLength2 <= 0) {
                                list.add(LastMemcacheContent.EMPTY_LAST_CONTENT);
                            } else {
                                if (readableBytes == 0) {
                                    return;
                                }
                                int i2 = this.chunkSize;
                                if (readableBytes > i2) {
                                    readableBytes = i2;
                                }
                                int i3 = keyLength2 - this.alreadyReadChunkSize;
                                if (readableBytes > i3) {
                                    readableBytes = i3;
                                }
                                ByteBuf readRetainedSlice = byteBuf.readRetainedSlice(readableBytes);
                                int i4 = this.alreadyReadChunkSize + readableBytes;
                                this.alreadyReadChunkSize = i4;
                                if (i4 >= keyLength2) {
                                    defaultMemcacheContent = new DefaultLastMemcacheContent(readRetainedSlice);
                                } else {
                                    defaultMemcacheContent = new DefaultMemcacheContent(readRetainedSlice);
                                }
                                list.add(defaultMemcacheContent);
                                if (this.alreadyReadChunkSize < keyLength2) {
                                    return;
                                }
                            }
                            resetDecoder();
                            this.state = State.READ_HEADER;
                            return;
                        }
                        keyLength = this.currentMessage.keyLength();
                        if (keyLength > 0) {
                            if (byteBuf.readableBytes() < keyLength) {
                                return;
                            } else {
                                this.currentMessage.setKey(byteBuf.readRetainedSlice(keyLength));
                            }
                        }
                        list.add(this.currentMessage.retain());
                        this.state = State.READ_CONTENT;
                        keyLength2 = (this.currentMessage.totalBodyLength() - this.currentMessage.keyLength()) - this.currentMessage.extrasLength();
                        int readableBytes2 = byteBuf.readableBytes();
                        if (keyLength2 <= 0) {
                        }
                        resetDecoder();
                        this.state = State.READ_HEADER;
                        return;
                    }
                    keyLength2 = (this.currentMessage.totalBodyLength() - this.currentMessage.keyLength()) - this.currentMessage.extrasLength();
                    int readableBytes22 = byteBuf.readableBytes();
                    if (keyLength2 <= 0) {
                    }
                    resetDecoder();
                    this.state = State.READ_HEADER;
                    return;
                } catch (Exception e2) {
                    resetDecoder();
                    list.add(invalidChunk(e2));
                    return;
                }
                keyLength = this.currentMessage.keyLength();
                if (keyLength > 0) {
                }
                list.add(this.currentMessage.retain());
                this.state = State.READ_CONTENT;
            } catch (Exception e3) {
                resetDecoder();
                list.add(invalidMessage(e3));
                return;
            }
            byte extrasLength = this.currentMessage.extrasLength();
            if (extrasLength > 0) {
                if (byteBuf.readableBytes() < extrasLength) {
                    return;
                } else {
                    this.currentMessage.setExtras(byteBuf.readRetainedSlice(extrasLength));
                }
            }
            this.state = State.READ_KEY;
        } catch (Exception e4) {
            resetDecoder();
            list.add(invalidMessage(e4));
        }
    }

    private M invalidMessage(Exception exc) {
        this.state = State.BAD_MESSAGE;
        M buildInvalidMessage = buildInvalidMessage();
        buildInvalidMessage.setDecoderResult(DecoderResult.failure(exc));
        return buildInvalidMessage;
    }

    private MemcacheContent invalidChunk(Exception exc) {
        this.state = State.BAD_MESSAGE;
        DefaultLastMemcacheContent defaultLastMemcacheContent = new DefaultLastMemcacheContent(Unpooled.EMPTY_BUFFER);
        defaultLastMemcacheContent.setDecoderResult(DecoderResult.failure(exc));
        return defaultLastMemcacheContent;
    }

    @Override // io.netty.handler.codec.ByteToMessageDecoder, io.netty.channel.ChannelInboundHandlerAdapter, io.netty.channel.ChannelInboundHandler
    public void channelInactive(ChannelHandlerContext channelHandlerContext) throws Exception {
        super.channelInactive(channelHandlerContext);
        resetDecoder();
    }

    protected void resetDecoder() {
        M m = this.currentMessage;
        if (m != null) {
            m.release();
            this.currentMessage = null;
        }
        this.alreadyReadChunkSize = 0;
    }
}
