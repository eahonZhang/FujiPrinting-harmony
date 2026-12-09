package com.hannto.laser;

/* loaded from: classes.dex */
public class a implements k {
    private int a;
    private int b;
    private final int c;
    private final float d;

    public a() {
        this(2500, 1, 1.0f);
    }

    public a(int i, int i2, float f) {
        this.a = i;
        this.c = i2;
        this.d = f;
    }

    @Override // com.hannto.laser.k
    public int a() {
        return this.a;
    }

    @Override // com.hannto.laser.k
    public void a(HanntoError hanntoError) {
        this.b++;
        int i = this.a;
        this.a = i + ((int) (i * this.d));
        if (!b()) {
            throw hanntoError;
        }
    }

    protected boolean b() {
        return this.b <= this.c;
    }
}
