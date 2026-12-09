package com.tencent.bugly;

import android.content.Context;
import android.text.TextUtils;
import com.tencent.bugly.BuglyStrategy;
import com.tencent.bugly.crashreport.CrashReport;
import com.tencent.bugly.crashreport.common.strategy.StrategyBean;
import com.tencent.bugly.proguard.aa;
import com.tencent.bugly.proguard.al;
import com.tencent.bugly.proguard.aq;
import com.tencent.bugly.proguard.at;
import com.tencent.bugly.proguard.au;
import com.tencent.bugly.proguard.o;
import com.tencent.bugly.proguard.u;
import com.tencent.bugly.proguard.z;

/* compiled from: BUGLY */
/* loaded from: classes.dex */
public class CrashModule extends o {
    public static final int MODULE_ID = 1004;
    private static int c;
    private static CrashModule e = new CrashModule();
    private long a;
    private BuglyStrategy.a b;
    private boolean d = false;

    public static CrashModule getInstance() {
        e.f12id = 1004;
        return e;
    }

    public synchronized boolean hasInitialized() {
        return this.d;
    }

    /* JADX WARN: Removed duplicated region for block: B:29:0x00ad A[Catch: all -> 0x00e1, TryCatch #0 {, blocks: (B:7:0x0003, B:10:0x0009, B:12:0x0033, B:14:0x0055, B:15:0x0066, B:17:0x0078, B:19:0x007f, B:22:0x0086, B:24:0x0096, B:27:0x009d, B:29:0x00ad, B:31:0x00b5, B:32:0x00bc, B:37:0x00a8, B:38:0x0091, B:39:0x005b, B:40:0x0061), top: B:6:0x0003 }] */
    /* JADX WARN: Removed duplicated region for block: B:31:0x00b5 A[Catch: all -> 0x00e1, TryCatch #0 {, blocks: (B:7:0x0003, B:10:0x0009, B:12:0x0033, B:14:0x0055, B:15:0x0066, B:17:0x0078, B:19:0x007f, B:22:0x0086, B:24:0x0096, B:27:0x009d, B:29:0x00ad, B:31:0x00b5, B:32:0x00bc, B:37:0x00a8, B:38:0x0091, B:39:0x005b, B:40:0x0061), top: B:6:0x0003 }] */
    /* JADX WARN: Removed duplicated region for block: B:36:0x00ba  */
    @Override // com.tencent.bugly.proguard.o
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public synchronized void init(Context context, boolean z, BuglyStrategy buglyStrategy) {
        if (context != null) {
            if (!this.d) {
                al.a("Initializing crash module.", new Object[0]);
                u a = u.a();
                int i = c + 1;
                c = i;
                a.a(i);
                this.d = true;
                CrashReport.setContext(context);
                a(context, buglyStrategy);
                at a2 = at.a(context, z, this.b);
                a2.t.a();
                if (buglyStrategy != null) {
                    a2.B = buglyStrategy.getCallBackType();
                    a2.C = buglyStrategy.getCloseErrorCallback();
                    at.o = buglyStrategy.isUploadSpotCrash();
                    aa.a(context).S = buglyStrategy.isEnableRecordAnrMainStack();
                    if (!buglyStrategy.isEnableCatchAnrTrace()) {
                        a2.u.disableCatchAnrTrace();
                    } else {
                        a2.u.enableCatchAnrTrace();
                    }
                } else {
                    a2.u.enableCatchAnrTrace();
                }
                if (aa.b().d.equals(z.a(a2.c))) {
                    a2.u.removeEmptyNativeRecordFiles();
                }
                if (buglyStrategy != null && !buglyStrategy.isEnableNativeCrashMonitor()) {
                    al.a("[crash] Closed native crash monitor!", new Object[0]);
                    a2.d();
                    if (buglyStrategy != null && !buglyStrategy.isEnableANRCrashMonitor()) {
                        al.a("[crash] Closed ANR monitor!", new Object[0]);
                        a2.g();
                        if (buglyStrategy != null) {
                            at.e = buglyStrategy.isMerged();
                        }
                        a2.a(buglyStrategy == null ? buglyStrategy.getAppReportDelay() : 0L);
                        a2.u.checkUploadRecordCrash();
                        au.a(context);
                        aq a3 = aq.a();
                        a3.a("android.net.conn.CONNECTIVITY_CHANGE");
                        a3.a(context);
                        u a4 = u.a();
                        int i2 = c - 1;
                        c = i2;
                        a4.a(i2);
                    }
                    a2.f();
                    if (buglyStrategy != null) {
                    }
                    a2.a(buglyStrategy == null ? buglyStrategy.getAppReportDelay() : 0L);
                    a2.u.checkUploadRecordCrash();
                    au.a(context);
                    aq a32 = aq.a();
                    a32.a("android.net.conn.CONNECTIVITY_CHANGE");
                    a32.a(context);
                    u a42 = u.a();
                    int i22 = c - 1;
                    c = i22;
                    a42.a(i22);
                }
                a2.e();
                if (buglyStrategy != null) {
                    al.a("[crash] Closed ANR monitor!", new Object[0]);
                    a2.g();
                    if (buglyStrategy != null) {
                    }
                    a2.a(buglyStrategy == null ? buglyStrategy.getAppReportDelay() : 0L);
                    a2.u.checkUploadRecordCrash();
                    au.a(context);
                    aq a322 = aq.a();
                    a322.a("android.net.conn.CONNECTIVITY_CHANGE");
                    a322.a(context);
                    u a422 = u.a();
                    int i222 = c - 1;
                    c = i222;
                    a422.a(i222);
                }
                a2.f();
                if (buglyStrategy != null) {
                }
                a2.a(buglyStrategy == null ? buglyStrategy.getAppReportDelay() : 0L);
                a2.u.checkUploadRecordCrash();
                au.a(context);
                aq a3222 = aq.a();
                a3222.a("android.net.conn.CONNECTIVITY_CHANGE");
                a3222.a(context);
                u a4222 = u.a();
                int i2222 = c - 1;
                c = i2222;
                a4222.a(i2222);
            }
        }
    }

    private synchronized void a(Context context, BuglyStrategy buglyStrategy) {
        if (buglyStrategy == null) {
            return;
        }
        String libBuglySOFilePath = buglyStrategy.getLibBuglySOFilePath();
        if (!TextUtils.isEmpty(libBuglySOFilePath)) {
            aa.a(context).t = libBuglySOFilePath;
            al.a("setted libBugly.so file path :%s", libBuglySOFilePath);
        }
        if (buglyStrategy.getCrashHandleCallback() != null) {
            this.b = buglyStrategy.getCrashHandleCallback();
            al.a("setted CrashHanldeCallback", new Object[0]);
        }
        if (buglyStrategy.getAppReportDelay() > 0) {
            long appReportDelay = buglyStrategy.getAppReportDelay();
            this.a = appReportDelay;
            al.a("setted delay: %d", Long.valueOf(appReportDelay));
        }
    }

    @Override // com.tencent.bugly.proguard.o
    public void onServerStrategyChanged(StrategyBean strategyBean) {
        at a;
        if (strategyBean == null || (a = at.a()) == null) {
            return;
        }
        a.t.a(strategyBean);
        a.u.onStrategyChanged(strategyBean);
        a.x.b();
    }

    @Override // com.tencent.bugly.proguard.o
    public String[] getTables() {
        return new String[]{"t_cr"};
    }
}
