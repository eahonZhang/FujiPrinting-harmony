package io.netty.channel.nio;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.Channel;
import io.netty.channel.ChannelConfig;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelMetadata;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelOutboundBuffer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.FileRegion;
import io.netty.channel.RecvByteBufAllocator;
import io.netty.channel.nio.AbstractNioChannel;
import io.netty.channel.socket.ChannelInputShutdownEvent;
import io.netty.channel.socket.ChannelInputShutdownReadComplete;
import io.netty.util.internal.StringUtil;
import java.io.IOException;
import java.nio.channels.SelectableChannel;
import java.nio.channels.SelectionKey;

/* loaded from: classes.dex */
public abstract class AbstractNioByteChannel extends AbstractNioChannel {
    private Runnable flushTask;
    private static final ChannelMetadata METADATA = new ChannelMetadata(false, 16);
    private static final String EXPECTED_TYPES = " (expected: " + StringUtil.simpleClassName((Class<?>) ByteBuf.class) + ", " + StringUtil.simpleClassName((Class<?>) FileRegion.class) + ')';

    protected abstract int doReadBytes(ByteBuf byteBuf) throws Exception;

    protected abstract int doWriteBytes(ByteBuf byteBuf) throws Exception;

    protected abstract long doWriteFileRegion(FileRegion fileRegion) throws Exception;

    protected boolean isInputShutdown0() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public abstract ChannelFuture shutdownInput();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractNioByteChannel(Channel channel, SelectableChannel selectableChannel) {
        super(channel, selectableChannel, 1);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // io.netty.channel.AbstractChannel
    public AbstractNioChannel.AbstractNioUnsafe newUnsafe() {
        return new NioByteUnsafe();
    }

    @Override // io.netty.channel.Channel
    public ChannelMetadata metadata() {
        return METADATA;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes.dex */
    public class NioByteUnsafe extends AbstractNioChannel.AbstractNioUnsafe {
        /* JADX INFO: Access modifiers changed from: protected */
        public NioByteUnsafe() {
            super();
        }

        private void closeOnRead(ChannelPipeline channelPipeline) {
            if (!AbstractNioByteChannel.this.isInputShutdown0()) {
                if (Boolean.TRUE.equals(AbstractNioByteChannel.this.config().getOption(ChannelOption.ALLOW_HALF_CLOSURE))) {
                    AbstractNioByteChannel.this.shutdownInput();
                    channelPipeline.fireUserEventTriggered((Object) ChannelInputShutdownEvent.INSTANCE);
                    return;
                } else {
                    close(voidPromise());
                    return;
                }
            }
            channelPipeline.fireUserEventTriggered((Object) ChannelInputShutdownReadComplete.INSTANCE);
        }

        private void handleReadException(ChannelPipeline channelPipeline, ByteBuf byteBuf, Throwable th, boolean z, RecvByteBufAllocator.Handle handle) {
            if (byteBuf != null) {
                if (byteBuf.isReadable()) {
                    AbstractNioByteChannel.this.readPending = false;
                    channelPipeline.fireChannelRead((Object) byteBuf);
                } else {
                    byteBuf.release();
                }
            }
            handle.readComplete();
            channelPipeline.fireChannelReadComplete();
            channelPipeline.fireExceptionCaught(th);
            if (z || (th instanceof IOException)) {
                closeOnRead(channelPipeline);
            }
        }

        /* JADX WARN: Can't wrap try/catch for region: R(8:1|(13:2|3|4|5|6|(4:45|46|47|(1:49))(2:8|9)|11|12|(1:14)|16|(1:23)|20|21)|11|12|(0)|16|(2:18|23)(1:24)|(1:(0))) */
        /* JADX WARN: Code restructure failed: missing block: B:25:0x0060, code lost:
        
            r1 = move-exception;
         */
        /* JADX WARN: Code restructure failed: missing block: B:26:0x0061, code lost:
        
            r5 = r1;
            r6 = r4;
            r4 = null;
         */
        /* JADX WARN: Code restructure failed: missing block: B:29:0x006f, code lost:
        
            handleReadException(r3, r4, r5, r6, r7);
         */
        /* JADX WARN: Code restructure failed: missing block: B:34:?, code lost:
        
            return;
         */
        /* JADX WARN: Code restructure failed: missing block: B:35:?, code lost:
        
            return;
         */
        /* JADX WARN: Code restructure failed: missing block: B:37:0x0082, code lost:
        
            r1 = move-exception;
         */
        /* JADX WARN: Code restructure failed: missing block: B:39:0x0087, code lost:
        
            if (r9.this$0.readPending == false) goto L39;
         */
        /* JADX WARN: Code restructure failed: missing block: B:42:0x008f, code lost:
        
            removeReadOp();
         */
        /* JADX WARN: Code restructure failed: missing block: B:43:0x0092, code lost:
        
            throw r1;
         */
        /* JADX WARN: Removed duplicated region for block: B:14:0x0050 A[Catch: all -> 0x0060, TRY_LEAVE, TryCatch #0 {all -> 0x0060, blocks: (B:12:0x0048, B:14:0x0050), top: B:11:0x0048 }] */
        @Override // io.netty.channel.nio.AbstractNioChannel.NioUnsafe
        /*
            Code decompiled incorrectly, please refer to instructions dump.
        */
        public final void read() {
            boolean z;
            Throwable th;
            ByteBuf byteBuf;
            boolean z2;
            ChannelConfig config = AbstractNioByteChannel.this.config();
            ChannelPipeline pipeline = AbstractNioByteChannel.this.pipeline();
            ByteBufAllocator allocator = config.getAllocator();
            RecvByteBufAllocator.Handle recvBufAllocHandle = recvBufAllocHandle();
            recvBufAllocHandle.reset(config);
            do {
                z = false;
                try {
                    ByteBuf allocate = recvBufAllocHandle.allocate(allocator);
                    try {
                        recvBufAllocHandle.lastBytesRead(AbstractNioByteChannel.this.doReadBytes(allocate));
                        if (recvBufAllocHandle.lastBytesRead() <= 0) {
                            allocate.release();
                            if (recvBufAllocHandle.lastBytesRead() < 0) {
                                z = true;
                            }
                        } else {
                            recvBufAllocHandle.incMessagesRead(1);
                            AbstractNioByteChannel.this.readPending = false;
                            pipeline.fireChannelRead((Object) allocate);
                        }
                        recvBufAllocHandle.readComplete();
                        pipeline.fireChannelReadComplete();
                        if (z) {
                            closeOnRead(pipeline);
                        }
                        if (AbstractNioByteChannel.this.readPending || config.isAutoRead()) {
                        }
                    } catch (Throwable th2) {
                        byteBuf = allocate;
                        z2 = false;
                        th = th2;
                    }
                } catch (Throwable th3) {
                    th = th3;
                    byteBuf = null;
                    z2 = false;
                }
                return;
            } while (recvBufAllocHandle.continueReading());
            recvBufAllocHandle.readComplete();
            pipeline.fireChannelReadComplete();
            if (z) {
            }
            if (AbstractNioByteChannel.this.readPending) {
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Code restructure failed: missing block: B:33:0x009f, code lost:
    
        incompleteWrite(r5);
     */
    /* JADX WARN: Code restructure failed: missing block: B:34:0x00a2, code lost:
    
        return;
     */
    @Override // io.netty.channel.AbstractChannel
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void doWrite(ChannelOutboundBuffer channelOutboundBuffer) throws Exception {
        int i = -1;
        boolean z = false;
        while (true) {
            Object current = channelOutboundBuffer.current();
            if (current == null) {
                clearOpWrite();
                return;
            }
            long j = 0;
            boolean z2 = true;
            if (current instanceof ByteBuf) {
                ByteBuf byteBuf = (ByteBuf) current;
                if (byteBuf.readableBytes() == 0) {
                    channelOutboundBuffer.remove();
                } else {
                    if (i == -1) {
                        i = config().getWriteSpinCount();
                    }
                    int i2 = i - 1;
                    while (true) {
                        if (i2 < 0) {
                            break;
                        }
                        int doWriteBytes = doWriteBytes(byteBuf);
                        if (doWriteBytes == 0) {
                            z = true;
                            break;
                        }
                        j += doWriteBytes;
                        if (!byteBuf.isReadable()) {
                            break;
                        } else {
                            i2--;
                        }
                    }
                    z2 = false;
                    channelOutboundBuffer.progress(j);
                    if (!z2) {
                        break;
                    } else {
                        channelOutboundBuffer.remove();
                    }
                }
            } else if (current instanceof FileRegion) {
                FileRegion fileRegion = (FileRegion) current;
                boolean z3 = fileRegion.transferred() >= fileRegion.count();
                if (!z3) {
                    if (i == -1) {
                        i = config().getWriteSpinCount();
                    }
                    int i3 = i - 1;
                    long j2 = 0;
                    while (true) {
                        if (i3 < 0) {
                            z2 = z3;
                            break;
                        }
                        long doWriteFileRegion = doWriteFileRegion(fileRegion);
                        if (doWriteFileRegion == 0) {
                            z2 = z3;
                            z = true;
                            break;
                        } else {
                            j2 += doWriteFileRegion;
                            if (fileRegion.transferred() >= fileRegion.count()) {
                                break;
                            } else {
                                i3--;
                            }
                        }
                    }
                    channelOutboundBuffer.progress(j2);
                    z3 = z2;
                }
                if (!z3) {
                    break;
                } else {
                    channelOutboundBuffer.remove();
                }
            } else {
                throw new Error();
            }
        }
    }

    @Override // io.netty.channel.AbstractChannel
    protected final Object filterOutboundMessage(Object obj) {
        if (obj instanceof ByteBuf) {
            ByteBuf byteBuf = (ByteBuf) obj;
            return byteBuf.isDirect() ? obj : newDirectBuffer(byteBuf);
        }
        if (obj instanceof FileRegion) {
            return obj;
        }
        throw new UnsupportedOperationException("unsupported message type: " + StringUtil.simpleClassName(obj) + EXPECTED_TYPES);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final void incompleteWrite(boolean z) {
        if (z) {
            setOpWrite();
            return;
        }
        Runnable runnable = this.flushTask;
        if (runnable == null) {
            runnable = new Runnable() { // from class: io.netty.channel.nio.AbstractNioByteChannel.1
                @Override // java.lang.Runnable
                public void run() {
                    AbstractNioByteChannel.this.flush();
                }
            };
            this.flushTask = runnable;
        }
        eventLoop().execute(runnable);
    }

    protected final void setOpWrite() {
        SelectionKey selectionKey = selectionKey();
        if (selectionKey.isValid()) {
            int interestOps = selectionKey.interestOps();
            if ((interestOps & 4) == 0) {
                selectionKey.interestOps(interestOps | 4);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public final void clearOpWrite() {
        SelectionKey selectionKey = selectionKey();
        if (selectionKey.isValid()) {
            int interestOps = selectionKey.interestOps();
            if ((interestOps & 4) != 0) {
                selectionKey.interestOps(interestOps & (-5));
            }
        }
    }
}
