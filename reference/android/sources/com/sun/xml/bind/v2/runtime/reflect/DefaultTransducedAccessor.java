package com.sun.xml.bind.v2.runtime.reflect;

import com.sun.xml.bind.api.AccessorException;
import com.sun.xml.bind.v2.runtime.Name;
import com.sun.xml.bind.v2.runtime.XMLSerializer;
import java.io.IOException;
import javax.xml.stream.XMLStreamException;
import org.xml.sax.SAXException;

/* loaded from: classes.dex */
public abstract class DefaultTransducedAccessor<T> extends TransducedAccessor<T> {
    @Override // com.sun.xml.bind.v2.runtime.reflect.TransducedAccessor
    public abstract String print(T t) throws AccessorException, SAXException;

    /* JADX WARN: Multi-variable type inference failed */
    @Override // com.sun.xml.bind.v2.runtime.reflect.TransducedAccessor
    public /* bridge */ /* synthetic */ CharSequence print(Object obj) throws AccessorException, SAXException {
        return print((DefaultTransducedAccessor<T>) obj);
    }

    @Override // com.sun.xml.bind.v2.runtime.reflect.TransducedAccessor
    public void writeLeafElement(XMLSerializer xMLSerializer, Name name, T t, String str) throws SAXException, AccessorException, IOException, XMLStreamException {
        xMLSerializer.leafElement(name, print((DefaultTransducedAccessor<T>) t), str);
    }

    @Override // com.sun.xml.bind.v2.runtime.reflect.TransducedAccessor
    public void writeText(XMLSerializer xMLSerializer, T t, String str) throws AccessorException, SAXException, IOException, XMLStreamException {
        xMLSerializer.text(print((DefaultTransducedAccessor<T>) t), str);
    }
}
