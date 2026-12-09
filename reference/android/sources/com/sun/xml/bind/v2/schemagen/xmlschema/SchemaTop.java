package com.sun.xml.bind.v2.schemagen.xmlschema;

import com.sun.xml.txw2.TypedXmlWriter;
import com.sun.xml.txw2.annotation.XmlElement;

/* loaded from: classes.dex */
public interface SchemaTop extends Redefinable, TypedXmlWriter {
    @XmlElement
    TopLevelAttribute attribute();

    @XmlElement
    TopLevelElement element();
}
