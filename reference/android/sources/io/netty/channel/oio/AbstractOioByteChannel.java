package io.netty.channel.oio;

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
import io.netty.channel.socket.ChannelInputShutdownEvent;
import io.netty.util.internal.StringUtil;
import java.io.IOException;

/* loaded from: classes.dex */
public abstract class AbstractOioByteChannel extends AbstractOioChannel {
    private static final ChannelMetadata METADATA = new ChannelMetadata(false);
    private static final String EXPECTED_TYPES = " (expected: " + StringUtil.simpleClassName((Class<?>) ByteBuf.class) + ", " + StringUtil.simpleClassName((Class<?>) FileRegion.class) + ')';

    protected abstract int available();

    protected abstract int doReadBytes(ByteBuf byteBuf) throws Exception;

    protected abstract void doWriteBytes(ByteBuf byteBuf) throws Exception;

    protected abstract void doWriteFileRegion(FileRegion fileRegion) throws Exception;

    protected abstract boolean isInputShutdown();

    protected abstract ChannelFuture shutdownInput();

    /* JADX INFO: Access modifiers changed from: protected */
    public AbstractOioByteChannel(Channel channel) {
        super(channel);
    }

    @Override // io.netty.channel.Channel
    public ChannelMetadata metadata() {
        return METADATA;
    }

    private void closeOnRead(ChannelPipeline channelPipeline) {
        if (isOpen()) {
            if (Boolean.TRUE.equals(config().getOption(ChannelOption.ALLOW_HALF_CLOSURE))) {
                shutdownInput();
                channelPipeline.fireUserEventTriggered((Object) ChannelInputShutdownEvent.INSTANCE);
            } else {
                unsafe().close(unsafe().voidPromise());
            }
        }
    }

    private void handleReadException(ChannelPipeline channelPipeline, ByteBuf byteBuf, Throwable th, boolean z, RecvByteBufAllocator.Handle handle) {
        if (byteBuf != null) {
            if (byteBuf.isReadable()) {
                this.readPending = false;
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

    /* JADX WARN: Code restructure failed: missing block: B:101:0x004d, code lost:
    
        r2 = move-exception;
     */
    /* JADX WARN: Code restructure failed: missing block: B:102:0x004e, code lost:
    
        r5 = r2;
        r1 = r6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:103:0x00d9, code lost:
    
        r6 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:28:0x005a, code lost:
    
        r6 = true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:29:0x0052, code lost:
    
        r9 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:92:0x003e, code lost:
    
        if (r5.isReadable() != false) goto L22;
     */
    /* JADX WARN: Code restructure failed: missing block: B:93:0x0040, code lost:
    
        r5.release();
     */
    /* JADX WARN: Code restructure failed: missing block: B:97:0x0047, code lost:
    
        if (r7.lastBytesRead() >= 0) goto L18;
     */
    /* JADX WARN: Code restructure failed: missing block: B:98:0x004a, code lost:
    
        r9 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:99:0x004b, code lost:
    
        r5 = null;
     */
    /* JADX WARN: Removed duplicated region for block: B:44:0x00e2 A[DONT_GENERATE] */
    @Override // io.netty.channel.oio.AbstractOioChannel
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    protected void doRead() {
        Throwable th;
        boolean z;
        boolean z2;
        boolean isAutoRead;
        boolean isActive;
        boolean z3;
        ChannelConfig config = config();
        if (isInputShutdown() || !this.readPending) {
            return;
        }
        boolean z4 = false;
        this.readPending = false;
        ChannelPipeline pipeline = pipeline();
        ByteBufAllocator allocator = config.getAllocator();
        RecvByteBufAllocator.Handle recvBufAllocHandle = unsafe().recvBufAllocHandle();
        recvBufAllocHandle.reset(config);
        ByteBuf byteBuf = null;
        try {
            ByteBuf allocate = recvBufAllocHandle.allocate(allocator);
            boolean z5 = false;
            while (true) {
                try {
                    recvBufAllocHandle.lastBytesRead(doReadBytes(allocate));
                    z3 = true;
                    if (recvBufAllocHandle.lastBytesRead() <= 0) {
                        break;
                    }
                    try {
                        int available = available();
                        if (available <= 0) {
                            break;
                        }
                        if (!allocate.isWritable()) {
                            int capacity = allocate.capacity();
                            int maxCapacity = allocate.maxCapacity();
                            if (capacity == maxCapacity) {
                                recvBufAllocHandle.incMessagesRead(1);
                                this.readPending = false;
                                pipeline.fireChannelRead((Object) allocate);
                                allocate = recvBufAllocHandle.allocate(allocator);
                            } else if (allocate.writerIndex() + available > maxCapacity) {
                                allocate.capacity(maxCapacity);
                            } else {
                                allocate.ensureWritable(available);
                            }
                        }
                        if (!recvBufAllocHandle.continueReading()) {
                            break;
                        } else {
                            z5 = true;
                        }
                    } catch (Throwable th2) {
                        th = th2;
                        byteBuf = allocate;
                        z4 = true;
                        z = false;
                        th = th;
                        try {
                            handleReadException(pipeline, byteBuf, th, z, recvBufAllocHandle);
                        } finally {
                            if (this.readPending || config.isAutoRead() || (!z4 && isActive())) {
                                read();
                            }
                        }
                    }
                } catch (Throwable th3) {
                    th = th3;
                    byteBuf = allocate;
                    z4 = z5;
                }
            }
            if (allocate != null) {
                try {
                    if (allocate.isReadable()) {
                        this.readPending = false;
                        pipeline.fireChannelRead((Object) allocate);
                    } else {
                        allocate.release();
                    }
                } catch (Throwable th4) {
                    th = th4;
                    byteBuf = allocate;
                    th = th;
                    z4 = z5;
                    z = z3;
                    handleReadException(pipeline, byteBuf, th, z, recvBufAllocHandle);
                }
            } else {
                byteBuf = allocate;
            }
            if (z5) {
                try {
                    recvBufAllocHandle.readComplete();
                    pipeline.fireChannelReadComplete();
                } catch (Throwable th5) {
                    th = th5;
                    th = th;
                    z4 = z5;
                    z = z3;
                    handleReadException(pipeline, byteBuf, th, z, recvBufAllocHandle);
                    if (!z2) {
                        if (!isAutoRead) {
                            if (z4) {
                                return;
                            } else {
                                if (!isActive) {
                                    return;
                                }
                            }
                        }
                    }
                }
            }
            if (z3) {
                closeOnRead(pipeline);
            }
            if (!this.readPending && !config.isAutoRead() && (z5 || !isActive())) {
            }
        } catch (Throwable th6) {
            th = th6;
        }
    }

    @Override // io.netty.channel.AbstractChannel
    protected void doWrite(ChannelOutboundBuffer channelOutboundBuffer) throws Exception {
        while (true) {
            Object current = channelOutboundBuffer.current();
            if (current == null) {
                return;
            }
            if (current instanceof ByteBuf) {
                ByteBuf byteBuf = (ByteBuf) current;
                int readableBytes = byteBuf.readableBytes();
                while (readableBytes > 0) {
                    doWriteBytes(byteBuf);
                    int readableBytes2 = byteBuf.readableBytes();
                    channelOutboundBuffer.progress(readableBytes - readableBytes2);
                    readableBytes = readableBytes2;
                }
                channelOutboundBuffer.remove();
            } else if (current instanceof FileRegion) {
                FileRegion fileRegion = (FileRegion) current;
                long transferred = fileRegion.transferred();
                doWriteFileRegion(fileRegion);
                channelOutboundBuffer.progress(fileRegion.transferred() - transferred);
                channelOutboundBuffer.remove();
            } else {
                channelOutboundBuffer.remove(new UnsupportedOperationException("unsupported message type: " + StringUtil.simpleClassName(current)));
            }
        }
    }

    @Override // io.netty.channel.AbstractChannel
    protected final Object filterOutboundMessage(Object obj) throws Exception {
        if ((obj instanceof ByteBuf) || (obj instanceof FileRegion)) {
            return obj;
        }
        throw new UnsupportedOperationException("unsupported message type: " + StringUtil.simpleClassName(obj) + EXPECTED_TYPES);
    }
}
