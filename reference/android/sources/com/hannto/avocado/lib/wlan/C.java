package com.hannto.avocado.lib.wlan;

import com.hannto.avocado.lib.ConnectWlanDeviceCallback;
import com.hannto.laser.b.a;
import com.orhanobut.logger.Logger;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import java.util.concurrent.TimeUnit;

/* loaded from: classes.dex */
public class C extends SimpleChannelInboundHandler<byte[]> {
    private ChannelHandlerContext b;
    private ConnectWlanDeviceCallback c;
    private byte[] e;
    private InterfaceC0043z f;
    private String a = "MyNettyChannelHandle";
    private com.hannto.laser.a.a d = new com.hannto.laser.a.a();

    public C(ConnectWlanDeviceCallback connectWlanDeviceCallback) {
        this.c = connectWlanDeviceCallback;
        a.C0014a f = new a.C0014a().e((byte) this.d.h()).d(this.d.g()).a(this.d.b()).c((byte) 4).b(this.d.c()).f(0);
        int i = ca.c;
        ca.c = i + 1;
        this.e = f.e(i).d(0).c(0).a(false).a(this.d.d()).a(new byte[0]).a();
    }

    public void a() {
        ChannelHandlerContext channelHandlerContext = this.b;
        if (channelHandlerContext == null || !channelHandlerContext.channel().isActive()) {
            return;
        }
        this.b.channel().close();
        this.b = null;
    }

    public void a(InterfaceC0043z interfaceC0043z) {
        this.f = interfaceC0043z;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // io.netty.channel.SimpleChannelInboundHandler
    /* renamed from: a, reason: merged with bridge method [inline-methods] */
    public void channelRead0(ChannelHandlerContext channelHandlerContext, byte[] bArr) {
        Logger.d("channelRead0 msg = " + com.hannto.laser.b.a.b.a(bArr));
        InterfaceC0043z interfaceC0043z = this.f;
        if (interfaceC0043z != null) {
            interfaceC0043z.a(bArr);
        }
    }

    public boolean a(byte[] bArr) {
        Logger.d("data.length = " + bArr.length + " data = " + com.hannto.laser.b.a.b.a(bArr));
        ChannelHandlerContext channelHandlerContext = this.b;
        if (channelHandlerContext == null) {
            StringBuilder sb = new StringBuilder("ctx == null is ");
            sb.append(this.b == null);
            Logger.e(sb.toString(), new Object[0]);
            return false;
        }
        ChannelFuture writeAndFlush = channelHandlerContext.writeAndFlush(bArr);
        writeAndFlush.await(20000L, TimeUnit.MILLISECONDS);
        Logger.v("future.isSuccess() = " + writeAndFlush.isSuccess() + "  future.isDone() = " + writeAndFlush.isDone() + " future.isCancelled() = " + writeAndFlush.isCancelled(), new Object[0]);
        return true;
    }

    public InterfaceC0043z b() {
        return this.f;
    }

    @Override // io.netty.channel.ChannelInboundHandlerAdapter, io.netty.channel.ChannelInboundHandler
    public void channelActive(ChannelHandlerContext channelHandlerContext) {
        super.channelActive(channelHandlerContext);
        a();
        this.b = channelHandlerContext;
        Logger.e("channelActive", new Object[0]);
        this.c.onChannelActive(true);
    }

    @Override // io.netty.channel.ChannelInboundHandlerAdapter, io.netty.channel.ChannelInboundHandler
    public void channelInactive(ChannelHandlerContext channelHandlerContext) {
        super.channelInactive(channelHandlerContext);
        Logger.e("channelInactive", new Object[0]);
        this.c.onChannelActive(false);
    }

    @Override // io.netty.channel.ChannelInboundHandlerAdapter, io.netty.channel.ChannelInboundHandler
    public void userEventTriggered(ChannelHandlerContext channelHandlerContext, Object obj) {
        super.userEventTriggered(channelHandlerContext, obj);
        Logger.v("userEventTriggered0", new Object[0]);
        if (obj instanceof IdleStateEvent) {
            Logger.v("userEventTriggered1", new Object[0]);
            if (((IdleStateEvent) obj).state() == IdleState.WRITER_IDLE) {
                Logger.i("userEventTriggered2  buff = " + com.hannto.laser.b.a.b.a(this.e), new Object[0]);
                channelHandlerContext.writeAndFlush(this.e);
            }
        }
    }
}
