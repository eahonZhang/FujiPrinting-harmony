package io.netty.util;

import io.netty.util.internal.PlatformDependent;
import io.netty.util.internal.SocketUtils;
import io.netty.util.internal.logging.InternalLogger;
import io.netty.util.internal.logging.InternalLoggerFactory;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.StringTokenizer;
import kotlin.UByte;
import kotlin.jvm.internal.ByteCompanionObject;

/* loaded from: classes2.dex */
public final class NetUtil {
    private static final int IPV4_BYTE_COUNT = 4;
    private static final int IPV4_MAX_CHAR_BETWEEN_SEPARATOR = 3;
    private static final boolean IPV4_PREFERRED;
    private static final int IPV4_SEPARATORS = 3;
    private static final boolean IPV6_ADDRESSES_PREFERRED;
    private static final int IPV6_BYTE_COUNT = 16;
    private static final int IPV6_MAX_CHAR_BETWEEN_SEPARATOR = 4;
    private static final int IPV6_MAX_CHAR_COUNT = 39;
    private static final int IPV6_MAX_SEPARATORS = 8;
    private static final int IPV6_MIN_SEPARATORS = 2;
    private static final int IPV6_WORD_COUNT = 8;
    public static final InetAddress LOCALHOST;
    public static final Inet4Address LOCALHOST4;
    public static final Inet6Address LOCALHOST6;
    public static final NetworkInterface LOOPBACK_IF;
    public static final int SOMAXCONN;
    private static final InternalLogger logger;

    private static boolean inRangeEndExclusive(int i, int i2, int i3) {
        return i >= i2 && i < i3;
    }

    private static boolean isValidHexChar(char c) {
        return (c >= '0' && c <= '9') || (c >= 'A' && c <= 'F') || (c >= 'a' && c <= 'f');
    }

    private static boolean isValidNumericChar(char c) {
        return c >= '0' && c <= '9';
    }

    /* JADX WARN: Code restructure failed: missing block: B:50:0x0130, code lost:
    
        if (r9 != null) goto L68;
     */
    /* JADX WARN: Code restructure failed: missing block: B:66:0x00d8, code lost:
    
        r9 = r7.nextElement();
        r5 = r6;
     */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:34:0x00ee  */
    /* JADX WARN: Removed duplicated region for block: B:39:0x010e  */
    /* JADX WARN: Type inference failed for: r0v5, types: [io.netty.util.internal.logging.InternalLogger] */
    /* JADX WARN: Type inference failed for: r1v11 */
    /* JADX WARN: Type inference failed for: r1v2 */
    /* JADX WARN: Type inference failed for: r1v3, types: [java.net.Inet6Address, java.lang.Object] */
    /* JADX WARN: Type inference failed for: r4v12, types: [java.net.InetAddress] */
    /* JADX WARN: Type inference failed for: r9v9, types: [java.net.InetAddress] */
    static {
        Inet4Address inet4Address;
        ?? r1;
        Inet4Address inet4Address2;
        Inet4Address inet4Address3;
        boolean z = Boolean.getBoolean("java.net.preferIPv4Stack");
        IPV4_PREFERRED = z;
        boolean z2 = Boolean.getBoolean("java.net.preferIPv6Addresses");
        IPV6_ADDRESSES_PREFERRED = z2;
        InternalLogger internalLoggerFactory = InternalLoggerFactory.getInstance((Class<?>) NetUtil.class);
        logger = internalLoggerFactory;
        internalLoggerFactory.debug("-Djava.net.preferIPv4Stack: {}", Boolean.valueOf(z));
        internalLoggerFactory.debug("-Djava.net.preferIPv6Addresses: {}", Boolean.valueOf(z2));
        byte[] bArr = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 1};
        NetworkInterface networkInterface = null;
        try {
            inet4Address = (Inet4Address) InetAddress.getByAddress("localhost", new byte[]{ByteCompanionObject.MAX_VALUE, 0, 0, 1});
        } catch (Exception e) {
            PlatformDependent.throwException(e);
            inet4Address = null;
        }
        LOCALHOST4 = inet4Address;
        try {
            r1 = (Inet6Address) InetAddress.getByAddress("localhost", bArr);
        } catch (Exception e2) {
            PlatformDependent.throwException(e2);
            r1 = 0;
        }
        LOCALHOST6 = r1;
        ArrayList arrayList = new ArrayList();
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            if (networkInterfaces != null) {
                while (networkInterfaces.hasMoreElements()) {
                    NetworkInterface nextElement = networkInterfaces.nextElement();
                    if (SocketUtils.addressesFromNetworkInterface(nextElement).hasMoreElements()) {
                        arrayList.add(nextElement);
                    }
                }
            }
        } catch (SocketException e3) {
            logger.warn("Failed to retrieve the list of available network interfaces", (Throwable) e3);
        }
        Iterator it = arrayList.iterator();
        loop1: while (true) {
            if (!it.hasNext()) {
                inet4Address2 = null;
                break;
            }
            NetworkInterface networkInterface2 = (NetworkInterface) it.next();
            Enumeration<InetAddress> addressesFromNetworkInterface = SocketUtils.addressesFromNetworkInterface(networkInterface2);
            while (addressesFromNetworkInterface.hasMoreElements()) {
                InetAddress nextElement2 = addressesFromNetworkInterface.nextElement();
                if (nextElement2.isLoopbackAddress()) {
                    networkInterface = networkInterface2;
                    inet4Address2 = nextElement2;
                    break loop1;
                }
            }
        }
        if (networkInterface == null) {
            try {
                Iterator it2 = arrayList.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        break;
                    }
                    NetworkInterface networkInterface3 = (NetworkInterface) it2.next();
                    if (networkInterface3.isLoopback()) {
                        Enumeration<InetAddress> addressesFromNetworkInterface2 = SocketUtils.addressesFromNetworkInterface(networkInterface3);
                        if (addressesFromNetworkInterface2.hasMoreElements()) {
                            try {
                                break;
                            } catch (SocketException e4) {
                                e = e4;
                                networkInterface = networkInterface3;
                                logger.warn("Failed to find the loopback interface", (Throwable) e);
                                if (networkInterface == null) {
                                }
                                inet4Address = inet4Address2;
                                LOOPBACK_IF = networkInterface;
                                LOCALHOST = inet4Address;
                                SOMAXCONN = ((Integer) AccessController.doPrivileged(new PrivilegedAction<Integer>() { // from class: io.netty.util.NetUtil.1
                                    /* JADX WARN: Can't rename method to resolve collision */
                                    /* JADX WARN: Not initialized variable reg: 3, insn: 0x007d: MOVE (r2 I:??[OBJECT, ARRAY]) = (r3 I:??[OBJECT, ARRAY]), block:B:41:0x007d */
                                    @Override // java.security.PrivilegedAction
                                    public Integer run() {
                                        BufferedReader bufferedReader;
                                        BufferedReader bufferedReader2;
                                        Exception e5;
                                        int i = PlatformDependent.isWindows() ? 200 : 128;
                                        File file = new File("/proc/sys/net/core/somaxconn");
                                        BufferedReader bufferedReader3 = null;
                                        try {
                                        } catch (Throwable th) {
                                            th = th;
                                            bufferedReader3 = bufferedReader;
                                        }
                                        try {
                                            try {
                                                if (!file.exists()) {
                                                    if (NetUtil.logger.isDebugEnabled()) {
                                                        NetUtil.logger.debug("{}: {} (non-existent)", file, Integer.valueOf(i));
                                                    }
                                                } else {
                                                    bufferedReader2 = new BufferedReader(new FileReader(file));
                                                    try {
                                                        i = Integer.parseInt(bufferedReader2.readLine());
                                                        if (NetUtil.logger.isDebugEnabled()) {
                                                            NetUtil.logger.debug("{}: {}", file, Integer.valueOf(i));
                                                        }
                                                        bufferedReader3 = bufferedReader2;
                                                    } catch (Exception e6) {
                                                        e5 = e6;
                                                        NetUtil.logger.debug("Failed to get SOMAXCONN from: {}", file, e5);
                                                        if (bufferedReader2 != null) {
                                                            bufferedReader2.close();
                                                        }
                                                        return Integer.valueOf(i);
                                                    }
                                                }
                                            } catch (Exception unused) {
                                            }
                                        } catch (Exception e7) {
                                            bufferedReader2 = null;
                                            e5 = e7;
                                        } catch (Throwable th2) {
                                            th = th2;
                                            if (bufferedReader3 != null) {
                                                try {
                                                    bufferedReader3.close();
                                                } catch (Exception unused2) {
                                                }
                                            }
                                            throw th;
                                        }
                                        if (bufferedReader3 != null) {
                                            bufferedReader3.close();
                                        }
                                        return Integer.valueOf(i);
                                    }
                                })).intValue();
                            }
                        }
                    }
                }
                if (networkInterface == null) {
                    logger.warn("Failed to find the loopback interface");
                }
            } catch (SocketException e5) {
                e = e5;
            }
        }
        if (networkInterface == null) {
            logger.debug("Loopback interface: {} ({}, {})", networkInterface.getName(), networkInterface.getDisplayName(), inet4Address2.getHostAddress());
        } else if (inet4Address2 == null) {
            try {
                if (NetworkInterface.getByInetAddress(LOCALHOST6) != null) {
                    logger.debug("Using hard-coded IPv6 localhost address: {}", r1);
                    inet4Address3 = r1;
                } else {
                    inet4Address3 = inet4Address2;
                }
            } catch (Exception unused) {
            } catch (Throwable th) {
                if (inet4Address2 == null) {
                    logger.debug("Using hard-coded IPv4 localhost address: {}", inet4Address);
                }
                throw th;
            }
            if (inet4Address3 != null) {
                inet4Address = inet4Address3;
                LOOPBACK_IF = networkInterface;
                LOCALHOST = inet4Address;
                SOMAXCONN = ((Integer) AccessController.doPrivileged(new PrivilegedAction<Integer>() { // from class: io.netty.util.NetUtil.1
                    /* JADX WARN: Can't rename method to resolve collision */
                    /* JADX WARN: Not initialized variable reg: 3, insn: 0x007d: MOVE (r2 I:??[OBJECT, ARRAY]) = (r3 I:??[OBJECT, ARRAY]), block:B:41:0x007d */
                    @Override // java.security.PrivilegedAction
                    public Integer run() {
                        BufferedReader bufferedReader;
                        BufferedReader bufferedReader2;
                        Exception e52;
                        int i = PlatformDependent.isWindows() ? 200 : 128;
                        File file = new File("/proc/sys/net/core/somaxconn");
                        BufferedReader bufferedReader3 = null;
                        try {
                        } catch (Throwable th2) {
                            th = th2;
                            bufferedReader3 = bufferedReader;
                        }
                        try {
                            try {
                                if (!file.exists()) {
                                    if (NetUtil.logger.isDebugEnabled()) {
                                        NetUtil.logger.debug("{}: {} (non-existent)", file, Integer.valueOf(i));
                                    }
                                } else {
                                    bufferedReader2 = new BufferedReader(new FileReader(file));
                                    try {
                                        i = Integer.parseInt(bufferedReader2.readLine());
                                        if (NetUtil.logger.isDebugEnabled()) {
                                            NetUtil.logger.debug("{}: {}", file, Integer.valueOf(i));
                                        }
                                        bufferedReader3 = bufferedReader2;
                                    } catch (Exception e6) {
                                        e52 = e6;
                                        NetUtil.logger.debug("Failed to get SOMAXCONN from: {}", file, e52);
                                        if (bufferedReader2 != null) {
                                            bufferedReader2.close();
                                        }
                                        return Integer.valueOf(i);
                                    }
                                }
                            } catch (Exception unused2) {
                            }
                        } catch (Exception e7) {
                            bufferedReader2 = null;
                            e52 = e7;
                        } catch (Throwable th22) {
                            th = th22;
                            if (bufferedReader3 != null) {
                                try {
                                    bufferedReader3.close();
                                } catch (Exception unused22) {
                                }
                            }
                            throw th;
                        }
                        if (bufferedReader3 != null) {
                            bufferedReader3.close();
                        }
                        return Integer.valueOf(i);
                    }
                })).intValue();
            }
            logger.debug("Using hard-coded IPv4 localhost address: {}", inet4Address);
            LOOPBACK_IF = networkInterface;
            LOCALHOST = inet4Address;
            SOMAXCONN = ((Integer) AccessController.doPrivileged(new PrivilegedAction<Integer>() { // from class: io.netty.util.NetUtil.1
                /* JADX WARN: Can't rename method to resolve collision */
                /* JADX WARN: Not initialized variable reg: 3, insn: 0x007d: MOVE (r2 I:??[OBJECT, ARRAY]) = (r3 I:??[OBJECT, ARRAY]), block:B:41:0x007d */
                @Override // java.security.PrivilegedAction
                public Integer run() {
                    BufferedReader bufferedReader;
                    BufferedReader bufferedReader2;
                    Exception e52;
                    int i = PlatformDependent.isWindows() ? 200 : 128;
                    File file = new File("/proc/sys/net/core/somaxconn");
                    BufferedReader bufferedReader3 = null;
                    try {
                    } catch (Throwable th2) {
                        th = th2;
                        bufferedReader3 = bufferedReader;
                    }
                    try {
                        try {
                            if (!file.exists()) {
                                if (NetUtil.logger.isDebugEnabled()) {
                                    NetUtil.logger.debug("{}: {} (non-existent)", file, Integer.valueOf(i));
                                }
                            } else {
                                bufferedReader2 = new BufferedReader(new FileReader(file));
                                try {
                                    i = Integer.parseInt(bufferedReader2.readLine());
                                    if (NetUtil.logger.isDebugEnabled()) {
                                        NetUtil.logger.debug("{}: {}", file, Integer.valueOf(i));
                                    }
                                    bufferedReader3 = bufferedReader2;
                                } catch (Exception e6) {
                                    e52 = e6;
                                    NetUtil.logger.debug("Failed to get SOMAXCONN from: {}", file, e52);
                                    if (bufferedReader2 != null) {
                                        bufferedReader2.close();
                                    }
                                    return Integer.valueOf(i);
                                }
                            }
                        } catch (Exception unused2) {
                        }
                    } catch (Exception e7) {
                        bufferedReader2 = null;
                        e52 = e7;
                    } catch (Throwable th22) {
                        th = th22;
                        if (bufferedReader3 != null) {
                            try {
                                bufferedReader3.close();
                            } catch (Exception unused22) {
                            }
                        }
                        throw th;
                    }
                    if (bufferedReader3 != null) {
                        bufferedReader3.close();
                    }
                    return Integer.valueOf(i);
                }
            })).intValue();
        }
        inet4Address = inet4Address2;
        LOOPBACK_IF = networkInterface;
        LOCALHOST = inet4Address;
        SOMAXCONN = ((Integer) AccessController.doPrivileged(new PrivilegedAction<Integer>() { // from class: io.netty.util.NetUtil.1
            /* JADX WARN: Can't rename method to resolve collision */
            /* JADX WARN: Not initialized variable reg: 3, insn: 0x007d: MOVE (r2 I:??[OBJECT, ARRAY]) = (r3 I:??[OBJECT, ARRAY]), block:B:41:0x007d */
            @Override // java.security.PrivilegedAction
            public Integer run() {
                BufferedReader bufferedReader;
                BufferedReader bufferedReader2;
                Exception e52;
                int i = PlatformDependent.isWindows() ? 200 : 128;
                File file = new File("/proc/sys/net/core/somaxconn");
                BufferedReader bufferedReader3 = null;
                try {
                } catch (Throwable th2) {
                    th = th2;
                    bufferedReader3 = bufferedReader;
                }
                try {
                    try {
                        if (!file.exists()) {
                            if (NetUtil.logger.isDebugEnabled()) {
                                NetUtil.logger.debug("{}: {} (non-existent)", file, Integer.valueOf(i));
                            }
                        } else {
                            bufferedReader2 = new BufferedReader(new FileReader(file));
                            try {
                                i = Integer.parseInt(bufferedReader2.readLine());
                                if (NetUtil.logger.isDebugEnabled()) {
                                    NetUtil.logger.debug("{}: {}", file, Integer.valueOf(i));
                                }
                                bufferedReader3 = bufferedReader2;
                            } catch (Exception e6) {
                                e52 = e6;
                                NetUtil.logger.debug("Failed to get SOMAXCONN from: {}", file, e52);
                                if (bufferedReader2 != null) {
                                    bufferedReader2.close();
                                }
                                return Integer.valueOf(i);
                            }
                        }
                    } catch (Exception unused2) {
                    }
                } catch (Exception e7) {
                    bufferedReader2 = null;
                    e52 = e7;
                } catch (Throwable th22) {
                    th = th22;
                    if (bufferedReader3 != null) {
                        try {
                            bufferedReader3.close();
                        } catch (Exception unused22) {
                        }
                    }
                    throw th;
                }
                if (bufferedReader3 != null) {
                    bufferedReader3.close();
                }
                return Integer.valueOf(i);
            }
        })).intValue();
    }

    public static boolean isIpV4StackPreferred() {
        return IPV4_PREFERRED;
    }

    public static boolean isIpV6AddressesPreferred() {
        return IPV6_ADDRESSES_PREFERRED;
    }

    public static byte[] createByteArrayFromIpAddressString(String str) {
        int i = 0;
        if (isValidIpV4Address(str)) {
            StringTokenizer stringTokenizer = new StringTokenizer(str, ".");
            byte[] bArr = new byte[4];
            while (i < 4) {
                bArr[i] = (byte) Integer.parseInt(stringTokenizer.nextToken());
                i++;
            }
            return bArr;
        }
        if (!isValidIpV6Address(str)) {
            return null;
        }
        if (str.charAt(0) == '[') {
            str = str.substring(1, str.length() - 1);
        }
        int indexOf = str.indexOf(37);
        if (indexOf >= 0) {
            str = str.substring(0, indexOf);
        }
        StringTokenizer stringTokenizer2 = new StringTokenizer(str, ":.", true);
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        String str2 = "";
        String str3 = "";
        int i2 = -1;
        while (stringTokenizer2.hasMoreTokens()) {
            String nextToken = stringTokenizer2.nextToken();
            if (":".equals(nextToken)) {
                if (":".equals(str3)) {
                    i2 = arrayList.size();
                } else if (!str3.isEmpty()) {
                    arrayList.add(str3);
                }
            } else if (".".equals(nextToken)) {
                arrayList2.add(str3);
            }
            String str4 = str3;
            str3 = nextToken;
            str2 = str4;
        }
        if (":".equals(str2)) {
            if (":".equals(str3)) {
                i2 = arrayList.size();
            } else {
                arrayList.add(str3);
            }
        } else if (".".equals(str2)) {
            arrayList2.add(str3);
        }
        int i3 = !arrayList2.isEmpty() ? 6 : 8;
        if (i2 != -1) {
            int size = i3 - arrayList.size();
            for (int i4 = 0; i4 < size; i4++) {
                arrayList.add(i2, "0");
            }
        }
        byte[] bArr2 = new byte[16];
        for (int i5 = 0; i5 < arrayList.size(); i5++) {
            convertToBytes((String) arrayList.get(i5), bArr2, i5 << 1);
        }
        while (i < arrayList2.size()) {
            bArr2[i + 12] = (byte) (Integer.parseInt((String) arrayList2.get(i)) & 255);
            i++;
        }
        return bArr2;
    }

    private static void convertToBytes(String str, byte[] bArr, int i) {
        int length = str.length();
        int i2 = 0;
        bArr[i] = 0;
        int i3 = i + 1;
        bArr[i3] = 0;
        if (length > 3) {
            bArr[i] = (byte) ((getIntValue(str.charAt(0)) << 4) | bArr[i]);
            i2 = 1;
        }
        if (length > 2) {
            bArr[i] = (byte) (getIntValue(str.charAt(i2)) | bArr[i]);
            i2++;
        }
        if (length > 1) {
            bArr[i3] = (byte) ((getIntValue(str.charAt(i2)) << 4) | bArr[i3]);
            i2++;
        }
        bArr[i3] = (byte) ((getIntValue(str.charAt(i2)) & 15) | bArr[i3]);
    }

    private static int getIntValue(char c) {
        switch (c) {
            case '0':
                return 0;
            case '1':
                return 1;
            case '2':
                return 2;
            case '3':
                return 3;
            case '4':
                return 4;
            case '5':
                return 5;
            case '6':
                return 6;
            case '7':
                return 7;
            case '8':
                return 8;
            case '9':
                return 9;
            default:
                switch (Character.toLowerCase(c)) {
                    case 'a':
                        return 10;
                    case 'b':
                        return 11;
                    case 'c':
                        return 12;
                    case 'd':
                        return 13;
                    case 'e':
                        return 14;
                    case 'f':
                        return 15;
                    default:
                        return 0;
                }
        }
    }

    public static String intToIpAddress(int i) {
        StringBuilder sb = new StringBuilder(15);
        sb.append((i >> 24) & 255);
        sb.append('.');
        sb.append((i >> 16) & 255);
        sb.append('.');
        sb.append((i >> 8) & 255);
        sb.append('.');
        sb.append(i & 255);
        return sb.toString();
    }

    public static String bytesToIpAddress(byte[] bArr) {
        return bytesToIpAddress(bArr, 0, bArr.length);
    }

    public static String bytesToIpAddress(byte[] bArr, int i, int i2) {
        if (i2 != 4) {
            if (i2 == 16) {
                return toAddressString(bArr, i, false);
            }
            throw new IllegalArgumentException("length: " + i2 + " (expected: 4 or 16)");
        }
        StringBuilder sb = new StringBuilder(15);
        sb.append(bArr[i] & UByte.MAX_VALUE);
        sb.append('.');
        sb.append(bArr[i + 1] & UByte.MAX_VALUE);
        sb.append('.');
        sb.append(bArr[i + 2] & UByte.MAX_VALUE);
        sb.append('.');
        sb.append(bArr[i + 3] & UByte.MAX_VALUE);
        return sb.toString();
    }

    public static boolean isValidIpV6Address(String str) {
        int i;
        int length = str.length();
        StringBuilder sb = new StringBuilder();
        int length2 = str.length();
        if (length2 < 2) {
            return false;
        }
        if (str.charAt(0) != '[') {
            i = 0;
        } else {
            if (str.charAt(length2 - 1) != ']') {
                return false;
            }
            length2--;
            i = 1;
        }
        int indexOf = str.indexOf(37, i);
        if (indexOf >= 0) {
            length2 = indexOf;
        }
        int i2 = i;
        int i3 = 0;
        char c = 0;
        int i4 = 0;
        boolean z = false;
        while (i2 < length2) {
            char charAt = str.charAt(i2);
            if (charAt == '.') {
                i3++;
                if (i3 > 3 || !isValidIp4Word(sb.toString())) {
                    return false;
                }
                if (i4 != 6 && !z) {
                    return false;
                }
                if (i4 == 7 && str.charAt(i) != ':' && str.charAt(i + 1) != ':') {
                    return false;
                }
                sb.delete(0, sb.length());
            } else if (charAt == ':') {
                if ((i2 == i && (str.length() <= i2 || str.charAt(i2 + 1) != ':')) || (i4 = i4 + 1) > 7 || i3 > 0) {
                    return false;
                }
                if (c == ':') {
                    if (z) {
                        return false;
                    }
                    z = true;
                }
                sb.delete(0, sb.length());
            } else {
                if (sb.length() > 3 || !isValidHexChar(charAt)) {
                    return false;
                }
                sb.append(charAt);
            }
            i2++;
            c = charAt;
        }
        if (i3 > 0) {
            return i3 == 3 && isValidIp4Word(sb.toString()) && i4 < 7;
        }
        if (i4 == 7 || z) {
            return (sb.length() == 0 && str.charAt((length + (-1)) - i) == ':' && str.charAt((length - 2) - i) != ':') ? false : true;
        }
        return false;
    }

    private static boolean isValidIp4Word(String str) {
        if (str.length() < 1 || str.length() > 3) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            char charAt = str.charAt(i);
            if (charAt < '0' || charAt > '9') {
                return false;
            }
        }
        return Integer.parseInt(str) <= 255;
    }

    public static boolean isValidIpV4Address(String str) {
        int length = str.length();
        if (length > 15) {
            return false;
        }
        StringBuilder sb = new StringBuilder();
        int i = 0;
        for (int i2 = 0; i2 < length; i2++) {
            char charAt = str.charAt(i2);
            if (charAt == '.') {
                i++;
                if (i > 3 || sb.length() == 0 || Integer.parseInt(sb.toString()) > 255) {
                    return false;
                }
                sb.delete(0, sb.length());
            } else {
                if (!Character.isDigit(charAt) || sb.length() > 2) {
                    return false;
                }
                sb.append(charAt);
            }
        }
        return sb.length() != 0 && Integer.parseInt(sb.toString()) <= 255 && i == 3;
    }

    public static Inet6Address getByName(CharSequence charSequence) {
        return getByName(charSequence, true);
    }

    /* JADX WARN: Code restructure failed: missing block: B:208:0x0183, code lost:
    
        if (r18.charAt(0) == ':') goto L125;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static Inet6Address getByName(CharSequence charSequence, boolean z) {
        int i;
        int i2;
        String str;
        int i3;
        int i4;
        int i5;
        int i6;
        int i7;
        int i8;
        byte[] bArr = new byte[16];
        int length = charSequence.length();
        int i9 = 0;
        int i10 = 0;
        int i11 = 0;
        int i12 = -1;
        int i13 = 0;
        int i14 = 0;
        int i15 = 0;
        int i16 = 0;
        boolean z2 = false;
        while (i9 < length) {
            char charAt = charSequence.charAt(i9);
            if (charAt == '.') {
                i11++;
                int i17 = i9 - i12;
                if (i17 > 3 || i11 > 3) {
                    return null;
                }
                if ((i13 > 0 && i14 + i15 < 12) || i9 + 1 >= length || i14 >= 16 || i12 < 0) {
                    return null;
                }
                if (i12 == 0) {
                    if (i9 == 3 && (!isValidNumericChar(charSequence.charAt(2)) || !isValidNumericChar(charSequence.charAt(1)) || !isValidNumericChar(charSequence.charAt(0)))) {
                        return null;
                    }
                    if (i9 == 2) {
                        i5 = 1;
                        if (!isValidNumericChar(charSequence.charAt(1))) {
                            return null;
                        }
                        i6 = 0;
                        if (!isValidNumericChar(charSequence.charAt(0))) {
                            return null;
                        }
                    } else {
                        i5 = 1;
                        i6 = 0;
                    }
                    if (i9 == i5 && !isValidNumericChar(charSequence.charAt(i6))) {
                        return null;
                    }
                }
                int i18 = i16 << ((3 - i17) << 2);
                int i19 = ((i18 & 15) * 100) + (((i18 >> 4) & 15) * 10) + ((i18 >> 8) & 15);
                if (i19 < 0 || i19 > 255) {
                    return null;
                }
                bArr[i14] = (byte) i19;
                i14++;
            } else if (charAt == ':') {
                i13++;
                int i20 = i9 - i12;
                if (i20 > 4 || i11 > 0 || i13 > 8 || (i8 = i14 + 1) >= 16) {
                    return null;
                }
                int i21 = i16 << ((4 - i20) << 2);
                if (i15 > 0) {
                    i15 -= 2;
                }
                bArr[i14] = (byte) (((i21 & 15) << 4) | ((i21 >> 4) & 15));
                i14 = i8 + 1;
                bArr[i8] = (byte) ((((i21 >> 8) & 15) << 4) | ((i21 >> 12) & 15));
                int i22 = i9 + 1;
                if (i22 < length && charSequence.charAt(i22) == ':') {
                    int i23 = i22 + 1;
                    if (i10 != 0) {
                        return null;
                    }
                    if (i23 < length && charSequence.charAt(i23) == ':') {
                        return null;
                    }
                    i13++;
                    z2 = i13 == 2 && i21 == 0;
                    i15 = (16 - i14) - 2;
                    i10 = i14;
                    i9 = i22;
                }
            } else {
                if (!isValidHexChar(charAt)) {
                    return null;
                }
                if (i11 > 0 && !isValidNumericChar(charAt)) {
                    return null;
                }
                if (i12 < 0) {
                    i12 = i9;
                } else if (i9 - i12 > 4) {
                    return null;
                }
                i16 += getIntValue(charAt) << ((i9 - i12) << 2);
                i7 = 1;
                i9 += i7;
            }
            i7 = 1;
            i12 = -1;
            i16 = 0;
            i9 += i7;
        }
        boolean z3 = i10 > 0;
        if (i11 > 0) {
            if (i12 > 0) {
                i4 = 3;
                if (i9 - i12 > 3) {
                    return null;
                }
            } else {
                i4 = 3;
            }
            if (i11 != i4 || i14 >= 16) {
                return null;
            }
            if (i13 == 0) {
                i15 = 12;
            } else {
                if (i13 < 2 || charSequence.charAt(length - 1) == ':') {
                    return null;
                }
                int i24 = (z3 || i13 != 6) ? 0 : 0;
                if (!z3 || i13 + 1 >= 8) {
                    return null;
                }
                if (charSequence.charAt(i24) == ':') {
                    if (i10 > 2) {
                        return null;
                    }
                    i15 -= 2;
                }
                i15 -= 2;
            }
            int i25 = i16 << ((3 - (i9 - i12)) << 2);
            int i26 = ((i25 & 15) * 100) + (((i25 >> 4) & 15) * 10) + ((i25 >> 8) & 15);
            if (i26 < 0 || i26 > 255) {
                return null;
            }
            i2 = i14 + 1;
            bArr[i14] = (byte) i26;
        } else {
            int i27 = length - 1;
            if ((i12 > 0 && i9 - i12 > 4) || i13 < 2) {
                return null;
            }
            if (!z3 && (i13 + 1 != 8 || charSequence.charAt(0) == ':' || charSequence.charAt(i27) == ':')) {
                return null;
            }
            if (z3) {
                if (i13 > 8) {
                    return null;
                }
                if (i13 == 8) {
                    if (i10 <= 2 && charSequence.charAt(0) != ':') {
                        return null;
                    }
                    if (i10 >= 14 && charSequence.charAt(i27) != ':') {
                        return null;
                    }
                }
            }
            int i28 = i14 + 1;
            if (i28 >= 16) {
                return null;
            }
            if (i12 >= 0) {
                int i29 = i9 - i12;
                i = 4;
                if (i29 <= 4) {
                    i16 <<= (4 - i29) << 2;
                }
            } else {
                i = 4;
            }
            bArr[i14] = (byte) (((i16 >> 4) & 15) | ((i16 & 15) << i));
            bArr[i28] = (byte) ((((i16 >> 8) & 15) << 4) | ((i16 >> 12) & 15));
            i2 = i28 + 1;
        }
        int i30 = i2 + i15;
        if (!z2 && i30 < 16) {
            for (int i31 = 0; i31 < i15; i31++) {
                int i32 = i31 + i10;
                int i33 = i32 + i15;
                if (i33 >= 16) {
                    break;
                }
                bArr[i33] = bArr[i32];
                bArr[i32] = 0;
            }
        } else {
            if (i30 >= 16) {
                i10++;
            }
            while (i2 < 16) {
                int i34 = 15;
                while (i34 >= i10) {
                    bArr[i34] = bArr[i34 - 1];
                    i34--;
                }
                bArr[i34] = 0;
                i10++;
                i2++;
            }
        }
        if (z && i11 > 0 && bArr[0] == 0 && bArr[1] == 0 && bArr[2] == 0 && bArr[3] == 0 && bArr[4] == 0 && bArr[5] == 0 && bArr[6] == 0 && bArr[7] == 0 && bArr[8] == 0 && bArr[9] == 0) {
            i3 = -1;
            bArr[11] = -1;
            bArr[10] = -1;
            str = null;
        } else {
            str = null;
            i3 = -1;
        }
        try {
            return Inet6Address.getByAddress(str, bArr, i3);
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }

    public static String toSocketAddressString(InetSocketAddress inetSocketAddress) {
        StringBuilder newSocketAddressStringBuilder;
        String valueOf = String.valueOf(inetSocketAddress.getPort());
        if (inetSocketAddress.isUnresolved()) {
            newSocketAddressStringBuilder = newSocketAddressStringBuilder(PlatformDependent.javaVersion() >= 7 ? inetSocketAddress.getHostString() : inetSocketAddress.getHostName(), valueOf, !isValidIpV6Address(r3));
        } else {
            InetAddress address = inetSocketAddress.getAddress();
            newSocketAddressStringBuilder = newSocketAddressStringBuilder(toAddressString(address), valueOf, address instanceof Inet4Address);
        }
        newSocketAddressStringBuilder.append(':');
        newSocketAddressStringBuilder.append(valueOf);
        return newSocketAddressStringBuilder.toString();
    }

    public static String toSocketAddressString(String str, int i) {
        String valueOf = String.valueOf(i);
        StringBuilder newSocketAddressStringBuilder = newSocketAddressStringBuilder(str, valueOf, !isValidIpV6Address(str));
        newSocketAddressStringBuilder.append(':');
        newSocketAddressStringBuilder.append(valueOf);
        return newSocketAddressStringBuilder.toString();
    }

    private static StringBuilder newSocketAddressStringBuilder(String str, String str2, boolean z) {
        int length = str.length();
        if (z) {
            StringBuilder sb = new StringBuilder(length + 1 + str2.length());
            sb.append(str);
            return sb;
        }
        StringBuilder sb2 = new StringBuilder(length + 3 + str2.length());
        if (length > 1 && str.charAt(0) == '[' && str.charAt(length - 1) == ']') {
            sb2.append(str);
            return sb2;
        }
        sb2.append('[');
        sb2.append(str);
        sb2.append(']');
        return sb2;
    }

    public static String toAddressString(InetAddress inetAddress) {
        return toAddressString(inetAddress, false);
    }

    public static String toAddressString(InetAddress inetAddress, boolean z) {
        if (inetAddress instanceof Inet4Address) {
            return inetAddress.getHostAddress();
        }
        if (!(inetAddress instanceof Inet6Address)) {
            throw new IllegalArgumentException("Unhandled type: " + inetAddress);
        }
        return toAddressString(inetAddress.getAddress(), 0, z);
    }

    private static String toAddressString(byte[] bArr, int i, boolean z) {
        int i2;
        int i3;
        int[] iArr = new int[8];
        int i4 = i + 8;
        while (true) {
            i2 = 1;
            if (i >= i4) {
                break;
            }
            int i5 = i << 1;
            iArr[i] = (bArr[i5 + 1] & UByte.MAX_VALUE) | ((bArr[i5] & UByte.MAX_VALUE) << 8);
            i++;
        }
        int i6 = -1;
        boolean z2 = false;
        int i7 = 0;
        int i8 = -1;
        int i9 = 0;
        int i10 = -1;
        while (i7 < 8) {
            if (iArr[i7] == 0) {
                if (i8 < 0) {
                    i8 = i7;
                }
            } else if (i8 >= 0) {
                int i11 = i7 - i8;
                if (i11 > i9) {
                    i9 = i11;
                } else {
                    i8 = i10;
                }
                i10 = i8;
                i8 = -1;
            }
            i7++;
        }
        if (i8 < 0 || (i3 = i7 - i8) <= i9) {
            i8 = i10;
        } else {
            i9 = i3;
        }
        if (i9 == 1) {
            i9 = 0;
        } else {
            i6 = i8;
        }
        int i12 = i9 + i6;
        StringBuilder sb = new StringBuilder(39);
        if (i12 < 0) {
            sb.append(Integer.toHexString(iArr[0]));
            while (i2 < 8) {
                sb.append(':');
                sb.append(Integer.toHexString(iArr[i2]));
                i2++;
            }
        } else {
            if (inRangeEndExclusive(0, i6, i12)) {
                sb.append("::");
                if (z && i12 == 5 && iArr[5] == 65535) {
                    z2 = true;
                }
            } else {
                sb.append(Integer.toHexString(iArr[0]));
            }
            while (i2 < 8) {
                if (!inRangeEndExclusive(i2, i6, i12)) {
                    if (!inRangeEndExclusive(i2 - 1, i6, i12)) {
                        if (!z2 || i2 == 6) {
                            sb.append(':');
                        } else {
                            sb.append('.');
                        }
                    }
                    if (z2 && i2 > 5) {
                        sb.append(iArr[i2] >> 8);
                        sb.append('.');
                        sb.append(iArr[i2] & 255);
                    } else {
                        sb.append(Integer.toHexString(iArr[i2]));
                    }
                } else if (!inRangeEndExclusive(i2 - 1, i6, i12)) {
                    sb.append("::");
                }
                i2++;
            }
        }
        return sb.toString();
    }

    private NetUtil() {
    }
}
