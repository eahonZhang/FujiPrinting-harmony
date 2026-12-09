package io.netty.handler.codec.compression;

import kotlin.UByte;

/* loaded from: classes2.dex */
final class Bzip2DivSufSort {
    private static final int BUCKET_A_SIZE = 256;
    private static final int BUCKET_B_SIZE = 65536;
    private static final int INSERTIONSORT_THRESHOLD = 8;
    private static final int[] LOG_2_TABLE = {-1, 0, 1, 1, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 5, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 6, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7};
    private static final int SS_BLOCKSIZE = 1024;
    private static final int STACK_SIZE = 64;
    private final int[] SA;
    private final byte[] T;
    private final int n;

    private static int BUCKET_B(int i, int i2) {
        return i | (i2 << 8);
    }

    private static int BUCKET_BSTAR(int i, int i2) {
        return (i << 8) | i2;
    }

    private static int getIDX(int i) {
        return i >= 0 ? i : ~i;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Bzip2DivSufSort(byte[] bArr, int[] iArr, int i) {
        this.T = bArr;
        this.SA = iArr;
        this.n = i;
    }

    private static void swapElements(int[] iArr, int i, int[] iArr2, int i2) {
        int i3 = iArr[i];
        iArr[i] = iArr2[i2];
        iArr2[i2] = i3;
    }

    /* JADX WARN: Code restructure failed: missing block: B:11:?, code lost:
    
        return (r1[r5] & kotlin.UByte.MAX_VALUE) - (r1[r7] & kotlin.UByte.MAX_VALUE);
     */
    /* JADX WARN: Code restructure failed: missing block: B:13:0x0033, code lost:
    
        return 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:9:0x0027, code lost:
    
        if (r7 >= r3) goto L11;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private int ssCompare(int i, int i2, int i3) {
        int[] iArr = this.SA;
        byte[] bArr = this.T;
        int i4 = iArr[i + 1] + 2;
        int i5 = iArr[i2 + 1] + 2;
        int i6 = iArr[i] + i3;
        int i7 = i3 + iArr[i2];
        while (i6 < i4 && i7 < i5 && bArr[i6] == bArr[i7]) {
            i6++;
            i7++;
        }
        return i7 < i5 ? -1 : 0;
    }

    /* JADX WARN: Code restructure failed: missing block: B:11:0x002d, code lost:
    
        return (r1[r7] & kotlin.UByte.MAX_VALUE) - (r1[r9] & kotlin.UByte.MAX_VALUE);
     */
    /* JADX WARN: Code restructure failed: missing block: B:13:?, code lost:
    
        return 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:24:0x0047, code lost:
    
        if (r9 >= r8) goto L34;
     */
    /* JADX WARN: Code restructure failed: missing block: B:26:?, code lost:
    
        return (r1[r7] & kotlin.UByte.MAX_VALUE) - (r1[r9] & kotlin.UByte.MAX_VALUE);
     */
    /* JADX WARN: Code restructure failed: missing block: B:27:?, code lost:
    
        return 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:9:0x0021, code lost:
    
        if (r9 >= r8) goto L33;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private int ssCompareLast(int i, int i2, int i3, int i4, int i5) {
        int[] iArr = this.SA;
        byte[] bArr = this.T;
        int i6 = iArr[i2] + i4;
        int i7 = i4 + iArr[i3];
        int i8 = iArr[i3 + 1] + 2;
        while (i6 < i5 && i7 < i8 && bArr[i6] == bArr[i7]) {
            i6++;
            i7++;
        }
        if (i7 == i8) {
            return 1;
        }
        int i9 = i6 % i5;
        int i10 = iArr[i] + 2;
        while (i9 < i10 && i7 < i8 && bArr[i9] == bArr[i7]) {
            i9++;
            i7++;
        }
        return i7 < i8 ? -1 : 0;
    }

    private void ssInsertionSort(int i, int i2, int i3, int i4) {
        int ssCompare;
        int[] iArr = this.SA;
        for (int i5 = i3 - 2; i2 <= i5; i5--) {
            int i6 = iArr[i5];
            int i7 = i5 + 1;
            do {
                ssCompare = ssCompare(i + i6, iArr[i7] + i, i4);
                if (ssCompare <= 0) {
                    break;
                }
                do {
                    iArr[i7 - 1] = iArr[i7];
                    i7++;
                    if (i7 >= i3) {
                        break;
                    }
                } while (iArr[i7] < 0);
            } while (i3 > i7);
            if (ssCompare == 0) {
                iArr[i7] = ~iArr[i7];
            }
            iArr[i7 - 1] = i6;
        }
    }

    private void ssFixdown(int i, int i2, int i3, int i4, int i5) {
        int[] iArr = this.SA;
        byte[] bArr = this.T;
        int i6 = iArr[i3 + i4];
        int i7 = bArr[iArr[i2 + i6] + i] & UByte.MAX_VALUE;
        while (true) {
            int i8 = (i4 * 2) + 1;
            if (i8 >= i5) {
                break;
            }
            int i9 = i8 + 1;
            int i10 = bArr[iArr[iArr[i3 + i8] + i2] + i] & UByte.MAX_VALUE;
            int i11 = bArr[iArr[iArr[i3 + i9] + i2] + i] & UByte.MAX_VALUE;
            if (i10 < i11) {
                i8 = i9;
                i10 = i11;
            }
            if (i10 <= i7) {
                break;
            }
            iArr[i4 + i3] = iArr[i3 + i8];
            i4 = i8;
        }
        iArr[i3 + i4] = i6;
    }

    private void ssHeapSort(int i, int i2, int i3, int i4) {
        int i5;
        int[] iArr = this.SA;
        byte[] bArr = this.T;
        int i6 = i4 % 2;
        if (i6 == 0) {
            int i7 = i4 - 1;
            int i8 = (i7 / 2) + i3;
            int i9 = i3 + i7;
            if ((bArr[iArr[iArr[i8] + i2] + i] & UByte.MAX_VALUE) < (bArr[iArr[iArr[i9] + i2] + i] & UByte.MAX_VALUE)) {
                swapElements(iArr, i9, iArr, i8);
            }
            i5 = i7;
        } else {
            i5 = i4;
        }
        for (int i10 = (i5 / 2) - 1; i10 >= 0; i10--) {
            ssFixdown(i, i2, i3, i10, i5);
        }
        if (i6 == 0) {
            swapElements(iArr, i3, iArr, i3 + i5);
            ssFixdown(i, i2, i3, 0, i5);
        }
        for (int i11 = i5 - 1; i11 > 0; i11--) {
            int i12 = iArr[i3];
            int i13 = i3 + i11;
            iArr[i3] = iArr[i13];
            ssFixdown(i, i2, i3, 0, i11);
            iArr[i13] = i12;
        }
    }

    private int ssMedian3(int i, int i2, int i3, int i4, int i5) {
        int[] iArr = this.SA;
        byte[] bArr = this.T;
        int i6 = bArr[iArr[iArr[i3] + i2] + i] & UByte.MAX_VALUE;
        int i7 = bArr[iArr[iArr[i4] + i2] + i] & UByte.MAX_VALUE;
        int i8 = bArr[i + iArr[i2 + iArr[i5]]] & UByte.MAX_VALUE;
        if (i6 <= i7) {
            i4 = i3;
            i3 = i4;
            i7 = i6;
            i6 = i7;
        }
        return i6 > i8 ? i7 > i8 ? i4 : i5 : i3;
    }

    private int ssMedian5(int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        int i8;
        int i9;
        int i10;
        int i11;
        int i12;
        int i13;
        int i14;
        int i15;
        int i16;
        int[] iArr = this.SA;
        byte[] bArr = this.T;
        int i17 = bArr[iArr[iArr[i3] + i2] + i] & UByte.MAX_VALUE;
        int i18 = bArr[iArr[iArr[i4] + i2] + i] & UByte.MAX_VALUE;
        int i19 = bArr[iArr[iArr[i5] + i2] + i] & UByte.MAX_VALUE;
        int i20 = bArr[iArr[iArr[i6] + i2] + i] & UByte.MAX_VALUE;
        int i21 = bArr[iArr[iArr[i7] + i2] + i] & UByte.MAX_VALUE;
        if (i18 > i19) {
            i8 = i5;
            i9 = i18;
            i10 = i4;
        } else {
            i8 = i4;
            i9 = i19;
            i19 = i18;
            i10 = i5;
        }
        if (i20 > i21) {
            i12 = i21;
            i11 = i20;
            i14 = i6;
            i13 = i7;
        } else {
            i11 = i21;
            i12 = i20;
            i13 = i6;
            i14 = i7;
        }
        if (i19 > i12) {
            int i22 = i10;
            i10 = i14;
            i14 = i22;
            int i23 = i11;
            i11 = i9;
            i9 = i23;
        } else {
            i8 = i13;
            i19 = i12;
        }
        if (i17 > i9) {
            i15 = i17;
            i16 = i3;
        } else {
            i15 = i9;
            i9 = i17;
            i16 = i10;
            i10 = i3;
        }
        if (i9 > i19) {
            i8 = i10;
            i19 = i9;
        } else {
            i14 = i16;
            i11 = i15;
        }
        return i11 > i19 ? i8 : i14;
    }

    private int ssPivot(int i, int i2, int i3, int i4) {
        int i5 = i4 - i3;
        int i6 = i3 + (i5 / 2);
        if (i5 <= 512) {
            if (i5 <= 32) {
                return ssMedian3(i, i2, i3, i6, i4 - 1);
            }
            int i7 = i5 >> 2;
            int i8 = i4 - 1;
            return ssMedian5(i, i2, i3, i3 + i7, i6, i8 - i7, i8);
        }
        int i9 = i5 >> 3;
        int i10 = i9 << 1;
        int i11 = i4 - 1;
        return ssMedian3(i, i2, ssMedian3(i, i2, i3, i3 + i9, i3 + i10), ssMedian3(i, i2, i6 - i9, i6, i6 + i9), ssMedian3(i, i2, i11 - i10, i11 - i9, i11));
    }

    private static int ssLog(int i) {
        return (65280 & i) != 0 ? LOG_2_TABLE[(i >> 8) & 255] + 8 : LOG_2_TABLE[i & 255];
    }

    private int ssSubstringPartition(int i, int i2, int i3, int i4) {
        int i5;
        int[] iArr = this.SA;
        int i6 = i2 - 1;
        while (true) {
            i6++;
            if (i6 < i3) {
                int i7 = iArr[i6];
                if (iArr[i + i7] + i4 >= iArr[i + i7 + 1] + 1) {
                    iArr[i6] = ~i7;
                }
            }
            do {
                i3--;
                if (i6 >= i3) {
                    break;
                }
                i5 = iArr[i3];
            } while (iArr[i + i5] + i4 < iArr[i5 + i + 1] + 1);
            if (i3 <= i6) {
                break;
            }
            int i8 = ~iArr[i3];
            iArr[i3] = iArr[i6];
            iArr[i6] = i8;
        }
        if (i2 < i6) {
            iArr[i2] = ~iArr[i2];
        }
        return i6;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes2.dex */
    public static class StackEntry {
        final int a;
        final int b;
        final int c;
        final int d;

        StackEntry(int i, int i2, int i3, int i4) {
            this.a = i;
            this.b = i2;
            this.c = i3;
            this.d = i4;
        }
    }

    private void ssMultiKeyIntroSort(int i, int i2, int i3, int i4) {
        int i5;
        int i6;
        int i7;
        int i8;
        int i9;
        Bzip2DivSufSort bzip2DivSufSort = this;
        int[] iArr = bzip2DivSufSort.SA;
        byte[] bArr = bzip2DivSufSort.T;
        StackEntry[] stackEntryArr = new StackEntry[64];
        int i10 = i3;
        int i11 = i4;
        int ssLog = ssLog(i3 - i2);
        int i12 = 0;
        int i13 = 0;
        int i14 = i2;
        while (true) {
            int i15 = i10 - i14;
            if (i15 <= 8) {
                if (1 < i15) {
                    bzip2DivSufSort.ssInsertionSort(i, i14, i10, i11);
                }
                if (i12 == 0) {
                    return;
                }
                i12--;
                StackEntry stackEntry = stackEntryArr[i12];
                int i16 = stackEntry.a;
                int i17 = stackEntry.b;
                int i18 = stackEntry.c;
                ssLog = stackEntry.d;
                i14 = i16;
                i10 = i17;
                i11 = i18;
            } else {
                int i19 = ssLog - 1;
                if (ssLog == 0) {
                    bzip2DivSufSort.ssHeapSort(i11, i, i14, i15);
                }
                ssLog = -1;
                if (i19 < 0) {
                    int i20 = bArr[iArr[iArr[i14] + i] + i11] & UByte.MAX_VALUE;
                    int i21 = i13;
                    int i22 = i14;
                    i14++;
                    int i23 = i21;
                    while (i14 < i10) {
                        i23 = bArr[iArr[iArr[i14] + i] + i11] & UByte.MAX_VALUE;
                        if (i23 != i20) {
                            if (1 < i14 - i22) {
                                break;
                            }
                            i22 = i14;
                            i20 = i23;
                        }
                        i14++;
                    }
                    if ((bArr[(iArr[iArr[i22] + i] + i11) - 1] & UByte.MAX_VALUE) < i20) {
                        i22 = bzip2DivSufSort.ssSubstringPartition(i, i22, i14, i11);
                    }
                    int i24 = i14 - i22;
                    int i25 = i10 - i14;
                    if (i24 <= i25) {
                        if (1 < i24) {
                            i5 = i12 + 1;
                            stackEntryArr[i12] = new StackEntry(i14, i10, i11, -1);
                            i11++;
                            ssLog = ssLog(i24);
                            i10 = i14;
                            i14 = i22;
                            i13 = i23;
                            i12 = i5;
                        } else {
                            i13 = i23;
                        }
                    } else if (1 < i25) {
                        i5 = i12 + 1;
                        stackEntryArr[i12] = new StackEntry(i22, i14, i11 + 1, ssLog(i24));
                        i13 = i23;
                        i12 = i5;
                    } else {
                        i11++;
                        ssLog = ssLog(i24);
                        i10 = i14;
                        i14 = i22;
                        i13 = i23;
                    }
                } else {
                    int ssPivot = bzip2DivSufSort.ssPivot(i11, i, i14, i10);
                    int i26 = bArr[iArr[iArr[ssPivot] + i] + i11] & UByte.MAX_VALUE;
                    swapElements(iArr, i14, iArr, ssPivot);
                    int i27 = i14 + 1;
                    while (i27 < i10) {
                        i13 = bArr[iArr[iArr[i27] + i] + i11] & UByte.MAX_VALUE;
                        if (i13 != i26) {
                            break;
                        } else {
                            i27++;
                        }
                    }
                    if (i27 < i10 && i13 < i26) {
                        i6 = i27;
                        while (true) {
                            i27++;
                            if (i27 >= i10 || (i13 = bArr[iArr[iArr[i27] + i] + i11] & UByte.MAX_VALUE) > i26) {
                                break;
                            } else if (i13 == i26) {
                                swapElements(iArr, i27, iArr, i6);
                                i6++;
                            }
                        }
                    } else {
                        i6 = i27;
                    }
                    int i28 = i10 - 1;
                    while (i27 < i28) {
                        i13 = bArr[iArr[iArr[i28] + i] + i11] & UByte.MAX_VALUE;
                        if (i13 != i26) {
                            break;
                        } else {
                            i28--;
                        }
                    }
                    if (i27 < i28 && i13 > i26) {
                        int i29 = i13;
                        int i30 = i28;
                        while (true) {
                            i28 += ssLog;
                            if (i27 >= i28) {
                                i7 = i30;
                                i13 = i29;
                                break;
                            }
                            int i31 = bArr[i11 + iArr[i + iArr[i28]]] & UByte.MAX_VALUE;
                            if (i31 < i26) {
                                int i32 = i30;
                                i13 = i31;
                                i7 = i32;
                                break;
                            } else {
                                if (i31 == i26) {
                                    swapElements(iArr, i28, iArr, i30);
                                    i30--;
                                }
                                i29 = i31;
                                ssLog = -1;
                            }
                        }
                    } else {
                        i7 = i28;
                    }
                    while (i27 < i28) {
                        swapElements(iArr, i27, iArr, i28);
                        while (true) {
                            i27++;
                            if (i27 >= i28 || (i13 = bArr[iArr[iArr[i27] + i] + i11] & UByte.MAX_VALUE) > i26) {
                                break;
                            } else if (i13 == i26) {
                                swapElements(iArr, i27, iArr, i6);
                                i6++;
                            }
                        }
                        while (true) {
                            i28--;
                            if (i27 < i28 && (i13 = bArr[iArr[iArr[i28] + i] + i11] & UByte.MAX_VALUE) >= i26) {
                                if (i13 == i26) {
                                    swapElements(iArr, i28, iArr, i7);
                                    i7--;
                                }
                            }
                        }
                    }
                    if (i6 <= i7) {
                        int i33 = i27 - 1;
                        i8 = i13;
                        int i34 = i6 - i14;
                        int i35 = i27 - i6;
                        if (i34 > i35) {
                            i34 = i35;
                        }
                        int i36 = i14;
                        int i37 = i27;
                        int i38 = i27 - i34;
                        while (i34 > 0) {
                            swapElements(iArr, i36, iArr, i38);
                            i34--;
                            i36++;
                            i38++;
                        }
                        int i39 = i7 - i33;
                        int i40 = (i10 - i7) - 1;
                        if (i39 <= i40) {
                            i40 = i39;
                        }
                        int i41 = i10 - i40;
                        int i42 = i37;
                        while (i40 > 0) {
                            swapElements(iArr, i42, iArr, i41);
                            i40--;
                            i42++;
                            i41++;
                        }
                        int i43 = i14 + i35;
                        int i44 = i10 - i39;
                        int ssSubstringPartition = i26 <= (bArr[(iArr[iArr[i43] + i] + i11) + (-1)] & UByte.MAX_VALUE) ? i43 : bzip2DivSufSort.ssSubstringPartition(i, i43, i44, i11);
                        int i45 = i43 - i14;
                        int i46 = i10 - i44;
                        if (i45 <= i46) {
                            int i47 = i44 - ssSubstringPartition;
                            if (i46 <= i47) {
                                int i48 = i12 + 1;
                                stackEntryArr[i12] = new StackEntry(ssSubstringPartition, i44, i11 + 1, ssLog(i47));
                                i12 = i48 + 1;
                                i9 = i19;
                                stackEntryArr[i48] = new StackEntry(i44, i10, i11, i9);
                            } else {
                                i9 = i19;
                                if (i45 <= i47) {
                                    int i49 = i12 + 1;
                                    stackEntryArr[i12] = new StackEntry(i44, i10, i11, i9);
                                    i12 = i49 + 1;
                                    stackEntryArr[i49] = new StackEntry(ssSubstringPartition, i44, i11 + 1, ssLog(i47));
                                } else {
                                    int i50 = i12 + 1;
                                    stackEntryArr[i12] = new StackEntry(i44, i10, i11, i9);
                                    i12 = i50 + 1;
                                    stackEntryArr[i50] = new StackEntry(i14, i43, i11, i9);
                                    i11++;
                                    ssLog = ssLog(i47);
                                }
                            }
                            i13 = i8;
                            i10 = i43;
                            ssLog = i9;
                        } else {
                            int i51 = i44 - ssSubstringPartition;
                            if (i45 <= i51) {
                                int i52 = i12 + 1;
                                stackEntryArr[i12] = new StackEntry(ssSubstringPartition, i44, i11 + 1, ssLog(i51));
                                i12 = i52 + 1;
                                stackEntryArr[i52] = new StackEntry(i14, i43, i11, i19);
                            } else if (i46 <= i51) {
                                int i53 = i12 + 1;
                                stackEntryArr[i12] = new StackEntry(i14, i43, i11, i19);
                                i12 = i53 + 1;
                                stackEntryArr[i53] = new StackEntry(ssSubstringPartition, i44, i11 + 1, ssLog(i51));
                            } else {
                                int i54 = i12 + 1;
                                stackEntryArr[i12] = new StackEntry(i14, i43, i11, i19);
                                i12 = i54 + 1;
                                stackEntryArr[i54] = new StackEntry(i44, i10, i11, i19);
                                i11++;
                                ssLog = ssLog(i51);
                                bzip2DivSufSort = this;
                            }
                            bzip2DivSufSort = this;
                            i14 = i44;
                            ssLog = i19;
                        }
                        i10 = i44;
                        i14 = ssSubstringPartition;
                    } else {
                        i8 = i13;
                        int i55 = i19 + 1;
                        if ((bArr[(iArr[iArr[i14] + i] + i11) - 1] & UByte.MAX_VALUE) < i26) {
                            bzip2DivSufSort = this;
                            i14 = bzip2DivSufSort.ssSubstringPartition(i, i14, i10, i11);
                            ssLog = ssLog(i10 - i14);
                        } else {
                            bzip2DivSufSort = this;
                            ssLog = i55;
                        }
                        i11++;
                    }
                    i13 = i8;
                }
            }
        }
    }

    private static void ssBlockSwap(int[] iArr, int i, int[] iArr2, int i2, int i3) {
        while (i3 > 0) {
            swapElements(iArr, i, iArr2, i2);
            i3--;
            i++;
            i2++;
        }
    }

    private void ssMergeForward(int i, int[] iArr, int i2, int i3, int i4, int i5, int i6) {
        int i7;
        int[] iArr2 = this.SA;
        int i8 = i4 - i3;
        int i9 = (i2 + i8) - 1;
        ssBlockSwap(iArr, i2, iArr2, i3, i8);
        int i10 = iArr2[i3];
        while (true) {
            int ssCompare = ssCompare(iArr[i2] + i, iArr2[i4] + i, i6);
            if (ssCompare < 0) {
                while (true) {
                    i7 = i3 + 1;
                    iArr2[i3] = iArr[i2];
                    if (i9 <= i2) {
                        iArr[i2] = i10;
                        return;
                    }
                    int i11 = i2 + 1;
                    iArr[i2] = iArr2[i7];
                    if (iArr[i11] >= 0) {
                        i2 = i11;
                        break;
                    } else {
                        i2 = i11;
                        i3 = i7;
                    }
                }
            } else if (ssCompare > 0) {
                while (true) {
                    i7 = i3 + 1;
                    iArr2[i3] = iArr2[i4];
                    int i12 = i4 + 1;
                    iArr2[i4] = iArr2[i7];
                    if (i5 <= i12) {
                        while (i2 < i9) {
                            int i13 = i7 + 1;
                            iArr2[i7] = iArr[i2];
                            iArr[i2] = iArr2[i13];
                            i7 = i13;
                            i2++;
                        }
                        iArr2[i7] = iArr[i2];
                        iArr[i2] = i10;
                        return;
                    }
                    if (iArr2[i12] >= 0) {
                        i4 = i12;
                        break;
                    } else {
                        i4 = i12;
                        i3 = i7;
                    }
                }
            } else {
                iArr2[i4] = ~iArr2[i4];
                while (true) {
                    int i14 = i3 + 1;
                    iArr2[i3] = iArr[i2];
                    if (i9 <= i2) {
                        iArr[i2] = i10;
                        return;
                    }
                    int i15 = i2 + 1;
                    iArr[i2] = iArr2[i14];
                    if (iArr[i15] >= 0) {
                        while (true) {
                            int i16 = i14 + 1;
                            iArr2[i14] = iArr2[i4];
                            int i17 = i4 + 1;
                            iArr2[i4] = iArr2[i16];
                            if (i5 <= i17) {
                                while (i15 < i9) {
                                    int i18 = i16 + 1;
                                    iArr2[i16] = iArr[i15];
                                    iArr[i15] = iArr2[i18];
                                    i15++;
                                    i16 = i18;
                                }
                                iArr2[i16] = iArr[i15];
                                iArr[i15] = i10;
                                return;
                            }
                            if (iArr2[i17] >= 0) {
                                i4 = i17;
                                i3 = i16;
                                i2 = i15;
                                break;
                            }
                            i4 = i17;
                            i14 = i16;
                        }
                    } else {
                        i2 = i15;
                        i3 = i14;
                    }
                }
            }
            i3 = i7;
        }
    }

    private void ssMergeBackward(int i, int[] iArr, int i2, int i3, int i4, int i5, int i6) {
        int i7;
        int i8;
        int i9;
        int i10;
        int i11;
        int i12;
        int i13;
        int i14;
        int i15;
        int i16;
        int[] iArr2 = this.SA;
        int i17 = i5 - i4;
        ssBlockSwap(iArr, i2, iArr2, i4, i17);
        int i18 = (i2 + i17) - 1;
        int i19 = iArr[i18];
        if (i19 < 0) {
            i7 = i + (~i19);
            i8 = 1;
        } else {
            i7 = i + i19;
            i8 = 0;
        }
        int i20 = i4 - 1;
        int i21 = iArr2[i20];
        if (i21 < 0) {
            i8 |= 2;
            i21 = ~i21;
        }
        int i22 = i + i21;
        int i23 = i5 - 1;
        int i24 = iArr2[i23];
        while (true) {
            int ssCompare = ssCompare(i7, i22, i6);
            if (ssCompare > 0) {
                if ((i8 & 1) != 0) {
                    while (true) {
                        i9 = i23 - 1;
                        iArr2[i23] = iArr[i18];
                        i10 = i18 - 1;
                        iArr[i18] = iArr2[i9];
                        if (iArr[i10] >= 0) {
                            break;
                        }
                        i18 = i10;
                        i23 = i9;
                    }
                    i8 ^= 1;
                    i18 = i10;
                    i23 = i9;
                }
                int i25 = i23 - 1;
                iArr2[i23] = iArr[i18];
                if (i18 <= i2) {
                    iArr[i18] = i24;
                    return;
                }
                int i26 = i18 - 1;
                iArr[i18] = iArr2[i25];
                int i27 = iArr[i26];
                if (i27 < 0) {
                    i8 |= 1;
                    i27 = ~i27;
                }
                int i28 = i + i27;
                i18 = i26;
                i23 = i25;
                i7 = i28;
            } else if (ssCompare < 0) {
                if ((i8 & 2) != 0) {
                    while (true) {
                        i11 = i23 - 1;
                        iArr2[i23] = iArr2[i20];
                        i12 = i20 - 1;
                        iArr2[i20] = iArr2[i11];
                        if (iArr2[i12] >= 0) {
                            break;
                        }
                        i20 = i12;
                        i23 = i11;
                    }
                    i8 ^= 2;
                    i20 = i12;
                    i23 = i11;
                }
                int i29 = i23 - 1;
                iArr2[i23] = iArr2[i20];
                int i30 = i20 - 1;
                iArr2[i20] = iArr2[i29];
                if (i30 < i3) {
                    while (i2 < i18) {
                        int i31 = i29 - 1;
                        iArr2[i29] = iArr[i18];
                        iArr[i18] = iArr2[i31];
                        i29 = i31;
                        i18--;
                    }
                    iArr2[i29] = iArr[i18];
                    iArr[i18] = i24;
                    return;
                }
                int i32 = iArr2[i30];
                if (i32 < 0) {
                    i8 |= 2;
                    i32 = ~i32;
                }
                i22 = i + i32;
                i20 = i30;
                i23 = i29;
            } else {
                if ((i8 & 1) != 0) {
                    while (true) {
                        i15 = i23 - 1;
                        iArr2[i23] = iArr[i18];
                        i16 = i18 - 1;
                        iArr[i18] = iArr2[i15];
                        if (iArr[i16] >= 0) {
                            break;
                        }
                        i18 = i16;
                        i23 = i15;
                    }
                    i8 ^= 1;
                    i18 = i16;
                    i23 = i15;
                }
                int i33 = i23 - 1;
                iArr2[i23] = ~iArr[i18];
                if (i18 <= i2) {
                    iArr[i18] = i24;
                    return;
                }
                int i34 = i18 - 1;
                iArr[i18] = iArr2[i33];
                if ((i8 & 2) != 0) {
                    while (true) {
                        i13 = i33 - 1;
                        iArr2[i33] = iArr2[i20];
                        i14 = i20 - 1;
                        iArr2[i20] = iArr2[i13];
                        if (iArr2[i14] >= 0) {
                            break;
                        }
                        i20 = i14;
                        i33 = i13;
                    }
                    i8 ^= 2;
                    i20 = i14;
                    i33 = i13;
                }
                int i35 = i33 - 1;
                iArr2[i33] = iArr2[i20];
                int i36 = i20 - 1;
                iArr2[i20] = iArr2[i35];
                if (i36 < i3) {
                    while (i2 < i34) {
                        int i37 = i35 - 1;
                        iArr2[i35] = iArr[i34];
                        iArr[i34] = iArr2[i37];
                        i35 = i37;
                        i34--;
                    }
                    iArr2[i35] = iArr[i34];
                    iArr[i34] = i24;
                    return;
                }
                int i38 = iArr[i34];
                if (i38 < 0) {
                    i8 |= 1;
                    i38 = ~i38;
                }
                int i39 = i + i38;
                int i40 = iArr2[i36];
                if (i40 < 0) {
                    i8 |= 2;
                    i40 = ~i40;
                }
                i22 = i + i40;
                i7 = i39;
                i20 = i36;
                i18 = i34;
                i23 = i35;
            }
        }
    }

    private void ssMergeCheckEqual(int i, int i2, int i3) {
        int[] iArr = this.SA;
        if (iArr[i3] < 0 || ssCompare(getIDX(iArr[i3 - 1]) + i, i + iArr[i3], i2) != 0) {
            return;
        }
        iArr[i3] = ~iArr[i3];
    }

    private void ssMerge(int i, int i2, int i3, int i4, int[] iArr, int i5, int i6, int i7) {
        int i8;
        int i9;
        int i10;
        int i11;
        int i12;
        int[] iArr2 = this.SA;
        StackEntry[] stackEntryArr = new StackEntry[64];
        int i13 = i2;
        int i14 = i3;
        int i15 = i4;
        int i16 = 0;
        int i17 = 0;
        while (true) {
            int i18 = i15 - i14;
            if (i18 <= i6) {
                if (i13 >= i14 || i14 >= i15) {
                    i8 = i15;
                } else {
                    i8 = i15;
                    ssMergeBackward(i, iArr, i5, i13, i14, i15, i7);
                }
                if ((i16 & 1) != 0) {
                    ssMergeCheckEqual(i, i7, i13);
                }
                if ((i16 & 2) != 0) {
                    ssMergeCheckEqual(i, i7, i8);
                }
                if (i17 == 0) {
                    return;
                }
                i17--;
                StackEntry stackEntry = stackEntryArr[i17];
                i13 = stackEntry.a;
                i14 = stackEntry.b;
                i15 = stackEntry.c;
                i9 = stackEntry.d;
            } else {
                int i19 = i15;
                int i20 = i14 - i13;
                if (i20 <= i6) {
                    if (i13 < i14) {
                        ssMergeForward(i, iArr, i5, i13, i14, i19, i7);
                    }
                    if ((i16 & 1) != 0) {
                        ssMergeCheckEqual(i, i7, i13);
                    }
                    if ((i16 & 2) != 0) {
                        ssMergeCheckEqual(i, i7, i19);
                    }
                    if (i17 == 0) {
                        return;
                    }
                    i17--;
                    StackEntry stackEntry2 = stackEntryArr[i17];
                    i13 = stackEntry2.a;
                    i14 = stackEntry2.b;
                    i15 = stackEntry2.c;
                    i9 = stackEntry2.d;
                } else {
                    int min = Math.min(i20, i18);
                    int i21 = min >> 1;
                    int i22 = 0;
                    while (min > 0) {
                        if (ssCompare(getIDX(iArr2[i14 + i22 + i21]) + i, getIDX(iArr2[((i14 - i22) - i21) - 1]) + i, i7) < 0) {
                            i22 += i21 + 1;
                            i21 -= (min & 1) ^ 1;
                        }
                        min = i21;
                        i21 = min >> 1;
                    }
                    if (i22 > 0) {
                        int i23 = i14 - i22;
                        ssBlockSwap(iArr2, i23, iArr2, i14, i22);
                        int i24 = i14 + i22;
                        if (i24 < i19) {
                            if (iArr2[i24] < 0) {
                                i12 = i14;
                                while (iArr2[i12 - 1] < 0) {
                                    i12--;
                                }
                                iArr2[i24] = ~iArr2[i24];
                            } else {
                                i12 = i14;
                            }
                            i10 = i14;
                            while (iArr2[i10] < 0) {
                                i10++;
                            }
                            i15 = i12;
                            i11 = 1;
                        } else {
                            i10 = i14;
                            i15 = i10;
                            i11 = 0;
                        }
                        if (i15 - i13 <= i19 - i10) {
                            stackEntryArr[i17] = new StackEntry(i10, i24, i19, (i11 & 1) | (i16 & 2));
                            i16 &= 1;
                            i14 = i23;
                            i17++;
                        } else {
                            if (i15 == i14 && i14 == i10) {
                                i11 <<= 1;
                            }
                            stackEntryArr[i17] = new StackEntry(i13, i23, i15, (i16 & 1) | (i11 & 2));
                            i16 = (i16 & 2) | (i11 & 1);
                            i14 = i24;
                            i17++;
                            i13 = i10;
                            i15 = i19;
                        }
                    } else {
                        if ((i16 & 1) != 0) {
                            ssMergeCheckEqual(i, i7, i13);
                        }
                        ssMergeCheckEqual(i, i7, i14);
                        if ((i16 & 2) != 0) {
                            ssMergeCheckEqual(i, i7, i19);
                        }
                        if (i17 == 0) {
                            return;
                        }
                        i17--;
                        StackEntry stackEntry3 = stackEntryArr[i17];
                        i13 = stackEntry3.a;
                        i14 = stackEntry3.b;
                        i15 = stackEntry3.c;
                        i9 = stackEntry3.d;
                    }
                }
            }
            i16 = i9;
        }
    }

    private void subStringSort(int i, int i2, int i3, int[] iArr, int i4, int i5, int i6, boolean z, int i7) {
        int i8;
        int i9;
        int[] iArr2;
        int[] iArr3 = this.SA;
        int i10 = z ? i2 + 1 : i2;
        int i11 = i10;
        int i12 = 0;
        while (true) {
            int i13 = i11 + 1024;
            if (i13 >= i3) {
                break;
            }
            ssMultiKeyIntroSort(i, i11, i13, i6);
            int i14 = i3 - i13;
            if (i14 <= i5) {
                iArr2 = iArr;
                i9 = i4;
                i8 = i5;
            } else {
                i8 = i14;
                i9 = i13;
                iArr2 = iArr3;
            }
            int i15 = i11;
            int i16 = i12;
            int i17 = 1024;
            while ((i16 & 1) != 0) {
                int i18 = i15 - i17;
                ssMerge(i, i18, i15, i15 + i17, iArr2, i9, i8, i6);
                i17 <<= 1;
                i16 >>>= 1;
                i15 = i18;
                i13 = i13;
            }
            i12++;
            i11 = i13;
        }
        ssMultiKeyIntroSort(i, i11, i3, i6);
        int i19 = i11;
        int i20 = 1024;
        for (int i21 = i12; i21 != 0; i21 >>= 1) {
            if ((i21 & 1) != 0) {
                int i22 = i19 - i20;
                ssMerge(i, i22, i19, i3, iArr, i4, i5, i6);
                i19 = i22;
            }
            i20 <<= 1;
        }
        if (z) {
            int i23 = iArr3[i10 - 1];
            int i24 = 1;
            while (i10 < i3) {
                int i25 = iArr3[i10];
                if (i25 >= 0 && (i24 = ssCompareLast(i, i + i23, i + i25, i6, i7)) <= 0) {
                    break;
                }
                iArr3[i10 - 1] = iArr3[i10];
                i10++;
            }
            if (i24 == 0) {
                iArr3[i10] = ~iArr3[i10];
            }
            iArr3[i10 - 1] = i23;
        }
    }

    private int trGetC(int i, int i2, int i3, int i4) {
        int i5 = i2 + i4;
        return i5 < i3 ? this.SA[i5] : this.SA[i + (((i2 - i) + i4) % (i3 - i))];
    }

    private void trFixdown(int i, int i2, int i3, int i4, int i5, int i6) {
        int[] iArr = this.SA;
        int i7 = iArr[i4 + i5];
        int trGetC = trGetC(i, i2, i3, i7);
        while (true) {
            int i8 = (i5 * 2) + 1;
            if (i8 >= i6) {
                break;
            }
            int i9 = i8 + 1;
            int trGetC2 = trGetC(i, i2, i3, iArr[i4 + i8]);
            int trGetC3 = trGetC(i, i2, i3, iArr[i4 + i9]);
            if (trGetC2 < trGetC3) {
                i8 = i9;
                trGetC2 = trGetC3;
            }
            if (trGetC2 <= trGetC) {
                break;
            }
            iArr[i5 + i4] = iArr[i4 + i8];
            i5 = i8;
        }
        iArr[i4 + i5] = i7;
    }

    private void trHeapSort(int i, int i2, int i3, int i4, int i5) {
        int i6;
        int[] iArr = this.SA;
        int i7 = i5 % 2;
        if (i7 == 0) {
            int i8 = i5 - 1;
            int i9 = (i8 / 2) + i4;
            int i10 = i4 + i8;
            if (trGetC(i, i2, i3, iArr[i9]) < trGetC(i, i2, i3, iArr[i10])) {
                swapElements(iArr, i10, iArr, i9);
            }
            i6 = i8;
        } else {
            i6 = i5;
        }
        for (int i11 = (i6 / 2) - 1; i11 >= 0; i11--) {
            trFixdown(i, i2, i3, i4, i11, i6);
        }
        if (i7 == 0) {
            swapElements(iArr, i4, iArr, i4 + i6);
            trFixdown(i, i2, i3, i4, 0, i6);
        }
        for (int i12 = i6 - 1; i12 > 0; i12--) {
            int i13 = iArr[i4];
            int i14 = i4 + i12;
            iArr[i4] = iArr[i14];
            trFixdown(i, i2, i3, i4, 0, i12);
            iArr[i14] = i13;
        }
    }

    private void trInsertionSort(int i, int i2, int i3, int i4, int i5) {
        int trGetC;
        int[] iArr = this.SA;
        for (int i6 = i4 + 1; i6 < i5; i6++) {
            int i7 = iArr[i6];
            int i8 = i6 - 1;
            do {
                trGetC = trGetC(i, i2, i3, i7) - trGetC(i, i2, i3, iArr[i8]);
                if (trGetC >= 0) {
                    break;
                }
                do {
                    iArr[i8 + 1] = iArr[i8];
                    i8--;
                    if (i4 > i8) {
                        break;
                    }
                } while (iArr[i8] < 0);
            } while (i8 >= i4);
            if (trGetC == 0) {
                iArr[i8] = ~iArr[i8];
            }
            iArr[i8 + 1] = i7;
        }
    }

    private static int trLog(int i) {
        return ((-65536) & i) != 0 ? ((-16777216) & i) != 0 ? LOG_2_TABLE[(i >> 24) & 255] + 24 : LOG_2_TABLE[(i >> 16) & 271] : (65280 & i) != 0 ? LOG_2_TABLE[(i >> 8) & 255] + 8 : LOG_2_TABLE[i & 255];
    }

    private int trMedian3(int i, int i2, int i3, int i4, int i5, int i6) {
        int[] iArr = this.SA;
        int trGetC = trGetC(i, i2, i3, iArr[i4]);
        int trGetC2 = trGetC(i, i2, i3, iArr[i5]);
        int trGetC3 = trGetC(i, i2, i3, iArr[i6]);
        if (trGetC <= trGetC2) {
            i5 = i4;
            i4 = i5;
            trGetC2 = trGetC;
            trGetC = trGetC2;
        }
        return trGetC > trGetC3 ? trGetC2 > trGetC3 ? i5 : i6 : i4;
    }

    private int trMedian5(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {
        int[] iArr = this.SA;
        int trGetC = trGetC(i, i2, i3, iArr[i4]);
        int trGetC2 = trGetC(i, i2, i3, iArr[i5]);
        int trGetC3 = trGetC(i, i2, i3, iArr[i6]);
        int trGetC4 = trGetC(i, i2, i3, iArr[i7]);
        int trGetC5 = trGetC(i, i2, i3, iArr[i8]);
        if (trGetC2 > trGetC3) {
            i6 = i5;
            i5 = i6;
            trGetC3 = trGetC2;
            trGetC2 = trGetC3;
        }
        if (trGetC4 > trGetC5) {
            trGetC4 = trGetC5;
            trGetC5 = trGetC4;
        } else {
            i8 = i7;
            i7 = i8;
        }
        if (trGetC2 > trGetC4) {
            int i9 = trGetC3;
            trGetC3 = trGetC5;
            trGetC5 = i9;
            int i10 = i7;
            i7 = i6;
            i6 = i10;
        } else {
            i5 = i8;
            trGetC2 = trGetC4;
        }
        if (trGetC > trGetC3) {
            int i11 = i6;
            i6 = i4;
            i4 = i11;
            int i12 = trGetC3;
            trGetC3 = trGetC;
            trGetC = i12;
        }
        if (trGetC > trGetC2) {
            i5 = i4;
            trGetC2 = trGetC;
        } else {
            i7 = i6;
            trGetC5 = trGetC3;
        }
        return trGetC5 > trGetC2 ? i5 : i7;
    }

    private int trPivot(int i, int i2, int i3, int i4, int i5) {
        int i6 = i5 - i4;
        int i7 = i4 + (i6 / 2);
        if (i6 <= 512) {
            if (i6 <= 32) {
                return trMedian3(i, i2, i3, i4, i7, i5 - 1);
            }
            int i8 = i6 >> 2;
            int i9 = i5 - 1;
            return trMedian5(i, i2, i3, i4, i4 + i8, i7, i9 - i8, i9);
        }
        int i10 = i6 >> 3;
        int i11 = i10 << 1;
        int i12 = i5 - 1;
        return trMedian3(i, i2, i3, trMedian3(i, i2, i3, i4, i4 + i10, i4 + i11), trMedian3(i, i2, i3, i7 - i10, i7, i7 + i10), trMedian3(i, i2, i3, i12 - i11, i12 - i10, i12));
    }

    private void lsUpdateGroup(int i, int i2, int i3) {
        int[] iArr = this.SA;
        while (i2 < i3) {
            if (iArr[i2] >= 0) {
                int i4 = i2;
                do {
                    iArr[iArr[i4] + i] = i4;
                    i4++;
                    if (i4 >= i3) {
                        break;
                    }
                } while (iArr[i4] >= 0);
                iArr[i2] = i2 - i4;
                if (i3 <= i4) {
                    return;
                } else {
                    i2 = i4;
                }
            }
            int i5 = i2;
            do {
                iArr[i5] = ~iArr[i5];
                i5++;
            } while (iArr[i5] < 0);
            do {
                iArr[iArr[i2] + i] = i5;
                i2++;
            } while (i2 <= i5);
            i2 = i5 + 1;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:51:0x0104  */
    /* JADX WARN: Removed duplicated region for block: B:79:0x01be A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:88:0x0134 A[SYNTHETIC] */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:68:0x0128 -> B:54:0x00fc). Please report as a decompilation issue!!! */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void lsIntroSort(int i, int i2, int i3, int i4, int i5) {
        int i6;
        int i7;
        int i8;
        int i9;
        int i10;
        int i11;
        int[] iArr = this.SA;
        StackEntry[] stackEntryArr = new StackEntry[64];
        int trLog = trLog(i5 - i4);
        int i12 = i4;
        int i13 = i5;
        int i14 = 0;
        int i15 = 0;
        while (true) {
            int i16 = i13 - i12;
            if (i16 <= 8) {
                if (1 < i16) {
                    trInsertionSort(i, i2, i3, i12, i13);
                    lsUpdateGroup(i, i12, i13);
                } else if (i16 == 1) {
                    iArr[i12] = -1;
                }
                if (i14 == 0) {
                    return;
                }
                i14--;
                StackEntry stackEntry = stackEntryArr[i14];
                i12 = stackEntry.a;
                i13 = stackEntry.b;
                trLog = stackEntry.c;
            } else {
                int i17 = trLog - 1;
                if (trLog == 0) {
                    trHeapSort(i, i2, i3, i12, i16);
                    int i18 = i13 - 1;
                    while (i12 < i18) {
                        int trGetC = trGetC(i, i2, i3, iArr[i18]);
                        i18--;
                        while (i12 <= i18 && trGetC(i, i2, i3, iArr[i18]) == trGetC) {
                            iArr[i18] = ~iArr[i18];
                            i18--;
                        }
                        i15 = trGetC;
                    }
                    lsUpdateGroup(i, i12, i13);
                    if (i14 == 0) {
                        return;
                    }
                    i14--;
                    StackEntry stackEntry2 = stackEntryArr[i14];
                    i12 = stackEntry2.a;
                    i13 = stackEntry2.b;
                    trLog = stackEntry2.c;
                } else {
                    swapElements(iArr, i12, iArr, trPivot(i, i2, i3, i12, i13));
                    int trGetC2 = trGetC(i, i2, i3, iArr[i12]);
                    int i19 = i12 + 1;
                    while (true) {
                        if (i19 >= i13) {
                            i6 = i15;
                            break;
                        }
                        i6 = trGetC(i, i2, i3, iArr[i19]);
                        if (i6 != trGetC2) {
                            break;
                        }
                        i19++;
                        i15 = i6;
                    }
                    if (i19 < i13 && i6 < trGetC2) {
                        i7 = i6;
                        i8 = i19;
                        while (true) {
                            i19++;
                            if (i19 >= i13 || (i7 = trGetC(i, i2, i3, iArr[i19])) > trGetC2) {
                                break;
                            } else if (i7 == trGetC2) {
                                swapElements(iArr, i19, iArr, i8);
                                i8++;
                            }
                        }
                    } else {
                        i7 = i6;
                        i8 = i19;
                    }
                    int i20 = i13 - 1;
                    while (i19 < i20) {
                        i7 = trGetC(i, i2, i3, iArr[i20]);
                        if (i7 != trGetC2) {
                            break;
                        } else {
                            i20--;
                        }
                    }
                    if (i19 >= i20 || i7 <= trGetC2) {
                        i15 = i7;
                        i9 = i20;
                        while (i19 < i20) {
                            swapElements(iArr, i19, iArr, i20);
                            while (true) {
                                i19++;
                                if (i19 >= i20) {
                                    break;
                                }
                                int trGetC3 = trGetC(i, i2, i3, iArr[i19]);
                                if (trGetC3 > trGetC2) {
                                    i15 = trGetC3;
                                    break;
                                }
                                if (trGetC3 == trGetC2) {
                                    swapElements(iArr, i19, iArr, i8);
                                    i8++;
                                }
                                i15 = trGetC3;
                            }
                            while (true) {
                                i20--;
                                if (i19 >= i20) {
                                    break;
                                }
                                i7 = trGetC(i, i2, i3, iArr[i20]);
                                if (i7 < trGetC2) {
                                    break;
                                }
                                if (i7 == trGetC2) {
                                    swapElements(iArr, i20, iArr, i9);
                                    i9--;
                                    i15 = i7;
                                } else {
                                    i15 = i7;
                                }
                            }
                            i15 = i7;
                            while (i19 < i20) {
                            }
                        }
                        if (i8 > i9) {
                            int i21 = i19 - 1;
                            int i22 = i8 - i12;
                            int i23 = i19 - i8;
                            if (i22 > i23) {
                                i22 = i23;
                            }
                            int i24 = i19 - i22;
                            int i25 = i12;
                            while (i22 > 0) {
                                swapElements(iArr, i25, iArr, i24);
                                i22--;
                                i25++;
                                i24++;
                            }
                            int i26 = i9 - i21;
                            int i27 = (i13 - i9) - 1;
                            if (i26 <= i27) {
                                i27 = i26;
                            }
                            int i28 = i13 - i27;
                            while (i27 > 0) {
                                swapElements(iArr, i19, iArr, i28);
                                i27--;
                                i19++;
                                i28++;
                            }
                            int i29 = i12 + i23;
                            int i30 = i13 - i26;
                            int i31 = i29 - 1;
                            for (int i32 = i12; i32 < i29; i32++) {
                                iArr[iArr[i32] + i] = i31;
                            }
                            if (i30 < i13) {
                                int i33 = i30 - 1;
                                for (int i34 = i29; i34 < i30; i34++) {
                                    iArr[iArr[i34] + i] = i33;
                                }
                            }
                            if (i30 - i29 == 1) {
                                iArr[i29] = -1;
                            }
                            if (i29 - i12 > i13 - i30) {
                                i10 = i17;
                                if (i30 < i13) {
                                    i11 = i14 + 1;
                                    stackEntryArr[i14] = new StackEntry(i12, i29, i10, 0);
                                    i12 = i30;
                                    i14 = i11;
                                    trLog = i10;
                                } else {
                                    i13 = i29;
                                    trLog = i10;
                                }
                            } else if (i12 < i29) {
                                i11 = i14 + 1;
                                i10 = i17;
                                stackEntryArr[i14] = new StackEntry(i30, i13, i10, 0);
                                i13 = i29;
                                i14 = i11;
                                trLog = i10;
                            } else {
                                i10 = i17;
                                i12 = i30;
                                trLog = i10;
                            }
                        } else {
                            if (i14 == 0) {
                                return;
                            }
                            i14--;
                            StackEntry stackEntry3 = stackEntryArr[i14];
                            i12 = stackEntry3.a;
                            i13 = stackEntry3.b;
                            trLog = stackEntry3.c;
                        }
                    } else {
                        i9 = i20;
                        while (true) {
                            i20--;
                            if (i19 >= i20 || (i7 = trGetC(i, i2, i3, iArr[i20])) < trGetC2) {
                                break;
                            } else if (i7 == trGetC2) {
                                swapElements(iArr, i20, iArr, i9);
                                i9--;
                            }
                        }
                        i15 = i7;
                        while (i19 < i20) {
                        }
                        if (i8 > i9) {
                        }
                    }
                }
            }
        }
    }

    private void lsSort(int i, int i2, int i3) {
        int i4;
        int[] iArr = this.SA;
        int i5 = i3 + i;
        while (true) {
            int i6 = 0;
            if ((-i2) >= iArr[0]) {
                return;
            }
            int i7 = 0;
            int i8 = 0;
            do {
                int i9 = iArr[i8];
                if (i9 < 0) {
                    i8 -= i9;
                    i7 += i9;
                } else {
                    if (i7 != 0) {
                        iArr[i8 + i7] = i7;
                        i4 = 0;
                    } else {
                        i4 = i7;
                    }
                    int i10 = iArr[i9 + i] + 1;
                    lsIntroSort(i, i5, i + i2, i8, i10);
                    i7 = i4;
                    i8 = i10;
                }
            } while (i8 < i2);
            if (i7 != 0) {
                iArr[i8 + i7] = i7;
            }
            int i11 = i5 - i;
            if (i2 < i11) {
                do {
                    int i12 = iArr[i6];
                    if (i12 < 0) {
                        i6 -= i12;
                    } else {
                        int i13 = iArr[i12 + i] + 1;
                        while (i6 < i13) {
                            iArr[iArr[i6] + i] = i6;
                            i6++;
                        }
                        i6 = i13;
                    }
                } while (i6 < i2);
                return;
            }
            i5 += i11;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes2.dex */
    public static class PartitionResult {
        final int first;
        final int last;

        PartitionResult(int i, int i2) {
            this.first = i;
            this.last = i2;
        }
    }

    private PartitionResult trPartition(int i, int i2, int i3, int i4, int i5, int i6) {
        int i7;
        int i8;
        int trGetC;
        int trGetC2;
        int trGetC3;
        int[] iArr = this.SA;
        int i9 = 0;
        int i10 = i4;
        while (i10 < i5) {
            i9 = trGetC(i, i2, i3, iArr[i10]);
            if (i9 != i6) {
                break;
            }
            i10++;
        }
        if (i10 < i5 && i9 < i6) {
            i7 = i10;
            while (true) {
                i10++;
                if (i10 >= i5 || (i9 = trGetC(i, i2, i3, iArr[i10])) > i6) {
                    break;
                }
                if (i9 == i6) {
                    swapElements(iArr, i10, iArr, i7);
                    i7++;
                }
            }
        } else {
            i7 = i10;
        }
        int i11 = i5 - 1;
        while (i10 < i11) {
            i9 = trGetC(i, i2, i3, iArr[i11]);
            if (i9 != i6) {
                break;
            }
            i11--;
        }
        if (i10 < i11 && i9 > i6) {
            i8 = i11;
            while (true) {
                i11--;
                if (i10 >= i11 || (trGetC3 = trGetC(i, i2, i3, iArr[i11])) < i6) {
                    break;
                }
                if (trGetC3 == i6) {
                    swapElements(iArr, i11, iArr, i8);
                    i8--;
                }
            }
        } else {
            i8 = i11;
        }
        while (i10 < i11) {
            swapElements(iArr, i10, iArr, i11);
            while (true) {
                i10++;
                if (i10 >= i11 || (trGetC2 = trGetC(i, i2, i3, iArr[i10])) > i6) {
                    break;
                }
                if (trGetC2 == i6) {
                    swapElements(iArr, i10, iArr, i7);
                    i7++;
                }
            }
            while (true) {
                i11--;
                if (i10 < i11 && (trGetC = trGetC(i, i2, i3, iArr[i11])) >= i6) {
                    if (trGetC == i6) {
                        swapElements(iArr, i11, iArr, i8);
                        i8--;
                    }
                }
            }
        }
        if (i7 <= i8) {
            int i12 = i10 - 1;
            int i13 = i7 - i4;
            int i14 = i10 - i7;
            if (i13 > i14) {
                i13 = i14;
            }
            int i15 = i10 - i13;
            int i16 = i4;
            while (i13 > 0) {
                swapElements(iArr, i16, iArr, i15);
                i13--;
                i16++;
                i15++;
            }
            int i17 = i8 - i12;
            int i18 = (i5 - i8) - 1;
            if (i17 <= i18) {
                i18 = i17;
            }
            int i19 = i5 - i18;
            while (i18 > 0) {
                swapElements(iArr, i10, iArr, i19);
                i18--;
                i10++;
                i19++;
            }
            i4 += i14;
            i5 -= i17;
        }
        return new PartitionResult(i4, i5);
    }

    private void trCopy(int i, int i2, int i3, int i4, int i5, int i6, int i7) {
        int[] iArr = this.SA;
        int i8 = i5 - 1;
        int i9 = i4 - 1;
        while (i3 <= i9) {
            int i10 = iArr[i3] - i7;
            if (i10 < 0) {
                i10 += i2 - i;
            }
            int i11 = i + i10;
            if (iArr[i11] == i8) {
                i9++;
                iArr[i9] = i10;
                iArr[i11] = i9;
            }
            i3++;
        }
        int i12 = i6 - 1;
        int i13 = i9 + 1;
        while (i13 < i5) {
            int i14 = iArr[i12] - i7;
            if (i14 < 0) {
                i14 += i2 - i;
            }
            int i15 = i + i14;
            if (iArr[i15] == i8) {
                i5--;
                iArr[i5] = i14;
                iArr[i15] = i5;
            }
            i12--;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:255:0x0152, code lost:
    
        if (r13[r10] >= 0) goto L57;
     */
    /* JADX WARN: Code restructure failed: missing block: B:256:0x0154, code lost:
    
        r13[r13[r10] + r9] = r10;
        r10 = r10 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:257:0x015a, code lost:
    
        if (r10 >= r6) goto L345;
     */
    /* JADX WARN: Code restructure failed: missing block: B:259:0x015e, code lost:
    
        if (r13[r10] >= 0) goto L347;
     */
    /* JADX WARN: Code restructure failed: missing block: B:263:0x0160, code lost:
    
        if (r10 >= r6) goto L276;
     */
    /* JADX WARN: Code restructure failed: missing block: B:264:0x0162, code lost:
    
        r0 = r10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:265:0x0163, code lost:
    
        r13[r0] = ~r13[r0];
        r0 = r0 + 1;
        r1 = r13[r0];
     */
    /* JADX WARN: Code restructure failed: missing block: B:266:0x016b, code lost:
    
        if (r1 < 0) goto L349;
     */
    /* JADX WARN: Code restructure failed: missing block: B:269:0x0174, code lost:
    
        if (r13[r9 + r1] == r13[r1 + r7]) goto L68;
     */
    /* JADX WARN: Code restructure failed: missing block: B:270:0x0176, code lost:
    
        r1 = trLog((r0 - r10) + 1);
     */
    /* JADX WARN: Code restructure failed: missing block: B:271:0x017f, code lost:
    
        r5 = r0 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:272:0x0181, code lost:
    
        if (r5 >= r6) goto L74;
     */
    /* JADX WARN: Code restructure failed: missing block: B:273:0x0183, code lost:
    
        r0 = r5 - 1;
        r2 = r10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:274:0x0186, code lost:
    
        if (r2 >= r5) goto L350;
     */
    /* JADX WARN: Code restructure failed: missing block: B:275:0x0188, code lost:
    
        r13[r13[r2] + r9] = r0;
        r2 = r2 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:277:0x0190, code lost:
    
        r2 = r6 - r5;
     */
    /* JADX WARN: Code restructure failed: missing block: B:278:0x0194, code lost:
    
        if ((r5 - r10) > r2) goto L77;
     */
    /* JADX WARN: Code restructure failed: missing block: B:279:0x01a7, code lost:
    
        if (1 >= r2) goto L278;
     */
    /* JADX WARN: Code restructure failed: missing block: B:281:0x01a9, code lost:
    
        r4 = r15 + 1;
        r14[r15] = new io.netty.handler.codec.compression.Bzip2DivSufSort.StackEntry(r7 + 1, r10, r5, r1);
        r0 = -3;
        r8 = r24;
        r6 = r5;
        r5 = r6;
     */
    /* JADX WARN: Code restructure failed: missing block: B:284:0x01c0, code lost:
    
        r7 = r7 + 1;
        r8 = r24;
        r0 = r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:286:0x0196, code lost:
    
        r4 = r15 + 1;
        r14[r15] = new io.netty.handler.codec.compression.Bzip2DivSufSort.StackEntry(r7, r5, r6, -3);
        r7 = r7 + 1;
        r8 = r24;
        r0 = r1;
        r6 = r10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:287:0x017e, code lost:
    
        r1 = -1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:290:0x01c6, code lost:
    
        if (r15 != 0) goto L82;
     */
    /* JADX WARN: Code restructure failed: missing block: B:291:0x01c9, code lost:
    
        r4 = r15 - 1;
        r0 = r14[r4];
        r7 = r0.a;
        r6 = r0.b;
        r5 = r0.c;
        r0 = r0.d;
     */
    /* JADX WARN: Code restructure failed: missing block: B:294:0x01c8, code lost:
    
        return;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void trIntroSort(int i, int i2, int i3, int i4, int i5, TRBudget tRBudget, int i6) {
        int i7;
        Bzip2DivSufSort bzip2DivSufSort;
        int i8;
        int i9;
        int i10;
        int i11;
        int trLog;
        int i12;
        int i13;
        int i14;
        int i15;
        int i16;
        int i17;
        int i18;
        int[] iArr;
        int i19;
        Bzip2DivSufSort bzip2DivSufSort2 = this;
        int i20 = i;
        int[] iArr2 = bzip2DivSufSort2.SA;
        StackEntry[] stackEntryArr = new StackEntry[64];
        int trLog2 = trLog(i5 - i4);
        int i21 = i2;
        int i22 = i4;
        int i23 = i5;
        int i24 = 0;
        int i25 = 0;
        while (true) {
            if (trLog2 >= 0) {
                i7 = i24;
                i12 = i22;
                int i26 = i23;
                int i27 = i26 - i12;
                if (i27 > 8) {
                    int i28 = trLog2 - 1;
                    if (trLog2 == 0) {
                        if (!tRBudget.update(i6, i27)) {
                            break;
                        }
                        trHeapSort(i, i21, i3, i12, i27);
                        int i29 = i26 - 1;
                        while (i12 < i29) {
                            int i30 = i12;
                            int trGetC = trGetC(i20, i21, i3, iArr2[i29]);
                            i29--;
                            while (i30 <= i29 && trGetC(i20, i21, i3, iArr2[i29]) == trGetC) {
                                iArr2[i29] = ~iArr2[i29];
                                i29--;
                            }
                            i25 = trGetC;
                            i12 = i30;
                        }
                        i13 = i12;
                        trLog2 = -3;
                        bzip2DivSufSort2 = this;
                        i23 = i26;
                        i24 = i7;
                    } else {
                        bzip2DivSufSort = this;
                        i13 = i12;
                        swapElements(iArr2, i13, iArr2, trPivot(i, i21, i3, i12, i26));
                        int trGetC2 = bzip2DivSufSort.trGetC(i20, i21, i3, iArr2[i13]);
                        int i31 = i13 + 1;
                        while (true) {
                            if (i31 >= i26) {
                                i14 = i25;
                                break;
                            }
                            i14 = bzip2DivSufSort.trGetC(i20, i21, i3, iArr2[i31]);
                            if (i14 != trGetC2) {
                                break;
                            }
                            i31++;
                            i25 = i14;
                        }
                        if (i31 < i26 && i14 < trGetC2) {
                            i15 = i14;
                            int i32 = 1;
                            i16 = i31;
                            while (true) {
                                i31 += i32;
                                if (i31 >= i26 || (i15 = bzip2DivSufSort.trGetC(i20, i21, i3, iArr2[i31])) > trGetC2) {
                                    break;
                                }
                                if (i15 == trGetC2) {
                                    swapElements(iArr2, i31, iArr2, i16);
                                    i16++;
                                }
                                i32 = 1;
                            }
                        } else {
                            i15 = i14;
                            i16 = i31;
                        }
                        int i33 = i26 - 1;
                        while (i31 < i33) {
                            i15 = bzip2DivSufSort.trGetC(i20, i21, i3, iArr2[i33]);
                            if (i15 != trGetC2) {
                                break;
                            } else {
                                i33--;
                            }
                        }
                        if (i31 >= i33 || i15 <= trGetC2) {
                            i17 = i16;
                            i25 = i15;
                            i18 = i33;
                        } else {
                            int i34 = i16;
                            int i35 = i33;
                            while (true) {
                                i33--;
                                if (i31 >= i33 || (i15 = bzip2DivSufSort.trGetC(i20, i21, i3, iArr2[i33])) < trGetC2) {
                                    break;
                                } else if (i15 == trGetC2) {
                                    swapElements(iArr2, i33, iArr2, i35);
                                    i35--;
                                }
                            }
                            i25 = i15;
                            i18 = i35;
                            i17 = i34;
                        }
                        while (i31 < i33) {
                            swapElements(iArr2, i31, iArr2, i33);
                            while (true) {
                                i31++;
                                int i36 = i33;
                                if (i31 >= i33) {
                                    break;
                                }
                                int trGetC3 = bzip2DivSufSort.trGetC(i20, i21, i3, iArr2[i31]);
                                if (trGetC3 > trGetC2) {
                                    i25 = trGetC3;
                                    i33 = i36;
                                    break;
                                } else {
                                    if (trGetC3 == trGetC2) {
                                        swapElements(iArr2, i31, iArr2, i17);
                                        i17++;
                                    }
                                    i25 = trGetC3;
                                    i33 = i36;
                                }
                            }
                            while (true) {
                                i33--;
                                int i37 = i31;
                                if (i31 >= i33) {
                                    break;
                                }
                                int trGetC4 = bzip2DivSufSort.trGetC(i20, i21, i3, iArr2[i33]);
                                if (trGetC4 < trGetC2) {
                                    i25 = trGetC4;
                                    i31 = i37;
                                    break;
                                } else {
                                    if (trGetC4 == trGetC2) {
                                        swapElements(iArr2, i33, iArr2, i18);
                                        i18--;
                                    }
                                    i25 = trGetC4;
                                    i31 = i37;
                                }
                            }
                        }
                        if (i17 <= i18) {
                            int i38 = i31 - 1;
                            int i39 = i17 - i13;
                            int i40 = i31 - i17;
                            if (i39 > i40) {
                                i39 = i40;
                            }
                            int i41 = i31;
                            int i42 = i31 - i39;
                            int i43 = i39;
                            int i44 = i13;
                            while (i43 > 0) {
                                swapElements(iArr2, i44, iArr2, i42);
                                i43--;
                                i44++;
                                i42++;
                            }
                            int i45 = i18 - i38;
                            int i46 = (i26 - i18) - 1;
                            if (i45 <= i46) {
                                i46 = i45;
                            }
                            int i47 = i46;
                            int i48 = i26 - i46;
                            int i49 = i41;
                            while (i47 > 0) {
                                swapElements(iArr2, i49, iArr2, i48);
                                i47--;
                                i49++;
                                i48++;
                            }
                            i23 = i13 + i40;
                            int i50 = i26 - i45;
                            trLog2 = iArr2[iArr2[i23] + i20] != trGetC2 ? trLog(i50 - i23) : -1;
                            int i51 = i23 - 1;
                            for (int i52 = i13; i52 < i23; i52++) {
                                iArr2[iArr2[i52] + i20] = i51;
                            }
                            if (i50 < i26) {
                                int i53 = i50 - 1;
                                for (int i54 = i23; i54 < i50; i54++) {
                                    iArr2[iArr2[i54] + i20] = i53;
                                }
                            }
                            int i55 = i23 - i13;
                            int i56 = i26 - i50;
                            if (i55 <= i56) {
                                int i57 = i50 - i23;
                                if (i56 <= i57) {
                                    iArr = iArr2;
                                    if (1 < i55) {
                                        int i58 = i7 + 1;
                                        stackEntryArr[i7] = new StackEntry(i21 + 1, i23, i50, trLog2);
                                        i19 = i28;
                                        stackEntryArr[i58] = new StackEntry(i21, i50, i26, i19);
                                        i24 = i58 + 1;
                                    } else {
                                        i19 = i28;
                                        if (1 < i56) {
                                            i24 = i7 + 1;
                                            stackEntryArr[i7] = new StackEntry(i21 + 1, i23, i50, trLog2);
                                            i23 = i26;
                                            bzip2DivSufSort2 = bzip2DivSufSort;
                                            trLog2 = i19;
                                            iArr2 = iArr;
                                            i22 = i50;
                                        } else if (1 < i57) {
                                            i21++;
                                            i22 = i23;
                                            bzip2DivSufSort2 = bzip2DivSufSort;
                                            i24 = i7;
                                            iArr2 = iArr;
                                            i23 = i50;
                                        } else {
                                            if (i7 == 0) {
                                                return;
                                            }
                                            i24 = i7 - 1;
                                            StackEntry stackEntry = stackEntryArr[i24];
                                            i21 = stackEntry.a;
                                            i22 = stackEntry.b;
                                            i23 = stackEntry.c;
                                            trLog2 = stackEntry.d;
                                            bzip2DivSufSort2 = bzip2DivSufSort;
                                            iArr2 = iArr;
                                        }
                                    }
                                } else {
                                    iArr = iArr2;
                                    i19 = i28;
                                    if (i55 <= i57) {
                                        if (1 < i55) {
                                            int i59 = i7 + 1;
                                            stackEntryArr[i7] = new StackEntry(i21, i50, i26, i19);
                                            stackEntryArr[i59] = new StackEntry(i21 + 1, i23, i50, trLog2);
                                            i22 = i13;
                                            i24 = i59 + 1;
                                            bzip2DivSufSort2 = bzip2DivSufSort;
                                            trLog2 = i19;
                                            iArr2 = iArr;
                                        } else if (1 < i57) {
                                            i24 = i7 + 1;
                                            stackEntryArr[i7] = new StackEntry(i21, i50, i26, i19);
                                            i21++;
                                        } else {
                                            i23 = i26;
                                            bzip2DivSufSort2 = bzip2DivSufSort;
                                            trLog2 = i19;
                                            i24 = i7;
                                            iArr2 = iArr;
                                            i22 = i50;
                                        }
                                    } else if (1 < i57) {
                                        int i60 = i7 + 1;
                                        stackEntryArr[i7] = new StackEntry(i21, i50, i26, i19);
                                        stackEntryArr[i60] = new StackEntry(i21, i13, i23, i19);
                                        i21++;
                                        i24 = i60 + 1;
                                    } else {
                                        i24 = i7 + 1;
                                        stackEntryArr[i7] = new StackEntry(i21, i50, i26, i19);
                                    }
                                    i22 = i23;
                                    bzip2DivSufSort2 = bzip2DivSufSort;
                                    iArr2 = iArr;
                                    i23 = i50;
                                }
                                i22 = i13;
                                bzip2DivSufSort2 = bzip2DivSufSort;
                                trLog2 = i19;
                                iArr2 = iArr;
                            } else {
                                iArr = iArr2;
                                i19 = i28;
                                int i61 = i50 - i23;
                                if (i55 <= i61) {
                                    if (1 < i56) {
                                        int i62 = i7 + 1;
                                        stackEntryArr[i7] = new StackEntry(i21 + 1, i23, i50, trLog2);
                                        stackEntryArr[i62] = new StackEntry(i21, i13, i23, i19);
                                        i20 = i;
                                        i24 = i62 + 1;
                                    } else if (1 < i55) {
                                        i24 = i7 + 1;
                                        stackEntryArr[i7] = new StackEntry(i21 + 1, i23, i50, trLog2);
                                        i20 = i;
                                        i22 = i13;
                                        bzip2DivSufSort2 = bzip2DivSufSort;
                                        trLog2 = i19;
                                        iArr2 = iArr;
                                    } else if (1 < i61) {
                                        i21++;
                                        i20 = i;
                                        i22 = i23;
                                        bzip2DivSufSort2 = bzip2DivSufSort;
                                        i24 = i7;
                                        iArr2 = iArr;
                                        i23 = i50;
                                    } else {
                                        i24 = i7 + 1;
                                        stackEntryArr[i7] = new StackEntry(i21, i13, i26, i19);
                                        i20 = i;
                                        i23 = i26;
                                        bzip2DivSufSort2 = bzip2DivSufSort;
                                        trLog2 = i19;
                                    }
                                } else if (i56 <= i61) {
                                    if (1 < i56) {
                                        int i63 = i7 + 1;
                                        stackEntryArr[i7] = new StackEntry(i21, i13, i23, i19);
                                        stackEntryArr[i63] = new StackEntry(i21 + 1, i23, i50, trLog2);
                                        i20 = i;
                                        i24 = i63 + 1;
                                    } else if (1 < i61) {
                                        i24 = i7 + 1;
                                        stackEntryArr[i7] = new StackEntry(i21, i13, i23, i19);
                                        i21++;
                                        i20 = i;
                                        i22 = i23;
                                        bzip2DivSufSort2 = bzip2DivSufSort;
                                        iArr2 = iArr;
                                        i23 = i50;
                                    } else {
                                        i20 = i;
                                        i22 = i13;
                                        bzip2DivSufSort2 = bzip2DivSufSort;
                                        trLog2 = i19;
                                        i24 = i7;
                                        iArr2 = iArr;
                                    }
                                } else if (1 < i61) {
                                    int i64 = i7 + 1;
                                    stackEntryArr[i7] = new StackEntry(i21, i13, i23, i19);
                                    stackEntryArr[i64] = new StackEntry(i21, i50, i26, i19);
                                    i21++;
                                    i20 = i;
                                    i24 = i64 + 1;
                                    i22 = i23;
                                    bzip2DivSufSort2 = bzip2DivSufSort;
                                    iArr2 = iArr;
                                    i23 = i50;
                                } else {
                                    i24 = i7 + 1;
                                    stackEntryArr[i7] = new StackEntry(i21, i13, i23, i19);
                                    i20 = i;
                                }
                                i23 = i26;
                                bzip2DivSufSort2 = bzip2DivSufSort;
                                trLog2 = i19;
                                iArr2 = iArr;
                                i22 = i50;
                            }
                        } else {
                            iArr = iArr2;
                            if (!tRBudget.update(i6, i27)) {
                                break;
                            }
                            trLog2 = i28 + 1;
                            i21++;
                            i20 = i;
                            i23 = i26;
                            bzip2DivSufSort2 = bzip2DivSufSort;
                            i24 = i7;
                        }
                        iArr2 = iArr;
                    }
                    i22 = i13;
                } else {
                    if (!tRBudget.update(i6, i27)) {
                        break;
                    }
                    i23 = i26;
                    trInsertionSort(i, i21, i3, i12, i23);
                    trLog2 = -3;
                    bzip2DivSufSort2 = this;
                    i22 = i12;
                    i24 = i7;
                }
            } else if (trLog2 != -1) {
                i7 = i24;
                i12 = i22;
                int i65 = i23;
                if (trLog2 == -2) {
                    int i66 = i7 - 1;
                    trCopy(i, i3, i12, stackEntryArr[i66].b, stackEntryArr[i66].c, i65, i21 - i20);
                    if (i66 == 0) {
                        return;
                    }
                    i24 = i66 - 1;
                    StackEntry stackEntry2 = stackEntryArr[i24];
                    i21 = stackEntry2.a;
                    i22 = stackEntry2.b;
                    i23 = stackEntry2.c;
                    trLog2 = stackEntry2.d;
                }
                bzip2DivSufSort2 = this;
            } else {
                if (!tRBudget.update(i6, i23 - i22)) {
                    i7 = i24;
                    bzip2DivSufSort = bzip2DivSufSort2;
                    break;
                }
                int i67 = i21 - 1;
                int i68 = i24;
                int i69 = i23;
                int i70 = i22;
                PartitionResult trPartition = trPartition(i, i67, i3, i22, i23, i23 - 1);
                int i71 = trPartition.first;
                int i72 = trPartition.last;
                if (i70 < i71 || i72 < i69) {
                    if (i71 < i69) {
                        int i73 = i71 - 1;
                        for (int i74 = i70; i74 < i71; i74++) {
                            iArr2[iArr2[i74] + i20] = i73;
                        }
                    }
                    if (i72 < i69) {
                        int i75 = i72 - 1;
                        for (int i76 = i71; i76 < i72; i76++) {
                            iArr2[iArr2[i76] + i20] = i75;
                        }
                    }
                    int i77 = i68 + 1;
                    stackEntryArr[i68] = new StackEntry(0, i71, i72, 0);
                    int i78 = i77 + 1;
                    stackEntryArr[i77] = new StackEntry(i67, i70, i69, -2);
                    int i79 = i71 - i70;
                    int i80 = i69 - i72;
                    if (i79 <= i80) {
                        if (1 < i79) {
                            stackEntryArr[i78] = new StackEntry(i21, i72, i69, trLog(i80));
                            trLog2 = trLog(i79);
                            i24 = i78 + 1;
                            i22 = i70;
                        } else if (1 < i80) {
                            trLog = trLog(i80);
                            i24 = i78;
                            i22 = i72;
                            trLog2 = trLog;
                            i71 = i69;
                        } else {
                            if (i78 == 0) {
                                return;
                            }
                            i8 = i78 - 1;
                            StackEntry stackEntry3 = stackEntryArr[i8];
                            i9 = stackEntry3.a;
                            i10 = stackEntry3.b;
                            i11 = stackEntry3.c;
                            trLog2 = stackEntry3.d;
                            i21 = i9;
                            i22 = i10;
                            i71 = i11;
                            i24 = i8;
                        }
                    } else if (1 < i80) {
                        stackEntryArr[i78] = new StackEntry(i21, i70, i71, trLog(i79));
                        trLog = trLog(i80);
                        i24 = i78 + 1;
                        i22 = i72;
                        trLog2 = trLog;
                        i71 = i69;
                    } else if (1 < i79) {
                        trLog2 = trLog(i79);
                        i24 = i78;
                        i22 = i70;
                    } else {
                        if (i78 == 0) {
                            return;
                        }
                        i8 = i78 - 1;
                        StackEntry stackEntry4 = stackEntryArr[i8];
                        i9 = stackEntry4.a;
                        i10 = stackEntry4.b;
                        i11 = stackEntry4.c;
                        trLog2 = stackEntry4.d;
                        i21 = i9;
                        i22 = i10;
                        i71 = i11;
                        i24 = i8;
                    }
                } else {
                    while (i70 < i69) {
                        iArr2[iArr2[i70] + i20] = i70;
                        i70++;
                    }
                    if (i68 == 0) {
                        return;
                    }
                    i24 = i68 - 1;
                    StackEntry stackEntry5 = stackEntryArr[i24];
                    int i81 = stackEntry5.a;
                    int i82 = stackEntry5.b;
                    int i83 = stackEntry5.c;
                    trLog2 = stackEntry5.d;
                    i21 = i81;
                    i22 = i82;
                    i71 = i83;
                }
                bzip2DivSufSort2 = this;
                i23 = i71;
            }
        }
        bzip2DivSufSort = this;
        for (int i84 = 0; i84 < i7; i84++) {
            if (stackEntryArr[i84].d == -3) {
                bzip2DivSufSort.lsUpdateGroup(i, stackEntryArr[i84].b, stackEntryArr[i84].c);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes2.dex */
    public static class TRBudget {
        int budget;
        int chance;

        TRBudget(int i, int i2) {
            this.budget = i;
            this.chance = i2;
        }

        boolean update(int i, int i2) {
            int i3 = this.budget - i2;
            this.budget = i3;
            if (i3 <= 0) {
                int i4 = this.chance - 1;
                this.chance = i4;
                if (i4 == 0) {
                    return false;
                }
                this.budget = i3 + i;
            }
            return true;
        }
    }

    private void trSort(int i, int i2, int i3) {
        int[] iArr = this.SA;
        if ((-i2) < iArr[0]) {
            TRBudget tRBudget = new TRBudget(i2, ((trLog(i2) * 2) / 3) + 1);
            int i4 = 0;
            do {
                int i5 = iArr[i4];
                if (i5 < 0) {
                    i4 -= i5;
                } else {
                    int i6 = iArr[i + i5] + 1;
                    if (1 < i6 - i4) {
                        trIntroSort(i, i + i3, i + i2, i4, i6, tRBudget, i2);
                        if (tRBudget.chance == 0) {
                            if (i4 > 0) {
                                iArr[0] = -i4;
                            }
                            lsSort(i, i2, i3);
                            return;
                        }
                    }
                    i4 = i6;
                }
            } while (i4 < i2);
        }
    }

    private int sortTypeBstar(int[] iArr, int[] iArr2) {
        boolean z;
        int i;
        int i2;
        int i3;
        int i4;
        int[] iArr3;
        int i5;
        int i6;
        byte b;
        int i7;
        int i8;
        int i9;
        int i10;
        int i11;
        int i12;
        int i13;
        byte[] bArr = this.T;
        int[] iArr4 = this.SA;
        int i14 = this.n;
        int[] iArr5 = new int[256];
        int i15 = 1;
        while (true) {
            if (i15 >= i14) {
                break;
            }
            byte b2 = bArr[i15 - 1];
            byte b3 = bArr[i15];
            if (b2 == b3) {
                i15++;
            } else if ((b2 & UByte.MAX_VALUE) > (b3 & UByte.MAX_VALUE)) {
                z = false;
            }
        }
        z = true;
        int i16 = i14 - 1;
        byte b4 = bArr[i16];
        int i17 = b4 & UByte.MAX_VALUE;
        byte b5 = bArr[0];
        int i18 = b5 & UByte.MAX_VALUE;
        if (i17 < i18 || (b4 == b5 && z)) {
            if (!z) {
                int BUCKET_BSTAR = BUCKET_BSTAR(i17, i18);
                iArr2[BUCKET_BSTAR] = iArr2[BUCKET_BSTAR] + 1;
                i = i14 - 1;
                iArr4[i] = i16;
            } else {
                int BUCKET_B = BUCKET_B(i17, i18);
                iArr2[BUCKET_B] = iArr2[BUCKET_B] + 1;
                i = i14;
            }
            i2 = i16 - 1;
            while (i2 >= 0) {
                int i19 = bArr[i2] & UByte.MAX_VALUE;
                int i20 = bArr[i2 + 1] & UByte.MAX_VALUE;
                if (i19 <= i20) {
                    int BUCKET_B2 = BUCKET_B(i19, i20);
                    iArr2[BUCKET_B2] = iArr2[BUCKET_B2] + 1;
                    i2--;
                }
            }
        } else {
            i = i14;
            i2 = i16;
        }
        while (i2 >= 0) {
            do {
                int i21 = bArr[i2] & UByte.MAX_VALUE;
                iArr[i21] = iArr[i21] + 1;
                i2--;
                if (i2 < 0) {
                    break;
                }
            } while ((bArr[i2] & UByte.MAX_VALUE) >= (bArr[i2 + 1] & UByte.MAX_VALUE));
            if (i2 >= 0) {
                int BUCKET_BSTAR2 = BUCKET_BSTAR(bArr[i2] & UByte.MAX_VALUE, bArr[i2 + 1] & UByte.MAX_VALUE);
                iArr2[BUCKET_BSTAR2] = iArr2[BUCKET_BSTAR2] + 1;
                i--;
                iArr4[i] = i2;
                while (true) {
                    i2--;
                    if (i2 >= 0 && (i12 = bArr[i2] & UByte.MAX_VALUE) <= (i13 = bArr[i2 + 1] & UByte.MAX_VALUE)) {
                        int BUCKET_B3 = BUCKET_B(i12, i13);
                        iArr2[BUCKET_B3] = iArr2[BUCKET_B3] + 1;
                    }
                }
            }
        }
        int i22 = i14 - i;
        if (i22 == 0) {
            for (int i23 = 0; i23 < i14; i23++) {
                iArr4[i23] = i23;
            }
            return 0;
        }
        int i24 = 0;
        int i25 = -1;
        int i26 = 0;
        while (i24 < 256) {
            int i27 = iArr[i24] + i25;
            iArr[i24] = i25 + i26;
            int i28 = i27 + iArr2[BUCKET_B(i24, i24)];
            int i29 = i24 + 1;
            for (int i30 = i29; i30 < 256; i30++) {
                i26 += iArr2[BUCKET_BSTAR(i24, i30)];
                iArr2[(i24 << 8) | i30] = i26;
                i28 += iArr2[BUCKET_B(i24, i30)];
            }
            i24 = i29;
            i25 = i28;
        }
        int i31 = i14 - i22;
        for (int i32 = i22 - 2; i32 >= 0; i32--) {
            int i33 = iArr4[i31 + i32];
            int BUCKET_BSTAR3 = BUCKET_BSTAR(bArr[i33] & UByte.MAX_VALUE, bArr[i33 + 1] & UByte.MAX_VALUE);
            int i34 = iArr2[BUCKET_BSTAR3] - 1;
            iArr2[BUCKET_BSTAR3] = i34;
            iArr4[i34] = i32;
        }
        int i35 = iArr4[(i31 + i22) - 1];
        int BUCKET_BSTAR4 = BUCKET_BSTAR(bArr[i35] & UByte.MAX_VALUE, bArr[i35 + 1] & UByte.MAX_VALUE);
        int i36 = iArr2[BUCKET_BSTAR4] - 1;
        iArr2[BUCKET_BSTAR4] = i36;
        int i37 = i22 - 1;
        iArr4[i36] = i37;
        int i38 = i14 - (i22 * 2);
        if (i38 <= 256) {
            iArr3 = iArr5;
            i3 = 256;
            i4 = 0;
        } else {
            i3 = i38;
            i4 = i22;
            iArr3 = iArr4;
        }
        int i39 = i22;
        int i40 = 255;
        while (i39 > 0) {
            int i41 = i39;
            int i42 = 255;
            while (i40 < i42) {
                int i43 = iArr2[BUCKET_BSTAR(i40, i42)];
                if (1 < i41 - i43) {
                    i8 = i42;
                    i9 = i40;
                    i10 = i37;
                    i11 = i22;
                    subStringSort(i31, i43, i41, iArr3, i4, i3, 2, iArr4[i43] == i37, i14);
                } else {
                    i8 = i42;
                    i9 = i40;
                    i10 = i37;
                    i11 = i22;
                }
                i42 = i8 - 1;
                i22 = i11;
                i41 = i43;
                i40 = i9;
                i37 = i10;
            }
            i40--;
            i39 = i41;
        }
        int i44 = i37;
        int i45 = i22;
        while (i37 >= 0) {
            if (iArr4[i37] >= 0) {
                int i46 = i37;
                do {
                    iArr4[i45 + iArr4[i46]] = i46;
                    i46--;
                    if (i46 < 0) {
                        break;
                    }
                } while (iArr4[i46] >= 0);
                iArr4[i46 + 1] = i46 - i37;
                if (i46 <= 0) {
                    break;
                }
                i37 = i46;
            }
            int i47 = i37;
            do {
                int i48 = ~iArr4[i47];
                iArr4[i47] = i48;
                iArr4[i45 + i48] = i37;
                i47--;
                i7 = iArr4[i47];
            } while (i7 < 0);
            iArr4[i45 + i7] = i37;
            i37 = i47 - 1;
        }
        trSort(i45, i45, 1);
        byte b6 = bArr[i16];
        int i49 = b6 & UByte.MAX_VALUE;
        byte b7 = bArr[0];
        if (i49 < (b7 & UByte.MAX_VALUE) || (b6 == b7 && z)) {
            if (z) {
                i5 = i45;
            } else {
                i5 = i45 - 1;
                iArr4[iArr4[i45 + i5]] = i16;
            }
            i6 = i16 - 1;
            while (i6 >= 0) {
                byte b8 = bArr[i6];
                b = UByte.MAX_VALUE;
                if ((b8 & UByte.MAX_VALUE) <= (bArr[i6 + 1] & UByte.MAX_VALUE)) {
                    i6--;
                }
                break;
            }
        } else {
            i5 = i45;
            i6 = i16;
        }
        b = UByte.MAX_VALUE;
        break;
        while (i6 >= 0) {
            do {
                i6--;
                if (i6 < 0) {
                    break;
                }
            } while ((bArr[i6] & b) >= (bArr[i6 + 1] & b));
            if (i6 >= 0) {
                i5--;
                iArr4[iArr4[i45 + i5]] = i6;
                do {
                    i6--;
                    if (i6 >= 0) {
                    }
                } while ((bArr[i6] & b) <= (bArr[i6 + 1] & b));
            }
        }
        int i50 = i44;
        for (int i51 = 255; i51 >= 0; i51--) {
            for (int i52 = 255; i51 < i52; i52--) {
                int i53 = i16 - iArr2[BUCKET_B(i51, i52)];
                iArr2[BUCKET_B(i51, i52)] = i16 + 1;
                int i54 = iArr2[BUCKET_BSTAR(i51, i52)];
                i16 = i53;
                while (i54 <= i50) {
                    iArr4[i16] = iArr4[i50];
                    i16--;
                    i50--;
                }
            }
            int i55 = i16 - iArr2[BUCKET_B(i51, i51)];
            iArr2[BUCKET_B(i51, i51)] = i16 + 1;
            if (i51 < b) {
                iArr2[BUCKET_BSTAR(i51, i51 + 1)] = i55 + 1;
            }
            i16 = iArr[i51];
        }
        return i45;
    }

    private int constructBWT(int[] iArr, int[] iArr2) {
        byte[] bArr = this.T;
        int[] iArr3 = this.SA;
        int i = this.n;
        int i2 = 254;
        int i3 = 0;
        int i4 = 0;
        while (i2 >= 0) {
            int i5 = i2 + 1;
            int i6 = iArr2[BUCKET_BSTAR(i2, i5)];
            int i7 = 0;
            int i8 = -1;
            for (int i9 = iArr[i5]; i6 <= i9; i9--) {
                int i10 = iArr3[i9];
                if (i10 >= 0) {
                    int i11 = i10 - 1;
                    if (i11 < 0) {
                        i11 = i - 1;
                    }
                    int i12 = bArr[i11] & UByte.MAX_VALUE;
                    if (i12 <= i2) {
                        iArr3[i9] = ~i10;
                        if (i11 > 0 && (bArr[i11 - 1] & UByte.MAX_VALUE) > i12) {
                            i11 = ~i11;
                        }
                        if (i8 == i12) {
                            i7--;
                            iArr3[i7] = i11;
                        } else {
                            if (i8 >= 0) {
                                iArr2[BUCKET_B(i8, i2)] = i7;
                            }
                            i7 = iArr2[BUCKET_B(i12, i2)] - 1;
                            iArr3[i7] = i11;
                            i8 = i12;
                        }
                    }
                } else {
                    iArr3[i9] = ~i10;
                }
            }
            i2--;
            i3 = i7;
            i4 = i8;
        }
        int i13 = -1;
        for (int i14 = 0; i14 < i; i14++) {
            int i15 = iArr3[i14];
            if (i15 >= 0) {
                int i16 = i15 - 1;
                if (i16 < 0) {
                    i16 = i - 1;
                }
                int i17 = bArr[i16] & UByte.MAX_VALUE;
                if (i17 >= (bArr[i16 + 1] & UByte.MAX_VALUE)) {
                    if (i16 > 0 && (bArr[i16 - 1] & UByte.MAX_VALUE) < i17) {
                        i16 = ~i16;
                    }
                    if (i17 == i4) {
                        i3++;
                        iArr3[i3] = i16;
                    } else {
                        if (i4 != -1) {
                            iArr[i4] = i3;
                        }
                        i3 = iArr[i17] + 1;
                        iArr3[i3] = i16;
                        i4 = i17;
                    }
                }
            } else {
                i15 = ~i15;
            }
            if (i15 == 0) {
                iArr3[i14] = bArr[i - 1];
                i13 = i14;
            } else {
                iArr3[i14] = bArr[i15 - 1];
            }
        }
        return i13;
    }

    public int bwt() {
        int[] iArr = this.SA;
        byte[] bArr = this.T;
        int i = this.n;
        int[] iArr2 = new int[256];
        int[] iArr3 = new int[65536];
        if (i == 0) {
            return 0;
        }
        if (i == 1) {
            iArr[0] = bArr[0];
            return 0;
        }
        if (sortTypeBstar(iArr2, iArr3) > 0) {
            return constructBWT(iArr2, iArr3);
        }
        return 0;
    }
}
