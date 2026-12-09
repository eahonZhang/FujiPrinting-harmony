package io.netty.handler.ssl;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.base64.Base64;
import io.netty.handler.codec.base64.Base64Dialect;
import java.nio.ByteBuffer;
import kotlin.UByte;
import kotlin.UShort;
import kotlin.jvm.internal.ShortCompanionObject;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes2.dex */
public final class SslUtils {
    static final int NOT_ENCRYPTED = -2;
    static final int NOT_ENOUGH_DATA = -1;
    static final int SSL_CONTENT_TYPE_ALERT = 21;
    static final int SSL_CONTENT_TYPE_APPLICATION_DATA = 23;
    static final int SSL_CONTENT_TYPE_CHANGE_CIPHER_SPEC = 20;
    static final int SSL_CONTENT_TYPE_HANDSHAKE = 22;
    static final int SSL_RECORD_HEADER_LENGTH = 5;

    private static short unsignedByte(byte b) {
        return (short) (b & UByte.MAX_VALUE);
    }

    private static int unsignedShort(short s) {
        return s & UShort.MAX_VALUE;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Removed duplicated region for block: B:12:0x0028  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static int getEncryptedPacketLength(ByteBuf byteBuf, int i) {
        boolean z;
        int i2;
        int i3;
        boolean z2 = false;
        switch (byteBuf.getUnsignedByte(i)) {
            case 20:
            case 21:
            case 22:
            case 23:
                z = true;
                break;
            default:
                z = false;
                break;
        }
        if (!z) {
            z2 = z;
        } else if (byteBuf.getUnsignedByte(i + 1) == 3) {
            i2 = byteBuf.getUnsignedShort(i + 3) + 5;
            if (i2 > 5) {
                z2 = z;
            }
            if (!z2) {
                int i4 = (byteBuf.getUnsignedByte(i) & 128) != 0 ? 2 : 3;
                short unsignedByte = byteBuf.getUnsignedByte(i + i4 + 1);
                if (unsignedByte != 2 && unsignedByte != 3) {
                    return -2;
                }
                if (i4 == 2) {
                    i3 = (byteBuf.getShort(i) & ShortCompanionObject.MAX_VALUE) + 2;
                } else {
                    i3 = (byteBuf.getShort(i) & 16383) + 3;
                }
                i2 = i3;
                if (i2 <= i4) {
                    return -1;
                }
            }
            return i2;
        }
        i2 = 0;
        if (!z2) {
        }
        return i2;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static int getEncryptedPacketLength(ByteBuffer[] byteBufferArr, int i) {
        ByteBuffer byteBuffer = byteBufferArr[i];
        if (byteBuffer.remaining() >= 5) {
            return getEncryptedPacketLength(byteBuffer);
        }
        ByteBuffer allocate = ByteBuffer.allocate(5);
        while (true) {
            int i2 = i + 1;
            ByteBuffer duplicate = byteBufferArr[i].duplicate();
            if (duplicate.remaining() > allocate.remaining()) {
                duplicate.limit(duplicate.position() + allocate.remaining());
            }
            allocate.put(duplicate);
            if (!allocate.hasRemaining()) {
                allocate.flip();
                return getEncryptedPacketLength(allocate);
            }
            i = i2;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x0038  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private static int getEncryptedPacketLength(ByteBuffer byteBuffer) {
        boolean z;
        int i;
        int i2;
        int position = byteBuffer.position();
        boolean z2 = false;
        switch (unsignedByte(byteBuffer.get(position))) {
            case 20:
            case 21:
            case 22:
            case 23:
                z = true;
                break;
            default:
                z = false;
                break;
        }
        if (!z) {
            z2 = z;
        } else if (unsignedByte(byteBuffer.get(position + 1)) == 3) {
            i = unsignedShort(byteBuffer.getShort(position + 3)) + 5;
            if (i > 5) {
                z2 = z;
            }
            if (!z2) {
                int i3 = (unsignedByte(byteBuffer.get(position)) & 128) != 0 ? 2 : 3;
                short unsignedByte = unsignedByte(byteBuffer.get(position + i3 + 1));
                if (unsignedByte != 2 && unsignedByte != 3) {
                    return -2;
                }
                if (i3 == 2) {
                    i2 = (byteBuffer.getShort(position) & ShortCompanionObject.MAX_VALUE) + 2;
                } else {
                    i2 = (byteBuffer.getShort(position) & 16383) + 3;
                }
                i = i2;
                if (i <= i3) {
                    return -1;
                }
            }
            return i;
        }
        i = 0;
        if (!z2) {
        }
        return i;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void notifyHandshakeFailure(ChannelHandlerContext channelHandlerContext, Throwable th) {
        channelHandlerContext.flush();
        channelHandlerContext.fireUserEventTriggered((Object) new SslHandshakeCompletionEvent(th));
        channelHandlerContext.close();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void zeroout(ByteBuf byteBuf) {
        if (byteBuf.isReadOnly()) {
            return;
        }
        byteBuf.setZero(0, byteBuf.capacity());
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void zerooutAndRelease(ByteBuf byteBuf) {
        zeroout(byteBuf);
        byteBuf.release();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static ByteBuf toBase64(ByteBufAllocator byteBufAllocator, ByteBuf byteBuf) {
        ByteBuf encode = Base64.encode(byteBuf, byteBuf.readerIndex(), byteBuf.readableBytes(), true, Base64Dialect.STANDARD, byteBufAllocator);
        byteBuf.readerIndex(byteBuf.writerIndex());
        return encode;
    }

    private SslUtils() {
    }
}
