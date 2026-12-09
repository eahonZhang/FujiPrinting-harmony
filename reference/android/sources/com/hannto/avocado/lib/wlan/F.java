package com.hannto.avocado.lib.wlan;

import com.hannto.avocado.lib.ConnectWlanDeviceCallback;
import com.orhanobut.logger.Logger;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetSocketAddress;

/* loaded from: classes.dex */
public class F {
    private static F a = new F();
    private C b;
    private EventLoopGroup c;
    private SocketChannel d;

    public static F c() {
        return a;
    }

    public void a() {
        Logger.e("disconnect", new Object[0]);
        C c = this.b;
        if (c != null) {
            c.a();
        }
    }

    public void a(InterfaceC0043z interfaceC0043z) {
        C c = this.b;
        if (c != null) {
            c.a(interfaceC0043z);
        }
    }

    public void a(String str, int i, ConnectWlanDeviceCallback connectWlanDeviceCallback) {
        this.b = new C(connectWlanDeviceCallback);
        this.c = new NioEventLoopGroup();
        new Bootstrap().channel(NioSocketChannel.class).group(this.c).option(ChannelOption.TCP_NODELAY, true).option(ChannelOption.SO_KEEPALIVE, true).handler(new E(this)).connect(new InetSocketAddress(str, i)).addListener((GenericFutureListener<? extends Future<? super Void>>) new D(this, connectWlanDeviceCallback));
    }

    public boolean a(byte[] bArr) {
        try {
            return this.b.a(bArr);
        } catch (InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }

    public InterfaceC0043z b() {
        C c = this.b;
        if (c != null) {
            return c.b();
        }
        return null;
    }
}
