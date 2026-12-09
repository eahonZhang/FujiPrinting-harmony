package com.tencent.bugly.proguard;

import android.content.Context;
import android.os.Process;
import android.util.Pair;
import androidx.core.app.NotificationCompat;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/* compiled from: BUGLY */
/* loaded from: classes.dex */
public final class aj implements Runnable {
    protected int a;
    protected long b;
    protected long c;
    private int d;
    private int e;
    private final Context f;
    private final int g;
    private final byte[] h;
    private final aa i;
    private final ac j;
    private final af k;
    private final ai l;
    private final int m;
    private final ah n;
    private final ah o;
    private String p;
    private final String q;
    private final Map<String, String> r;
    private boolean s;

    public aj(Context context, int i, int i2, byte[] bArr, String str, String str2, ah ahVar, boolean z) {
        this(context, i, i2, bArr, str, str2, ahVar, 2, 30000, z);
    }

    public aj(Context context, int i, int i2, byte[] bArr, String str, String str2, ah ahVar, int i3, int i4, boolean z) {
        this.d = 2;
        this.e = 30000;
        this.p = null;
        this.a = 0;
        this.b = 0L;
        this.c = 0L;
        this.s = false;
        this.f = context;
        this.i = aa.a(context);
        this.h = bArr;
        this.j = ac.a();
        if (af.a == null) {
            af.a = new af(context);
        }
        this.k = af.a;
        ai a = ai.a();
        this.l = a;
        this.m = i;
        this.p = str;
        this.q = str2;
        this.n = ahVar;
        this.o = a.a;
        this.g = i2;
        if (i3 > 0) {
            this.d = i3;
        }
        if (i4 > 0) {
            this.e = i4;
        }
        this.s = z;
        this.r = null;
    }

    private static void a(String str) {
        al.e("[Upload] Failed to upload(%d): %s", 1, str);
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x0020  */
    /* JADX WARN: Removed duplicated region for block: B:15:0x0048  */
    /* JADX WARN: Removed duplicated region for block: B:18:0x0061  */
    /* JADX WARN: Removed duplicated region for block: B:21:0x0068  */
    /* JADX WARN: Removed duplicated region for block: B:24:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:25:0x002a  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void a(boolean z, int i, String str) {
        String str2;
        ah ahVar;
        ah ahVar2;
        int i2 = this.g;
        if (i2 != 630) {
            if (i2 != 640) {
                if (i2 != 830) {
                    if (i2 != 840) {
                        str2 = String.valueOf(i2);
                        if (z) {
                            al.a("[Upload] Success: %s", str2);
                        } else {
                            al.e("[Upload] Failed to upload(%d) %s: %s", Integer.valueOf(i), str2, str);
                        }
                        if (this.b + this.c > 0) {
                            this.l.a(this.l.a(this.s) + this.b + this.c, this.s);
                        }
                        ahVar = this.n;
                        if (ahVar != null) {
                            ahVar.a(z, str);
                        }
                        ahVar2 = this.o;
                        if (ahVar2 != null) {
                            ahVar2.a(z, str);
                            return;
                        }
                        return;
                    }
                }
            }
            str2 = "userinfo";
            if (z) {
            }
            if (this.b + this.c > 0) {
            }
            ahVar = this.n;
            if (ahVar != null) {
            }
            ahVar2 = this.o;
            if (ahVar2 != null) {
            }
        }
        str2 = "crash";
        if (z) {
        }
        if (this.b + this.c > 0) {
        }
        ahVar = this.n;
        if (ahVar != null) {
        }
        ahVar2 = this.o;
        if (ahVar2 != null) {
        }
    }

    private static boolean a(br brVar, aa aaVar, ac acVar) {
        if (brVar == null) {
            al.d("resp == null!", new Object[0]);
            return false;
        }
        if (brVar.a != 0) {
            al.e("resp result error %d", Byte.valueOf(brVar.a));
            return false;
        }
        try {
            if (!ap.b(brVar.g) && !aa.b().i().equals(brVar.g)) {
                w.a().a(ac.a, "device", brVar.g.getBytes("UTF-8"), true);
                aaVar.d(brVar.g);
            }
        } catch (Throwable th) {
            al.a(th);
        }
        aaVar.m = brVar.e;
        if (brVar.b == 510) {
            if (brVar.c == null) {
                al.e("[Upload] Strategy data is null. Response cmd: %d", Integer.valueOf(brVar.b));
                return false;
            }
            bt btVar = (bt) ae.a(brVar.c, bt.class);
            if (btVar == null) {
                al.e("[Upload] Failed to decode strategy from server. Response cmd: %d", Integer.valueOf(brVar.b));
                return false;
            }
            acVar.a(btVar);
        }
        return true;
    }

    @Override // java.lang.Runnable
    public final void run() {
        String str;
        ac acVar;
        Pair pair;
        boolean booleanValue;
        try {
            this.a = 0;
            this.b = 0L;
            this.c = 0L;
            if (ab.c(this.f) == null) {
                str = "network is not available";
            } else {
                byte[] bArr = this.h;
                if (bArr != null && bArr.length != 0) {
                    if (this.f != null && this.i != null && (acVar = this.j) != null && this.k != null) {
                        str = acVar.c() == null ? "illegal local strategy" : null;
                    }
                    str = "illegal access error";
                }
                str = "request package is empty!";
            }
            if (str != null) {
                a(false, 0, str);
                return;
            }
            byte[] a = ap.a(this.h);
            if (a == null) {
                a(false, 0, "failed to zip request body");
                return;
            }
            HashMap hashMap = new HashMap(10);
            hashMap.put("tls", "1");
            hashMap.put("prodId", this.i.e());
            hashMap.put("bundleId", this.i.c);
            hashMap.put("appVer", this.i.o);
            Map<String, String> map = this.r;
            if (map != null) {
                hashMap.putAll(map);
            }
            hashMap.put("cmd", Integer.toString(this.g));
            hashMap.put("platformId", Byte.toString((byte) 1));
            hashMap.put("sdkVer", this.i.h);
            hashMap.put("strategylastUpdateTime", Long.toString(this.j.c().o));
            this.l.a(this.m, System.currentTimeMillis());
            String str2 = this.p;
            this.j.c();
            int i = 0;
            int i2 = 0;
            while (true) {
                int i3 = i + 1;
                if (i < this.d) {
                    if (i3 > 1) {
                        al.d("[Upload] Failed to upload last time, wait and try(%d) again.", Integer.valueOf(i3));
                        ap.b(this.e);
                        if (i3 == this.d) {
                            al.d("[Upload] Use the back-up url at the last time: %s", this.q);
                            str2 = this.q;
                        }
                    }
                    al.c("[Upload] Send %d bytes", Integer.valueOf(a.length));
                    str2 = b(str2);
                    al.c("[Upload] Upload to %s with cmd %d (pid=%d | tid=%d).", str2, Integer.valueOf(this.g), Integer.valueOf(Process.myPid()), Integer.valueOf(Process.myTid()));
                    byte[] a2 = this.k.a(str2, a, this, hashMap);
                    Map<String, String> map2 = this.k.c;
                    Pair<Boolean, Boolean> a3 = a(a2, map2);
                    if (!((Boolean) a3.first).booleanValue()) {
                        booleanValue = ((Boolean) a3.second).booleanValue();
                    } else {
                        Pair<Boolean, Boolean> a4 = a(map2);
                        if (!((Boolean) a4.first).booleanValue()) {
                            booleanValue = ((Boolean) a4.second).booleanValue();
                        } else {
                            byte[] b = ap.b(a2);
                            if (b != null) {
                                a2 = b;
                            }
                            br a5 = ae.a(a2);
                            if (a5 == null) {
                                a(false, 1, "failed to decode response package");
                                Boolean bool = Boolean.FALSE;
                                pair = new Pair(bool, bool);
                            } else {
                                Object[] objArr = new Object[2];
                                objArr[0] = Integer.valueOf(a5.b);
                                objArr[1] = Integer.valueOf(a5.c == null ? 0 : a5.c.length);
                                al.c("[Upload] Response cmd is: %d, length of sBuffer is: %d", objArr);
                                if (!a(a5, this.i, this.j)) {
                                    a(false, 2, "failed to process response package");
                                    Boolean bool2 = Boolean.FALSE;
                                    pair = new Pair(bool2, bool2);
                                } else {
                                    a(true, 2, "successfully uploaded");
                                    Boolean bool3 = Boolean.TRUE;
                                    pair = new Pair(bool3, bool3);
                                }
                            }
                            booleanValue = !((Boolean) pair.first).booleanValue() ? ((Boolean) pair.second).booleanValue() : false;
                        }
                    }
                    if (!booleanValue) {
                        return;
                    }
                    i = i3;
                    i2 = 1;
                } else {
                    a(false, i2, "failed after many attempts");
                    return;
                }
            }
        } catch (Throwable th) {
            if (al.a(th)) {
                return;
            }
            th.printStackTrace();
        }
    }

    private Pair<Boolean, Boolean> a(byte[] bArr, Map<String, String> map) {
        if (bArr == null) {
            a("Failed to upload for no response!");
            return new Pair<>(Boolean.FALSE, Boolean.TRUE);
        }
        al.c("[Upload] Received %d bytes", Integer.valueOf(bArr.length));
        if (bArr.length == 0) {
            a(false, 1, "response data from server is empty");
            if (map != null) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    al.c("[Upload] HTTP headers from server: key = %s, value = %s", entry.getKey(), entry.getValue());
                }
            }
            Boolean bool = Boolean.FALSE;
            return new Pair<>(bool, bool);
        }
        Boolean bool2 = Boolean.TRUE;
        return new Pair<>(bool2, bool2);
    }

    public final void a(long j) {
        this.a++;
        this.b += j;
    }

    public final void b(long j) {
        this.c += j;
    }

    private static String b(String str) {
        if (ap.b(str)) {
            return str;
        }
        try {
            return String.format("%s?aid=%s", str, UUID.randomUUID().toString());
        } catch (Throwable th) {
            al.a(th);
            return str;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x005b  */
    /* JADX WARN: Removed duplicated region for block: B:21:0x00ba A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private Pair<Boolean, Boolean> a(Map<String, String> map) {
        boolean z;
        int i;
        if (map == null || map.size() == 0) {
            al.d("[Upload] Headers is empty.", new Object[0]);
        } else if (!map.containsKey(NotificationCompat.CATEGORY_STATUS)) {
            al.d("[Upload] Headers does not contain %s", NotificationCompat.CATEGORY_STATUS);
        } else if (!map.containsKey("Bugly-Version")) {
            al.d("[Upload] Headers does not contain %s", "Bugly-Version");
        } else {
            String str = map.get("Bugly-Version");
            if (!str.contains("bugly")) {
                al.d("[Upload] Bugly version is not valid: %s", str);
            } else {
                al.c("[Upload] Bugly version from headers is: %s", str);
                z = true;
                if (z) {
                    al.c("[Upload] Headers from server is not valid, just try again (pid=%d | tid=%d).", Integer.valueOf(Process.myPid()), Integer.valueOf(Process.myTid()));
                    a("[Upload] Failed to upload for no status header.");
                    if (map != null) {
                        for (Map.Entry<String, String> entry : map.entrySet()) {
                            al.c(String.format("[key]: %s, [value]: %s", entry.getKey(), entry.getValue()), new Object[0]);
                        }
                    }
                    al.c("[Upload] Failed to upload for no status header.", new Object[0]);
                    return new Pair<>(Boolean.FALSE, Boolean.TRUE);
                }
                try {
                    i = Integer.parseInt(map.get(NotificationCompat.CATEGORY_STATUS));
                } catch (Throwable unused) {
                    i = -1;
                }
                try {
                    al.c("[Upload] Status from server is %d (pid=%d | tid=%d).", Integer.valueOf(i), Integer.valueOf(Process.myPid()), Integer.valueOf(Process.myTid()));
                    if (i != 0) {
                        a(false, 1, "status of server is ".concat(String.valueOf(i)));
                        Boolean bool = Boolean.FALSE;
                        return new Pair<>(bool, bool);
                    }
                    Boolean bool2 = Boolean.TRUE;
                    return new Pair<>(bool2, bool2);
                } catch (Throwable unused2) {
                    a("[Upload] Failed to upload for format of status header is invalid: " + Integer.toString(i));
                    return new Pair<>(Boolean.FALSE, Boolean.TRUE);
                }
            }
        }
        z = false;
        if (z) {
        }
    }
}
