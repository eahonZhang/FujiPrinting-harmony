package com.hannto.avocado.lib.wlan;

import android.text.TextUtils;
import com.google.gson.Gson;
import com.hannto.avocado.lib.RequestListener;
import com.orhanobut.logger.Logger;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class Z {
    private static int a = 0;
    private static int b = 100;

    public static void a(int i, RequestListener requestListener) {
        ArrayList arrayList = new ArrayList();
        if (i > 0) {
            arrayList.add(Integer.valueOf(i));
        }
        PrintJobEvent printJobEvent = new PrintJobEvent();
        printJobEvent.setMethod("cancel_job");
        printJobEvent.setParams(arrayList);
        printJobEvent.setId(com.hannto.laser.b.a.a.a());
        ba.a().a(new Gson().toJson(printJobEvent).getBytes(), printJobEvent.getId(), new V(requestListener), new W(requestListener));
    }

    public static void a(RequestListener requestListener) {
        b("clean_eng", requestListener);
    }

    public static void a(String str, int i, ProgressListener progressListener) {
        ba.a().a(str, i, progressListener, new N(progressListener), new O(progressListener));
    }

    public static void a(String str, int i, String str2, boolean z, RequestListener requestListener) {
        int i2;
        Logger.e("path = " + str, new Object[0]);
        PrintJobBean printJobBean = new PrintJobBean();
        printJobBean.setFile_size((long) aa.a(str).length);
        printJobBean.setCopies(i);
        printJobBean.setChannel(528);
        printJobBean.setFile_type((TextUtils.isEmpty(str) || !(str.endsWith("png") || str.endsWith("PNG"))) ? 11 : 12);
        if (z) {
            i2 = b;
        } else {
            printJobBean.setPaper_size(str2);
            i2 = a;
        }
        printJobBean.setJob_type(i2);
        PrintJobEvent printJobEvent = new PrintJobEvent();
        printJobEvent.setMethod("print_job");
        printJobEvent.setId(com.hannto.laser.b.a.a.a());
        printJobEvent.setParams(printJobBean);
        String json = new Gson().toJson(printJobEvent);
        Logger.e(json, new Object[0]);
        ba.a().a(json.getBytes(), printJobEvent.getId(), new I(requestListener), new J(requestListener));
    }

    private static void a(String str, RequestListener requestListener) {
        ArrayList arrayList = new ArrayList();
        arrayList.add(str);
        PrintJobEvent printJobEvent = new PrintJobEvent();
        printJobEvent.setMethod("get_prop");
        printJobEvent.setId(com.hannto.laser.b.a.a.a());
        printJobEvent.setParams(arrayList);
        ba.a().a(new Gson().toJson(printJobEvent).getBytes(), printJobEvent.getId(), new G(requestListener), new H(requestListener));
    }

    public static void a(String str, Object obj, RequestListener requestListener) {
        Logger.e("setProp keyname = " + str + " value = " + obj.toString(), new Object[0]);
        PrintJobEvent printJobEvent = new PrintJobEvent();
        printJobEvent.setMethod("set_prop");
        printJobEvent.setId(com.hannto.laser.b.a.a.a());
        printJobEvent.setParams(obj);
        String json = new Gson().toJson(printJobEvent);
        Logger.e(json, new Object[0]);
        ba.a().a(json.getBytes(), printJobEvent.getId(), new K(requestListener), new M(requestListener));
    }

    public static void a(ArrayList<Integer> arrayList, RequestListener requestListener) {
        Logger.e("getJobInfos() jobs = " + arrayList, new Object[0]);
        PrintJobEvent printJobEvent = new PrintJobEvent();
        printJobEvent.setMethod("job_info");
        printJobEvent.setId(com.hannto.laser.b.a.a.a());
        printJobEvent.setParams(arrayList);
        String json = new Gson().toJson(printJobEvent);
        Logger.e("jobInfo uri = " + json, new Object[0]);
        ba.a().a(json.getBytes(), printJobEvent.getId(), new S(requestListener), new T(requestListener));
    }

    public static void b(int i, RequestListener requestListener) {
        Logger.e("getJobInfo() jobId = " + i, new Object[0]);
        ArrayList arrayList = new ArrayList();
        arrayList.add(Integer.valueOf(i));
        PrintJobEvent printJobEvent = new PrintJobEvent();
        printJobEvent.setMethod("job_info");
        printJobEvent.setId(com.hannto.laser.b.a.a.a());
        printJobEvent.setParams(arrayList);
        String json = new Gson().toJson(printJobEvent);
        Logger.e("jobInfo uri = " + json, new Object[0]);
        ba.a().a(json.getBytes(), printJobEvent.getId(), new P(requestListener), new Q(requestListener));
    }

    public static void b(RequestListener requestListener) {
        a("ap_pwd", requestListener);
    }

    private static void b(String str, RequestListener requestListener) {
        PrintJobEvent printJobEvent = new PrintJobEvent();
        printJobEvent.setMethod(str);
        printJobEvent.setId(com.hannto.laser.b.a.a.a());
        printJobEvent.setParams(new Object());
        String json = new Gson().toJson(printJobEvent);
        Logger.d(json);
        ba.a().a(json.getBytes(), printJobEvent.getId(), new L(requestListener), new U(requestListener));
    }

    public static void c(RequestListener requestListener) {
        b("device_status", requestListener);
    }

    public static void d(RequestListener requestListener) {
        a("paper_size", requestListener);
    }

    public static void e(RequestListener requestListener) {
        a("ribbon_info", requestListener);
    }

    public static void f(RequestListener requestListener) {
        a("off_interval", requestListener);
    }

    public static void g(RequestListener requestListener) {
        a("device_info", requestListener);
    }

    public static void h(RequestListener requestListener) {
        ArrayList arrayList = new ArrayList();
        PrintJobEvent printJobEvent = new PrintJobEvent();
        printJobEvent.setMethod("resume_printer");
        printJobEvent.setParams(arrayList);
        printJobEvent.setId(com.hannto.laser.b.a.a.a());
        ba.a().a(new Gson().toJson(printJobEvent).getBytes(), printJobEvent.getId(), new X(requestListener), new Y(requestListener));
    }
}
