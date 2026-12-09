package com.hannto.laser.c;

import io.netty.handler.codec.memcache.binary.BinaryMemcacheOpcodes;

/* loaded from: classes.dex */
public class d implements e {
    @Override // com.hannto.laser.c.e
    public g a(com.hannto.laser.g<?> gVar) {
        return new g(new byte[]{BinaryMemcacheOpcodes.PREPEND});
    }
}
