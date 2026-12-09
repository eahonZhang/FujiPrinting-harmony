package com.hannto.avocado.lib.wlan;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

/* loaded from: classes.dex */
public class PrintJobEvent<T> {

    /* renamed from: id, reason: collision with root package name */
    @Expose
    private int f8id;

    @Expose
    private String method;

    @Expose
    private T params;

    @SerializedName("spec-type")
    private int spec_type;

    public int getId() {
        return this.f8id;
    }

    public String getMethod() {
        return this.method;
    }

    public T getParams() {
        return this.params;
    }

    public int getSpec_type() {
        return this.spec_type;
    }

    public void setId(int i) {
        this.f8id = i;
    }

    public void setMethod(String str) {
        this.method = str;
    }

    public void setParams(T t) {
        this.params = t;
    }

    public void setSpec_type(int i) {
        this.spec_type = i;
    }
}
