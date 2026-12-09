package com.sun.xml.bind.v2.runtime;

import com.sun.xml.bind.api.Bridge;
import java.io.IOException;
import javax.xml.stream.XMLStreamException;
import org.xml.sax.SAXException;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public abstract class InternalBridge<T> extends Bridge<T> {
    /* JADX INFO: Access modifiers changed from: package-private */
    public abstract void marshal(T t, XMLSerializer xMLSerializer) throws IOException, SAXException, XMLStreamException;

    /* JADX INFO: Access modifiers changed from: protected */
    public InternalBridge(JAXBContextImpl jAXBContextImpl) {
        super(jAXBContextImpl);
    }

    @Override // com.sun.xml.bind.api.Bridge
    public JAXBContextImpl getContext() {
        return this.context;
    }
}
