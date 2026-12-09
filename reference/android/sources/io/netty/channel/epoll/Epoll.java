package io.netty.channel.epoll;

import io.netty.channel.unix.FileDescriptor;
import io.netty.util.internal.PlatformDependent;

/* loaded from: classes.dex */
public final class Epoll {
    private static final Throwable UNAVAILABILITY_CAUSE;

    /* JADX WARN: Removed duplicated region for block: B:10:0x0026  */
    /* JADX WARN: Removed duplicated region for block: B:13:0x0029  */
    static {
        FileDescriptor fileDescriptor;
        try {
            fileDescriptor = Native.newEpollCreate();
            try {
                FileDescriptor newEventFd = Native.newEventFd();
                if (fileDescriptor != null) {
                    try {
                        fileDescriptor.close();
                    } catch (Exception unused) {
                    }
                }
                if (newEventFd != null) {
                    try {
                        newEventFd.close();
                    } catch (Exception unused2) {
                    }
                }
                th = null;
            } catch (Throwable th) {
                th = th;
                if (fileDescriptor != null) {
                    try {
                        fileDescriptor.close();
                    } catch (Exception unused3) {
                    }
                }
                if (th == null) {
                }
            }
        } catch (Throwable th2) {
            th = th2;
            fileDescriptor = null;
        }
        if (th == null) {
            UNAVAILABILITY_CAUSE = th;
        } else {
            UNAVAILABILITY_CAUSE = PlatformDependent.hasUnsafe() ? null : new IllegalStateException("sun.misc.Unsafe not available");
        }
    }

    public static boolean isAvailable() {
        return UNAVAILABILITY_CAUSE == null;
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

    private Epoll() {
    }
}
