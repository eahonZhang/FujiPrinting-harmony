package org.apache.commons.net.telnet;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;

/* loaded from: classes2.dex */
final class TelnetInputStream extends BufferedInputStream implements Runnable {
    private static final int EOF = -1;
    private static final int WOULD_BLOCK = -2;
    static final int _STATE_CR = 8;
    static final int _STATE_DATA = 0;
    static final int _STATE_DO = 4;
    static final int _STATE_DONT = 5;
    static final int _STATE_IAC = 1;
    static final int _STATE_IAC_SB = 9;
    static final int _STATE_SB = 6;
    static final int _STATE_SE = 7;
    static final int _STATE_WILL = 2;
    static final int _STATE_WONT = 3;
    private int __bytesAvailable;
    private final TelnetClient __client;
    private boolean __hasReachedEOF;
    private IOException __ioException;
    private volatile boolean __isClosed;
    private final int[] __queue;
    private int __queueHead;
    private int __queueTail;
    private boolean __readIsWaiting;
    private int __receiveState;
    private final int[] __suboption;
    private int __suboption_count;
    private final Thread __thread;
    private volatile boolean __threaded;

    @Override // java.io.BufferedInputStream, java.io.FilterInputStream, java.io.InputStream
    public boolean markSupported() {
        return false;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public TelnetInputStream(InputStream inputStream, TelnetClient telnetClient, boolean z) {
        super(inputStream);
        this.__suboption = new int[512];
        this.__suboption_count = 0;
        this.__client = telnetClient;
        this.__receiveState = 0;
        this.__isClosed = true;
        this.__hasReachedEOF = false;
        this.__queue = new int[2049];
        this.__queueHead = 0;
        this.__queueTail = 0;
        this.__bytesAvailable = 0;
        this.__ioException = null;
        this.__readIsWaiting = false;
        this.__threaded = false;
        if (z) {
            this.__thread = new Thread(this);
        } else {
            this.__thread = null;
        }
    }

    TelnetInputStream(InputStream inputStream, TelnetClient telnetClient) {
        this(inputStream, telnetClient, true);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void _start() {
        if (this.__thread == null) {
            return;
        }
        this.__isClosed = false;
        int priority = Thread.currentThread().getPriority() + 1;
        if (priority > 10) {
            priority = 10;
        }
        this.__thread.setPriority(priority);
        this.__thread.setDaemon(true);
        this.__thread.start();
        this.__threaded = true;
    }

    /* JADX WARN: Failed to find 'out' block for switch in B:107:0x00cc. Please report as an issue. */
    /* JADX WARN: Failed to find 'out' block for switch in B:15:0x002a. Please report as an issue. */
    /* JADX WARN: Removed duplicated region for block: B:20:0x00fb  */
    /* JADX WARN: Removed duplicated region for block: B:23:0x0100 A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private int __read(boolean z) throws IOException {
        int i;
        while (true) {
            if (!z && super.available() == 0) {
                return -2;
            }
            int read = super.read();
            if (read < 0) {
                return -1;
            }
            i = read & 255;
            synchronized (this.__client) {
                this.__client._processAYTResponse();
            }
            this.__client._spyRead(i);
            switch (this.__receiveState) {
                case 0:
                    if (i == 255) {
                        if (i == 13) {
                            synchronized (this.__client) {
                                if (this.__client._requestedDont(0)) {
                                    this.__receiveState = 8;
                                } else {
                                    this.__receiveState = 0;
                                }
                            }
                            break;
                        } else {
                            this.__receiveState = 0;
                            break;
                        }
                    } else {
                        this.__receiveState = 1;
                    }
                case 1:
                    if (i != 240) {
                        switch (i) {
                            case 250:
                                this.__suboption_count = 0;
                                this.__receiveState = 6;
                                break;
                            case 251:
                                this.__receiveState = 2;
                                break;
                            case TelnetCommand.WONT /* 252 */:
                                this.__receiveState = 3;
                                break;
                            case TelnetCommand.DO /* 253 */:
                                this.__receiveState = 4;
                                break;
                            case 254:
                                this.__receiveState = 5;
                                break;
                            case 255:
                                this.__receiveState = 0;
                                break;
                            default:
                                this.__receiveState = 0;
                                this.__client._processCommand(i);
                                break;
                        }
                    } else {
                        this.__receiveState = 0;
                    }
                case 2:
                    synchronized (this.__client) {
                        this.__client._processWill(i);
                        this.__client._flushOutputStream();
                    }
                    this.__receiveState = 0;
                case 3:
                    synchronized (this.__client) {
                        this.__client._processWont(i);
                        this.__client._flushOutputStream();
                    }
                    this.__receiveState = 0;
                case 4:
                    synchronized (this.__client) {
                        this.__client._processDo(i);
                        this.__client._flushOutputStream();
                    }
                    this.__receiveState = 0;
                case 5:
                    synchronized (this.__client) {
                        this.__client._processDont(i);
                        this.__client._flushOutputStream();
                    }
                    this.__receiveState = 0;
                case 6:
                    if (i == 255) {
                        this.__receiveState = 9;
                    } else {
                        int i2 = this.__suboption_count;
                        int[] iArr = this.__suboption;
                        if (i2 < iArr.length) {
                            this.__suboption_count = i2 + 1;
                            iArr[i2] = i;
                        }
                        this.__receiveState = 6;
                    }
                case 8:
                    if (i == 0) {
                        continue;
                    } else if (i == 255) {
                    }
                    break;
                case 9:
                    if (i == 240) {
                        synchronized (this.__client) {
                            this.__client._processSuboption(this.__suboption, this.__suboption_count);
                            this.__client._flushOutputStream();
                        }
                        this.__receiveState = 0;
                    } else {
                        if (i == 255) {
                            int i3 = this.__suboption_count;
                            int[] iArr2 = this.__suboption;
                            if (i3 < iArr2.length) {
                                this.__suboption_count = i3 + 1;
                                iArr2[i3] = i;
                            }
                        }
                        this.__receiveState = 6;
                    }
            }
        }
        return i;
    }

    private boolean __processChar(int i) throws InterruptedException {
        boolean z;
        synchronized (this.__queue) {
            z = this.__bytesAvailable == 0;
            while (this.__bytesAvailable >= this.__queue.length - 1) {
                if (this.__threaded) {
                    this.__queue.notify();
                    try {
                        this.__queue.wait();
                    } catch (InterruptedException e) {
                        throw e;
                    }
                } else {
                    throw new IllegalStateException("Queue is full! Cannot process another character.");
                }
            }
            if (this.__readIsWaiting && this.__threaded) {
                this.__queue.notify();
            }
            int[] iArr = this.__queue;
            int i2 = this.__queueTail;
            iArr[i2] = i;
            this.__bytesAvailable++;
            int i3 = i2 + 1;
            this.__queueTail = i3;
            if (i3 >= iArr.length) {
                this.__queueTail = 0;
            }
        }
        return z;
    }

    /* JADX WARN: Code restructure failed: missing block: B:32:0x005a, code lost:
    
        r7.__readIsWaiting = false;
     */
    @Override // java.io.BufferedInputStream, java.io.FilterInputStream, java.io.InputStream
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public int read() throws IOException {
        synchronized (this.__queue) {
            while (true) {
                IOException iOException = this.__ioException;
                if (iOException != null) {
                    this.__ioException = null;
                    throw iOException;
                }
                int i = this.__bytesAvailable;
                if (i == 0) {
                    if (this.__hasReachedEOF) {
                        return -1;
                    }
                    if (this.__threaded) {
                        this.__queue.notify();
                        try {
                            this.__readIsWaiting = true;
                            this.__queue.wait();
                            this.__readIsWaiting = false;
                        } catch (InterruptedException unused) {
                            throw new InterruptedIOException("Fatal thread interruption during read.");
                        }
                    } else {
                        this.__readIsWaiting = true;
                        boolean z = true;
                        while (true) {
                            try {
                                int __read = __read(z);
                                if (__read < 0 && __read != -2) {
                                    return __read;
                                }
                                if (__read != -2) {
                                    try {
                                        __processChar(__read);
                                    } catch (InterruptedException unused2) {
                                        if (this.__isClosed) {
                                            return -1;
                                        }
                                    }
                                }
                                if (super.available() <= 0 || this.__bytesAvailable >= this.__queue.length - 1) {
                                    break;
                                }
                                z = false;
                            } catch (InterruptedIOException e) {
                                synchronized (this.__queue) {
                                    this.__ioException = e;
                                    this.__queue.notifyAll();
                                    try {
                                        this.__queue.wait(100L);
                                    } catch (InterruptedException unused3) {
                                    }
                                    return -1;
                                }
                            }
                        }
                    }
                } else {
                    int[] iArr = this.__queue;
                    int i2 = this.__queueHead;
                    int i3 = iArr[i2];
                    int i4 = i2 + 1;
                    this.__queueHead = i4;
                    if (i4 >= iArr.length) {
                        this.__queueHead = 0;
                    }
                    int i5 = i - 1;
                    this.__bytesAvailable = i5;
                    if (i5 == 0 && this.__threaded) {
                        this.__queue.notify();
                    }
                    return i3;
                }
            }
        }
    }

    @Override // java.io.FilterInputStream, java.io.InputStream
    public int read(byte[] bArr) throws IOException {
        return read(bArr, 0, bArr.length);
    }

    @Override // java.io.BufferedInputStream, java.io.FilterInputStream, java.io.InputStream
    public int read(byte[] bArr, int i, int i2) throws IOException {
        int i3;
        if (i2 < 1) {
            return 0;
        }
        synchronized (this.__queue) {
            int i4 = this.__bytesAvailable;
            if (i2 > i4) {
                i2 = i4;
            }
        }
        int read = read();
        if (read == -1) {
            return -1;
        }
        int i5 = i;
        while (true) {
            i3 = i5 + 1;
            bArr[i5] = (byte) read;
            i2--;
            if (i2 <= 0 || (read = read()) == -1) {
                break;
            }
            i5 = i3;
        }
        return i3 - i;
    }

    @Override // java.io.BufferedInputStream, java.io.FilterInputStream, java.io.InputStream
    public int available() throws IOException {
        synchronized (this.__queue) {
            if (this.__threaded) {
                return this.__bytesAvailable;
            }
            return this.__bytesAvailable + super.available();
        }
    }

    @Override // java.io.BufferedInputStream, java.io.FilterInputStream, java.io.InputStream, java.io.Closeable, java.lang.AutoCloseable
    public void close() throws IOException {
        super.close();
        synchronized (this.__queue) {
            this.__hasReachedEOF = true;
            this.__isClosed = true;
            Thread thread = this.__thread;
            if (thread != null && thread.isAlive()) {
                this.__thread.interrupt();
            }
            this.__queue.notifyAll();
        }
    }

    @Override // java.lang.Runnable
    public void run() {
        int __read;
        boolean z;
        while (!this.__isClosed) {
            try {
                try {
                    __read = __read(true);
                } catch (InterruptedIOException e) {
                    synchronized (this.__queue) {
                        this.__ioException = e;
                        this.__queue.notifyAll();
                        try {
                            this.__queue.wait(100L);
                        } catch (InterruptedException unused) {
                            if (this.__isClosed) {
                                break;
                            }
                        }
                    }
                } catch (RuntimeException unused2) {
                    super.close();
                }
                if (__read < 0) {
                    break;
                }
                try {
                    z = __processChar(__read);
                } catch (InterruptedException unused3) {
                    if (this.__isClosed) {
                        break;
                    } else {
                        z = false;
                    }
                }
                if (z) {
                    this.__client.notifyInputListener();
                }
            } catch (IOException e2) {
                synchronized (this.__queue) {
                    this.__ioException = e2;
                    this.__client.notifyInputListener();
                }
            }
        }
        synchronized (this.__queue) {
            this.__isClosed = true;
            this.__hasReachedEOF = true;
            this.__queue.notify();
        }
        this.__threaded = false;
    }
}
