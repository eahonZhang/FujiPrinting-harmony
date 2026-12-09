package com.sun.xml.bind.v2.schemagen.xmlschema;

import com.sun.xml.txw2.TypedXmlWriter;
import com.sun.xml.txw2.annotation.XmlElement;

/* loaded from: classes.dex */
public interface ContentModelContainer extends TypedXmlWriter {
    @XmlElement
    ExplicitGroup all();

    @XmlElement
    Any any();

    @XmlElement
    ExplicitGroup choice();

    @XmlElement
    LocalElement element();

    @XmlElement
    ExplicitGroup sequence();
}
