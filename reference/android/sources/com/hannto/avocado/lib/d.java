package com.hannto.avocado.lib;

import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public class d implements NsdManager.DiscoveryListener {
    final /* synthetic */ WlanDiscoverCallback a;
    final /* synthetic */ AvocadoManager b;

    /* JADX INFO: Access modifiers changed from: package-private */
    public d(AvocadoManager avocadoManager, WlanDiscoverCallback wlanDiscoverCallback) {
        this.b = avocadoManager;
        this.a = wlanDiscoverCallback;
    }

    @Override // android.net.nsd.NsdManager.DiscoveryListener
    public void onDiscoveryStarted(String str) {
        this.b.g = true;
        this.a.onDiscoveryStarted();
    }

    @Override // android.net.nsd.NsdManager.DiscoveryListener
    public void onDiscoveryStopped(String str) {
        this.b.g = false;
        this.a.onDiscoveryStopped(str);
    }

    @Override // android.net.nsd.NsdManager.DiscoveryListener
    public void onServiceFound(NsdServiceInfo nsdServiceInfo) {
        this.a.onServiceFound(nsdServiceInfo);
        this.b.a(nsdServiceInfo, this.a);
    }

    @Override // android.net.nsd.NsdManager.DiscoveryListener
    public void onServiceLost(NsdServiceInfo nsdServiceInfo) {
        this.a.onServiceLost(nsdServiceInfo);
    }

    @Override // android.net.nsd.NsdManager.DiscoveryListener
    public void onStartDiscoveryFailed(String str, int i) {
        NsdManager nsdManager;
        nsdManager = this.b.f;
        nsdManager.stopServiceDiscovery(this);
        this.a.onStartDiscoveryFailed(str, i);
        this.b.g = false;
    }

    @Override // android.net.nsd.NsdManager.DiscoveryListener
    public void onStopDiscoveryFailed(String str, int i) {
        NsdManager nsdManager;
        nsdManager = this.b.f;
        nsdManager.stopServiceDiscovery(this);
        this.a.onStopDiscoveryFailed(str, i);
    }
}
