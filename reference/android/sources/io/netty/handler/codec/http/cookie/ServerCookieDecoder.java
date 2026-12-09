package io.netty.handler.codec.http.cookie;

import io.netty.util.internal.ObjectUtil;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

/* loaded from: classes2.dex */
public final class ServerCookieDecoder extends CookieDecoder {
    private static final String RFC2965_DOMAIN = "$Domain";
    private static final String RFC2965_PATH = "$Path";
    private static final String RFC2965_PORT = "$Port";
    private static final String RFC2965_VERSION = "$Version";
    public static final ServerCookieDecoder STRICT = new ServerCookieDecoder(true);
    public static final ServerCookieDecoder LAX = new ServerCookieDecoder(false);

    private ServerCookieDecoder(boolean z) {
        super(z);
    }

    /* JADX WARN: Code restructure failed: missing block: B:50:0x0069, code lost:
    
        r6 = r2 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:51:0x006b, code lost:
    
        if (r6 != r0) goto L39;
     */
    /* JADX WARN: Code restructure failed: missing block: B:52:0x006d, code lost:
    
        r9 = r2;
        r2 = r6;
        r10 = 0;
        r11 = 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:53:0x0072, code lost:
    
        r7 = r14.indexOf(59, r6);
     */
    /* JADX WARN: Code restructure failed: missing block: B:54:0x0076, code lost:
    
        if (r7 <= 0) goto L42;
     */
    /* JADX WARN: Code restructure failed: missing block: B:55:0x0079, code lost:
    
        r7 = r0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:56:0x007a, code lost:
    
        r9 = r2;
        r10 = r6;
        r2 = r7;
        r11 = r2;
     */
    /* JADX WARN: Removed duplicated region for block: B:12:0x0035  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:34:0x008e -> B:9:0x002e). Please report as a decompilation issue!!! */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:36:0x0097 -> B:9:0x002e). Please report as a decompilation issue!!! */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:38:0x009f -> B:9:0x002e). Please report as a decompilation issue!!! */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:40:0x00a8 -> B:9:0x002e). Please report as a decompilation issue!!! */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:41:0x00aa -> B:9:0x002e). Please report as a decompilation issue!!! */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public Set<Cookie> decode(String str) {
        boolean z;
        int i;
        int i2;
        DefaultCookie initCookie;
        int length = ((String) ObjectUtil.checkNotNull(str, "header")).length();
        if (length == 0) {
            return Collections.emptySet();
        }
        TreeSet treeSet = new TreeSet();
        if (!str.regionMatches(true, 0, RFC2965_VERSION, 0, 8)) {
            z = false;
            i = 0;
            while (i != length) {
            }
            return treeSet;
        }
        z = true;
        int i3 = str.indexOf(59) + 1;
        i = i3;
        while (i != length) {
            char charAt = str.charAt(i);
            if (charAt == '\t' || charAt == '\n' || charAt == 11 || charAt == '\f' || charAt == '\r' || charAt == ' ' || charAt == ',' || charAt == ';') {
                i++;
            } else {
                i3 = i;
                while (true) {
                    char charAt2 = str.charAt(i3);
                    if (charAt2 == ';') {
                        i2 = i3;
                        break;
                    }
                    if (charAt2 == '=') {
                        break;
                    }
                    i3++;
                    if (i3 == length) {
                        i2 = length;
                        break;
                    }
                }
                int i4 = -1;
                int i5 = -1;
                if ((!z || (!str.regionMatches(i, RFC2965_PATH, 0, 5) && !str.regionMatches(i, RFC2965_DOMAIN, 0, 7) && !str.regionMatches(i, RFC2965_PORT, 0, 5))) && (initCookie = initCookie(str, i, i2, i4, i5)) != null) {
                    treeSet.add(initCookie);
                }
                i = i3;
                while (i != length) {
                }
            }
        }
        return treeSet;
    }
}
