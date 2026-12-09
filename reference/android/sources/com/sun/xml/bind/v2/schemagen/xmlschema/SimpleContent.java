package com.sun.xml.bind.v2.schemagen.xmlschema;

import com.sun.xml.txw2.TypedXmlWriter;
import com.sun.xml.txw2.annotation.XmlElement;

@XmlElement("simpleContent")
/* loaded from: classes.dex */
public interface SimpleContent extends Annotated, TypedXmlWriter {
    @XmlElement
    SimpleExtension extension();

    @XmlElement
    SimpleRestriction restriction();
}
