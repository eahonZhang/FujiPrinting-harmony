package com.sun.xml.bind.v2.model.annotation;

import java.lang.annotation.Annotation;

/* loaded from: classes.dex */
public interface AnnotationSource {
    boolean hasAnnotation(Class<? extends Annotation> cls);

    <A extends Annotation> A readAnnotation(Class<A> cls);
}
