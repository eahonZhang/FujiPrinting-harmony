package com.sun.xml.bind.v2.model.core;

import javax.xml.namespace.QName;

/* loaded from: classes.dex */
public interface TypeRef<T, C> extends NonElementRef<T, C> {
    String getDefaultValue();

    QName getTagName();

    boolean isNillable();
}
