package io.netty.handler.codec.socks;

import io.netty.buffer.ByteBuf;
import io.netty.util.CharsetUtil;
import io.netty.util.internal.StringUtil;

/* loaded from: classes2.dex */
final class SocksCommonUtils {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final int FIRST_ADDRESS_OCTET_SHIFT = 24;
    private static final int SECOND_ADDRESS_OCTET_SHIFT = 16;
    private static final int THIRD_ADDRESS_OCTET_SHIFT = 8;
    private static final int XOR_DEFAULT_VALUE = 255;
    public static final SocksRequest UNKNOWN_SOCKS_REQUEST = new UnknownSocksRequest();
    public static final SocksResponse UNKNOWN_SOCKS_RESPONSE = new UnknownSocksResponse();
    private static final char ipv6hextetSeparator = ':';
    private static final char[] ipv6conseqZeroFiller = {ipv6hextetSeparator, ipv6hextetSeparator};

    private SocksCommonUtils() {
    }

    public static String intToIp(int i) {
        return String.valueOf((i >> 24) & 255) + '.' + ((i >> 16) & 255) + '.' + ((i >> 8) & 255) + '.' + (i & 255);
    }

    /* JADX WARN: Code restructure failed: missing block: B:14:0x0020, code lost:
    
        r3 = r2;
        r4 = r6;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static String ipv6toCompressedForm(byte[] bArr) {
        int i = 0;
        int i2 = -1;
        int i3 = 0;
        while (i < 8) {
            int i4 = i * 2;
            int i5 = 0;
            while (i4 < bArr.length && bArr[i4] == 0 && bArr[i4 + 1] == 0) {
                i4 += 2;
                i5++;
            }
            i = (i4 / 2) + 1;
        }
        if (i2 == -1 || i3 < 2) {
            return ipv6toStr(bArr);
        }
        StringBuilder sb = new StringBuilder(39);
        ipv6toStr(sb, bArr, 0, i2);
        sb.append(ipv6conseqZeroFiller);
        ipv6toStr(sb, bArr, i2 + i3, 8);
        return sb.toString();
    }

    public static String ipv6toStr(byte[] bArr) {
        StringBuilder sb = new StringBuilder(39);
        ipv6toStr(sb, bArr, 0, 8);
        return sb.toString();
    }

    private static void ipv6toStr(StringBuilder sb, byte[] bArr, int i, int i2) {
        int i3 = i2 - 1;
        while (i < i3) {
            appendHextet(sb, bArr, i);
            sb.append(ipv6hextetSeparator);
            i++;
        }
        appendHextet(sb, bArr, i);
    }

    private static void appendHextet(StringBuilder sb, byte[] bArr, int i) {
        StringUtil.toHexString(sb, bArr, i << 1, 2);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static String readUsAscii(ByteBuf byteBuf, int i) {
        String byteBuf2 = byteBuf.toString(byteBuf.readerIndex(), i, CharsetUtil.US_ASCII);
        byteBuf.skipBytes(i);
        return byteBuf2;
    }
}
