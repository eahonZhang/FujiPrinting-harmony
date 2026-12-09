package com.hiti.utility;

/* loaded from: classes.dex */
public interface Verify {

    /* loaded from: classes.dex */
    public enum PrintMode {
        NormalMain,
        NFC,
        NFC_launch,
        Init,
        Init_Launch,
        camera,
        NormalPrint,
        BLE
    }

    /* loaded from: classes.dex */
    public enum ThreadMode {
        Non,
        SetSSID,
        AutoWifi,
        GetInfo,
        FethcImage,
        AlbumMeta,
        ThumnailMeta,
        DeleteToEdit,
        MakePhoto,
        PaperJam
    }
}
