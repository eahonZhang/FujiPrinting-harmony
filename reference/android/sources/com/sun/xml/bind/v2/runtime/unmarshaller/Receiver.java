package com.sun.xml.bind.v2.runtime.unmarshaller;

import com.sun.xml.bind.v2.runtime.unmarshaller.UnmarshallingContext;
import org.xml.sax.SAXException;

/* loaded from: classes.dex */
public interface Receiver {
    void receive(UnmarshallingContext.State state, Object obj) throws SAXException;
}
