package com.sun.xml.bind.v2.schemagen.episode;

import com.sun.xml.txw2.TypedXmlWriter;
import com.sun.xml.txw2.annotation.XmlAttribute;
import com.sun.xml.txw2.annotation.XmlElement;

/* loaded from: classes.dex */
public interface SchemaBindings extends TypedXmlWriter {
    @XmlElement("package")
    Package _package();

    @XmlAttribute
    void map(boolean z);
}
