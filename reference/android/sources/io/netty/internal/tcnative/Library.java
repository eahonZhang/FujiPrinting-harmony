package io.netty.internal.tcnative;

import java.io.File;

/* loaded from: classes2.dex */
public final class Library {
    private static final String[] NAMES = {"netty-tcnative", "libnetty-tcnative", "netty-tcnative-1", "libnetty-tcnative-1"};
    private static Library _instance = null;

    private static native String aprVersionString();

    private static native boolean has(int i);

    private static native boolean initialize0();

    private static native int version(int i);

    /* JADX WARN: Code restructure failed: missing block: B:10:0x005e, code lost:
    
        if (r4 == false) goto L28;
     */
    /* JADX WARN: Code restructure failed: missing block: B:11:0x0060, code lost:
    
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:14:0x006a, code lost:
    
        throw new java.lang.UnsatisfiedLinkError(r1.toString());
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private Library() throws Exception {
        String[] split = System.getProperty("java.library.path").split(File.pathSeparator);
        StringBuilder sb = new StringBuilder();
        int i = 0;
        boolean z = false;
        while (true) {
            String[] strArr = NAMES;
            if (i >= strArr.length) {
                break;
            }
            try {
                System.loadLibrary(strArr[i]);
                z = true;
            } catch (ThreadDeath e) {
                throw e;
            } catch (VirtualMachineError e2) {
                throw e2;
            } catch (Throwable th) {
                String mapLibraryName = System.mapLibraryName(NAMES[i]);
                for (String str : split) {
                    if (new File(str, mapLibraryName).exists()) {
                        throw new RuntimeException(th);
                    }
                }
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(th.getMessage());
            }
            if (z) {
                break;
            } else {
                i++;
            }
        }
    }

    private Library(String str) {
        if ("provided".equals(str)) {
            return;
        }
        System.loadLibrary(str);
    }

    public static boolean initialize() throws Exception {
        return initialize("provided", null);
    }

    public static boolean initialize(String str, String str2) throws Exception {
        if (_instance == null) {
            if (str == null) {
                _instance = new Library();
            } else {
                _instance = new Library(str);
            }
            if (version(17) < 1) {
                throw new UnsatisfiedLinkError("Unsupported APR Version (" + aprVersionString() + ")");
            }
            if (!has(2)) {
                throw new UnsatisfiedLinkError("Missing APR_HAS_THREADS");
            }
        }
        return initialize0() && SSL.initialize(str2) == 0;
    }
}
