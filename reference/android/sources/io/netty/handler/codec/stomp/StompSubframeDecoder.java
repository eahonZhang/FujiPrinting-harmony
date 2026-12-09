package io.netty.handler.codec.stomp;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.DecoderResult;
import io.netty.handler.codec.ReplayingDecoder;
import io.netty.handler.codec.TooLongFrameException;
import io.netty.util.internal.AppendableCharSequence;
import java.util.List;
import java.util.Locale;

/* loaded from: classes2.dex */
public class StompSubframeDecoder extends ReplayingDecoder<State> {
    private static final int DEFAULT_CHUNK_SIZE = 8132;
    private static final int DEFAULT_MAX_LINE_LENGTH = 1024;
    private int alreadyReadChunkSize;
    private long contentLength;
    private LastStompContentSubframe lastContent;
    private final int maxChunkSize;
    private final int maxLineLength;

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes2.dex */
    public enum State {
        SKIP_CONTROL_CHARACTERS,
        READ_HEADERS,
        READ_CONTENT,
        FINALIZE_FRAME_READ,
        BAD_FRAME,
        INVALID_CHUNK
    }

    public StompSubframeDecoder() {
        this(1024, DEFAULT_CHUNK_SIZE);
    }

    public StompSubframeDecoder(int i, int i2) {
        super(State.SKIP_CONTROL_CHARACTERS);
        this.contentLength = -1L;
        if (i <= 0) {
            throw new IllegalArgumentException("maxLineLength must be a positive integer: " + i);
        }
        if (i2 <= 0) {
            throw new IllegalArgumentException("maxChunkSize must be a positive integer: " + i2);
        }
        this.maxChunkSize = i2;
        this.maxLineLength = i;
    }

    /* renamed from: io.netty.handler.codec.stomp.StompSubframeDecoder$1, reason: invalid class name */
    /* loaded from: classes2.dex */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$io$netty$handler$codec$stomp$StompSubframeDecoder$State;

        static {
            int[] iArr = new int[State.values().length];
            $SwitchMap$io$netty$handler$codec$stomp$StompSubframeDecoder$State = iArr;
            try {
                iArr[State.SKIP_CONTROL_CHARACTERS.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$stomp$StompSubframeDecoder$State[State.READ_HEADERS.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$stomp$StompSubframeDecoder$State[State.BAD_FRAME.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$stomp$StompSubframeDecoder$State[State.READ_CONTENT.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$io$netty$handler$codec$stomp$StompSubframeDecoder$State[State.FINALIZE_FRAME_READ.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't wrap try/catch for region: R(6:1|(3:(8:(2:3|(9:5|(2:7|8)|10|11|(2:13|(2:15|16))(2:22|(1:24)(4:25|(1:27)|28|(4:30|(1:32)|33|(1:35)(2:36|37))(2:38|(1:40)(3:(1:42)(1:48)|43|(1:45)(2:46|47)))))|17|(1:19)|20|21))(1:66)|10|11|(0)(0)|17|(0)|20|21)|56|57)|52|53|54|(1:(0))) */
    /* JADX WARN: Code restructure failed: missing block: B:65:0x011c, code lost:
    
        r7 = e;
     */
    /* JADX WARN: Removed duplicated region for block: B:13:0x0053  */
    /* JADX WARN: Removed duplicated region for block: B:19:0x00eb A[Catch: Exception -> 0x0101, TryCatch #2 {Exception -> 0x0101, blocks: (B:11:0x0042, B:17:0x00e4, B:19:0x00eb, B:20:0x00ef, B:22:0x0058, B:25:0x005f, B:28:0x0064, B:30:0x006c, B:33:0x0074, B:35:0x0088, B:36:0x0095, B:38:0x009e, B:40:0x00b1, B:42:0x00b9, B:43:0x00c9, B:45:0x00d8, B:46:0x00f8, B:48:0x00c0), top: B:10:0x0042 }] */
    /* JADX WARN: Removed duplicated region for block: B:22:0x0058 A[Catch: Exception -> 0x0101, TryCatch #2 {Exception -> 0x0101, blocks: (B:11:0x0042, B:17:0x00e4, B:19:0x00eb, B:20:0x00ef, B:22:0x0058, B:25:0x005f, B:28:0x0064, B:30:0x006c, B:33:0x0074, B:35:0x0088, B:36:0x0095, B:38:0x009e, B:40:0x00b1, B:42:0x00b9, B:43:0x00c9, B:45:0x00d8, B:46:0x00f8, B:48:0x00c0), top: B:10:0x0042 }] */
    @Override // io.netty.handler.codec.ByteToMessageDecoder
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        StompCommand stompCommand;
        DefaultStompHeadersSubframe defaultStompHeadersSubframe;
        DefaultStompHeadersSubframe defaultStompHeadersSubframe2;
        int i;
        int writerIndex;
        int i2 = AnonymousClass1.$SwitchMap$io$netty$handler$codec$stomp$StompSubframeDecoder$State[state().ordinal()];
        try {
            try {
                if (i2 == 1) {
                    skipControlCharacters(byteBuf);
                    checkpoint(State.READ_HEADERS);
                } else if (i2 != 2) {
                    if (i2 == 3) {
                        byteBuf.skipBytes(actualReadableBytes());
                        return;
                    }
                    i = AnonymousClass1.$SwitchMap$io$netty$handler$codec$stomp$StompSubframeDecoder$State[state().ordinal()];
                    if (i != 4) {
                        int readableBytes = byteBuf.readableBytes();
                        if (readableBytes == 0) {
                            return;
                        }
                        int i3 = this.maxChunkSize;
                        if (readableBytes > i3) {
                            readableBytes = i3;
                        }
                        long j = this.contentLength;
                        if (j >= 0) {
                            int i4 = (int) (j - this.alreadyReadChunkSize);
                            if (readableBytes > i4) {
                                readableBytes = i4;
                            }
                            ByteBuf readBytes = ByteBufUtil.readBytes(channelHandlerContext.alloc(), byteBuf, readableBytes);
                            int i5 = this.alreadyReadChunkSize + readableBytes;
                            this.alreadyReadChunkSize = i5;
                            if (i5 >= this.contentLength) {
                                this.lastContent = new DefaultLastStompContentSubframe(readBytes);
                                checkpoint(State.FINALIZE_FRAME_READ);
                            } else {
                                list.add(new DefaultStompContentSubframe(readBytes));
                                return;
                            }
                        } else {
                            int indexOf = ByteBufUtil.indexOf(byteBuf, byteBuf.readerIndex(), byteBuf.writerIndex(), (byte) 0);
                            if (indexOf == byteBuf.readerIndex()) {
                                checkpoint(State.FINALIZE_FRAME_READ);
                            } else {
                                if (indexOf > 0) {
                                    writerIndex = indexOf - byteBuf.readerIndex();
                                } else {
                                    writerIndex = byteBuf.writerIndex() - byteBuf.readerIndex();
                                }
                                ByteBuf readBytes2 = ByteBufUtil.readBytes(channelHandlerContext.alloc(), byteBuf, writerIndex);
                                this.alreadyReadChunkSize += writerIndex;
                                if (indexOf > 0) {
                                    this.lastContent = new DefaultLastStompContentSubframe(readBytes2);
                                    checkpoint(State.FINALIZE_FRAME_READ);
                                } else {
                                    list.add(new DefaultStompContentSubframe(readBytes2));
                                    return;
                                }
                            }
                        }
                    } else if (i != 5) {
                        return;
                    }
                    skipNullCharacter(byteBuf);
                    if (this.lastContent == null) {
                        this.lastContent = LastStompContentSubframe.EMPTY_LAST_CONTENT;
                    }
                    list.add(this.lastContent);
                    resetDecoder();
                    return;
                }
                i = AnonymousClass1.$SwitchMap$io$netty$handler$codec$stomp$StompSubframeDecoder$State[state().ordinal()];
                if (i != 4) {
                }
                skipNullCharacter(byteBuf);
                if (this.lastContent == null) {
                }
                list.add(this.lastContent);
                resetDecoder();
                return;
            } catch (Exception e) {
                DefaultLastStompContentSubframe defaultLastStompContentSubframe = new DefaultLastStompContentSubframe(Unpooled.EMPTY_BUFFER);
                defaultLastStompContentSubframe.setDecoderResult(DecoderResult.failure(e));
                list.add(defaultLastStompContentSubframe);
                checkpoint(State.BAD_FRAME);
                return;
            }
            checkpoint(readHeaders(byteBuf, defaultStompHeadersSubframe2.headers()));
            list.add(defaultStompHeadersSubframe2);
        } catch (Exception e2) {
            e = e2;
            defaultStompHeadersSubframe = defaultStompHeadersSubframe2;
            if (defaultStompHeadersSubframe == null) {
                defaultStompHeadersSubframe = new DefaultStompHeadersSubframe(stompCommand);
            }
            defaultStompHeadersSubframe.setDecoderResult(DecoderResult.failure(e));
            list.add(defaultStompHeadersSubframe);
            checkpoint(State.BAD_FRAME);
            return;
        }
        stompCommand = StompCommand.UNKNOWN;
        defaultStompHeadersSubframe = null;
        stompCommand = readCommand(byteBuf);
        defaultStompHeadersSubframe2 = new DefaultStompHeadersSubframe(stompCommand);
    }

    private StompCommand readCommand(ByteBuf byteBuf) {
        StompCommand stompCommand;
        String readLine = readLine(byteBuf, this.maxLineLength);
        try {
            stompCommand = StompCommand.valueOf(readLine);
        } catch (IllegalArgumentException unused) {
            stompCommand = null;
        }
        if (stompCommand == null) {
            try {
                stompCommand = StompCommand.valueOf(readLine.toUpperCase(Locale.US));
            } catch (IllegalArgumentException unused2) {
            }
        }
        if (stompCommand != null) {
            return stompCommand;
        }
        throw new DecoderException("failed to read command from channel");
    }

    private State readHeaders(ByteBuf byteBuf, StompHeaders stompHeaders) {
        while (true) {
            String readLine = readLine(byteBuf, this.maxLineLength);
            if (readLine.isEmpty()) {
                break;
            }
            String[] split = readLine.split(":");
            if (split.length == 2) {
                stompHeaders.add((StompHeaders) split[0], split[1]);
            }
        }
        if (stompHeaders.contains(StompHeaders.CONTENT_LENGTH)) {
            long contentLength = getContentLength(stompHeaders, 0L);
            this.contentLength = contentLength;
            if (contentLength == 0) {
                return State.FINALIZE_FRAME_READ;
            }
        }
        return State.READ_CONTENT;
    }

    private static long getContentLength(StompHeaders stompHeaders, long j) {
        long j2 = stompHeaders.getLong(StompHeaders.CONTENT_LENGTH, j);
        if (j2 >= 0) {
            return j2;
        }
        throw new DecoderException(((Object) StompHeaders.CONTENT_LENGTH) + " must be non-negative");
    }

    private static void skipNullCharacter(ByteBuf byteBuf) {
        byte readByte = byteBuf.readByte();
        if (readByte == 0) {
            return;
        }
        throw new IllegalStateException("unexpected byte in buffer " + ((int) readByte) + " while expecting NULL byte");
    }

    private static void skipControlCharacters(ByteBuf byteBuf) {
        while (true) {
            byte readByte = byteBuf.readByte();
            if (readByte != 13 && readByte != 10) {
                byteBuf.readerIndex(byteBuf.readerIndex() - 1);
                return;
            }
        }
    }

    private static String readLine(ByteBuf byteBuf, int i) {
        AppendableCharSequence appendableCharSequence = new AppendableCharSequence(128);
        int i2 = 0;
        while (true) {
            byte readByte = byteBuf.readByte();
            if (readByte == 13) {
                if (byteBuf.readByte() == 10) {
                    return appendableCharSequence.toString();
                }
            } else {
                if (readByte == 10) {
                    return appendableCharSequence.toString();
                }
                if (i2 >= i) {
                    throw new TooLongFrameException("An STOMP line is larger than " + i + " bytes.");
                }
                i2++;
                appendableCharSequence.append((char) readByte);
            }
        }
    }

    private void resetDecoder() {
        checkpoint(State.SKIP_CONTROL_CHARACTERS);
        this.contentLength = -1L;
        this.alreadyReadChunkSize = 0;
        this.lastContent = null;
    }
}
