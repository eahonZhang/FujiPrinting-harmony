package com.sun.xml.bind.v2.schemagen.xmlschema;

import com.sun.xml.txw2.TypedXmlWriter;
import com.sun.xml.txw2.annotation.XmlAttribute;
import com.sun.xml.txw2.annotation.XmlElement;
import javax.xml.namespace.QName;

@XmlElement("union")
/* loaded from: classes.dex */
public interface Union extends Annotated, SimpleTypeHost, TypedXmlWriter {
    @XmlAttribute
    Union memberTypes(QName[] qNameArr);
}
