package com.sun.xml.bind.v2.runtime.property;

import com.sun.xml.bind.v2.runtime.JaxBeanInfo;
import com.sun.xml.bind.v2.runtime.Name;

/* loaded from: classes.dex */
class TagAndType {
    final JaxBeanInfo beanInfo;
    final Name tagName;

    /* JADX INFO: Access modifiers changed from: package-private */
    public TagAndType(Name name, JaxBeanInfo jaxBeanInfo) {
        this.tagName = name;
        this.beanInfo = jaxBeanInfo;
    }
}
