package io.netty.handler.codec.compression;

import com.jcraft.jzlib.Inflater;
import com.jcraft.jzlib.JZlib;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import java.util.List;

/* loaded from: classes2.dex */
public class JZlibDecoder extends ZlibDecoder {
    private byte[] dictionary;
    private volatile boolean finished;
    private final Inflater z;

    public JZlibDecoder() {
        this(ZlibWrapper.ZLIB);
    }

    public JZlibDecoder(ZlibWrapper zlibWrapper) {
        Inflater inflater = new Inflater();
        this.z = inflater;
        if (zlibWrapper == null) {
            throw new NullPointerException("wrapper");
        }
        int init = inflater.init(ZlibUtil.convertWrapperType(zlibWrapper));
        if (init != 0) {
            ZlibUtil.fail(inflater, "initialization failure", init);
        }
    }

    public JZlibDecoder(byte[] bArr) {
        Inflater inflater = new Inflater();
        this.z = inflater;
        if (bArr == null) {
            throw new NullPointerException("dictionary");
        }
        this.dictionary = bArr;
        int inflateInit = inflater.inflateInit(JZlib.W_ZLIB);
        if (inflateInit != 0) {
            ZlibUtil.fail(inflater, "initialization failure", inflateInit);
        }
    }

    @Override // io.netty.handler.codec.compression.ZlibDecoder
    public boolean isClosed() {
        return this.finished;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Code restructure failed: missing block: B:56:0x00b6, code lost:
    
        r8.finished = true;
        r8.z.inflateEnd();
     */
    @Override // io.netty.handler.codec.ByteToMessageDecoder
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void decode(ChannelHandlerContext channelHandlerContext, ByteBuf byteBuf, List<Object> list) throws Exception {
        if (this.finished) {
            byteBuf.skipBytes(byteBuf.readableBytes());
            return;
        }
        int readableBytes = byteBuf.readableBytes();
        if (readableBytes == 0) {
            return;
        }
        try {
            this.z.avail_in = readableBytes;
            if (byteBuf.hasArray()) {
                this.z.next_in = byteBuf.array();
                this.z.next_in_index = byteBuf.arrayOffset() + byteBuf.readerIndex();
            } else {
                byte[] bArr = new byte[readableBytes];
                byteBuf.getBytes(byteBuf.readerIndex(), bArr);
                this.z.next_in = bArr;
                this.z.next_in_index = 0;
            }
            int i = this.z.next_in_index;
            int i2 = readableBytes << 1;
            ByteBuf heapBuffer = channelHandlerContext.alloc().heapBuffer(i2);
            while (true) {
                try {
                    this.z.avail_out = i2;
                    heapBuffer.ensureWritable(i2);
                    this.z.next_out = heapBuffer.array();
                    this.z.next_out_index = heapBuffer.arrayOffset() + heapBuffer.writerIndex();
                    int i3 = this.z.next_out_index;
                    int inflate = this.z.inflate(2);
                    int i4 = this.z.next_out_index - i3;
                    if (i4 > 0) {
                        heapBuffer.writerIndex(heapBuffer.writerIndex() + i4);
                    }
                    if (inflate != -5) {
                        if (inflate != 0) {
                            if (inflate == 1) {
                                break;
                            }
                            if (inflate == 2) {
                                byte[] bArr2 = this.dictionary;
                                if (bArr2 == null) {
                                    ZlibUtil.fail(this.z, "decompression failure", inflate);
                                } else {
                                    int inflateSetDictionary = this.z.inflateSetDictionary(bArr2, bArr2.length);
                                    if (inflateSetDictionary != 0) {
                                        ZlibUtil.fail(this.z, "failed to set the dictionary", inflateSetDictionary);
                                    }
                                }
                            } else {
                                ZlibUtil.fail(this.z, "decompression failure", inflate);
                            }
                        } else {
                            continue;
                        }
                    } else if (this.z.avail_in <= 0) {
                        break;
                    }
                } finally {
                    byteBuf.skipBytes(this.z.next_in_index - i);
                    if (heapBuffer.isReadable()) {
                        list.add(heapBuffer);
                    } else {
                        heapBuffer.release();
                    }
                }
            }
        } finally {
            this.z.next_in = null;
            this.z.next_out = null;
        }
    }
}
