package io.netty.handler.ssl;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.handler.ssl.ApplicationProtocolConfig;
import io.netty.internal.tcnative.Buffer;
import io.netty.internal.tcnative.SSL;
import io.netty.util.AbstractReferenceCounted;
import io.netty.util.ReferenceCounted;
import io.netty.util.ResourceLeakDetector;
import io.netty.util.ResourceLeakDetectorFactory;
import io.netty.util.ResourceLeakTracker;
import io.netty.util.internal.EmptyArrays;
import io.netty.util.internal.ObjectUtil;
import io.netty.util.internal.PlatformDependent;
import io.netty.util.internal.ThrowableUtil;
import io.netty.util.internal.logging.InternalLogger;
import io.netty.util.internal.logging.InternalLoggerFactory;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import java.security.Principal;
import java.security.cert.Certificate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import javax.net.ssl.SNIMatcher;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLEngineResult;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLHandshakeException;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLPeerUnverifiedException;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSessionBindingEvent;
import javax.net.ssl.SSLSessionBindingListener;
import javax.net.ssl.SSLSessionContext;
import javax.security.cert.X509Certificate;
import org.apache.commons.net.imap.IMAPSClient;

/* loaded from: classes2.dex */
public class ReferenceCountedOpenSslEngine extends SSLEngine implements ReferenceCounted {
    static final /* synthetic */ boolean $assertionsDisabled = false;
    private static final int DEFAULT_HOSTNAME_VALIDATION_FLAGS = 0;
    private static final String INVALID_CIPHER = "SSL_NULL_WITH_NULL_NULL";
    static final int MAX_ENCRYPTED_PACKET_LENGTH = 16474;
    static final int MAX_PLAINTEXT_LENGTH = 16384;
    static final int MAX_TLS_RECORD_OVERHEAD_LENGTH = 90;
    private Object algorithmConstraints;
    private final ByteBufAllocator alloc;
    private final OpenSslApplicationProtocolNegotiator apn;
    private boolean certificateSet;
    private volatile ClientAuth clientAuth;
    private final boolean clientMode;
    private volatile int destroyed;
    private String endPointIdentificationAlgorithm;
    private final OpenSslEngineMap engineMap;
    SSLHandshakeException handshakeException;
    private HandshakeState handshakeState;
    private boolean isInboundDone;
    private final OpenSslKeyMaterialManager keyMaterialManager;
    private volatile long lastAccessed;
    private final ResourceLeakTracker<ReferenceCountedOpenSslEngine> leak;
    private final Certificate[] localCerts;
    private long networkBIO;
    private boolean outboundClosed;
    private boolean receivedShutdown;
    private final AbstractReferenceCounted refCnt;
    private final boolean rejectRemoteInitiatedRenegation;
    private boolean renegotiationPending;
    private final OpenSslSession session;
    private final ByteBuffer[] singleDstBuffer;
    private final ByteBuffer[] singleSrcBuffer;
    private List<String> sniHostNames;
    private long ssl;
    private static final InternalLogger logger = InternalLoggerFactory.getInstance((Class<?>) ReferenceCountedOpenSslEngine.class);
    private static final SSLException BEGIN_HANDSHAKE_ENGINE_CLOSED = (SSLException) ThrowableUtil.unknownStackTrace(new SSLException("engine closed"), ReferenceCountedOpenSslEngine.class, "beginHandshake()");
    private static final SSLException HANDSHAKE_ENGINE_CLOSED = (SSLException) ThrowableUtil.unknownStackTrace(new SSLException("engine closed"), ReferenceCountedOpenSslEngine.class, "handshake()");
    private static final SSLException RENEGOTIATION_UNSUPPORTED = (SSLException) ThrowableUtil.unknownStackTrace(new SSLException("renegotiation unsupported"), ReferenceCountedOpenSslEngine.class, "beginHandshake()");
    private static final ResourceLeakDetector<ReferenceCountedOpenSslEngine> leakDetector = ResourceLeakDetectorFactory.instance().newResourceLeakDetector(ReferenceCountedOpenSslEngine.class);
    private static final AtomicIntegerFieldUpdater<ReferenceCountedOpenSslEngine> DESTROYED_UPDATER = AtomicIntegerFieldUpdater.newUpdater(ReferenceCountedOpenSslEngine.class, "destroyed");
    private static final SSLEngineResult NEED_UNWRAP_OK = new SSLEngineResult(SSLEngineResult.Status.OK, SSLEngineResult.HandshakeStatus.NEED_UNWRAP, 0, 0);
    private static final SSLEngineResult NEED_UNWRAP_CLOSED = new SSLEngineResult(SSLEngineResult.Status.CLOSED, SSLEngineResult.HandshakeStatus.NEED_UNWRAP, 0, 0);
    private static final SSLEngineResult NEED_WRAP_OK = new SSLEngineResult(SSLEngineResult.Status.OK, SSLEngineResult.HandshakeStatus.NEED_WRAP, 0, 0);
    private static final SSLEngineResult NEED_WRAP_CLOSED = new SSLEngineResult(SSLEngineResult.Status.CLOSED, SSLEngineResult.HandshakeStatus.NEED_WRAP, 0, 0);
    private static final SSLEngineResult CLOSED_NOT_HANDSHAKING = new SSLEngineResult(SSLEngineResult.Status.CLOSED, SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING, 0, 0);

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes2.dex */
    public enum HandshakeState {
        NOT_STARTED,
        STARTED_IMPLICITLY,
        STARTED_EXPLICITLY,
        FINISHED
    }

    @Override // javax.net.ssl.SSLEngine
    public final Runnable getDelegatedTask() {
        return null;
    }

    @Override // javax.net.ssl.SSLEngine
    public final boolean getEnableSessionCreation() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public ReferenceCountedOpenSslEngine(ReferenceCountedOpenSslContext referenceCountedOpenSslContext, ByteBufAllocator byteBufAllocator, String str, int i, boolean z) {
        super(str, i);
        this.handshakeState = HandshakeState.NOT_STARTED;
        this.refCnt = new AbstractReferenceCounted() { // from class: io.netty.handler.ssl.ReferenceCountedOpenSslEngine.1
            static final /* synthetic */ boolean $assertionsDisabled = false;

            @Override // io.netty.util.ReferenceCounted
            public ReferenceCounted touch(Object obj) {
                if (ReferenceCountedOpenSslEngine.this.leak != null) {
                    ReferenceCountedOpenSslEngine.this.leak.record(obj);
                }
                return ReferenceCountedOpenSslEngine.this;
            }

            @Override // io.netty.util.AbstractReferenceCounted
            protected void deallocate() {
                ReferenceCountedOpenSslEngine.this.shutdown();
                if (ReferenceCountedOpenSslEngine.this.leak != null) {
                    ReferenceCountedOpenSslEngine.this.leak.close(ReferenceCountedOpenSslEngine.this);
                }
            }
        };
        this.clientAuth = ClientAuth.NONE;
        this.lastAccessed = -1L;
        this.singleSrcBuffer = new ByteBuffer[1];
        this.singleDstBuffer = new ByteBuffer[1];
        OpenSsl.ensureAvailability();
        this.leak = z ? leakDetector.track(this) : null;
        this.alloc = (ByteBufAllocator) ObjectUtil.checkNotNull(byteBufAllocator, "alloc");
        this.apn = (OpenSslApplicationProtocolNegotiator) referenceCountedOpenSslContext.applicationProtocolNegotiator();
        this.session = new OpenSslSession(referenceCountedOpenSslContext.sessionContext());
        boolean isClient = referenceCountedOpenSslContext.isClient();
        this.clientMode = isClient;
        this.engineMap = referenceCountedOpenSslContext.engineMap;
        this.rejectRemoteInitiatedRenegation = referenceCountedOpenSslContext.getRejectRemoteInitiatedRenegotiation();
        this.localCerts = referenceCountedOpenSslContext.keyCertChain;
        this.keyMaterialManager = referenceCountedOpenSslContext.keyMaterialManager();
        long newSSL = SSL.newSSL(referenceCountedOpenSslContext.ctx, true ^ referenceCountedOpenSslContext.isClient());
        this.ssl = newSSL;
        try {
            this.networkBIO = SSL.bioNewByteBuffer(newSSL, referenceCountedOpenSslContext.getBioNonApplicationBufferSize());
            setClientAuth(isClient ? ClientAuth.NONE : referenceCountedOpenSslContext.clientAuth);
            if (referenceCountedOpenSslContext.protocols != null) {
                setEnabledProtocols(referenceCountedOpenSslContext.protocols);
            }
            if (!isClient || str == null) {
                return;
            }
            SSL.setTlsExtHostName(this.ssl, str);
        } catch (Throwable th) {
            SSL.freeSSL(this.ssl);
            PlatformDependent.throwException(th);
        }
    }

    @Override // io.netty.util.ReferenceCounted
    public final int refCnt() {
        return this.refCnt.refCnt();
    }

    @Override // io.netty.util.ReferenceCounted
    public final ReferenceCounted retain() {
        this.refCnt.retain();
        return this;
    }

    @Override // io.netty.util.ReferenceCounted
    public final ReferenceCounted retain(int i) {
        this.refCnt.retain(i);
        return this;
    }

    @Override // io.netty.util.ReferenceCounted
    public final ReferenceCounted touch() {
        this.refCnt.touch();
        return this;
    }

    @Override // io.netty.util.ReferenceCounted
    public final ReferenceCounted touch(Object obj) {
        this.refCnt.touch(obj);
        return this;
    }

    @Override // io.netty.util.ReferenceCounted
    public final boolean release() {
        return this.refCnt.release();
    }

    @Override // io.netty.util.ReferenceCounted
    public final boolean release(int i) {
        return this.refCnt.release(i);
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized SSLSession getHandshakeSession() {
        int i = AnonymousClass2.$SwitchMap$io$netty$handler$ssl$ReferenceCountedOpenSslEngine$HandshakeState[this.handshakeState.ordinal()];
        if (i == 1 || i == 2) {
            return null;
        }
        return this.session;
    }

    public final synchronized long sslPointer() {
        return this.ssl;
    }

    public final synchronized void shutdown() {
        if (DESTROYED_UPDATER.compareAndSet(this, 0, 1)) {
            this.engineMap.remove(this.ssl);
            SSL.freeSSL(this.ssl);
            this.networkBIO = 0L;
            this.ssl = 0L;
            this.outboundClosed = true;
            this.isInboundDone = true;
        }
        SSL.clearError();
    }

    private int writePlaintextData(ByteBuffer byteBuffer, int i) {
        int writeToSSL;
        int position = byteBuffer.position();
        int limit = byteBuffer.limit();
        if (byteBuffer.isDirect()) {
            writeToSSL = SSL.writeToSSL(this.ssl, Buffer.address(byteBuffer) + position, i);
            if (writeToSSL > 0) {
                byteBuffer.position(position + writeToSSL);
            }
        } else {
            ByteBuf directBuffer = this.alloc.directBuffer(i);
            try {
                byteBuffer.limit(position + i);
                directBuffer.setBytes(0, byteBuffer);
                byteBuffer.limit(limit);
                writeToSSL = SSL.writeToSSL(this.ssl, OpenSsl.memoryAddress(directBuffer), i);
                if (writeToSSL > 0) {
                    byteBuffer.position(position + writeToSSL);
                } else {
                    byteBuffer.position(position);
                }
            } finally {
                directBuffer.release();
            }
        }
        return writeToSSL;
    }

    private ByteBuf writeEncryptedData(ByteBuffer byteBuffer, int i) {
        int position = byteBuffer.position();
        if (byteBuffer.isDirect()) {
            SSL.bioSetByteBuffer(this.networkBIO, Buffer.address(byteBuffer) + position, i, false);
            return null;
        }
        ByteBuf directBuffer = this.alloc.directBuffer(i);
        try {
            int limit = byteBuffer.limit();
            byteBuffer.limit(position + i);
            directBuffer.writeBytes(byteBuffer);
            byteBuffer.position(position);
            byteBuffer.limit(limit);
            SSL.bioSetByteBuffer(this.networkBIO, OpenSsl.memoryAddress(directBuffer), i, false);
            return directBuffer;
        } catch (Throwable th) {
            directBuffer.release();
            PlatformDependent.throwException(th);
            return null;
        }
    }

    private int readPlaintextData(ByteBuffer byteBuffer) {
        int position = byteBuffer.position();
        if (byteBuffer.isDirect()) {
            int readFromSSL = SSL.readFromSSL(this.ssl, Buffer.address(byteBuffer) + position, byteBuffer.limit() - position);
            if (readFromSSL <= 0) {
                return readFromSSL;
            }
            byteBuffer.position(position + readFromSSL);
            return readFromSSL;
        }
        int limit = byteBuffer.limit();
        int min = Math.min(MAX_ENCRYPTED_PACKET_LENGTH, limit - position);
        ByteBuf directBuffer = this.alloc.directBuffer(min);
        try {
            int readFromSSL2 = SSL.readFromSSL(this.ssl, OpenSsl.memoryAddress(directBuffer), min);
            if (readFromSSL2 > 0) {
                byteBuffer.limit(position + readFromSSL2);
                directBuffer.getBytes(directBuffer.readerIndex(), byteBuffer);
                byteBuffer.limit(limit);
            }
            return readFromSSL2;
        } finally {
            directBuffer.release();
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:129:0x03cf A[Catch: all -> 0x03e7, TryCatch #5 {, blocks: (B:11:0x0013, B:13:0x0019, B:15:0x001f, B:18:0x0026, B:19:0x002b, B:22:0x0029, B:34:0x007a, B:36:0x0081, B:37:0x0098, B:39:0x008a, B:43:0x00a6, B:45:0x00ad, B:46:0x00c4, B:48:0x00b6, B:52:0x00d3, B:54:0x00da, B:55:0x00f1, B:57:0x00e3, B:127:0x03c8, B:129:0x03cf, B:130:0x03e6, B:131:0x03de, B:225:0x0120, B:227:0x0127, B:228:0x013e, B:230:0x0130, B:76:0x0180, B:78:0x0187, B:79:0x019e, B:81:0x0190, B:88:0x01af, B:90:0x01b6, B:91:0x01cd, B:93:0x01bf, B:99:0x01dd, B:101:0x01e4, B:102:0x01fb, B:104:0x01ed, B:136:0x0254, B:138:0x025b, B:139:0x0272, B:141:0x0264, B:161:0x02ac, B:163:0x02b3, B:164:0x02ca, B:166:0x02bc, B:179:0x02ff, B:181:0x0306, B:182:0x031d, B:184:0x030f, B:187:0x0325, B:189:0x032c, B:190:0x0343, B:192:0x0335, B:196:0x034f, B:198:0x0356, B:199:0x036d, B:201:0x035f, B:205:0x0379, B:207:0x0380, B:208:0x0397, B:210:0x0389, B:215:0x03a4, B:217:0x03ab, B:218:0x03c2, B:220:0x03b4), top: B:10:0x0013 }] */
    /* JADX WARN: Removed duplicated region for block: B:131:0x03de A[Catch: all -> 0x03e7, TryCatch #5 {, blocks: (B:11:0x0013, B:13:0x0019, B:15:0x001f, B:18:0x0026, B:19:0x002b, B:22:0x0029, B:34:0x007a, B:36:0x0081, B:37:0x0098, B:39:0x008a, B:43:0x00a6, B:45:0x00ad, B:46:0x00c4, B:48:0x00b6, B:52:0x00d3, B:54:0x00da, B:55:0x00f1, B:57:0x00e3, B:127:0x03c8, B:129:0x03cf, B:130:0x03e6, B:131:0x03de, B:225:0x0120, B:227:0x0127, B:228:0x013e, B:230:0x0130, B:76:0x0180, B:78:0x0187, B:79:0x019e, B:81:0x0190, B:88:0x01af, B:90:0x01b6, B:91:0x01cd, B:93:0x01bf, B:99:0x01dd, B:101:0x01e4, B:102:0x01fb, B:104:0x01ed, B:136:0x0254, B:138:0x025b, B:139:0x0272, B:141:0x0264, B:161:0x02ac, B:163:0x02b3, B:164:0x02ca, B:166:0x02bc, B:179:0x02ff, B:181:0x0306, B:182:0x031d, B:184:0x030f, B:187:0x0325, B:189:0x032c, B:190:0x0343, B:192:0x0335, B:196:0x034f, B:198:0x0356, B:199:0x036d, B:201:0x035f, B:205:0x0379, B:207:0x0380, B:208:0x0397, B:210:0x0389, B:215:0x03a4, B:217:0x03ab, B:218:0x03c2, B:220:0x03b4), top: B:10:0x0013 }] */
    @Override // javax.net.ssl.SSLEngine
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final SSLEngineResult wrap(ByteBuffer[] byteBufferArr, int i, int i2, ByteBuffer byteBuffer) throws SSLException {
        int i3;
        int i4;
        SSLEngineResult sSLEngineResult;
        if (byteBufferArr == null) {
            throw new IllegalArgumentException("srcs is null");
        }
        if (byteBuffer == null) {
            throw new IllegalArgumentException("dst is null");
        }
        if (i >= byteBufferArr.length || (i3 = i + i2) > byteBufferArr.length) {
            throw new IndexOutOfBoundsException("offset: " + i + ", length: " + i2 + " (expected: offset <= offset + length <= srcs.length (" + byteBufferArr.length + "))");
        }
        if (byteBuffer.isReadOnly()) {
            throw new ReadOnlyBufferException();
        }
        synchronized (this) {
            if (isOutboundDone()) {
                if (!isInboundDone() && !isDestroyed()) {
                    sSLEngineResult = NEED_UNWRAP_CLOSED;
                    return sSLEngineResult;
                }
                sSLEngineResult = CLOSED_NOT_HANDSHAKING;
                return sSLEngineResult;
            }
            int i5 = 0;
            ByteBuf byteBuf = null;
            try {
                if (byteBuffer.isDirect()) {
                    SSL.bioSetByteBuffer(this.networkBIO, Buffer.address(byteBuffer) + byteBuffer.position(), byteBuffer.remaining(), true);
                } else {
                    byteBuf = this.alloc.directBuffer(byteBuffer.remaining());
                    SSL.bioSetByteBuffer(this.networkBIO, OpenSsl.memoryAddress(byteBuf), byteBuf.writableBytes(), true);
                }
                int bioLengthByteBuffer = SSL.bioLengthByteBuffer(this.networkBIO);
                try {
                    try {
                        if (this.outboundClosed) {
                            int bioFlushByteBuffer = SSL.bioFlushByteBuffer(this.networkBIO);
                            if (bioFlushByteBuffer <= 0) {
                                SSLEngineResult newResultMayFinishHandshake = newResultMayFinishHandshake(SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING, 0, 0);
                                SSL.bioClearByteBuffer(this.networkBIO);
                                if (byteBuf == null) {
                                    byteBuffer.position(byteBuffer.position() + bioFlushByteBuffer);
                                } else {
                                    byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioFlushByteBuffer));
                                    byteBuf.release();
                                }
                                return newResultMayFinishHandshake;
                            }
                            if (!doSSLShutdown()) {
                                SSLEngineResult newResultMayFinishHandshake2 = newResultMayFinishHandshake(SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING, 0, bioFlushByteBuffer);
                                SSL.bioClearByteBuffer(this.networkBIO);
                                if (byteBuf == null) {
                                    byteBuffer.position(byteBuffer.position() + bioFlushByteBuffer);
                                } else {
                                    byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioFlushByteBuffer));
                                    byteBuf.release();
                                }
                                return newResultMayFinishHandshake2;
                            }
                            int bioLengthByteBuffer2 = bioLengthByteBuffer - SSL.bioLengthByteBuffer(this.networkBIO);
                            SSLEngineResult newResultMayFinishHandshake3 = newResultMayFinishHandshake(SSLEngineResult.HandshakeStatus.NEED_WRAP, 0, bioLengthByteBuffer2);
                            SSL.bioClearByteBuffer(this.networkBIO);
                            if (byteBuf == null) {
                                byteBuffer.position(byteBuffer.position() + bioLengthByteBuffer2);
                            } else {
                                byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioLengthByteBuffer2));
                                byteBuf.release();
                            }
                            return newResultMayFinishHandshake3;
                        }
                        SSLEngineResult.HandshakeStatus handshakeStatus = SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING;
                        if (this.handshakeState != HandshakeState.FINISHED) {
                            if (this.handshakeState != HandshakeState.STARTED_EXPLICITLY) {
                                this.handshakeState = HandshakeState.STARTED_IMPLICITLY;
                            }
                            int bioFlushByteBuffer2 = SSL.bioFlushByteBuffer(this.networkBIO);
                            if (bioFlushByteBuffer2 > 0) {
                                try {
                                    if (this.handshakeException != null) {
                                        SSLEngineResult newResult = newResult(SSLEngineResult.HandshakeStatus.NEED_WRAP, 0, bioFlushByteBuffer2);
                                        SSL.bioClearByteBuffer(this.networkBIO);
                                        if (byteBuf == null) {
                                            byteBuffer.position(byteBuffer.position() + bioFlushByteBuffer2);
                                        } else {
                                            byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioFlushByteBuffer2));
                                            byteBuf.release();
                                        }
                                        return newResult;
                                    }
                                } catch (Throwable th) {
                                    th = th;
                                    i5 = bioFlushByteBuffer2;
                                    SSL.bioClearByteBuffer(this.networkBIO);
                                    if (byteBuf == null) {
                                        byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), i5));
                                        byteBuf.release();
                                    } else {
                                        byteBuffer.position(byteBuffer.position() + i5);
                                    }
                                    throw th;
                                }
                            }
                            SSLEngineResult.HandshakeStatus handshake = handshake();
                            if (this.renegotiationPending && handshake == SSLEngineResult.HandshakeStatus.FINISHED) {
                                this.renegotiationPending = false;
                                SSL.setState(this.ssl, SSL.SSL_ST_ACCEPT);
                                this.handshakeState = HandshakeState.STARTED_EXPLICITLY;
                                handshake = handshake();
                            }
                            int bioLengthByteBuffer3 = bioLengthByteBuffer - SSL.bioLengthByteBuffer(this.networkBIO);
                            if (bioLengthByteBuffer3 > 0) {
                                SSLEngineResult newResult2 = newResult(mayFinishHandshake(handshake != SSLEngineResult.HandshakeStatus.FINISHED ? getHandshakeStatus(SSL.bioLengthNonApplication(this.networkBIO)) : SSLEngineResult.HandshakeStatus.FINISHED), 0, bioLengthByteBuffer3);
                                SSL.bioClearByteBuffer(this.networkBIO);
                                if (byteBuf == null) {
                                    byteBuffer.position(byteBuffer.position() + bioLengthByteBuffer3);
                                } else {
                                    byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioLengthByteBuffer3));
                                    byteBuf.release();
                                }
                                return newResult2;
                            }
                            if (handshake == SSLEngineResult.HandshakeStatus.NEED_UNWRAP) {
                                SSLEngineResult sSLEngineResult2 = isOutboundDone() ? NEED_UNWRAP_CLOSED : NEED_UNWRAP_OK;
                                SSL.bioClearByteBuffer(this.networkBIO);
                                if (byteBuf == null) {
                                    byteBuffer.position(byteBuffer.position() + bioLengthByteBuffer3);
                                } else {
                                    byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioLengthByteBuffer3));
                                    byteBuf.release();
                                }
                                return sSLEngineResult2;
                            }
                            if (this.outboundClosed) {
                                int bioFlushByteBuffer3 = SSL.bioFlushByteBuffer(this.networkBIO);
                                SSLEngineResult newResultMayFinishHandshake4 = newResultMayFinishHandshake(handshake, 0, bioFlushByteBuffer3);
                                SSL.bioClearByteBuffer(this.networkBIO);
                                if (byteBuf == null) {
                                    byteBuffer.position(byteBuffer.position() + bioFlushByteBuffer3);
                                } else {
                                    byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioFlushByteBuffer3));
                                    byteBuf.release();
                                }
                                return newResultMayFinishHandshake4;
                            }
                            SSLEngineResult.HandshakeStatus handshakeStatus2 = handshake;
                            i4 = bioLengthByteBuffer3;
                            handshakeStatus = handshakeStatus2;
                        } else {
                            i4 = 0;
                        }
                        int i6 = 0;
                        for (int i7 = i; i7 < i3; i7++) {
                            try {
                                ByteBuffer byteBuffer2 = byteBufferArr[i7];
                                if (byteBuffer2 == null) {
                                    throw new IllegalArgumentException("srcs[" + i7 + "] is null");
                                }
                                if (i6 != 16384 && ((i6 = i6 + byteBuffer2.remaining()) > 16384 || i6 < 0)) {
                                    i6 = 16384;
                                }
                            } catch (Throwable th2) {
                                th = th2;
                                i5 = i4;
                                SSL.bioClearByteBuffer(this.networkBIO);
                                if (byteBuf == null) {
                                }
                                throw th;
                            }
                        }
                        if (byteBuffer.remaining() < calculateOutNetBufSize(i6, i3 - i)) {
                            SSLEngineResult sSLEngineResult3 = new SSLEngineResult(SSLEngineResult.Status.BUFFER_OVERFLOW, getHandshakeStatus(), 0, 0);
                            SSL.bioClearByteBuffer(this.networkBIO);
                            if (byteBuf == null) {
                                byteBuffer.position(byteBuffer.position() + i4);
                            } else {
                                byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), i4));
                                byteBuf.release();
                            }
                            return sSLEngineResult3;
                        }
                        int bioFlushByteBuffer4 = SSL.bioFlushByteBuffer(this.networkBIO);
                        while (i < i3) {
                            ByteBuffer byteBuffer3 = byteBufferArr[i];
                            int remaining = byteBuffer3.remaining();
                            if (remaining != 0) {
                                int writePlaintextData = writePlaintextData(byteBuffer3, Math.min(remaining, 16384 - i5));
                                if (writePlaintextData > 0) {
                                    i5 += writePlaintextData;
                                    int bioLengthByteBuffer4 = SSL.bioLengthByteBuffer(this.networkBIO);
                                    int i8 = (bioLengthByteBuffer - bioLengthByteBuffer4) + bioFlushByteBuffer4;
                                    if (i5 != 16384 && i8 != byteBuffer.remaining()) {
                                        bioFlushByteBuffer4 = i8;
                                        bioLengthByteBuffer = bioLengthByteBuffer4;
                                    }
                                    SSLEngineResult newResultMayFinishHandshake5 = newResultMayFinishHandshake(handshakeStatus, i5, i8);
                                    SSL.bioClearByteBuffer(this.networkBIO);
                                    if (byteBuf == null) {
                                        byteBuffer.position(byteBuffer.position() + i8);
                                    } else {
                                        byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), i8));
                                        byteBuf.release();
                                    }
                                    return newResultMayFinishHandshake5;
                                }
                                int error = SSL.getError(this.ssl, writePlaintextData);
                                if (error == SSL.SSL_ERROR_ZERO_RETURN) {
                                    if (this.receivedShutdown) {
                                        SSLEngineResult newResult3 = newResult(SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING, i5, bioFlushByteBuffer4);
                                        SSL.bioClearByteBuffer(this.networkBIO);
                                        if (byteBuf == null) {
                                            byteBuffer.position(byteBuffer.position() + bioFlushByteBuffer4);
                                        } else {
                                            byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioFlushByteBuffer4));
                                            byteBuf.release();
                                        }
                                        return newResult3;
                                    }
                                    closeAll();
                                    int bioLengthByteBuffer5 = bioFlushByteBuffer4 + (bioLengthByteBuffer - SSL.bioLengthByteBuffer(this.networkBIO));
                                    SSLEngineResult newResult4 = newResult(mayFinishHandshake(handshakeStatus != SSLEngineResult.HandshakeStatus.FINISHED ? getHandshakeStatus(SSL.bioLengthNonApplication(this.networkBIO)) : SSLEngineResult.HandshakeStatus.FINISHED), i5, bioLengthByteBuffer5);
                                    SSL.bioClearByteBuffer(this.networkBIO);
                                    if (byteBuf == null) {
                                        byteBuffer.position(byteBuffer.position() + bioLengthByteBuffer5);
                                    } else {
                                        byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioLengthByteBuffer5));
                                        byteBuf.release();
                                    }
                                    return newResult4;
                                }
                                if (error == SSL.SSL_ERROR_WANT_READ) {
                                    SSLEngineResult newResult5 = newResult(SSLEngineResult.HandshakeStatus.NEED_UNWRAP, i5, bioFlushByteBuffer4);
                                    SSL.bioClearByteBuffer(this.networkBIO);
                                    if (byteBuf == null) {
                                        byteBuffer.position(byteBuffer.position() + bioFlushByteBuffer4);
                                    } else {
                                        byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioFlushByteBuffer4));
                                        byteBuf.release();
                                    }
                                    return newResult5;
                                }
                                if (error != SSL.SSL_ERROR_WANT_WRITE) {
                                    throw shutdownWithError("SSL_write");
                                }
                                SSLEngineResult newResult6 = newResult(SSLEngineResult.HandshakeStatus.NEED_WRAP, i5, bioFlushByteBuffer4);
                                SSL.bioClearByteBuffer(this.networkBIO);
                                if (byteBuf == null) {
                                    byteBuffer.position(byteBuffer.position() + bioFlushByteBuffer4);
                                } else {
                                    byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioFlushByteBuffer4));
                                    byteBuf.release();
                                }
                                return newResult6;
                            }
                            i++;
                        }
                        SSLEngineResult newResultMayFinishHandshake6 = newResultMayFinishHandshake(handshakeStatus, i5, bioFlushByteBuffer4);
                        SSL.bioClearByteBuffer(this.networkBIO);
                        if (byteBuf == null) {
                            byteBuffer.position(byteBuffer.position() + bioFlushByteBuffer4);
                        } else {
                            byteBuffer.put(byteBuf.internalNioBuffer(byteBuf.readerIndex(), bioFlushByteBuffer4));
                            byteBuf.release();
                        }
                        return newResultMayFinishHandshake6;
                    } catch (Throwable th3) {
                        th = th3;
                        i5 = bioLengthByteBuffer;
                    }
                } catch (Throwable th4) {
                    i5 = byteBufferArr;
                    th = th4;
                }
            } catch (Throwable th5) {
                th = th5;
            }
        }
    }

    private SSLEngineResult newResult(SSLEngineResult.HandshakeStatus handshakeStatus, int i, int i2) {
        return newResult(SSLEngineResult.Status.OK, handshakeStatus, i, i2);
    }

    private SSLEngineResult newResult(SSLEngineResult.Status status, SSLEngineResult.HandshakeStatus handshakeStatus, int i, int i2) {
        if (isOutboundDone()) {
            if (isInboundDone()) {
                handshakeStatus = SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING;
                shutdown();
            }
            return new SSLEngineResult(SSLEngineResult.Status.CLOSED, handshakeStatus, i, i2);
        }
        return new SSLEngineResult(status, handshakeStatus, i, i2);
    }

    private SSLEngineResult newResultMayFinishHandshake(SSLEngineResult.HandshakeStatus handshakeStatus, int i, int i2) throws SSLException {
        return newResult(mayFinishHandshake(handshakeStatus != SSLEngineResult.HandshakeStatus.FINISHED ? getHandshakeStatus() : SSLEngineResult.HandshakeStatus.FINISHED), i, i2);
    }

    private SSLEngineResult newResultMayFinishHandshake(SSLEngineResult.Status status, SSLEngineResult.HandshakeStatus handshakeStatus, int i, int i2) throws SSLException {
        return newResult(status, mayFinishHandshake(handshakeStatus != SSLEngineResult.HandshakeStatus.FINISHED ? getHandshakeStatus() : SSLEngineResult.HandshakeStatus.FINISHED), i, i2);
    }

    private SSLException shutdownWithError(String str) {
        return shutdownWithError(str, SSL.getLastError());
    }

    private SSLException shutdownWithError(String str, String str2) {
        InternalLogger internalLogger = logger;
        if (internalLogger.isDebugEnabled()) {
            internalLogger.debug("{} failed: OpenSSL error: {}", str, str2);
        }
        shutdown();
        if (this.handshakeState == HandshakeState.FINISHED) {
            return new SSLException(str2);
        }
        return new SSLHandshakeException(str2);
    }

    /* JADX WARN: Removed duplicated region for block: B:107:0x01ce A[Catch: all -> 0x01e0, TryCatch #0 {all -> 0x01e0, blocks: (B:84:0x00fc, B:88:0x01d1, B:89:0x0109, B:133:0x015e, B:107:0x01ce, B:113:0x01dc, B:156:0x0199, B:163:0x01b0, B:169:0x01c0, B:170:0x01c3, B:92:0x0113, B:96:0x0144, B:97:0x0120, B:99:0x013d, B:128:0x014d, B:130:0x0153, B:131:0x0158, B:137:0x0156, B:140:0x016e, B:142:0x0178, B:146:0x017d, B:148:0x0181, B:150:0x0185, B:151:0x0188, B:153:0x018e, B:154:0x0193, B:160:0x0191, B:161:0x01a6), top: B:83:0x00fc, outer: #2, inners: #1 }] */
    /* JADX WARN: Removed duplicated region for block: B:109:0x01d1 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:113:0x01dc A[Catch: all -> 0x01e0, TRY_LEAVE, TryCatch #0 {all -> 0x01e0, blocks: (B:84:0x00fc, B:88:0x01d1, B:89:0x0109, B:133:0x015e, B:107:0x01ce, B:113:0x01dc, B:156:0x0199, B:163:0x01b0, B:169:0x01c0, B:170:0x01c3, B:92:0x0113, B:96:0x0144, B:97:0x0120, B:99:0x013d, B:128:0x014d, B:130:0x0153, B:131:0x0158, B:137:0x0156, B:140:0x016e, B:142:0x0178, B:146:0x017d, B:148:0x0181, B:150:0x0185, B:151:0x0188, B:153:0x018e, B:154:0x0193, B:160:0x0191, B:161:0x01a6), top: B:83:0x00fc, outer: #2, inners: #1 }] */
    /* JADX WARN: Removed duplicated region for block: B:116:0x01f6 A[Catch: all -> 0x021f, TryCatch #2 {, blocks: (B:38:0x0084, B:40:0x008a, B:42:0x0090, B:45:0x0097, B:46:0x009c, B:48:0x009a, B:49:0x009e, B:51:0x00a6, B:53:0x00ac, B:54:0x00b0, B:56:0x00b8, B:57:0x00ba, B:59:0x00bc, B:61:0x00c0, B:62:0x00c2, B:66:0x00cb, B:67:0x00d1, B:69:0x00d3, B:71:0x00da, B:73:0x00e1, B:74:0x00e8, B:76:0x00ea, B:78:0x00ef, B:79:0x00f6, B:134:0x0161, B:135:0x0169, B:157:0x019c, B:158:0x01a4, B:164:0x01b3, B:165:0x01bb, B:114:0x01ea, B:116:0x01f6, B:118:0x0203, B:119:0x0206, B:121:0x020c, B:122:0x0211, B:123:0x0215, B:125:0x020f, B:174:0x01e1, B:175:0x01e9, B:177:0x0217, B:178:0x021e, B:84:0x00fc, B:88:0x01d1, B:89:0x0109, B:133:0x015e, B:107:0x01ce, B:113:0x01dc, B:156:0x0199, B:163:0x01b0, B:169:0x01c0, B:170:0x01c3, B:92:0x0113, B:96:0x0144, B:97:0x0120, B:99:0x013d, B:128:0x014d, B:130:0x0153, B:131:0x0158, B:137:0x0156, B:140:0x016e, B:142:0x0178, B:146:0x017d, B:148:0x0181, B:150:0x0185, B:151:0x0188, B:153:0x018e, B:154:0x0193, B:160:0x0191, B:161:0x01a6), top: B:37:0x0084, inners: #0 }] */
    /* JADX WARN: Removed duplicated region for block: B:121:0x020c A[Catch: all -> 0x021f, TryCatch #2 {, blocks: (B:38:0x0084, B:40:0x008a, B:42:0x0090, B:45:0x0097, B:46:0x009c, B:48:0x009a, B:49:0x009e, B:51:0x00a6, B:53:0x00ac, B:54:0x00b0, B:56:0x00b8, B:57:0x00ba, B:59:0x00bc, B:61:0x00c0, B:62:0x00c2, B:66:0x00cb, B:67:0x00d1, B:69:0x00d3, B:71:0x00da, B:73:0x00e1, B:74:0x00e8, B:76:0x00ea, B:78:0x00ef, B:79:0x00f6, B:134:0x0161, B:135:0x0169, B:157:0x019c, B:158:0x01a4, B:164:0x01b3, B:165:0x01bb, B:114:0x01ea, B:116:0x01f6, B:118:0x0203, B:119:0x0206, B:121:0x020c, B:122:0x0211, B:123:0x0215, B:125:0x020f, B:174:0x01e1, B:175:0x01e9, B:177:0x0217, B:178:0x021e, B:84:0x00fc, B:88:0x01d1, B:89:0x0109, B:133:0x015e, B:107:0x01ce, B:113:0x01dc, B:156:0x0199, B:163:0x01b0, B:169:0x01c0, B:170:0x01c3, B:92:0x0113, B:96:0x0144, B:97:0x0120, B:99:0x013d, B:128:0x014d, B:130:0x0153, B:131:0x0158, B:137:0x0156, B:140:0x016e, B:142:0x0178, B:146:0x017d, B:148:0x0181, B:150:0x0185, B:151:0x0188, B:153:0x018e, B:154:0x0193, B:160:0x0191, B:161:0x01a6), top: B:37:0x0084, inners: #0 }] */
    /* JADX WARN: Removed duplicated region for block: B:125:0x020f A[Catch: all -> 0x021f, TryCatch #2 {, blocks: (B:38:0x0084, B:40:0x008a, B:42:0x0090, B:45:0x0097, B:46:0x009c, B:48:0x009a, B:49:0x009e, B:51:0x00a6, B:53:0x00ac, B:54:0x00b0, B:56:0x00b8, B:57:0x00ba, B:59:0x00bc, B:61:0x00c0, B:62:0x00c2, B:66:0x00cb, B:67:0x00d1, B:69:0x00d3, B:71:0x00da, B:73:0x00e1, B:74:0x00e8, B:76:0x00ea, B:78:0x00ef, B:79:0x00f6, B:134:0x0161, B:135:0x0169, B:157:0x019c, B:158:0x01a4, B:164:0x01b3, B:165:0x01bb, B:114:0x01ea, B:116:0x01f6, B:118:0x0203, B:119:0x0206, B:121:0x020c, B:122:0x0211, B:123:0x0215, B:125:0x020f, B:174:0x01e1, B:175:0x01e9, B:177:0x0217, B:178:0x021e, B:84:0x00fc, B:88:0x01d1, B:89:0x0109, B:133:0x015e, B:107:0x01ce, B:113:0x01dc, B:156:0x0199, B:163:0x01b0, B:169:0x01c0, B:170:0x01c3, B:92:0x0113, B:96:0x0144, B:97:0x0120, B:99:0x013d, B:128:0x014d, B:130:0x0153, B:131:0x0158, B:137:0x0156, B:140:0x016e, B:142:0x0178, B:146:0x017d, B:148:0x0181, B:150:0x0185, B:151:0x0188, B:153:0x018e, B:154:0x0193, B:160:0x0191, B:161:0x01a6), top: B:37:0x0084, inners: #0 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final SSLEngineResult unwrap(ByteBuffer[] byteBufferArr, int i, int i2, ByteBuffer[] byteBufferArr2, int i3, int i4) throws SSLException {
        int i5;
        int i6;
        int i7;
        int i8;
        int i9;
        SSLEngineResult sSLEngineResult;
        int i10 = i;
        int i11 = i3;
        if (byteBufferArr == null) {
            throw new NullPointerException("srcs");
        }
        if (i10 >= byteBufferArr.length || (i5 = i10 + i2) > byteBufferArr.length) {
            throw new IndexOutOfBoundsException("offset: " + i10 + ", length: " + i2 + " (expected: offset <= offset + length <= srcs.length (" + byteBufferArr.length + "))");
        }
        if (byteBufferArr2 == null) {
            throw new IllegalArgumentException("dsts is null");
        }
        if (i11 >= byteBufferArr2.length || (i6 = i11 + i4) > byteBufferArr2.length) {
            throw new IndexOutOfBoundsException("offset: " + i11 + ", length: " + i4 + " (expected: offset <= offset + length <= dsts.length (" + byteBufferArr2.length + "))");
        }
        long j = 0;
        long j2 = 0;
        for (int i12 = i11; i12 < i6; i12++) {
            ByteBuffer byteBuffer = byteBufferArr2[i12];
            if (byteBuffer == null) {
                throw new IllegalArgumentException("dsts[" + i12 + "] is null");
            }
            if (byteBuffer.isReadOnly()) {
                throw new ReadOnlyBufferException();
            }
            j2 += byteBuffer.remaining();
        }
        for (int i13 = i10; i13 < i5; i13++) {
            if (byteBufferArr[i13] == null) {
                throw new IllegalArgumentException("srcs[" + i13 + "] is null");
            }
            j += r12.remaining();
        }
        synchronized (this) {
            if (isInboundDone()) {
                if (!isOutboundDone() && !isDestroyed()) {
                    sSLEngineResult = NEED_WRAP_CLOSED;
                    return sSLEngineResult;
                }
                sSLEngineResult = CLOSED_NOT_HANDSHAKING;
                return sSLEngineResult;
            }
            SSLEngineResult.HandshakeStatus handshakeStatus = SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING;
            if (this.handshakeState != HandshakeState.FINISHED) {
                if (this.handshakeState != HandshakeState.STARTED_EXPLICITLY) {
                    this.handshakeState = HandshakeState.STARTED_IMPLICITLY;
                }
                handshakeStatus = handshake();
                if (handshakeStatus == SSLEngineResult.HandshakeStatus.NEED_WRAP) {
                    return NEED_WRAP_OK;
                }
                if (this.isInboundDone) {
                    return NEED_WRAP_CLOSED;
                }
            }
            if (j < 5) {
                return newResultMayFinishHandshake(SSLEngineResult.Status.BUFFER_UNDERFLOW, handshakeStatus, 0, 0);
            }
            int encryptedPacketLength = SslUtils.getEncryptedPacketLength(byteBufferArr, i);
            if (encryptedPacketLength == -2) {
                throw new NotSslRecordException("not an SSL/TLS record");
            }
            if (encryptedPacketLength - 5 > j2) {
                return newResultMayFinishHandshake(SSLEngineResult.Status.BUFFER_OVERFLOW, handshakeStatus, 0, 0);
            }
            if (j < encryptedPacketLength) {
                return newResultMayFinishHandshake(SSLEngineResult.Status.BUFFER_UNDERFLOW, handshakeStatus, 0, 0);
            }
            int i14 = 0;
            int i15 = 0;
            while (i10 < i5) {
                try {
                    ByteBuffer byteBuffer2 = byteBufferArr[i10];
                    int remaining = byteBuffer2.remaining();
                    if (remaining != 0) {
                        int min = Math.min(encryptedPacketLength, remaining);
                        ByteBuf writeEncryptedData = writeEncryptedData(byteBuffer2, min);
                        while (i11 < i6) {
                            try {
                                ByteBuffer byteBuffer3 = byteBufferArr2[i11];
                                if (byteBuffer3.hasRemaining()) {
                                    int readPlaintextData = readPlaintextData(byteBuffer3);
                                    i7 = i10;
                                    i9 = i6;
                                    int bioLengthByteBuffer = min - SSL.bioLengthByteBuffer(this.networkBIO);
                                    i14 += bioLengthByteBuffer;
                                    encryptedPacketLength -= bioLengthByteBuffer;
                                    min -= bioLengthByteBuffer;
                                    byteBuffer2.position(byteBuffer2.position() + bioLengthByteBuffer);
                                    if (readPlaintextData > 0) {
                                        i15 += readPlaintextData;
                                        if (byteBuffer3.hasRemaining()) {
                                            if (encryptedPacketLength == 0) {
                                                return newResultMayFinishHandshake(isInboundDone() ? SSLEngineResult.Status.CLOSED : SSLEngineResult.Status.OK, handshakeStatus, i14, i15);
                                            }
                                        }
                                    } else {
                                        int error = SSL.getError(this.ssl, readPlaintextData);
                                        if (error != SSL.SSL_ERROR_WANT_READ && error != SSL.SSL_ERROR_WANT_WRITE) {
                                            if (error != SSL.SSL_ERROR_ZERO_RETURN) {
                                                SSLEngineResult sslReadErrorResult = sslReadErrorResult(SSL.getLastErrorNumber(), i14, i15);
                                                if (writeEncryptedData != null) {
                                                    writeEncryptedData.release();
                                                }
                                                return sslReadErrorResult;
                                            }
                                            if (!this.receivedShutdown) {
                                                closeAll();
                                            }
                                            SSLEngineResult newResultMayFinishHandshake = newResultMayFinishHandshake(isInboundDone() ? SSLEngineResult.Status.CLOSED : SSLEngineResult.Status.OK, handshakeStatus, i14, i15);
                                            if (writeEncryptedData != null) {
                                                writeEncryptedData.release();
                                            }
                                            return newResultMayFinishHandshake;
                                        }
                                    }
                                    i8 = i9;
                                    if (i11 < i8 && encryptedPacketLength != 0) {
                                        if (writeEncryptedData == null) {
                                            writeEncryptedData.release();
                                        }
                                    }
                                    if (writeEncryptedData != null) {
                                        writeEncryptedData.release();
                                    }
                                    SSL.bioClearByteBuffer(this.networkBIO);
                                    rejectRemoteInitiatedRenegation();
                                    if (!this.receivedShutdown && (SSL.getShutdown(this.ssl) & SSL.SSL_RECEIVED_SHUTDOWN) == SSL.SSL_RECEIVED_SHUTDOWN) {
                                        closeAll();
                                    }
                                    return newResultMayFinishHandshake(isInboundDone() ? SSLEngineResult.Status.CLOSED : SSLEngineResult.Status.OK, handshakeStatus, i14, i15);
                                }
                                i7 = i10;
                                i9 = i6;
                                i11++;
                                i10 = i7;
                                i6 = i9;
                            } finally {
                                if (writeEncryptedData != null) {
                                    writeEncryptedData.release();
                                }
                            }
                        }
                        i7 = i10;
                        i8 = i6;
                        if (i11 < i8) {
                            if (writeEncryptedData == null) {
                            }
                        }
                        if (writeEncryptedData != null) {
                        }
                        SSL.bioClearByteBuffer(this.networkBIO);
                        rejectRemoteInitiatedRenegation();
                        if (!this.receivedShutdown) {
                            closeAll();
                        }
                        return newResultMayFinishHandshake(isInboundDone() ? SSLEngineResult.Status.CLOSED : SSLEngineResult.Status.OK, handshakeStatus, i14, i15);
                    }
                    i7 = i10;
                    i8 = i6;
                    i6 = i8;
                    i10 = i7 + 1;
                } finally {
                    SSL.bioClearByteBuffer(this.networkBIO);
                    rejectRemoteInitiatedRenegation();
                }
            }
            SSL.bioClearByteBuffer(this.networkBIO);
            rejectRemoteInitiatedRenegation();
            if (!this.receivedShutdown) {
            }
            return newResultMayFinishHandshake(isInboundDone() ? SSLEngineResult.Status.CLOSED : SSLEngineResult.Status.OK, handshakeStatus, i14, i15);
        }
    }

    private SSLEngineResult sslReadErrorResult(int i, int i2, int i3) throws SSLException {
        String errorString = SSL.getErrorString(i);
        if (SSL.bioLengthNonApplication(this.networkBIO) > 0) {
            if (this.handshakeException == null && this.handshakeState != HandshakeState.FINISHED) {
                this.handshakeException = new SSLHandshakeException(errorString);
            }
            return new SSLEngineResult(SSLEngineResult.Status.OK, SSLEngineResult.HandshakeStatus.NEED_WRAP, i2, i3);
        }
        throw shutdownWithError("SSL_read", errorString);
    }

    private void closeAll() throws SSLException {
        this.receivedShutdown = true;
        closeOutbound();
        closeInbound();
    }

    private void rejectRemoteInitiatedRenegation() throws SSLHandshakeException {
        if (!this.rejectRemoteInitiatedRenegation || SSL.getHandshakeCount(this.ssl) <= 1) {
            return;
        }
        shutdown();
        throw new SSLHandshakeException("remote-initiated renegotation not allowed");
    }

    public final SSLEngineResult unwrap(ByteBuffer[] byteBufferArr, ByteBuffer[] byteBufferArr2) throws SSLException {
        return unwrap(byteBufferArr, 0, byteBufferArr.length, byteBufferArr2, 0, byteBufferArr2.length);
    }

    private ByteBuffer[] singleSrcBuffer(ByteBuffer byteBuffer) {
        ByteBuffer[] byteBufferArr = this.singleSrcBuffer;
        byteBufferArr[0] = byteBuffer;
        return byteBufferArr;
    }

    private void resetSingleSrcBuffer() {
        this.singleSrcBuffer[0] = null;
    }

    private ByteBuffer[] singleDstBuffer(ByteBuffer byteBuffer) {
        ByteBuffer[] byteBufferArr = this.singleDstBuffer;
        byteBufferArr[0] = byteBuffer;
        return byteBufferArr;
    }

    private void resetSingleDstBuffer() {
        this.singleDstBuffer[0] = null;
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized SSLEngineResult unwrap(ByteBuffer byteBuffer, ByteBuffer[] byteBufferArr, int i, int i2) throws SSLException {
        try {
        } finally {
            resetSingleSrcBuffer();
        }
        return unwrap(singleSrcBuffer(byteBuffer), 0, 1, byteBufferArr, i, i2);
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized SSLEngineResult wrap(ByteBuffer byteBuffer, ByteBuffer byteBuffer2) throws SSLException {
        try {
        } finally {
            resetSingleSrcBuffer();
        }
        return wrap(singleSrcBuffer(byteBuffer), byteBuffer2);
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized SSLEngineResult unwrap(ByteBuffer byteBuffer, ByteBuffer byteBuffer2) throws SSLException {
        try {
        } finally {
            resetSingleSrcBuffer();
            resetSingleDstBuffer();
        }
        return unwrap(singleSrcBuffer(byteBuffer), singleDstBuffer(byteBuffer2));
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized SSLEngineResult unwrap(ByteBuffer byteBuffer, ByteBuffer[] byteBufferArr) throws SSLException {
        try {
        } finally {
            resetSingleSrcBuffer();
        }
        return unwrap(singleSrcBuffer(byteBuffer), byteBufferArr);
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized void closeInbound() throws SSLException {
        if (this.isInboundDone) {
            return;
        }
        this.isInboundDone = true;
        if (isOutboundDone()) {
            shutdown();
        }
        if (this.handshakeState != HandshakeState.NOT_STARTED && !this.receivedShutdown) {
            throw new SSLException("Inbound closed before receiving peer's close_notify: possible truncation attack?");
        }
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized boolean isInboundDone() {
        return this.isInboundDone;
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized void closeOutbound() {
        if (this.outboundClosed) {
            return;
        }
        this.outboundClosed = true;
        if (this.handshakeState != HandshakeState.NOT_STARTED && !isDestroyed()) {
            if ((SSL.getShutdown(this.ssl) & SSL.SSL_SENT_SHUTDOWN) != SSL.SSL_SENT_SHUTDOWN) {
                doSSLShutdown();
            }
        } else {
            shutdown();
        }
    }

    private boolean doSSLShutdown() {
        if (SSL.isInInit(this.ssl) != 0) {
            return false;
        }
        int shutdownSSL = SSL.shutdownSSL(this.ssl);
        if (shutdownSSL >= 0) {
            return true;
        }
        int error = SSL.getError(this.ssl, shutdownSSL);
        if (error == SSL.SSL_ERROR_SYSCALL || error == SSL.SSL_ERROR_SSL) {
            InternalLogger internalLogger = logger;
            if (internalLogger.isDebugEnabled()) {
                internalLogger.debug("SSL_shutdown failed: OpenSSL error: {}", SSL.getLastError());
            }
            shutdown();
            return false;
        }
        SSL.clearError();
        return true;
    }

    /* JADX WARN: Code restructure failed: missing block: B:8:0x0011, code lost:
    
        if (io.netty.internal.tcnative.SSL.bioLengthNonApplication(r0) == 0) goto L9;
     */
    @Override // javax.net.ssl.SSLEngine
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public final synchronized boolean isOutboundDone() {
        boolean z;
        if (this.outboundClosed) {
            long j = this.networkBIO;
            if (j != 0) {
            }
            z = true;
        }
        z = false;
        return z;
    }

    @Override // javax.net.ssl.SSLEngine
    public final String[] getSupportedCipherSuites() {
        return (String[]) OpenSsl.AVAILABLE_CIPHER_SUITES.toArray(new String[OpenSsl.AVAILABLE_CIPHER_SUITES.size()]);
    }

    @Override // javax.net.ssl.SSLEngine
    public final String[] getEnabledCipherSuites() {
        synchronized (this) {
            if (!isDestroyed()) {
                String[] ciphers = SSL.getCiphers(this.ssl);
                if (ciphers == null) {
                    return EmptyArrays.EMPTY_STRINGS;
                }
                synchronized (this) {
                    for (int i = 0; i < ciphers.length; i++) {
                        String javaCipherSuite = toJavaCipherSuite(ciphers[i]);
                        if (javaCipherSuite != null) {
                            ciphers[i] = javaCipherSuite;
                        }
                    }
                }
                return ciphers;
            }
            return EmptyArrays.EMPTY_STRINGS;
        }
    }

    @Override // javax.net.ssl.SSLEngine
    public final void setEnabledCipherSuites(String[] strArr) {
        ObjectUtil.checkNotNull(strArr, "cipherSuites");
        StringBuilder sb = new StringBuilder();
        for (String str : strArr) {
            if (str == null) {
                break;
            }
            String openSsl = CipherSuiteConverter.toOpenSsl(str);
            if (openSsl == null) {
                openSsl = str;
            }
            if (!OpenSsl.isCipherSuiteAvailable(openSsl)) {
                throw new IllegalArgumentException("unsupported cipher suite: " + str + '(' + openSsl + ')');
            }
            sb.append(openSsl);
            sb.append(':');
        }
        if (sb.length() == 0) {
            throw new IllegalArgumentException("empty cipher suites");
        }
        sb.setLength(sb.length() - 1);
        String sb2 = sb.toString();
        synchronized (this) {
            if (!isDestroyed()) {
                try {
                    SSL.setCipherSuites(this.ssl, sb2);
                } catch (Exception e) {
                    throw new IllegalStateException("failed to enable cipher suites: " + sb2, e);
                }
            } else {
                throw new IllegalStateException("failed to enable cipher suites: " + sb2);
            }
        }
    }

    @Override // javax.net.ssl.SSLEngine
    public final String[] getSupportedProtocols() {
        return (String[]) OpenSsl.SUPPORTED_PROTOCOLS_SET.toArray(new String[OpenSsl.SUPPORTED_PROTOCOLS_SET.size()]);
    }

    @Override // javax.net.ssl.SSLEngine
    public final String[] getEnabledProtocols() {
        ArrayList arrayList = new ArrayList(6);
        arrayList.add("SSLv2Hello");
        synchronized (this) {
            if (!isDestroyed()) {
                int options = SSL.getOptions(this.ssl);
                if (isProtocolEnabled(options, SSL.SSL_OP_NO_TLSv1, "TLSv1")) {
                    arrayList.add("TLSv1");
                }
                if (isProtocolEnabled(options, SSL.SSL_OP_NO_TLSv1_1, "TLSv1.1")) {
                    arrayList.add("TLSv1.1");
                }
                if (isProtocolEnabled(options, SSL.SSL_OP_NO_TLSv1_2, "TLSv1.2")) {
                    arrayList.add("TLSv1.2");
                }
                if (isProtocolEnabled(options, SSL.SSL_OP_NO_SSLv2, "SSLv2")) {
                    arrayList.add("SSLv2");
                }
                if (isProtocolEnabled(options, SSL.SSL_OP_NO_SSLv3, "SSLv3")) {
                    arrayList.add("SSLv3");
                }
                return (String[]) arrayList.toArray(new String[arrayList.size()]);
            }
            return (String[]) arrayList.toArray(new String[1]);
        }
    }

    private static boolean isProtocolEnabled(int i, int i2, String str) {
        return (i & i2) == 0 && OpenSsl.SUPPORTED_PROTOCOLS_SET.contains(str);
    }

    @Override // javax.net.ssl.SSLEngine
    public final void setEnabledProtocols(String[] strArr) {
        if (strArr == null) {
            throw new IllegalArgumentException();
        }
        boolean z = false;
        boolean z2 = false;
        boolean z3 = false;
        boolean z4 = false;
        boolean z5 = false;
        for (String str : strArr) {
            if (!OpenSsl.SUPPORTED_PROTOCOLS_SET.contains(str)) {
                throw new IllegalArgumentException("Protocol " + str + " is not supported.");
            }
            if (str.equals("SSLv2")) {
                z = true;
            } else if (str.equals("SSLv3")) {
                z2 = true;
            } else if (str.equals("TLSv1")) {
                z3 = true;
            } else if (str.equals("TLSv1.1")) {
                z4 = true;
            } else if (str.equals("TLSv1.2")) {
                z5 = true;
            }
        }
        synchronized (this) {
            if (!isDestroyed()) {
                SSL.clearOptions(this.ssl, SSL.SSL_OP_NO_SSLv2 | SSL.SSL_OP_NO_SSLv3 | SSL.SSL_OP_NO_TLSv1 | SSL.SSL_OP_NO_TLSv1_1 | SSL.SSL_OP_NO_TLSv1_2);
                int i = z ? 0 : 0 | SSL.SSL_OP_NO_SSLv2;
                if (!z2) {
                    i |= SSL.SSL_OP_NO_SSLv3;
                }
                if (!z3) {
                    i |= SSL.SSL_OP_NO_TLSv1;
                }
                if (!z4) {
                    i |= SSL.SSL_OP_NO_TLSv1_1;
                }
                if (!z5) {
                    i |= SSL.SSL_OP_NO_TLSv1_2;
                }
                SSL.setOptions(this.ssl, i);
            } else {
                throw new IllegalStateException("failed to enable protocols: " + Arrays.asList(strArr));
            }
        }
    }

    @Override // javax.net.ssl.SSLEngine
    public final SSLSession getSession() {
        return this.session;
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized void beginHandshake() throws SSLException {
        int i = AnonymousClass2.$SwitchMap$io$netty$handler$ssl$ReferenceCountedOpenSslEngine$HandshakeState[this.handshakeState.ordinal()];
        if (i != 1) {
            if (i != 2) {
                if (i == 3) {
                    checkEngineClosed(BEGIN_HANDSHAKE_ENGINE_CLOSED);
                    this.handshakeState = HandshakeState.STARTED_EXPLICITLY;
                } else if (i != 4) {
                    throw new Error();
                }
            }
            if (this.clientMode) {
                throw RENEGOTIATION_UNSUPPORTED;
            }
            int renegotiate = SSL.renegotiate(this.ssl);
            if (renegotiate == 1 && (renegotiate = SSL.doHandshake(this.ssl)) == 1) {
                SSL.setState(this.ssl, SSL.SSL_ST_ACCEPT);
                this.lastAccessed = System.currentTimeMillis();
            }
            int error = SSL.getError(this.ssl, renegotiate);
            if (error != SSL.SSL_ERROR_WANT_READ && error != SSL.SSL_ERROR_WANT_WRITE) {
                throw shutdownWithError("renegotiation failed");
            }
            this.renegotiationPending = true;
            this.handshakeState = HandshakeState.STARTED_EXPLICITLY;
            this.lastAccessed = System.currentTimeMillis();
            return;
        }
        this.handshakeState = HandshakeState.STARTED_EXPLICITLY;
        handshake();
    }

    private void checkEngineClosed(SSLException sSLException) throws SSLException {
        if (isDestroyed()) {
            throw sSLException;
        }
    }

    private static SSLEngineResult.HandshakeStatus pendingStatus(int i) {
        return i > 0 ? SSLEngineResult.HandshakeStatus.NEED_WRAP : SSLEngineResult.HandshakeStatus.NEED_UNWRAP;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isEmpty(Object[] objArr) {
        return objArr == null || objArr.length == 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean isEmpty(byte[] bArr) {
        return bArr == null || bArr.length == 0;
    }

    private SSLEngineResult.HandshakeStatus handshake() throws SSLException {
        OpenSslKeyMaterialManager openSslKeyMaterialManager;
        if (this.handshakeState == HandshakeState.FINISHED) {
            return SSLEngineResult.HandshakeStatus.FINISHED;
        }
        checkEngineClosed(HANDSHAKE_ENGINE_CLOSED);
        SSLHandshakeException sSLHandshakeException = this.handshakeException;
        if (sSLHandshakeException != null) {
            if (SSL.bioLengthNonApplication(this.networkBIO) > 0) {
                return SSLEngineResult.HandshakeStatus.NEED_WRAP;
            }
            this.handshakeException = null;
            shutdown();
            throw sSLHandshakeException;
        }
        this.engineMap.add(this);
        if (this.lastAccessed == -1) {
            this.lastAccessed = System.currentTimeMillis();
        }
        if (!this.certificateSet && (openSslKeyMaterialManager = this.keyMaterialManager) != null) {
            this.certificateSet = true;
            openSslKeyMaterialManager.setKeyMaterial(this);
        }
        int doHandshake = SSL.doHandshake(this.ssl);
        if (doHandshake <= 0) {
            SSLHandshakeException sSLHandshakeException2 = this.handshakeException;
            if (sSLHandshakeException2 != null) {
                this.handshakeException = null;
                shutdown();
                throw sSLHandshakeException2;
            }
            int error = SSL.getError(this.ssl, doHandshake);
            if (error == SSL.SSL_ERROR_WANT_READ || error == SSL.SSL_ERROR_WANT_WRITE) {
                return pendingStatus(SSL.bioLengthNonApplication(this.networkBIO));
            }
            throw shutdownWithError("SSL_do_handshake");
        }
        this.session.handshakeFinished();
        this.engineMap.remove(this.ssl);
        return SSLEngineResult.HandshakeStatus.FINISHED;
    }

    private SSLEngineResult.HandshakeStatus mayFinishHandshake(SSLEngineResult.HandshakeStatus handshakeStatus) throws SSLException {
        return (handshakeStatus != SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING || this.handshakeState == HandshakeState.FINISHED) ? handshakeStatus : handshake();
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized SSLEngineResult.HandshakeStatus getHandshakeStatus() {
        return needPendingStatus() ? pendingStatus(SSL.bioLengthNonApplication(this.networkBIO)) : SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING;
    }

    private SSLEngineResult.HandshakeStatus getHandshakeStatus(int i) {
        return needPendingStatus() ? pendingStatus(i) : SSLEngineResult.HandshakeStatus.NOT_HANDSHAKING;
    }

    private boolean needPendingStatus() {
        return (this.handshakeState == HandshakeState.NOT_STARTED || isDestroyed() || (this.handshakeState == HandshakeState.FINISHED && !isInboundDone() && !isOutboundDone())) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String toJavaCipherSuite(String str) {
        if (str == null) {
            return null;
        }
        return CipherSuiteConverter.toJava(str, toJavaCipherSuitePrefix(SSL.getVersion(this.ssl)));
    }

    private static String toJavaCipherSuitePrefix(String str) {
        char c = 0;
        if (str != null && !str.isEmpty()) {
            c = str.charAt(0);
        }
        return c != 'S' ? c != 'T' ? "UNKNOWN" : IMAPSClient.DEFAULT_PROTOCOL : "SSL";
    }

    @Override // javax.net.ssl.SSLEngine
    public final void setUseClientMode(boolean z) {
        if (z != this.clientMode) {
            throw new UnsupportedOperationException();
        }
    }

    @Override // javax.net.ssl.SSLEngine
    public final boolean getUseClientMode() {
        return this.clientMode;
    }

    @Override // javax.net.ssl.SSLEngine
    public final void setNeedClientAuth(boolean z) {
        setClientAuth(z ? ClientAuth.REQUIRE : ClientAuth.NONE);
    }

    @Override // javax.net.ssl.SSLEngine
    public final boolean getNeedClientAuth() {
        return this.clientAuth == ClientAuth.REQUIRE;
    }

    @Override // javax.net.ssl.SSLEngine
    public final void setWantClientAuth(boolean z) {
        setClientAuth(z ? ClientAuth.OPTIONAL : ClientAuth.NONE);
    }

    @Override // javax.net.ssl.SSLEngine
    public final boolean getWantClientAuth() {
        return this.clientAuth == ClientAuth.OPTIONAL;
    }

    public final synchronized void setVerify(int i, int i2) {
        SSL.setVerify(this.ssl, i, i2);
    }

    private void setClientAuth(ClientAuth clientAuth) {
        if (this.clientMode) {
            return;
        }
        synchronized (this) {
            if (this.clientAuth == clientAuth) {
                return;
            }
            int i = AnonymousClass2.$SwitchMap$io$netty$handler$ssl$ClientAuth[clientAuth.ordinal()];
            if (i == 1) {
                SSL.setVerify(this.ssl, 0, 10);
            } else if (i == 2) {
                SSL.setVerify(this.ssl, 2, 10);
            } else if (i == 3) {
                SSL.setVerify(this.ssl, 1, 10);
            } else {
                throw new Error(clientAuth.toString());
            }
            this.clientAuth = clientAuth;
        }
    }

    @Override // javax.net.ssl.SSLEngine
    public final void setEnableSessionCreation(boolean z) {
        if (z) {
            throw new UnsupportedOperationException();
        }
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized SSLParameters getSSLParameters() {
        SSLParameters sSLParameters;
        sSLParameters = super.getSSLParameters();
        int javaVersion = PlatformDependent.javaVersion();
        if (javaVersion >= 7) {
            sSLParameters.setEndpointIdentificationAlgorithm(this.endPointIdentificationAlgorithm);
            Java7SslParametersUtils.setAlgorithmConstraints(sSLParameters, this.algorithmConstraints);
            if (javaVersion >= 8) {
                List<String> list = this.sniHostNames;
                if (list != null) {
                    Java8SslParametersUtils.setSniHostNames(sSLParameters, list);
                }
                if (!isDestroyed()) {
                    Java8SslParametersUtils.setUseCipherSuitesOrder(sSLParameters, (SSL.getOptions(this.ssl) & SSL.SSL_OP_CIPHER_SERVER_PREFERENCE) != 0);
                }
            }
        }
        return sSLParameters;
    }

    @Override // javax.net.ssl.SSLEngine
    public final synchronized void setSSLParameters(SSLParameters sSLParameters) {
        int javaVersion = PlatformDependent.javaVersion();
        if (javaVersion >= 7) {
            if (sSLParameters.getAlgorithmConstraints() != null) {
                throw new IllegalArgumentException("AlgorithmConstraints are not supported.");
            }
            if (javaVersion >= 8) {
                Collection<SNIMatcher> sNIMatchers = sSLParameters.getSNIMatchers();
                if (sNIMatchers != null && !sNIMatchers.isEmpty()) {
                    throw new IllegalArgumentException("SNIMatchers are not supported.");
                }
                if (!isDestroyed()) {
                    if (this.clientMode) {
                        List<String> sniHostNames = Java8SslParametersUtils.getSniHostNames(sSLParameters);
                        Iterator<String> it = sniHostNames.iterator();
                        while (it.hasNext()) {
                            SSL.setTlsExtHostName(this.ssl, it.next());
                        }
                        this.sniHostNames = sniHostNames;
                    }
                    if (Java8SslParametersUtils.getUseCipherSuitesOrder(sSLParameters)) {
                        SSL.setOptions(this.ssl, SSL.SSL_OP_CIPHER_SERVER_PREFERENCE);
                    } else {
                        SSL.clearOptions(this.ssl, SSL.SSL_OP_CIPHER_SERVER_PREFERENCE);
                    }
                }
            }
            String endpointIdentificationAlgorithm = sSLParameters.getEndpointIdentificationAlgorithm();
            boolean z = (endpointIdentificationAlgorithm == null || endpointIdentificationAlgorithm.isEmpty()) ? false : true;
            SSL.setHostNameValidation(this.ssl, 0, z ? getPeerHost() : null);
            if (this.clientMode && z) {
                SSL.setVerify(this.ssl, 2, -1);
            }
            this.endPointIdentificationAlgorithm = endpointIdentificationAlgorithm;
            this.algorithmConstraints = sSLParameters.getAlgorithmConstraints();
        }
        super.setSSLParameters(sSLParameters);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean isDestroyed() {
        return this.destroyed != 0;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static int calculateOutNetBufSize(int i, int i2) {
        return (int) Math.min(2147483647L, i + (i2 * 90));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes2.dex */
    public final class OpenSslSession implements SSLSession, ApplicationProtocolAccessor {
        static final /* synthetic */ boolean $assertionsDisabled = false;
        private String applicationProtocol;
        private String cipher;
        private long creationTime;

        /* renamed from: id, reason: collision with root package name */
        private byte[] f19id;
        private Certificate[] peerCerts;
        private String protocol;
        private final OpenSslSessionContext sessionContext;
        private Map<String, Object> values;
        private X509Certificate[] x509PeerCerts;

        @Override // javax.net.ssl.SSLSession
        public int getApplicationBufferSize() {
            return 16384;
        }

        @Override // javax.net.ssl.SSLSession
        public int getPacketBufferSize() {
            return ReferenceCountedOpenSslEngine.MAX_ENCRYPTED_PACKET_LENGTH;
        }

        OpenSslSession(OpenSslSessionContext openSslSessionContext) {
            this.sessionContext = openSslSessionContext;
        }

        @Override // javax.net.ssl.SSLSession
        public byte[] getId() {
            synchronized (ReferenceCountedOpenSslEngine.this) {
                byte[] bArr = this.f19id;
                if (bArr == null) {
                    return EmptyArrays.EMPTY_BYTES;
                }
                return (byte[]) bArr.clone();
            }
        }

        @Override // javax.net.ssl.SSLSession
        public SSLSessionContext getSessionContext() {
            return this.sessionContext;
        }

        @Override // javax.net.ssl.SSLSession
        public long getCreationTime() {
            synchronized (ReferenceCountedOpenSslEngine.this) {
                if (this.creationTime == 0 && !ReferenceCountedOpenSslEngine.this.isDestroyed()) {
                    this.creationTime = SSL.getTime(ReferenceCountedOpenSslEngine.this.ssl) * 1000;
                }
            }
            return this.creationTime;
        }

        @Override // javax.net.ssl.SSLSession
        public long getLastAccessedTime() {
            long j = ReferenceCountedOpenSslEngine.this.lastAccessed;
            return j == -1 ? getCreationTime() : j;
        }

        @Override // javax.net.ssl.SSLSession
        public void invalidate() {
            synchronized (ReferenceCountedOpenSslEngine.this) {
                if (!ReferenceCountedOpenSslEngine.this.isDestroyed()) {
                    SSL.setTimeout(ReferenceCountedOpenSslEngine.this.ssl, 0L);
                }
            }
        }

        @Override // javax.net.ssl.SSLSession
        public boolean isValid() {
            synchronized (ReferenceCountedOpenSslEngine.this) {
                if (ReferenceCountedOpenSslEngine.this.isDestroyed()) {
                    return false;
                }
                return System.currentTimeMillis() - (SSL.getTimeout(ReferenceCountedOpenSslEngine.this.ssl) * 1000) < SSL.getTime(ReferenceCountedOpenSslEngine.this.ssl) * 1000;
            }
        }

        @Override // javax.net.ssl.SSLSession
        public void putValue(String str, Object obj) {
            if (str == null) {
                throw new NullPointerException("name");
            }
            if (obj == null) {
                throw new NullPointerException("value");
            }
            Map map = this.values;
            if (map == null) {
                map = new HashMap(2);
                this.values = map;
            }
            Object put = map.put(str, obj);
            if (obj instanceof SSLSessionBindingListener) {
                ((SSLSessionBindingListener) obj).valueBound(new SSLSessionBindingEvent(this, str));
            }
            notifyUnbound(put, str);
        }

        @Override // javax.net.ssl.SSLSession
        public Object getValue(String str) {
            if (str == null) {
                throw new NullPointerException("name");
            }
            Map<String, Object> map = this.values;
            if (map == null) {
                return null;
            }
            return map.get(str);
        }

        @Override // javax.net.ssl.SSLSession
        public void removeValue(String str) {
            if (str == null) {
                throw new NullPointerException("name");
            }
            Map<String, Object> map = this.values;
            if (map == null) {
                return;
            }
            notifyUnbound(map.remove(str), str);
        }

        @Override // javax.net.ssl.SSLSession
        public String[] getValueNames() {
            Map<String, Object> map = this.values;
            if (map == null || map.isEmpty()) {
                return EmptyArrays.EMPTY_STRINGS;
            }
            return (String[]) map.keySet().toArray(new String[map.size()]);
        }

        private void notifyUnbound(Object obj, String str) {
            if (obj instanceof SSLSessionBindingListener) {
                ((SSLSessionBindingListener) obj).valueUnbound(new SSLSessionBindingEvent(this, str));
            }
        }

        void handshakeFinished() throws SSLException {
            synchronized (ReferenceCountedOpenSslEngine.this) {
                if (!ReferenceCountedOpenSslEngine.this.isDestroyed()) {
                    this.f19id = SSL.getSessionId(ReferenceCountedOpenSslEngine.this.ssl);
                    ReferenceCountedOpenSslEngine referenceCountedOpenSslEngine = ReferenceCountedOpenSslEngine.this;
                    this.cipher = referenceCountedOpenSslEngine.toJavaCipherSuite(SSL.getCipherForSSL(referenceCountedOpenSslEngine.ssl));
                    this.protocol = SSL.getVersion(ReferenceCountedOpenSslEngine.this.ssl);
                    initPeerCerts();
                    selectApplicationProtocol();
                    ReferenceCountedOpenSslEngine.this.handshakeState = HandshakeState.FINISHED;
                } else {
                    throw new SSLException("Already closed");
                }
            }
        }

        private void initPeerCerts() {
            byte[][] peerCertChain = SSL.getPeerCertChain(ReferenceCountedOpenSslEngine.this.ssl);
            if (ReferenceCountedOpenSslEngine.this.clientMode) {
                if (ReferenceCountedOpenSslEngine.isEmpty(peerCertChain)) {
                    this.peerCerts = EmptyArrays.EMPTY_CERTIFICATES;
                    this.x509PeerCerts = EmptyArrays.EMPTY_JAVAX_X509_CERTIFICATES;
                    return;
                } else {
                    this.peerCerts = new Certificate[peerCertChain.length];
                    this.x509PeerCerts = new X509Certificate[peerCertChain.length];
                    initCerts(peerCertChain, 0);
                    return;
                }
            }
            byte[] peerCertificate = SSL.getPeerCertificate(ReferenceCountedOpenSslEngine.this.ssl);
            if (!ReferenceCountedOpenSslEngine.isEmpty(peerCertificate)) {
                if (ReferenceCountedOpenSslEngine.isEmpty(peerCertChain)) {
                    this.peerCerts = new Certificate[]{new OpenSslX509Certificate(peerCertificate)};
                    this.x509PeerCerts = new X509Certificate[]{new OpenSslJavaxX509Certificate(peerCertificate)};
                    return;
                }
                Certificate[] certificateArr = new Certificate[peerCertChain.length + 1];
                this.peerCerts = certificateArr;
                this.x509PeerCerts = new X509Certificate[peerCertChain.length + 1];
                certificateArr[0] = new OpenSslX509Certificate(peerCertificate);
                this.x509PeerCerts[0] = new OpenSslJavaxX509Certificate(peerCertificate);
                initCerts(peerCertChain, 1);
                return;
            }
            this.peerCerts = EmptyArrays.EMPTY_CERTIFICATES;
            this.x509PeerCerts = EmptyArrays.EMPTY_JAVAX_X509_CERTIFICATES;
        }

        private void initCerts(byte[][] bArr, int i) {
            for (int i2 = 0; i2 < bArr.length; i2++) {
                int i3 = i + i2;
                this.peerCerts[i3] = new OpenSslX509Certificate(bArr[i2]);
                this.x509PeerCerts[i3] = new OpenSslJavaxX509Certificate(bArr[i2]);
            }
        }

        private void selectApplicationProtocol() throws SSLException {
            ApplicationProtocolConfig.SelectedListenerFailureBehavior selectedListenerFailureBehavior = ReferenceCountedOpenSslEngine.this.apn.selectedListenerFailureBehavior();
            List<String> protocols = ReferenceCountedOpenSslEngine.this.apn.protocols();
            int i = AnonymousClass2.$SwitchMap$io$netty$handler$ssl$ApplicationProtocolConfig$Protocol[ReferenceCountedOpenSslEngine.this.apn.protocol().ordinal()];
            if (i != 1) {
                if (i == 2) {
                    String alpnSelected = SSL.getAlpnSelected(ReferenceCountedOpenSslEngine.this.ssl);
                    if (alpnSelected != null) {
                        this.applicationProtocol = selectApplicationProtocol(protocols, selectedListenerFailureBehavior, alpnSelected);
                        return;
                    }
                    return;
                }
                if (i == 3) {
                    String nextProtoNegotiated = SSL.getNextProtoNegotiated(ReferenceCountedOpenSslEngine.this.ssl);
                    if (nextProtoNegotiated != null) {
                        this.applicationProtocol = selectApplicationProtocol(protocols, selectedListenerFailureBehavior, nextProtoNegotiated);
                        return;
                    }
                    return;
                }
                if (i == 4) {
                    String alpnSelected2 = SSL.getAlpnSelected(ReferenceCountedOpenSslEngine.this.ssl);
                    if (alpnSelected2 == null) {
                        alpnSelected2 = SSL.getNextProtoNegotiated(ReferenceCountedOpenSslEngine.this.ssl);
                    }
                    if (alpnSelected2 != null) {
                        this.applicationProtocol = selectApplicationProtocol(protocols, selectedListenerFailureBehavior, alpnSelected2);
                        return;
                    }
                    return;
                }
                throw new Error();
            }
        }

        private String selectApplicationProtocol(List<String> list, ApplicationProtocolConfig.SelectedListenerFailureBehavior selectedListenerFailureBehavior, String str) throws SSLException {
            if (selectedListenerFailureBehavior == ApplicationProtocolConfig.SelectedListenerFailureBehavior.ACCEPT) {
                return str;
            }
            int size = list.size();
            if (list.contains(str)) {
                return str;
            }
            if (selectedListenerFailureBehavior == ApplicationProtocolConfig.SelectedListenerFailureBehavior.CHOOSE_MY_LAST_PROTOCOL) {
                return list.get(size - 1);
            }
            throw new SSLException("unknown protocol " + str);
        }

        @Override // javax.net.ssl.SSLSession
        public Certificate[] getPeerCertificates() throws SSLPeerUnverifiedException {
            Certificate[] certificateArr;
            synchronized (ReferenceCountedOpenSslEngine.this) {
                if (ReferenceCountedOpenSslEngine.isEmpty(this.peerCerts)) {
                    throw new SSLPeerUnverifiedException("peer not verified");
                }
                certificateArr = (Certificate[]) this.peerCerts.clone();
            }
            return certificateArr;
        }

        @Override // javax.net.ssl.SSLSession
        public Certificate[] getLocalCertificates() {
            if (ReferenceCountedOpenSslEngine.this.localCerts == null) {
                return null;
            }
            return (Certificate[]) ReferenceCountedOpenSslEngine.this.localCerts.clone();
        }

        @Override // javax.net.ssl.SSLSession
        public X509Certificate[] getPeerCertificateChain() throws SSLPeerUnverifiedException {
            X509Certificate[] x509CertificateArr;
            synchronized (ReferenceCountedOpenSslEngine.this) {
                if (ReferenceCountedOpenSslEngine.isEmpty(this.x509PeerCerts)) {
                    throw new SSLPeerUnverifiedException("peer not verified");
                }
                x509CertificateArr = (X509Certificate[]) this.x509PeerCerts.clone();
            }
            return x509CertificateArr;
        }

        @Override // javax.net.ssl.SSLSession
        public Principal getPeerPrincipal() throws SSLPeerUnverifiedException {
            return ((java.security.cert.X509Certificate) getPeerCertificates()[0]).getSubjectX500Principal();
        }

        @Override // javax.net.ssl.SSLSession
        public Principal getLocalPrincipal() {
            Certificate[] certificateArr = ReferenceCountedOpenSslEngine.this.localCerts;
            if (certificateArr == null || certificateArr.length == 0) {
                return null;
            }
            return ((java.security.cert.X509Certificate) certificateArr[0]).getIssuerX500Principal();
        }

        @Override // javax.net.ssl.SSLSession
        public String getCipherSuite() {
            synchronized (ReferenceCountedOpenSslEngine.this) {
                String str = this.cipher;
                return str == null ? ReferenceCountedOpenSslEngine.INVALID_CIPHER : str;
            }
        }

        @Override // javax.net.ssl.SSLSession
        public String getProtocol() {
            String str = this.protocol;
            if (str == null) {
                synchronized (ReferenceCountedOpenSslEngine.this) {
                    str = !ReferenceCountedOpenSslEngine.this.isDestroyed() ? SSL.getVersion(ReferenceCountedOpenSslEngine.this.ssl) : "";
                }
            }
            return str;
        }

        @Override // io.netty.handler.ssl.ApplicationProtocolAccessor
        public String getApplicationProtocol() {
            String str;
            synchronized (ReferenceCountedOpenSslEngine.this) {
                str = this.applicationProtocol;
            }
            return str;
        }

        @Override // javax.net.ssl.SSLSession
        public String getPeerHost() {
            return ReferenceCountedOpenSslEngine.this.getPeerHost();
        }

        @Override // javax.net.ssl.SSLSession
        public int getPeerPort() {
            return ReferenceCountedOpenSslEngine.this.getPeerPort();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: io.netty.handler.ssl.ReferenceCountedOpenSslEngine$2, reason: invalid class name */
    /* loaded from: classes2.dex */
    public static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$io$netty$handler$ssl$ApplicationProtocolConfig$Protocol;
        static final /* synthetic */ int[] $SwitchMap$io$netty$handler$ssl$ClientAuth;
        static final /* synthetic */ int[] $SwitchMap$io$netty$handler$ssl$ReferenceCountedOpenSslEngine$HandshakeState;

        static {
            int[] iArr = new int[ApplicationProtocolConfig.Protocol.values().length];
            $SwitchMap$io$netty$handler$ssl$ApplicationProtocolConfig$Protocol = iArr;
            try {
                iArr[ApplicationProtocolConfig.Protocol.NONE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$io$netty$handler$ssl$ApplicationProtocolConfig$Protocol[ApplicationProtocolConfig.Protocol.ALPN.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$io$netty$handler$ssl$ApplicationProtocolConfig$Protocol[ApplicationProtocolConfig.Protocol.NPN.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$io$netty$handler$ssl$ApplicationProtocolConfig$Protocol[ApplicationProtocolConfig.Protocol.NPN_AND_ALPN.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            int[] iArr2 = new int[ClientAuth.values().length];
            $SwitchMap$io$netty$handler$ssl$ClientAuth = iArr2;
            try {
                iArr2[ClientAuth.NONE.ordinal()] = 1;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$io$netty$handler$ssl$ClientAuth[ClientAuth.REQUIRE.ordinal()] = 2;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$io$netty$handler$ssl$ClientAuth[ClientAuth.OPTIONAL.ordinal()] = 3;
            } catch (NoSuchFieldError unused7) {
            }
            int[] iArr3 = new int[HandshakeState.values().length];
            $SwitchMap$io$netty$handler$ssl$ReferenceCountedOpenSslEngine$HandshakeState = iArr3;
            try {
                iArr3[HandshakeState.NOT_STARTED.ordinal()] = 1;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$io$netty$handler$ssl$ReferenceCountedOpenSslEngine$HandshakeState[HandshakeState.FINISHED.ordinal()] = 2;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$io$netty$handler$ssl$ReferenceCountedOpenSslEngine$HandshakeState[HandshakeState.STARTED_IMPLICITLY.ordinal()] = 3;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$io$netty$handler$ssl$ReferenceCountedOpenSslEngine$HandshakeState[HandshakeState.STARTED_EXPLICITLY.ordinal()] = 4;
            } catch (NoSuchFieldError unused11) {
            }
        }
    }
}
