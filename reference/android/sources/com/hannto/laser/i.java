package com.hannto.laser;

/* loaded from: classes.dex */
public class i<T> {
    public final T a;
    public final HanntoError b;
    public boolean c;

    /* loaded from: classes.dex */
    public interface a {
        void a(HanntoError hanntoError);
    }

    /* loaded from: classes.dex */
    public interface b<T> {
        void a(T t);
    }

    private i(HanntoError hanntoError) {
        this.c = false;
        this.a = null;
        this.b = hanntoError;
    }

    private i(T t) {
        this.c = false;
        this.a = t;
        this.b = null;
    }

    public static <T> i<T> a(HanntoError hanntoError) {
        return new i<>(hanntoError);
    }

    public static <T> i<T> a(T t) {
        return new i<>(t);
    }

    public boolean a() {
        return this.b == null;
    }
}
