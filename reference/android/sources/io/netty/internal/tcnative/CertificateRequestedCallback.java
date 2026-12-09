package io.netty.internal.tcnative;

/* loaded from: classes2.dex */
public interface CertificateRequestedCallback {
    public static final byte TLS_CT_DSS_FIXED_DH = 4;
    public static final byte TLS_CT_DSS_SIGN = 2;
    public static final byte TLS_CT_ECDSA_FIXED_ECDH = 66;
    public static final byte TLS_CT_ECDSA_SIGN = 64;
    public static final byte TLS_CT_RSA_FIXED_DH = 3;
    public static final byte TLS_CT_RSA_FIXED_ECDH = 65;
    public static final byte TLS_CT_RSA_SIGN = 1;

    KeyMaterial requested(long j, byte[] bArr, byte[][] bArr2);

    /* loaded from: classes2.dex */
    public static class KeyMaterial {
        private final long certificateChain;
        private final long privateKey;

        public KeyMaterial(long j, long j2) {
            this.certificateChain = j;
            this.privateKey = j2;
        }

        public final long privateKey() {
            return this.privateKey;
        }

        public final long certificateChain() {
            return this.certificateChain;
        }
    }
}
