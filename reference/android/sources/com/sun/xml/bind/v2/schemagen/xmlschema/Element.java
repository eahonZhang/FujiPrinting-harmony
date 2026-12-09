package com.sun.xml.bind.v2.schemagen.xmlschema;

import com.sun.xml.txw2.TypedXmlWriter;
import com.sun.xml.txw2.annotation.XmlAttribute;
import javax.xml.namespace.QName;

/* loaded from: classes.dex */
public interface Element extends Annotated, ComplexTypeHost, FixedOrDefault, SimpleTypeHost, TypedXmlWriter {
    @XmlAttribute
    Element block(String str);

    @XmlAttribute
    Element block(String[] strArr);

    @XmlAttribute
    Element nillable(boolean z);

    @XmlAttribute
    Element type(QName qName);
}
