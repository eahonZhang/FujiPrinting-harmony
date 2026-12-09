package io.netty.handler.ssl;

import io.netty.buffer.ByteBuf;
import io.netty.handler.ssl.util.SelfSignedCertificate;
import io.netty.internal.tcnative.Buffer;
import io.netty.internal.tcnative.Library;
import io.netty.internal.tcnative.SSL;
import io.netty.internal.tcnative.SSLContext;
import io.netty.util.ReferenceCountUtil;
import io.netty.util.ReferenceCounted;
import io.netty.util.internal.NativeLibraryLoader;
import io.netty.util.internal.SystemPropertyUtil;
import io.netty.util.internal.logging.InternalLogger;
import io.netty.util.internal.logging.InternalLoggerFactory;
import java.security.AccessController;
import java.security.PrivilegedAction;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import org.apache.commons.net.imap.IMAPSClient;

/* loaded from: classes2.dex */
public final class OpenSsl {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    static final Set<String> AVAILABLE_CIPHER_SUITES;
    private static final Set<String> AVAILABLE_JAVA_CIPHER_SUITES;
    private static final Set<String> AVAILABLE_OPENSSL_CIPHER_SUITES;
    private static final String LINUX = "linux";
    static final String PROTOCOL_SSL_V2 = "SSLv2";
    static final String PROTOCOL_SSL_V2_HELLO = "SSLv2Hello";
    static final String PROTOCOL_SSL_V3 = "SSLv3";
    static final String PROTOCOL_TLS_V1 = "TLSv1";
    static final String PROTOCOL_TLS_V1_1 = "TLSv1.1";
    static final String PROTOCOL_TLS_V1_2 = "TLSv1.2";
    static final Set<String> SUPPORTED_PROTOCOLS_SET;
    private static final boolean SUPPORTS_HOSTNAME_VALIDATION;
    private static final boolean SUPPORTS_KEYMANAGER_FACTORY;
    private static final Throwable UNAVAILABILITY_CAUSE;
    private static final String UNKNOWN = "unknown";
    private static final boolean USE_KEYMANAGER_FACTORY;
    private static final InternalLogger logger = InternalLoggerFactory.getInstance((Class<?>) OpenSsl.class);

    /* JADX WARN: Removed duplicated region for block: B:46:0x00e0 A[Catch: all -> 0x00e7, TRY_LEAVE, TryCatch #2 {all -> 0x00e7, blocks: (B:44:0x00d9, B:46:0x00e0), top: B:43:0x00d9 }] */
    /* JADX WARN: Removed duplicated region for block: B:52:0x012c A[LOOP:1: B:50:0x0126->B:52:0x012c, LOOP_END] */
    /* JADX WARN: Removed duplicated region for block: B:57:0x0165 A[LOOP:2: B:55:0x015f->B:57:0x0165, LOOP_END] */
    /* JADX WARN: Removed duplicated region for block: B:62:0x017b A[LOOP:3: B:60:0x0175->B:62:0x017b, LOOP_END] */
    /* JADX WARN: Removed duplicated region for block: B:66:0x019e  */
    /* JADX WARN: Removed duplicated region for block: B:69:0x01a9  */
    /* JADX WARN: Removed duplicated region for block: B:72:0x01b5  */
    /* JADX WARN: Removed duplicated region for block: B:75:0x01c2  */
    /* JADX WARN: Removed duplicated region for block: B:78:0x01cf  */
    static {
        ClassNotFoundException classNotFoundException;
        boolean z;
        boolean z2;
        Iterator<String> it;
        Iterator<String> it2;
        long make;
        long j;
        boolean z3;
        long j2;
        ClassNotFoundException classNotFoundException2 = null;
        boolean z4 = false;
        try {
            Class.forName("io.netty.internal.tcnative.SSL", false, OpenSsl.class.getClassLoader());
            e = null;
        } catch (ClassNotFoundException e) {
            e = e;
            logger.debug("netty-tcnative not in the classpath; OpenSslEngine will be unavailable.");
        }
        if (e == null) {
            try {
                loadTcNative();
                classNotFoundException = e;
            } catch (Throwable th) {
                classNotFoundException = th;
                logger.debug("Failed to load netty-tcnative; OpenSslEngine will be unavailable, unless the application has already loaded the symbols by some other means. See http://netty.io/wiki/forked-tomcat-native.html for more information.", (Throwable) classNotFoundException);
            }
            try {
                initializeTcNative();
            } catch (Throwable th2) {
                if (classNotFoundException == null) {
                    classNotFoundException = th2;
                }
                logger.debug("Failed to initialize netty-tcnative; OpenSslEngine will be unavailable. See http://netty.io/wiki/forked-tomcat-native.html for more information.", (Throwable) th2);
                classNotFoundException2 = classNotFoundException;
            }
        } else {
            classNotFoundException2 = e;
        }
        UNAVAILABILITY_CAUSE = classNotFoundException2;
        if (classNotFoundException2 == null) {
            logger.debug("netty-tcnative using native library: {}", SSL.versionString());
            LinkedHashSet linkedHashSet = new LinkedHashSet(128);
            try {
                try {
                    make = SSLContext.make(31, 1);
                } catch (Exception e2) {
                    e = e2;
                    z = false;
                    z2 = false;
                    logger.warn("Failed to get the list of available OpenSSL cipher suites.", (Throwable) e);
                    Set<String> unmodifiableSet = Collections.unmodifiableSet(linkedHashSet);
                    AVAILABLE_OPENSSL_CIPHER_SUITES = unmodifiableSet;
                    LinkedHashSet linkedHashSet2 = new LinkedHashSet(unmodifiableSet.size() * 2);
                    while (r0.hasNext()) {
                    }
                    Set<String> unmodifiableSet2 = Collections.unmodifiableSet(linkedHashSet2);
                    AVAILABLE_JAVA_CIPHER_SUITES = unmodifiableSet2;
                    Set<String> set = AVAILABLE_OPENSSL_CIPHER_SUITES;
                    LinkedHashSet linkedHashSet3 = new LinkedHashSet(set.size() + unmodifiableSet2.size());
                    it = set.iterator();
                    while (it.hasNext()) {
                    }
                    it2 = AVAILABLE_JAVA_CIPHER_SUITES.iterator();
                    while (it2.hasNext()) {
                    }
                    AVAILABLE_CIPHER_SUITES = linkedHashSet3;
                    SUPPORTS_KEYMANAGER_FACTORY = z4;
                    SUPPORTS_HOSTNAME_VALIDATION = z;
                    USE_KEYMANAGER_FACTORY = z2;
                    LinkedHashSet linkedHashSet4 = new LinkedHashSet(6);
                    linkedHashSet4.add(PROTOCOL_SSL_V2_HELLO);
                    if (doesSupportProtocol(1)) {
                    }
                    if (doesSupportProtocol(2)) {
                    }
                    if (doesSupportProtocol(4)) {
                    }
                    if (doesSupportProtocol(8)) {
                    }
                    if (doesSupportProtocol(16)) {
                    }
                    SUPPORTED_PROTOCOLS_SET = Collections.unmodifiableSet(linkedHashSet4);
                }
            } catch (Exception e3) {
                e = e3;
                logger.warn("Failed to get the list of available OpenSSL cipher suites.", (Throwable) e);
                Set<String> unmodifiableSet3 = Collections.unmodifiableSet(linkedHashSet);
                AVAILABLE_OPENSSL_CIPHER_SUITES = unmodifiableSet3;
                LinkedHashSet linkedHashSet22 = new LinkedHashSet(unmodifiableSet3.size() * 2);
                while (r0.hasNext()) {
                }
                Set<String> unmodifiableSet22 = Collections.unmodifiableSet(linkedHashSet22);
                AVAILABLE_JAVA_CIPHER_SUITES = unmodifiableSet22;
                Set<String> set2 = AVAILABLE_OPENSSL_CIPHER_SUITES;
                LinkedHashSet linkedHashSet32 = new LinkedHashSet(set2.size() + unmodifiableSet22.size());
                it = set2.iterator();
                while (it.hasNext()) {
                }
                it2 = AVAILABLE_JAVA_CIPHER_SUITES.iterator();
                while (it2.hasNext()) {
                }
                AVAILABLE_CIPHER_SUITES = linkedHashSet32;
                SUPPORTS_KEYMANAGER_FACTORY = z4;
                SUPPORTS_HOSTNAME_VALIDATION = z;
                USE_KEYMANAGER_FACTORY = z2;
                LinkedHashSet linkedHashSet42 = new LinkedHashSet(6);
                linkedHashSet42.add(PROTOCOL_SSL_V2_HELLO);
                if (doesSupportProtocol(1)) {
                }
                if (doesSupportProtocol(2)) {
                }
                if (doesSupportProtocol(4)) {
                }
                if (doesSupportProtocol(8)) {
                }
                if (doesSupportProtocol(16)) {
                }
                SUPPORTED_PROTOCOLS_SET = Collections.unmodifiableSet(linkedHashSet42);
            }
            try {
                SSLContext.setCipherSuite(make, "ALL");
                long newSSL = SSL.newSSL(make, true);
                try {
                    for (String str : SSL.getCiphers(newSSL)) {
                        if (str != null && !str.isEmpty() && !linkedHashSet.contains(str)) {
                            linkedHashSet.add(str);
                        }
                    }
                    try {
                        SSL.setHostNameValidation(newSSL, 0, "netty.io");
                        z = true;
                    } catch (Throwable unused) {
                        logger.debug("Hostname Verification not supported.");
                        z = false;
                    }
                    try {
                        j = ReferenceCountedOpenSslContext.toBIO(new SelfSignedCertificate().cert());
                    } catch (Throwable unused2) {
                        j = 0;
                    }
                    try {
                        try {
                            SSL.setCertificateChainBio(newSSL, j, false);
                            try {
                                try {
                                    z4 = ((Boolean) AccessController.doPrivileged(new PrivilegedAction<Boolean>() { // from class: io.netty.handler.ssl.OpenSsl.1
                                        /* JADX WARN: Can't rename method to resolve collision */
                                        @Override // java.security.PrivilegedAction
                                        public Boolean run() {
                                            return Boolean.valueOf(SystemPropertyUtil.getBoolean("io.netty.handler.ssl.openssl.useKeyManagerFactory", true));
                                        }
                                    })).booleanValue();
                                } catch (Throwable unused3) {
                                    logger.debug("Failed to get useKeyManagerFactory system property.");
                                }
                                j2 = j;
                                z2 = z4;
                                z4 = true;
                            } catch (Throwable unused4) {
                                z3 = true;
                                try {
                                    logger.debug("KeyManagerFactory not supported.");
                                    z4 = z3;
                                    j2 = j;
                                    z2 = false;
                                    SSL.freeSSL(newSSL);
                                    if (j2 != 0) {
                                    }
                                    SSLContext.free(make);
                                    Set<String> unmodifiableSet32 = Collections.unmodifiableSet(linkedHashSet);
                                    AVAILABLE_OPENSSL_CIPHER_SUITES = unmodifiableSet32;
                                    LinkedHashSet linkedHashSet222 = new LinkedHashSet(unmodifiableSet32.size() * 2);
                                    while (r0.hasNext()) {
                                    }
                                    Set<String> unmodifiableSet222 = Collections.unmodifiableSet(linkedHashSet222);
                                    AVAILABLE_JAVA_CIPHER_SUITES = unmodifiableSet222;
                                    Set<String> set22 = AVAILABLE_OPENSSL_CIPHER_SUITES;
                                    LinkedHashSet linkedHashSet322 = new LinkedHashSet(set22.size() + unmodifiableSet222.size());
                                    it = set22.iterator();
                                    while (it.hasNext()) {
                                    }
                                    it2 = AVAILABLE_JAVA_CIPHER_SUITES.iterator();
                                    while (it2.hasNext()) {
                                    }
                                    AVAILABLE_CIPHER_SUITES = linkedHashSet322;
                                    SUPPORTS_KEYMANAGER_FACTORY = z4;
                                    SUPPORTS_HOSTNAME_VALIDATION = z;
                                    USE_KEYMANAGER_FACTORY = z2;
                                    LinkedHashSet linkedHashSet422 = new LinkedHashSet(6);
                                    linkedHashSet422.add(PROTOCOL_SSL_V2_HELLO);
                                    if (doesSupportProtocol(1)) {
                                    }
                                    if (doesSupportProtocol(2)) {
                                    }
                                    if (doesSupportProtocol(4)) {
                                    }
                                    if (doesSupportProtocol(8)) {
                                    }
                                    if (doesSupportProtocol(16)) {
                                    }
                                    SUPPORTED_PROTOCOLS_SET = Collections.unmodifiableSet(linkedHashSet422);
                                } catch (Throwable th3) {
                                    th = th3;
                                    try {
                                        SSL.freeSSL(newSSL);
                                        if (j != 0) {
                                            SSL.freeBIO(j);
                                        }
                                        throw th;
                                    } catch (Throwable th4) {
                                        th = th4;
                                        SSLContext.free(make);
                                        throw th;
                                    }
                                }
                            }
                        } catch (Throwable unused5) {
                            z3 = false;
                            logger.debug("KeyManagerFactory not supported.");
                            z4 = z3;
                            j2 = j;
                            z2 = false;
                            SSL.freeSSL(newSSL);
                            if (j2 != 0) {
                            }
                            SSLContext.free(make);
                            Set<String> unmodifiableSet322 = Collections.unmodifiableSet(linkedHashSet);
                            AVAILABLE_OPENSSL_CIPHER_SUITES = unmodifiableSet322;
                            LinkedHashSet linkedHashSet2222 = new LinkedHashSet(unmodifiableSet322.size() * 2);
                            while (r0.hasNext()) {
                            }
                            Set<String> unmodifiableSet2222 = Collections.unmodifiableSet(linkedHashSet2222);
                            AVAILABLE_JAVA_CIPHER_SUITES = unmodifiableSet2222;
                            Set<String> set222 = AVAILABLE_OPENSSL_CIPHER_SUITES;
                            LinkedHashSet linkedHashSet3222 = new LinkedHashSet(set222.size() + unmodifiableSet2222.size());
                            it = set222.iterator();
                            while (it.hasNext()) {
                            }
                            it2 = AVAILABLE_JAVA_CIPHER_SUITES.iterator();
                            while (it2.hasNext()) {
                            }
                            AVAILABLE_CIPHER_SUITES = linkedHashSet3222;
                            SUPPORTS_KEYMANAGER_FACTORY = z4;
                            SUPPORTS_HOSTNAME_VALIDATION = z;
                            USE_KEYMANAGER_FACTORY = z2;
                            LinkedHashSet linkedHashSet4222 = new LinkedHashSet(6);
                            linkedHashSet4222.add(PROTOCOL_SSL_V2_HELLO);
                            if (doesSupportProtocol(1)) {
                            }
                            if (doesSupportProtocol(2)) {
                            }
                            if (doesSupportProtocol(4)) {
                            }
                            if (doesSupportProtocol(8)) {
                            }
                            if (doesSupportProtocol(16)) {
                            }
                            SUPPORTED_PROTOCOLS_SET = Collections.unmodifiableSet(linkedHashSet4222);
                        }
                        SSL.freeSSL(newSSL);
                        if (j2 != 0) {
                            SSL.freeBIO(j2);
                        }
                        SSLContext.free(make);
                        Set<String> unmodifiableSet3222 = Collections.unmodifiableSet(linkedHashSet);
                        AVAILABLE_OPENSSL_CIPHER_SUITES = unmodifiableSet3222;
                        LinkedHashSet linkedHashSet22222 = new LinkedHashSet(unmodifiableSet3222.size() * 2);
                        for (String str2 : unmodifiableSet3222) {
                            linkedHashSet22222.add(CipherSuiteConverter.toJava(str2, IMAPSClient.DEFAULT_PROTOCOL));
                            linkedHashSet22222.add(CipherSuiteConverter.toJava(str2, "SSL"));
                        }
                        Set<String> unmodifiableSet22222 = Collections.unmodifiableSet(linkedHashSet22222);
                        AVAILABLE_JAVA_CIPHER_SUITES = unmodifiableSet22222;
                        Set<String> set2222 = AVAILABLE_OPENSSL_CIPHER_SUITES;
                        LinkedHashSet linkedHashSet32222 = new LinkedHashSet(set2222.size() + unmodifiableSet22222.size());
                        it = set2222.iterator();
                        while (it.hasNext()) {
                            linkedHashSet32222.add(it.next());
                        }
                        it2 = AVAILABLE_JAVA_CIPHER_SUITES.iterator();
                        while (it2.hasNext()) {
                            linkedHashSet32222.add(it2.next());
                        }
                        AVAILABLE_CIPHER_SUITES = linkedHashSet32222;
                        SUPPORTS_KEYMANAGER_FACTORY = z4;
                        SUPPORTS_HOSTNAME_VALIDATION = z;
                        USE_KEYMANAGER_FACTORY = z2;
                        LinkedHashSet linkedHashSet42222 = new LinkedHashSet(6);
                        linkedHashSet42222.add(PROTOCOL_SSL_V2_HELLO);
                        if (doesSupportProtocol(1)) {
                            linkedHashSet42222.add(PROTOCOL_SSL_V2);
                        }
                        if (doesSupportProtocol(2)) {
                            linkedHashSet42222.add(PROTOCOL_SSL_V3);
                        }
                        if (doesSupportProtocol(4)) {
                            linkedHashSet42222.add(PROTOCOL_TLS_V1);
                        }
                        if (doesSupportProtocol(8)) {
                            linkedHashSet42222.add(PROTOCOL_TLS_V1_1);
                        }
                        if (doesSupportProtocol(16)) {
                            linkedHashSet42222.add(PROTOCOL_TLS_V1_2);
                        }
                        SUPPORTED_PROTOCOLS_SET = Collections.unmodifiableSet(linkedHashSet42222);
                    } catch (Throwable th5) {
                        th = th5;
                        SSLContext.free(make);
                        throw th;
                    }
                } catch (Throwable th6) {
                    th = th6;
                    j = 0;
                    z3 = false;
                }
            } catch (Throwable th7) {
                th = th7;
            }
        } else {
            AVAILABLE_OPENSSL_CIPHER_SUITES = Collections.emptySet();
            AVAILABLE_JAVA_CIPHER_SUITES = Collections.emptySet();
            AVAILABLE_CIPHER_SUITES = Collections.emptySet();
            SUPPORTS_KEYMANAGER_FACTORY = false;
            SUPPORTS_HOSTNAME_VALIDATION = false;
            USE_KEYMANAGER_FACTORY = false;
            SUPPORTED_PROTOCOLS_SET = Collections.emptySet();
        }
    }

    private static boolean doesSupportProtocol(int i) {
        try {
            long make = SSLContext.make(i, 2);
            if (make == -1) {
                return true;
            }
            SSLContext.free(make);
            return true;
        } catch (Exception unused) {
            return false;
        }
    }

    public static boolean isAvailable() {
        return UNAVAILABILITY_CAUSE == null;
    }

    public static boolean isAlpnSupported() {
        return ((long) version()) >= 268443648;
    }

    public static int version() {
        if (isAvailable()) {
            return SSL.version();
        }
        return -1;
    }

    public static String versionString() {
        if (isAvailable()) {
            return SSL.versionString();
        }
        return null;
    }

    public static void ensureAvailability() {
        Throwable th = UNAVAILABILITY_CAUSE;
        if (th != null) {
            throw ((Error) new UnsatisfiedLinkError("failed to load the required native library").initCause(th));
        }
    }

    public static Throwable unavailabilityCause() {
        return UNAVAILABILITY_CAUSE;
    }

    @Deprecated
    public static Set<String> availableCipherSuites() {
        return availableOpenSslCipherSuites();
    }

    public static Set<String> availableOpenSslCipherSuites() {
        return AVAILABLE_OPENSSL_CIPHER_SUITES;
    }

    public static Set<String> availableJavaCipherSuites() {
        return AVAILABLE_JAVA_CIPHER_SUITES;
    }

    public static boolean isCipherSuiteAvailable(String str) {
        String openSsl = CipherSuiteConverter.toOpenSsl(str);
        if (openSsl != null) {
            str = openSsl;
        }
        return AVAILABLE_OPENSSL_CIPHER_SUITES.contains(str);
    }

    public static boolean supportsKeyManagerFactory() {
        return SUPPORTS_KEYMANAGER_FACTORY;
    }

    public static boolean supportsHostnameValidation() {
        return SUPPORTS_HOSTNAME_VALIDATION;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static boolean useKeyManagerFactory() {
        return USE_KEYMANAGER_FACTORY;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static long memoryAddress(ByteBuf byteBuf) {
        return byteBuf.hasMemoryAddress() ? byteBuf.memoryAddress() : Buffer.address(byteBuf.nioBuffer());
    }

    private OpenSsl() {
    }

    private static void loadTcNative() throws Exception {
        String normalizeOs = normalizeOs(SystemPropertyUtil.get("os.name", ""));
        String normalizeArch = normalizeArch(SystemPropertyUtil.get("os.arch", ""));
        LinkedHashSet linkedHashSet = new LinkedHashSet(3);
        linkedHashSet.add("netty-tcnative-" + normalizeOs + '-' + normalizeArch);
        if (LINUX.equalsIgnoreCase(normalizeOs)) {
            linkedHashSet.add("netty-tcnative-" + normalizeOs + '-' + normalizeArch + "-fedora");
        }
        linkedHashSet.add("netty-tcnative");
        NativeLibraryLoader.loadFirstAvailable(SSL.class.getClassLoader(), (String[]) linkedHashSet.toArray(new String[linkedHashSet.size()]));
    }

    private static boolean initializeTcNative() throws Exception {
        return Library.initialize();
    }

    private static String normalizeOs(String str) {
        String normalize = normalize(str);
        if (normalize.startsWith("aix")) {
            return "aix";
        }
        if (normalize.startsWith("hpux")) {
            return "hpux";
        }
        if (normalize.startsWith("os400") && (normalize.length() <= 5 || !Character.isDigit(normalize.charAt(5)))) {
            return "os400";
        }
        if (normalize.startsWith(LINUX)) {
            return LINUX;
        }
        String str2 = "osx";
        if (!normalize.startsWith("macosx") && !normalize.startsWith("osx")) {
            if (normalize.startsWith("freebsd")) {
                return "freebsd";
            }
            if (normalize.startsWith("openbsd")) {
                return "openbsd";
            }
            if (normalize.startsWith("netbsd")) {
                return "netbsd";
            }
            str2 = "sunos";
            if (!normalize.startsWith("solaris") && !normalize.startsWith("sunos")) {
                return normalize.startsWith("windows") ? "windows" : "unknown";
            }
        }
        return str2;
    }

    private static String normalizeArch(String str) {
        String normalize = normalize(str);
        return normalize.matches("^(x8664|amd64|ia32e|em64t|x64)$") ? "x86_64" : normalize.matches("^(x8632|x86|i[3-6]86|ia32|x32)$") ? "x86_32" : normalize.matches("^(ia64|itanium64)$") ? "itanium_64" : normalize.matches("^(sparc|sparc32)$") ? "sparc_32" : normalize.matches("^(sparcv9|sparc64)$") ? "sparc_64" : normalize.matches("^(arm|arm32)$") ? "arm_32" : "aarch64".equals(normalize) ? "aarch_64" : normalize.matches("^(ppc|ppc32)$") ? "ppc_32" : "ppc64".equals(normalize) ? "ppc_64" : "ppc64le".equals(normalize) ? "ppcle_64" : "s390".equals(normalize) ? "s390_32" : "s390x".equals(normalize) ? "s390_64" : "unknown";
    }

    private static String normalize(String str) {
        return str.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", "");
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void releaseIfNeeded(ReferenceCounted referenceCounted) {
        if (referenceCounted.refCnt() > 0) {
            ReferenceCountUtil.safeRelease(referenceCounted);
        }
    }
}
