package com.sun.xml.bind.v2.model.impl;

import com.sun.xml.bind.v2.runtime.IllegalAnnotationException;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.namespace.QName;

/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public abstract class ERPropertyInfoImpl<TypeT, ClassDeclT, FieldT, MethodT> extends PropertyInfoImpl<TypeT, ClassDeclT, FieldT, MethodT> {
    private final boolean wrapperNillable;
    private final boolean wrapperRequired;
    private final QName xmlName;

    public ERPropertyInfoImpl(ClassInfoImpl<TypeT, ClassDeclT, FieldT, MethodT> classInfoImpl, PropertySeed<TypeT, ClassDeclT, FieldT, MethodT> propertySeed) {
        super(classInfoImpl, propertySeed);
        boolean required;
        XmlElementWrapper xmlElementWrapper = (XmlElementWrapper) this.seed.readAnnotation(XmlElementWrapper.class);
        boolean z = false;
        if (!isCollection()) {
            this.xmlName = null;
            if (xmlElementWrapper != null) {
                classInfoImpl.builder.reportError(new IllegalAnnotationException(Messages.XML_ELEMENT_WRAPPER_ON_NON_COLLECTION.format(nav().getClassName(this.parent.getClazz()) + '.' + this.seed.getName()), xmlElementWrapper));
            }
        } else {
            if (xmlElementWrapper != null) {
                this.xmlName = calcXmlName(xmlElementWrapper);
                z = xmlElementWrapper.nillable();
                required = xmlElementWrapper.required();
                this.wrapperNillable = z;
                this.wrapperRequired = required;
            }
            this.xmlName = null;
        }
        required = false;
        this.wrapperNillable = z;
        this.wrapperRequired = required;
    }

    public final QName getXmlName() {
        return this.xmlName;
    }

    public final boolean isCollectionNillable() {
        return this.wrapperNillable;
    }

    public final boolean isCollectionRequired() {
        return this.wrapperRequired;
    }
}
