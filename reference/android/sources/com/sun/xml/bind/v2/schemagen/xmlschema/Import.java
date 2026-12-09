package com.sun.xml.bind.v2.schemagen.xmlschema;

import com.sun.xml.txw2.TypedXmlWriter;
import com.sun.xml.txw2.annotation.XmlAttribute;
import com.sun.xml.txw2.annotation.XmlElement;

@XmlElement("import")
/* loaded from: classes.dex */
public interface Import extends Annotated, TypedXmlWriter {
    @XmlAttribute
    Import namespace(String str);

    @XmlAttribute
    Import schemaLocation(String str);
}
