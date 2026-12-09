package com.sun.xml.bind.v2.model.core;

import com.sun.xml.bind.v2.model.annotation.Locatable;

/* loaded from: classes.dex */
public interface TypeInfo<T, C> extends Locatable {
    boolean canBeReferencedByIDREF();

    T getType();
}
