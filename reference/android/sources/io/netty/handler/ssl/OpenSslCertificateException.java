package io.netty.handler.ssl;

import io.netty.internal.tcnative.CertificateVerifier;
import java.security.cert.CertificateException;

/* loaded from: classes2.dex */
public final class OpenSslCertificateException extends CertificateException {
    private static final long serialVersionUID = 5542675253797129798L;
    private final int errorCode;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public OpenSslCertificateException(int i) {
        this((String) null, i);
    }

    public OpenSslCertificateException(String str, int i) {
        super(str);
        this.errorCode = checkErrorCode(i);
    }

    public OpenSslCertificateException(String str, Throwable th, int i) {
        super(str, th);
        this.errorCode = checkErrorCode(i);
    }

    public OpenSslCertificateException(Throwable th, int i) {
        this(null, th, i);
    }

    public int errorCode() {
        return this.errorCode;
    }

    private static int checkErrorCode(int i) {
        if (i >= CertificateVerifier.X509_V_OK && i <= CertificateVerifier.X509_V_ERR_DANE_NO_MATCH) {
            return i;
        }
        throw new IllegalArgumentException("errorCode must be " + CertificateVerifier.X509_V_OK + " => " + CertificateVerifier.X509_V_ERR_DANE_NO_MATCH + ". See https://www.openssl.org/docs/manmaster/apps/verify.html .");
    }
}
