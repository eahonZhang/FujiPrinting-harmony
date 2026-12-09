package com.sun.xml.bind.v2.model.core;

import java.util.Set;

/* loaded from: classes.dex */
public interface RegistryInfo<T, C> {
    C getClazz();

    Set<TypeInfo<T, C>> getReferences();
}
