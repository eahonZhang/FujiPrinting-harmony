package io.netty.handler.codec.compression;

import kotlin.UByte;

/* loaded from: classes2.dex */
final class FastLz {
    static final byte BLOCK_TYPE_COMPRESSED = 1;
    static final byte BLOCK_TYPE_NON_COMPRESSED = 0;
    static final byte BLOCK_WITHOUT_CHECKSUM = 0;
    static final byte BLOCK_WITH_CHECKSUM = 16;
    static final int CHECKSUM_OFFSET = 4;
    private static final int HASH_LOG = 13;
    private static final int HASH_MASK = 8191;
    private static final int HASH_SIZE = 8192;
    static final int LEVEL_1 = 1;
    static final int LEVEL_2 = 2;
    static final int LEVEL_AUTO = 0;
    static final int MAGIC_NUMBER = 4607066;
    static final int MAX_CHUNK_LENGTH = 65535;
    private static final int MAX_COPY = 32;
    private static final int MAX_DISTANCE = 8191;
    private static final int MAX_FARDISTANCE = 73725;
    private static final int MAX_LEN = 264;
    static final int MIN_LENGTH_TO_COMPRESSION = 32;
    private static final int MIN_RECOMENDED_LENGTH_FOR_LEVEL_2 = 65536;
    static final int OPTIONS_OFFSET = 3;

    /* JADX INFO: Access modifiers changed from: package-private */
    public static int calculateOutputBufferLength(int i) {
        return Math.max((int) (i * 1.06d), 66);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Removed duplicated region for block: B:140:0x0144 A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:32:0x0090  */
    /* JADX WARN: Removed duplicated region for block: B:54:0x014e  */
    /* JADX WARN: Removed duplicated region for block: B:61:0x01f9  */
    /* JADX WARN: Removed duplicated region for block: B:64:0x0213  */
    /* JADX WARN: Removed duplicated region for block: B:85:0x02c7  */
    /* JADX WARN: Removed duplicated region for block: B:94:0x0204  */
    /* JADX WARN: Removed duplicated region for block: B:96:0x0164  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static int compress(byte[] bArr, int i, int i2, byte[] bArr2, int i3, int i4) {
        int i5;
        long j;
        int i6;
        boolean z;
        int i7;
        long j2;
        int[] iArr;
        int i8;
        int i9;
        int i10;
        int i11 = 2;
        int i12 = 1;
        int i13 = i4 == 0 ? i2 < 65536 ? 1 : 2 : i4;
        int i14 = i2 + 0;
        int i15 = i14 - 2;
        int i16 = i14 - 12;
        int[] iArr2 = new int[8192];
        if (i2 < 4) {
            if (i2 == 0) {
                return 0;
            }
            bArr2[i3 + 0] = (byte) (i2 - 1);
            int i17 = i15 + 1;
            int i18 = 1;
            for (int i19 = 0; i19 <= i17; i19++) {
                bArr2[i3 + i18] = bArr[i + i19];
                i18++;
            }
            return i2 + 1;
        }
        for (int i20 = 0; i20 < 8192; i20++) {
            iArr2[i20] = 0;
        }
        byte b = 31;
        bArr2[i3 + 0] = 31;
        bArr2[i3 + 1] = bArr[i + 0];
        bArr2[i3 + 2] = bArr[i + 1];
        int i21 = 3;
        int i22 = 2;
        int i23 = 3;
        int i24 = 2;
        while (i22 < i16) {
            if (i13 == i11) {
                int i25 = i + i22;
                int i26 = i25 - 1;
                if (bArr[i25] == bArr[i26] && readU16(bArr, i26) == readU16(bArr, i25 + 1)) {
                    i5 = i22 + 3;
                    i6 = (i22 - 1) + i21;
                    z = true;
                    j = 1;
                    if (z) {
                        int i27 = i + i5;
                        int hashFunction = hashFunction(bArr, i27);
                        int i28 = iArr2[hashFunction];
                        long j3 = i22 - i28;
                        iArr2[hashFunction] = i22;
                        if (j3 != 0 && (i13 != i12 ? j3 < 73725 : j3 < 8191)) {
                            int i29 = i28 + 1;
                            int i30 = i5 + 1;
                            if (bArr[i + i28] == bArr[i27]) {
                                int i31 = i29 + 1;
                                int i32 = i30 + 1;
                                if (bArr[i + i29] == bArr[i + i30]) {
                                    int i33 = i31 + 1;
                                    int i34 = i32 + 1;
                                    if (bArr[i + i31] == bArr[i + i32]) {
                                        if (i13 != i11 || j3 < 8191) {
                                            j = j3;
                                            i6 = i33;
                                        } else {
                                            int i35 = i34 + 1;
                                            int i36 = i33 + 1;
                                            if (bArr[i + i34] == bArr[i + i33]) {
                                                byte b2 = bArr[i + i35];
                                                int i37 = i36 + 1;
                                                if (b2 == bArr[i + i36]) {
                                                    i7 = 5;
                                                    j = j3;
                                                    i6 = i37;
                                                    int i38 = i7 + i22;
                                                    j2 = j - 1;
                                                    if (j2 == 0) {
                                                        byte b3 = bArr[(i + i38) - 1];
                                                        while (i38 < i15) {
                                                            int i39 = i6 + 1;
                                                            if (bArr[i + i6] != b3) {
                                                                break;
                                                            }
                                                            i38++;
                                                            i6 = i39;
                                                        }
                                                    } else {
                                                        int i40 = i6 + 1;
                                                        int i41 = i38 + 1;
                                                        if (bArr[i + i6] == bArr[i + i38]) {
                                                            int i42 = i40 + 1;
                                                            int i43 = i41 + 1;
                                                            if (bArr[i + i40] == bArr[i + i41]) {
                                                                int i44 = i42 + 1;
                                                                i41 = i43 + 1;
                                                                if (bArr[i + i42] == bArr[i + i43]) {
                                                                    int i45 = i44 + 1;
                                                                    i43 = i41 + 1;
                                                                    if (bArr[i + i44] == bArr[i + i41]) {
                                                                        int i46 = i45 + 1;
                                                                        i41 = i43 + 1;
                                                                        if (bArr[i + i45] == bArr[i + i43]) {
                                                                            int i47 = i46 + 1;
                                                                            i43 = i41 + 1;
                                                                            if (bArr[i + i46] == bArr[i + i41]) {
                                                                                int i48 = i47 + 1;
                                                                                i41 = i43 + 1;
                                                                                if (bArr[i + i47] == bArr[i + i43]) {
                                                                                    int i49 = i48 + 1;
                                                                                    i43 = i41 + 1;
                                                                                    if (bArr[i + i48] == bArr[i + i41]) {
                                                                                        int i50 = i49;
                                                                                        i38 = i43;
                                                                                        while (i38 < i15) {
                                                                                            int i51 = i50 + 1;
                                                                                            i41 = i38 + 1;
                                                                                            if (bArr[i + i50] == bArr[i + i38]) {
                                                                                                i50 = i51;
                                                                                                i38 = i41;
                                                                                            }
                                                                                        }
                                                                                    }
                                                                                }
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                            i38 = i43;
                                                        }
                                                        i38 = i41;
                                                        break;
                                                    }
                                                    if (i24 != 0) {
                                                        bArr2[((i3 + i23) - i24) - 1] = (byte) (i24 - 1);
                                                    } else {
                                                        i23--;
                                                    }
                                                    byte b4 = -3;
                                                    int i52 = i38 - 3;
                                                    int i53 = i52 - i22;
                                                    if (i13 == i11) {
                                                        if (j2 < 8191) {
                                                            if (i53 < 7) {
                                                                int i54 = i23 + 1;
                                                                bArr2[i3 + i23] = (byte) ((i53 << 5) + (j2 >>> 8));
                                                                i8 = i54 + 1;
                                                                bArr2[i3 + i54] = (byte) (j2 & 255);
                                                            } else {
                                                                int i55 = i23 + 1;
                                                                bArr2[i3 + i23] = (byte) ((j2 >>> 8) + 224);
                                                                int i56 = i53 - 7;
                                                                while (i56 >= 255) {
                                                                    bArr2[i3 + i55] = -1;
                                                                    i56 -= 255;
                                                                    i55++;
                                                                }
                                                                int i57 = i55 + 1;
                                                                bArr2[i3 + i55] = (byte) i56;
                                                                i8 = i57 + 1;
                                                                bArr2[i3 + i57] = (byte) (j2 & 255);
                                                            }
                                                        } else if (i53 < 7) {
                                                            long j4 = j2 - 8191;
                                                            int i58 = i23 + 1;
                                                            bArr2[i3 + i23] = (byte) ((i53 << 5) + b);
                                                            int i59 = i58 + 1;
                                                            bArr2[i3 + i58] = -1;
                                                            int i60 = i59 + 1;
                                                            bArr2[i3 + i59] = (byte) (j4 >>> 8);
                                                            i8 = i60 + 1;
                                                            bArr2[i3 + i60] = (byte) (j4 & 255);
                                                        } else {
                                                            long j5 = j2 - 8191;
                                                            int i61 = i23 + 1;
                                                            bArr2[i3 + i23] = -1;
                                                            int i62 = i53 - 7;
                                                            while (i62 >= 255) {
                                                                bArr2[i3 + i61] = -1;
                                                                i62 -= 255;
                                                                i61++;
                                                            }
                                                            int i63 = i61 + 1;
                                                            bArr2[i3 + i61] = (byte) i62;
                                                            int i64 = i63 + 1;
                                                            bArr2[i3 + i63] = -1;
                                                            int i65 = i64 + 1;
                                                            bArr2[i3 + i64] = (byte) (j5 >>> 8);
                                                            i8 = i65 + 1;
                                                            bArr2[i3 + i65] = (byte) (j5 & 255);
                                                        }
                                                        iArr = iArr2;
                                                    } else {
                                                        int i66 = 262;
                                                        if (i53 > 262) {
                                                            while (i53 > i66) {
                                                                int i67 = i23 + 1;
                                                                bArr2[i3 + i23] = (byte) ((j2 >>> 8) + 224);
                                                                int i68 = i67 + 1;
                                                                bArr2[i3 + i67] = b4;
                                                                i23 = i68 + 1;
                                                                bArr2[i3 + i68] = (byte) (j2 & 255);
                                                                i53 -= 262;
                                                                iArr2 = iArr2;
                                                                i66 = 262;
                                                                b4 = -3;
                                                            }
                                                        }
                                                        iArr = iArr2;
                                                        if (i53 < 7) {
                                                            int i69 = i23 + 1;
                                                            bArr2[i3 + i23] = (byte) ((i53 << 5) + (j2 >>> 8));
                                                            i8 = i69 + 1;
                                                            bArr2[i3 + i69] = (byte) (j2 & 255);
                                                        } else {
                                                            int i70 = i23 + 1;
                                                            bArr2[i3 + i23] = (byte) ((j2 >>> 8) + 224);
                                                            int i71 = i70 + 1;
                                                            bArr2[i3 + i70] = (byte) (i53 - 7);
                                                            i8 = i71 + 1;
                                                            bArr2[i3 + i71] = (byte) (j2 & 255);
                                                        }
                                                    }
                                                    int i72 = i52 + 1;
                                                    iArr[hashFunction(bArr, i + i52)] = i52;
                                                    iArr[hashFunction(bArr, i + i72)] = i72;
                                                    i23 = i8 + 1;
                                                    bArr2[i3 + i8] = 31;
                                                    i22 = i72 + 1;
                                                    iArr2 = iArr;
                                                    i21 = 3;
                                                    i11 = 2;
                                                    i12 = 1;
                                                    b = 31;
                                                    i24 = 0;
                                                }
                                            }
                                            i9 = i23 + 1;
                                            i10 = i22 + 1;
                                            bArr2[i3 + i23] = bArr[i + i22];
                                            i24++;
                                            if (i24 == 32) {
                                                i23 = i9 + 1;
                                                bArr2[i3 + i9] = b;
                                                i22 = i10;
                                                i21 = 3;
                                                i12 = 1;
                                                i24 = 0;
                                            } else {
                                                i23 = i9;
                                                i22 = i10;
                                                i21 = 3;
                                                i12 = 1;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        i9 = i23 + 1;
                        i10 = i22 + 1;
                        bArr2[i3 + i23] = bArr[i + i22];
                        i24++;
                        if (i24 == 32) {
                            i23 = i9 + 1;
                            bArr2[i3 + i9] = b;
                            i22 = i10;
                            i21 = 3;
                            i12 = 1;
                            i24 = 0;
                        } else {
                            i23 = i9;
                            i22 = i10;
                            i21 = 3;
                            i12 = 1;
                        }
                    }
                    i7 = 3;
                    int i382 = i7 + i22;
                    j2 = j - 1;
                    if (j2 == 0) {
                    }
                    if (i24 != 0) {
                    }
                    byte b42 = -3;
                    int i522 = i382 - 3;
                    int i532 = i522 - i22;
                    if (i13 == i11) {
                    }
                    int i722 = i522 + 1;
                    iArr[hashFunction(bArr, i + i522)] = i522;
                    iArr[hashFunction(bArr, i + i722)] = i722;
                    i23 = i8 + 1;
                    bArr2[i3 + i8] = 31;
                    i22 = i722 + 1;
                    iArr2 = iArr;
                    i21 = 3;
                    i11 = 2;
                    i12 = 1;
                    b = 31;
                    i24 = 0;
                }
            }
            i5 = i22;
            j = 0;
            i6 = 0;
            z = false;
            if (z) {
            }
            i7 = 3;
            int i3822 = i7 + i22;
            j2 = j - 1;
            if (j2 == 0) {
            }
            if (i24 != 0) {
            }
            byte b422 = -3;
            int i5222 = i3822 - 3;
            int i5322 = i5222 - i22;
            if (i13 == i11) {
            }
            int i7222 = i5222 + 1;
            iArr[hashFunction(bArr, i + i5222)] = i5222;
            iArr[hashFunction(bArr, i + i7222)] = i7222;
            i23 = i8 + 1;
            bArr2[i3 + i8] = 31;
            i22 = i7222 + 1;
            iArr2 = iArr;
            i21 = 3;
            i11 = 2;
            i12 = 1;
            b = 31;
            i24 = 0;
        }
        int i73 = i15 + 1;
        while (i22 <= i73) {
            int i74 = i23 + 1;
            int i75 = i22 + 1;
            bArr2[i3 + i23] = bArr[i + i22];
            i24++;
            if (i24 == 32) {
                i23 = i74 + 1;
                bArr2[i3 + i74] = 31;
                i22 = i75;
                i24 = 0;
            } else {
                i23 = i74;
                i22 = i75;
            }
        }
        if (i24 != 0) {
            bArr2[((i3 + i23) - i24) - 1] = (byte) (i24 - 1);
        } else {
            i23--;
        }
        if (i13 == 2) {
            bArr2[i3] = (byte) (bArr2[i3] | 32);
        }
        return i23;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Removed duplicated region for block: B:17:0x0092  */
    /* JADX WARN: Removed duplicated region for block: B:23:0x00d6  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x00ed  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x0118  */
    /* JADX WARN: Removed duplicated region for block: B:41:0x00e5  */
    /* JADX WARN: Removed duplicated region for block: B:46:0x009b  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static int decompress(byte[] bArr, int i, int i2, byte[] bArr2, int i3, int i4) {
        int i5;
        boolean z;
        byte b;
        int i6;
        int i7;
        int i8;
        int i9;
        int i10;
        char c = 5;
        int i11 = (bArr[i] >> 5) + 1;
        if (i11 != 1 && i11 != 2) {
            throw new DecompressionException(String.format("invalid level: %d (expected: %d or %d)", Integer.valueOf(i11), 1, 2));
        }
        long j = bArr[i + 0] & 31;
        int i12 = 0;
        int i13 = 1;
        boolean z2 = true;
        while (true) {
            long j2 = j >> c;
            long j3 = (31 & j) << 8;
            if (j >= 32) {
                long j4 = j2 - 1;
                long j5 = j;
                long j6 = i12;
                int i14 = (int) (j6 - j3);
                if (j4 != 6) {
                    i5 = i12;
                    z = z2;
                    b = UByte.MAX_VALUE;
                } else if (i11 == 1) {
                    i5 = i12;
                    j4 += bArr[i + i13] & UByte.MAX_VALUE;
                    i13++;
                    z = z2;
                    i6 = 1;
                    b = UByte.MAX_VALUE;
                    if (i11 != i6) {
                        i7 = i13 + 1;
                        i8 = i14 - (bArr[i + i13] & b);
                    } else {
                        i7 = i13 + 1;
                        int i15 = bArr[i + i13] & b;
                        i8 = i14 - i15;
                        if (i15 == b && j3 == 7936) {
                            long j7 = (bArr[i + i7] & b) << 8;
                            i7 = i7 + 1 + 1;
                            i8 = (int) ((j6 - (j7 + (bArr[i + r4] & b))) - 8191);
                        }
                    }
                    if (j6 + j4 + 3 <= i4 || i8 - 1 < 0) {
                        return 0;
                    }
                    if (i7 >= i2) {
                        i9 = i7 + 1;
                        j = bArr[i + i7] & UByte.MAX_VALUE;
                        i10 = i5;
                        z2 = z;
                    } else {
                        i9 = i7;
                        j = j5;
                        i10 = i5;
                        z2 = false;
                    }
                    if (i8 != i10) {
                        byte b2 = bArr2[(i3 + i8) - 1];
                        int i16 = i10 + 1;
                        bArr2[i3 + i10] = b2;
                        int i17 = i16 + 1;
                        bArr2[i3 + i16] = b2;
                        int i18 = i17 + 1;
                        bArr2[i3 + i17] = b2;
                        while (j4 != 0) {
                            bArr2[i3 + i18] = b2;
                            j4--;
                            i18++;
                        }
                        i12 = i18;
                        i13 = i9;
                    } else {
                        int i19 = i8 - 1;
                        int i20 = i10 + 1;
                        int i21 = i19 + 1;
                        bArr2[i3 + i10] = bArr2[i3 + i19];
                        int i22 = i20 + 1;
                        int i23 = i3 + i20;
                        int i24 = i21 + 1;
                        bArr2[i23] = bArr2[i3 + i21];
                        i12 = i22 + 1;
                        int i25 = i24 + 1;
                        bArr2[i3 + i22] = bArr2[i3 + i24];
                        while (j4 != 0) {
                            bArr2[i3 + i12] = bArr2[i3 + i25];
                            j4--;
                            i12++;
                            i25++;
                        }
                        i13 = i9;
                    }
                } else {
                    i5 = i12;
                    while (true) {
                        byte b3 = bArr[i + i13];
                        b = UByte.MAX_VALUE;
                        int i26 = b3 & UByte.MAX_VALUE;
                        z = z2;
                        j4 += i26;
                        i13++;
                        if (i26 != 255) {
                            break;
                        }
                        z2 = z;
                    }
                }
                i6 = 1;
                if (i11 != i6) {
                }
                if (j6 + j4 + 3 <= i4) {
                    return 0;
                }
                if (i7 >= i2) {
                }
                if (i8 != i10) {
                }
            } else {
                long j8 = j + 1;
                if (i12 + j8 > i4 || i13 + j8 > i2) {
                    return 0;
                }
                int i27 = i12 + 1;
                int i28 = i13 + 1;
                bArr2[i3 + i12] = bArr[i + i13];
                j = j8 - 1;
                while (j != 0) {
                    bArr2[i3 + i27] = bArr[i + i28];
                    j--;
                    i27++;
                    i28++;
                }
                boolean z3 = i28 < i2;
                if (z3) {
                    long j9 = bArr[i + i28] & UByte.MAX_VALUE;
                    boolean z4 = z3;
                    i12 = i27;
                    i13 = i28 + 1;
                    z2 = z4;
                    j = j9;
                } else {
                    i13 = i28;
                    z2 = z3;
                    i12 = i27;
                }
            }
            if (!z2) {
                return i12;
            }
            c = 5;
        }
    }

    private static int hashFunction(byte[] bArr, int i) {
        int readU16 = readU16(bArr, i);
        return ((readU16(bArr, i + 1) ^ (readU16 >> 3)) ^ readU16) & 8191;
    }

    private static int readU16(byte[] bArr, int i) {
        int i2 = i + 1;
        if (i2 >= bArr.length) {
            return bArr[i] & UByte.MAX_VALUE;
        }
        return (bArr[i] & UByte.MAX_VALUE) | ((bArr[i2] & UByte.MAX_VALUE) << 8);
    }

    private FastLz() {
    }
}
