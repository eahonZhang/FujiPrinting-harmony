package com.hannto.avocado.lib.wlan;

import android.text.format.DateFormat;
import com.hannto.laser.HanntoError;
import com.hannto.laser.b.a;
import com.orhanobut.logger.Logger;
import java.io.File;
import java.io.FileInputStream;
import java.util.HashMap;
import java.util.LinkedHashMap;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class ca implements com.hannto.laser.c.e, InterfaceC0043z {
    private static Object a = new Object();
    private static int b = 5000;
    public static int c;
    private byte[] d;
    private HashMap<Integer, Object> e = new LinkedHashMap();
    private HashMap<Integer, byte[]> f = new LinkedHashMap();
    private int g = 892;

    public ca() {
        F.c().a(this);
    }

    private com.hannto.laser.c.g b(com.hannto.laser.g<?> gVar) {
        this.d = null;
        com.hannto.laser.a.a aVar = new com.hannto.laser.a.a();
        byte[] a2 = gVar.a();
        com.hannto.avocado.lib.a.b bVar = new com.hannto.avocado.lib.a.b();
        bVar.a(ba.d);
        aVar.a(bVar.b(a2));
        Logger.d("packageBuilder.getBuff().length = " + aVar.a().length);
        a.C0014a f = new a.C0014a().e((byte) aVar.h()).d(aVar.g()).a(aVar.b()).c(aVar.e()).b(aVar.c()).f(0);
        int i = c;
        c = i + 1;
        F.c().a(f.e(i).d(0).c(0).a(false).a(aVar.d()).a(aVar.a()).a());
        int h = ((A) gVar).h();
        Logger.v("设置当前id currentID = " + h, new Object[0]);
        long currentTimeMillis = System.currentTimeMillis();
        Object obj = new Object();
        this.e.put(Integer.valueOf(h), obj);
        try {
            synchronized (obj) {
                StringBuilder sb = new StringBuilder("等待回复 currentID = ");
                sb.append(h);
                sb.append(" start = ");
                sb.append((Object) DateFormat.format("hh:mm:ss", currentTimeMillis));
                Logger.d(sb.toString());
                obj.wait(b);
            }
            Logger.d("收到 currentID = " + h + "的回复或时间已超时");
            this.e.remove(Integer.valueOf(h));
            long currentTimeMillis2 = System.currentTimeMillis();
            CharSequence format = DateFormat.format("hh:mm:ss", currentTimeMillis);
            CharSequence format2 = DateFormat.format("hh:mm:ss", currentTimeMillis2);
            long j = currentTimeMillis2 - currentTimeMillis;
            boolean containsKey = this.f.containsKey(Integer.valueOf(h));
            Logger.d("startTimeStr = " + ((Object) format) + " endTimeStr = " + ((Object) format2) + " timeSoFar = " + j + " hasResult = " + containsKey);
            byte[] bArr = this.f.get(Integer.valueOf(h));
            this.f.remove(Integer.valueOf(h));
            if (j >= b || !containsKey) {
                throw new HanntoError("获取信息超时");
            }
            return new com.hannto.laser.c.g(bArr);
        } catch (InterruptedException e) {
            e.printStackTrace();
            throw new HanntoError(e.toString());
        }
    }

    private com.hannto.laser.c.g c(com.hannto.laser.g<?> gVar) {
        Logger.e("handlePrintJobRequest", new Object[0]);
        B b2 = (B) gVar;
        ProgressListener i = b2.i();
        String path = b2.getPath();
        try {
            i.onProgressChange(true, 0, null);
            FileInputStream fileInputStream = new FileInputStream(path);
            long length = new File(path).length();
            int ceil = (int) Math.ceil((length * 1.0d) / this.g);
            StringBuilder sb = new StringBuilder("totalBytes = ");
            sb.append(length);
            sb.append(" totalPacageCount = ");
            sb.append(ceil);
            Logger.e(sb.toString(), new Object[0]);
            byte[] bArr = new byte[this.g];
            new com.hannto.avocado.lib.a.b().a(ba.d);
            int i2 = 1;
            for (int read = fileInputStream.read(bArr); read > 0; read = fileInputStream.read(bArr)) {
                StringBuilder sb2 = new StringBuilder();
                sb2.append("开始发送第");
                sb2.append(i2);
                sb2.append("包 总包数 = ");
                sb2.append(ceil);
                Logger.d(sb2.toString());
                com.hannto.laser.a.a aVar = new com.hannto.laser.a.a();
                aVar.a(b2.h());
                aVar.a(true);
                aVar.a((byte) 2);
                aVar.c((byte) 6);
                aVar.b((byte) 2);
                if (read < this.g) {
                    byte[] bArr2 = new byte[read];
                    System.arraycopy(bArr, 0, bArr2, 0, read);
                    aVar.a(bArr2);
                } else {
                    aVar.a(bArr);
                }
                byte[] bArr3 = new byte[aVar.a().length + 4];
                byte[] a2 = com.hannto.laser.b.a.b.a(aVar.f());
                System.arraycopy(a2, 0, bArr3, 0, a2.length);
                System.arraycopy(aVar.a(), 0, bArr3, a2.length, aVar.a().length);
                com.hannto.avocado.lib.a.b bVar = new com.hannto.avocado.lib.a.b();
                bVar.a(ba.d);
                byte[] b3 = bVar.b(bArr3);
                StringBuilder sb3 = new StringBuilder();
                sb3.append("packageBuilder.getBuff().length = ");
                sb3.append(aVar.a().length);
                Logger.d(sb3.toString());
                a.C0014a f = new a.C0014a().e((byte) aVar.h()).d(aVar.g()).a(aVar.b()).c(aVar.e()).b(aVar.c()).f(0);
                int i3 = c;
                c = i3 + 1;
                if (!F.c().a(f.e(i3).d(ceil).c(i2).a(true).a(aVar.d()).a(b3).a())) {
                    fileInputStream.close();
                    return new com.hannto.laser.c.g(new byte[]{2});
                }
                i.onProgressChange(true, (int) ((i2 * 100.0f) / ceil), null);
                i2++;
            }
            fileInputStream.close();
            return new com.hannto.laser.c.g(new byte[]{1});
        } catch (Exception e) {
            e.printStackTrace();
            throw new HanntoError(e);
        }
    }

    @Override // com.hannto.laser.c.e
    public com.hannto.laser.c.g a(com.hannto.laser.g<?> gVar) {
        if (gVar instanceof A) {
            return b(gVar);
        }
        if (gVar instanceof B) {
            return c(gVar);
        }
        return null;
    }

    @Override // com.hannto.avocado.lib.wlan.InterfaceC0043z
    public void a(byte[] bArr) {
        try {
            byte[] c2 = new com.hannto.laser.b.a(bArr, false, false).c();
            com.hannto.avocado.lib.a.b bVar = new com.hannto.avocado.lib.a.b();
            bVar.a(ba.d);
            String str = new String(bVar.a(c2));
            int i = new JSONObject(str).getInt("id");
            StringBuilder sb = new StringBuilder("收到回复 id = ");
            sb.append(i);
            sb.append(" jsonString = ");
            sb.append(str);
            Logger.d(sb.toString());
            if (this.e.containsKey(Integer.valueOf(i))) {
                this.f.put(Integer.valueOf(i), bArr);
                Object obj = this.e.get(Integer.valueOf(i));
                synchronized (obj) {
                    obj.notify();
                }
            }
        } catch (JSONException e) {
            Logger.e("handleJsonRequest() JSON解析错误", new Object[0]);
            e.printStackTrace();
        }
    }
}
