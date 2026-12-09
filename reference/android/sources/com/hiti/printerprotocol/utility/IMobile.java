package com.hiti.printerprotocol.utility;

import com.hiti.printerprotocol.request.HitiPPR_PrinterCommand;

/* loaded from: classes.dex */
public interface IMobile {
    void ChangeCopies(String str, int i);

    void EndCheckPrintInfo(String str, String str2);

    void ErrorOccur(String str);

    void ErrorOccurDueToPrinter(String str);

    void ErrorTimeOut(String str);

    void IsPrinterBusy(String str);

    void MediaSizeNotMatch(String str);

    void PaperJamDone();

    void PhotoLawQty(String str, int i, HitiPPR_PrinterCommand hitiPPR_PrinterCommand);

    void PrintDone(int i, int i2, int i3);

    void RecoveryDone();

    void SendingPhoto(String str);

    void SendingPhotoDone(int i);

    void StartCheckPrintInfo();

    void noPhoto();
}
