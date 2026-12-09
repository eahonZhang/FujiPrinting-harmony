package com.hannto.avocado.lib.a;

import java.io.ByteArrayOutputStream;

/* loaded from: classes.dex */
public class a {
    public static byte[] a(String str) {
        if (str == null || !str.matches("^([0-9a-fA-F]{2}):([0-9a-fA-F]{2}):([0-9a-fA-F]{2}):([0-9a-fA-F]{2}):([0-9a-fA-F]{2}):([0-9a-fA-F]{2})$")) {
            return new byte[6];
        }
        String[] split = str.split(":");
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(6);
        for (int i = 0; i < 6; i++) {
            byteArrayOutputStream.write(Integer.parseInt(split[i], 16));
        }
        return byteArrayOutputStream.toByteArray();
    }
}
