package com.sun.xml.bind.v2.runtime;

import javax.activation.DataHandler;
import javax.xml.bind.annotation.adapters.XmlAdapter;

/* loaded from: classes.dex */
public class SwaRefAdapterMarker extends XmlAdapter<String, DataHandler> {
    @Override // javax.xml.bind.annotation.adapters.XmlAdapter
    public DataHandler unmarshal(String str) throws Exception {
        throw new IllegalStateException("Not implemented");
    }

    @Override // javax.xml.bind.annotation.adapters.XmlAdapter
    public String marshal(DataHandler dataHandler) throws Exception {
        throw new IllegalStateException("Not implemented");
    }
}
