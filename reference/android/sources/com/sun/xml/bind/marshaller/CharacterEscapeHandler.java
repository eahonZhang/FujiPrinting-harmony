package com.sun.xml.bind.marshaller;

import java.io.IOException;
import java.io.Writer;

/* loaded from: classes.dex */
public interface CharacterEscapeHandler {
    void escape(char[] cArr, int i, int i2, boolean z, Writer writer) throws IOException;
}
