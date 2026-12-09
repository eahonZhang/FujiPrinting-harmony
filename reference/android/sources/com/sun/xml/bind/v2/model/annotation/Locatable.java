package com.sun.xml.bind.v2.model.annotation;

import com.sun.xml.bind.v2.runtime.Location;

/* loaded from: classes.dex */
public interface Locatable {
    Location getLocation();

    Locatable getUpstream();
}
