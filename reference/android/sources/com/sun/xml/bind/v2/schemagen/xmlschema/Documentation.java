package com.sun.xml.bind.v2.schemagen.xmlschema;

import com.sun.xml.txw2.TypedXmlWriter;
import com.sun.xml.txw2.annotation.XmlAttribute;
import com.sun.xml.txw2.annotation.XmlElement;

@XmlElement("documentation")
/* loaded from: classes.dex */
public interface Documentation extends TypedXmlWriter {
    @XmlAttribute(ns = "http://www.w3.org/XML/1998/namespace")
    Documentation lang(String str);

    @XmlAttribute
    Documentation source(String str);
}
