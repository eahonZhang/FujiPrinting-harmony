package com.sun.xml.bind.v2.runtime;

import com.sun.xml.bind.api.AccessorException;
import java.io.IOException;
import javax.xml.stream.XMLStreamException;
import org.xml.sax.SAXException;

/* loaded from: classes.dex */
public class InlineBinaryTransducer<V> extends FilterTransducer<V> {
    public InlineBinaryTransducer(Transducer<V> transducer) {
        super(transducer);
    }

    @Override // com.sun.xml.bind.v2.runtime.FilterTransducer, com.sun.xml.bind.v2.runtime.Transducer
    public CharSequence print(V v) throws AccessorException {
        XMLSerializer xMLSerializer = XMLSerializer.getInstance();
        boolean inlineBinaryFlag = xMLSerializer.setInlineBinaryFlag(true);
        try {
            return this.core.print(v);
        } finally {
            xMLSerializer.setInlineBinaryFlag(inlineBinaryFlag);
        }
    }

    @Override // com.sun.xml.bind.v2.runtime.FilterTransducer, com.sun.xml.bind.v2.runtime.Transducer
    public void writeText(XMLSerializer xMLSerializer, V v, String str) throws IOException, SAXException, XMLStreamException, AccessorException {
        boolean inlineBinaryFlag = xMLSerializer.setInlineBinaryFlag(true);
        try {
            this.core.writeText(xMLSerializer, v, str);
        } finally {
            xMLSerializer.setInlineBinaryFlag(inlineBinaryFlag);
        }
    }

    @Override // com.sun.xml.bind.v2.runtime.FilterTransducer, com.sun.xml.bind.v2.runtime.Transducer
    public void writeLeafElement(XMLSerializer xMLSerializer, Name name, V v, String str) throws IOException, SAXException, XMLStreamException, AccessorException {
        boolean inlineBinaryFlag = xMLSerializer.setInlineBinaryFlag(true);
        try {
            this.core.writeLeafElement(xMLSerializer, name, v, str);
        } finally {
            xMLSerializer.setInlineBinaryFlag(inlineBinaryFlag);
        }
    }
}
