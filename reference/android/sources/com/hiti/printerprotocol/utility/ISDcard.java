package com.hiti.printerprotocol.utility;

import android.content.Context;

/* loaded from: classes.dex */
public interface ISDcard {
    void EndCheckPrintInfo(String str, String str2);

    void ErrorOccur(String str);

    void ErrorOccurDuetoPrinter(String str);

    void ErrorTimeOut(String str);

    void OnPrintSendedNum(String str);

    void OnPrintingCountChange(String str, int i);

    void OnPrintingStatusChange(String str);

    void PaperJamDone();

    void PrintDone(int i, int i2, int i3);

    void RecoveryDone();

    void SizeNoMatch(String str);

    void StartCheckPrintInfo();

    String setProductID(Context context);
}
