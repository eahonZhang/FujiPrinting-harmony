package com.hiti.printerprotocol.utility;

import com.hiti.printerprotocol.request.HitiPPR_PrinterCommand;

/* loaded from: classes.dex */
public interface SendPhotoListener {
    int getCopies();

    boolean isQueueJobEmpty();

    void sendingPhoto();

    void setCommand(HitiPPR_PrinterCommand hitiPPR_PrinterCommand);
}
