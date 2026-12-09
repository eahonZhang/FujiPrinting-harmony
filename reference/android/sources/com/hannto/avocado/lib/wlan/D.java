package com.hannto.avocado.lib.wlan;

import com.hannto.avocado.lib.ConnectWlanDeviceCallback;
import com.orhanobut.logger.Logger;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.socket.SocketChannel;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class D implements ChannelFutureListener {
    final /* synthetic */ ConnectWlanDeviceCallback a;
    final /* synthetic */ F b;

    /* JADX INFO: Access modifiers changed from: package-private */
    public D(F f, ConnectWlanDeviceCallback connectWlanDeviceCallback) {
        this.b = f;
        this.a = connectWlanDeviceCallback;
    }

    @Override // io.netty.util.concurrent.GenericFutureListener
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public void operationComplete(ChannelFuture channelFuture) {
        EventLoopGroup eventLoopGroup;
        if (channelFuture.isSuccess()) {
            Logger.e("connect success", new Object[0]);
            this.a.onConnect(true);
            this.b.d = (SocketChannel) channelFuture.channel();
            ba.a();
            return;
        }
        StringBuilder sb = new StringBuilder("connect failed future.cause() = ");
        sb.append(channelFuture.cause() == null ? "null" : channelFuture.cause().getMessage());
        Logger.e(sb.toString(), new Object[0]);
        this.a.onConnect(false);
        channelFuture.channel().close();
        eventLoopGroup = this.b.c;
        eventLoopGroup.shutdownGracefully();
    }
}
