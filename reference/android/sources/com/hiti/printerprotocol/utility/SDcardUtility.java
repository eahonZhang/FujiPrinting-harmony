package com.hiti.printerprotocol.utility;

import android.content.Context;
import android.os.Message;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.printercommand.BasicCommand;
import com.hiti.printerprotocol.printercommand.Job;
import com.hiti.printerprotocol.request.HitiPPR_GetPrinterInfo;
import com.hiti.printerprotocol.request.HitiPPR_PaperJamRun;
import com.hiti.printerprotocol.request.HitiPPR_QuickPrint;
import com.hiti.printerprotocol.request.HitiPPR_RecoveryPrinter;
import com.hiti.trace.GlobalVariable_TotalPrintedRecord;
import com.hiti.trace.GlobalVariable_UploadInfo;
import com.hiti.utility.LogManager;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;

/* loaded from: classes.dex */
public class SDcardUtility {
    LogManager LOG;
    String TAG;
    private Context m_Context;
    private GlobalVariable_UploadInfo m_GVUploadInfo;
    private QuickPrintSDcardHandler m_QPrintSDcardHandler;
    private ArrayList<Integer> m_iMultiSelPhotoIdList;
    private ArrayList<Integer> m_iMultiSelStorageIdList;
    private ArrayList<Integer> m_iPhotoCopiesList;
    private int m_iLastCp = 0;
    private int m_iPaperType = 0;
    private SendPhotoInfo mPrintInfo = null;
    private String m_strProductIDString = null;
    private ISDcard m_PrintSDcardListener = null;
    private HitiPPR_GetPrinterInfo m_HitiPPR_GetPrinterInfo = null;
    private HitiPPR_RecoveryPrinter m_HitiPPR_RecoveryPrinter = null;
    private HitiPPR_QuickPrint printCommand = null;
    private String m_strModel = null;
    private String mIP = "192.168.5.1";
    private int mPort = 54321;
    private byte m_bSharpenValue = -120;
    private boolean m_bDuplex = false;
    private GlobalVariable_TotalPrintedRecord m_GVTotalPrintedRecord = null;
    private HitiPPR_PaperJamRun m_PaperJamRun = null;
    private Socket mSocket = null;

    public SDcardUtility(Context context, ArrayList<Integer> arrayList, ArrayList<Integer> arrayList2, ArrayList<Integer> arrayList3) {
        this.m_iMultiSelPhotoIdList = null;
        this.m_iMultiSelStorageIdList = null;
        this.m_iPhotoCopiesList = null;
        this.m_QPrintSDcardHandler = null;
        this.m_GVUploadInfo = null;
        this.LOG = null;
        this.TAG = null;
        this.m_Context = context;
        this.m_QPrintSDcardHandler = new QuickPrintSDcardHandler();
        this.m_iMultiSelPhotoIdList = arrayList;
        this.m_iMultiSelStorageIdList = arrayList2;
        this.m_iPhotoCopiesList = arrayList3;
        this.m_GVUploadInfo = new GlobalVariable_UploadInfo(this.m_Context);
        this.LOG = new LogManager(0);
        this.TAG = "SDcardUtility";
    }

    public void SetPrintingPhotoListener(ISDcard iSDcard) {
        this.m_PrintSDcardListener = iSDcard;
        this.m_strModel = iSDcard.setProductID(this.m_Context);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean HavePrintingPhotoListener() {
        return this.m_PrintSDcardListener != null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSocket(Socket socket) {
        this.mSocket = socket;
    }

    private Socket getSocket() {
        return this.mSocket;
    }

    public void SetPrinterInfo(int i, boolean z, boolean z2, int i2, int i3) {
        this.LOG.e(this.TAG, "SetPrinterInfo bIsTexture:" + z);
        if (this.mPrintInfo == null) {
            this.mPrintInfo = new SendPhotoInfo(this.m_strModel);
        }
        this.mPrintInfo.SetPhotoFace(z, (byte) i2, BasicCommand.GetSarpenValue(i3));
        SetOtherPrinterInfo(i, z2);
    }

    private void SetOtherPrinterInfo(int i, boolean z) {
        this.m_iPaperType = i;
        this.m_bDuplex = z;
        this.mPrintInfo.SetPhotoSize(PrinterInfo.GetMediaSize(i), PrinterInfo.GetPrintLayout(i), z, i);
    }

    public void Stop() {
        SetStop(true);
    }

    public void closeSocket() {
        HitiPPR_QuickPrint hitiPPR_QuickPrint = this.printCommand;
        if (hitiPPR_QuickPrint != null) {
            hitiPPR_QuickPrint.Stop();
        }
        HitiPPR_GetPrinterInfo hitiPPR_GetPrinterInfo = this.m_HitiPPR_GetPrinterInfo;
        if (hitiPPR_GetPrinterInfo != null) {
            hitiPPR_GetPrinterInfo.Stop();
        }
        HitiPPR_RecoveryPrinter hitiPPR_RecoveryPrinter = this.m_HitiPPR_RecoveryPrinter;
        if (hitiPPR_RecoveryPrinter != null) {
            hitiPPR_RecoveryPrinter.Stop();
        }
    }

    private void SetStop(boolean z) {
        HitiPPR_QuickPrint hitiPPR_QuickPrint = this.printCommand;
        if (hitiPPR_QuickPrint != null) {
            hitiPPR_QuickPrint.cancel();
        }
        QuickPrintSDcardHandler quickPrintSDcardHandler = this.m_QPrintSDcardHandler;
        if (quickPrintSDcardHandler == null) {
            return;
        }
        if (z) {
            quickPrintSDcardHandler.SetStop(true);
        } else {
            quickPrintSDcardHandler.SetStop(false);
        }
    }

    public void SendPhoto(Job job) {
        this.LOG.i(this.TAG, "SendPhoto");
        SetStop(false);
        if (HavePrintingPhotoListener()) {
            this.m_PrintSDcardListener.StartCheckPrintInfo();
        }
        this.mIP = job.IP;
        this.mPort = job.port;
        HitiPPR_GetPrinterInfo hitiPPR_GetPrinterInfo = new HitiPPR_GetPrinterInfo(this.m_Context, this.mIP, this.mPort, this.m_QPrintSDcardHandler);
        this.m_HitiPPR_GetPrinterInfo = hitiPPR_GetPrinterInfo;
        hitiPPR_GetPrinterInfo.SetSocket(getSocket());
        this.m_HitiPPR_GetPrinterInfo.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void StartPrint() {
        int i;
        HitiPPR_QuickPrint hitiPPR_QuickPrint = this.printCommand;
        if (hitiPPR_QuickPrint != null) {
            i = hitiPPR_QuickPrint.GetPrintedCount();
            this.m_iLastCp = this.printCommand.GetPrintedLastCopies();
        } else {
            i = 0;
        }
        SetPrintCommand(this.m_strProductIDString);
        this.LOG.i(this.TAG, "StartPrint iPrintedCount: " + i);
        this.LOG.i(this.TAG, "StartPrint m_iLastCp: " + this.m_iLastCp);
        int i2 = this.m_iLastCp;
        if (i + i2 > 0) {
            this.printCommand.ContinuePrint(i, i2);
        }
        this.printCommand.start();
    }

    private void SetPrintCommand(String str) {
        LogManager logManager = this.LOG;
        String str2 = this.TAG;
        StringBuilder sb = new StringBuilder("SetPrintCommand ");
        sb.append(this.mPrintInfo != null);
        logManager.e(str2, sb.toString());
        HitiPPR_QuickPrint hitiPPR_QuickPrint = new HitiPPR_QuickPrint(this.m_Context, this.mIP, this.mPort, this.m_QPrintSDcardHandler);
        this.printCommand = hitiPPR_QuickPrint;
        hitiPPR_QuickPrint.PutIDs(this.m_iMultiSelPhotoIdList, this.m_iMultiSelStorageIdList);
        this.printCommand.SetPrintInfo(this.mPrintInfo);
        this.printCommand.PutCopies(this.m_iPhotoCopiesList);
        this.printCommand.SetProductID(str);
        this.printCommand.SetSharpenValue(this.m_bSharpenValue);
        this.printCommand.SetSocket(getSocket());
    }

    public void RecoveryPrint(Context context, String str, int i) {
        HitiPPR_RecoveryPrinter hitiPPR_RecoveryPrinter = new HitiPPR_RecoveryPrinter(context, str, i, this.m_QPrintSDcardHandler);
        this.m_HitiPPR_RecoveryPrinter = hitiPPR_RecoveryPrinter;
        hitiPPR_RecoveryPrinter.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class QuickPrintSDcardHandler extends MSGHandler {
        private QuickPrintSDcardHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            SDcardUtility.this.LOG.e(SDcardUtility.this.TAG, "step: " + message.what);
            int i = message.what;
            if (i == 305) {
                SDcardUtility.this.m_PrintSDcardListener.RecoveryDone();
                return;
            }
            if (i != 306) {
                if (i == 356) {
                    SDcardUtility.this.m_PrintSDcardListener.OnPrintingCountChange("next", PrinterSumOfCopies(true));
                    return;
                }
                if (i == 357) {
                    SDcardUtility.this.m_PrintSDcardListener.OnPrintSendedNum(message.getData().getString(MSGHandler.MSG));
                    return;
                }
                if (i == 363) {
                    int PrinterSumOfCopies = PrinterSumOfCopies(false);
                    if (SDcardUtility.this.HavePrintingPhotoListener()) {
                        SDcardUtility.this.m_PrintSDcardListener.OnPrintingCountChange("plus", PrinterSumOfCopies);
                        return;
                    }
                    return;
                }
                if (i != 400) {
                    switch (i) {
                        case RequestState.REQUEST_SEND_PHOTO_ERROR_DUETO_PRINTER /* 309 */:
                            String string = message.getData().getString(MSGHandler.MSG);
                            if (string == null || string.isEmpty() || !SDcardUtility.this.HavePrintingPhotoListener()) {
                                return;
                            }
                            SDcardUtility.this.m_PrintSDcardListener.ErrorOccurDuetoPrinter(string);
                            return;
                        case RequestState.REQUEST_GET_PRINTER_INFO /* 310 */:
                            SDcardUtility sDcardUtility = SDcardUtility.this;
                            sDcardUtility.setSocket(sDcardUtility.m_HitiPPR_GetPrinterInfo.GetSocket());
                            When_REQUEST_GET_PRINTER_INFO();
                            return;
                        case RequestState.REQUEST_GET_PRINTER_INFO_ERROR /* 311 */:
                            if (SDcardUtility.this.HavePrintingPhotoListener()) {
                                String string2 = message.getData().getString(MSGHandler.MSG);
                                if (SDcardUtility.this.HavePrintingPhotoListener()) {
                                    SDcardUtility.this.m_PrintSDcardListener.ErrorOccur(string2);
                                    return;
                                }
                                return;
                            }
                            return;
                        case RequestState.REQUEST_TIMEOUT_ERROR /* 312 */:
                            String string3 = message.getData().getString(MSGHandler.MSG);
                            if (SDcardUtility.this.HavePrintingPhotoListener()) {
                                SDcardUtility.this.m_PrintSDcardListener.ErrorTimeOut(string3);
                                return;
                            }
                            return;
                        default:
                            switch (i) {
                                case RequestState.REQUEST_QUICK_PRINT /* 352 */:
                                    String string4 = message.getData().getString(MSGHandler.MSG);
                                    SDcardUtility.this.LOG.i("REQUEST_QUICK_PRINT", "complete: " + string4);
                                    int parseInt = Integer.parseInt(string4);
                                    int PrinterSumOfCopies2 = PrinterSumOfCopies(true);
                                    if (SDcardUtility.this.HavePrintingPhotoListener()) {
                                        SDcardUtility.this.m_PrintSDcardListener.PrintDone(PrinterSumOfCopies2, SDcardUtility.this.printCommand.GetPrintedCount(), parseInt);
                                        return;
                                    }
                                    return;
                                case RequestState.REQUEST_QUICK_PRINT_ERROR /* 353 */:
                                    String string5 = message.getData().getString(MSGHandler.MSG);
                                    SDcardUtility.this.LOG.i("...REQUEST_QUICK_PRINT_ERROR", String.valueOf(string5));
                                    if (SDcardUtility.this.HavePrintingPhotoListener()) {
                                        if (string5.contains(ErrorMSG.ERROR_SIZE_NOT_MATCH_1004.name())) {
                                            SDcardUtility.this.m_PrintSDcardListener.SizeNoMatch(string5);
                                            return;
                                        } else {
                                            SDcardUtility.this.m_PrintSDcardListener.ErrorOccur(string5);
                                            return;
                                        }
                                    }
                                    return;
                                case 354:
                                    String string6 = message.getData().getString(MSGHandler.MSG);
                                    if (SDcardUtility.this.HavePrintingPhotoListener()) {
                                        SDcardUtility.this.m_PrintSDcardListener.OnPrintingStatusChange(string6);
                                        return;
                                    }
                                    return;
                                default:
                                    switch (i) {
                                        case RequestState.REQUEST_PAPER_JAM_RUN /* 393 */:
                                            if (SDcardUtility.this.HavePrintingPhotoListener()) {
                                                SDcardUtility.this.m_PrintSDcardListener.PaperJamDone();
                                                return;
                                            }
                                            return;
                                        case RequestState.REQUEST_PAPER_JAM_RUN_ERROR /* 394 */:
                                            break;
                                        case RequestState.REQUEST_PAPER_JAM_RUN_ERROR_DUETO_PRINTER /* 395 */:
                                            String string7 = message.getData().getString(MSGHandler.MSG);
                                            if (SDcardUtility.this.HavePrintingPhotoListener()) {
                                                SDcardUtility.this.m_PrintSDcardListener.ErrorOccurDuetoPrinter(string7);
                                                return;
                                            }
                                            return;
                                        case RequestState.REQUEST_GPS_TOTAL_PRINTED_COUNT /* 396 */:
                                            SetTotalPrintedRecord();
                                            return;
                                        default:
                                            return;
                                    }
                            }
                    }
                } else {
                    SDcardUtility.this.closeSocket();
                    return;
                }
            }
            String string8 = message.getData().getString(MSGHandler.MSG);
            if (SDcardUtility.this.HavePrintingPhotoListener()) {
                SDcardUtility.this.m_PrintSDcardListener.ErrorOccur(string8);
            }
        }

        private void When_REQUEST_GET_PRINTER_INFO() {
            SDcardUtility.this.LOG.i(SDcardUtility.this.TAG, "When_REQUEST_GET_PRINTER_INFO");
            String substring = SDcardUtility.this.m_HitiPPR_GetPrinterInfo.GetAttrFirmwareVersionString().replace(".", "").substring(0, 3);
            SDcardUtility sDcardUtility = SDcardUtility.this;
            sDcardUtility.m_strProductIDString = sDcardUtility.m_HitiPPR_GetPrinterInfo.GetAttrProductIDString();
            SDcardUtility.this.LOG.i(SDcardUtility.this.TAG, "When_REQUEST_GET_PRINTER_INFO PID: " + SDcardUtility.this.m_strProductIDString);
            SDcardUtility.this.LOG.i(SDcardUtility.this.TAG, "m_strModel: " + SDcardUtility.this.m_strModel);
            if (SDcardUtility.this.m_strProductIDString != null) {
                SDcardUtility sDcardUtility2 = SDcardUtility.this;
                sDcardUtility2.m_GVTotalPrintedRecord = new GlobalVariable_TotalPrintedRecord(sDcardUtility2.m_Context, SDcardUtility.this.m_strProductIDString);
                if (!SDcardUtility.this.m_strModel.equals(SDcardUtility.this.m_strProductIDString)) {
                    if (SDcardUtility.this.HavePrintingPhotoListener()) {
                        SDcardUtility.this.m_PrintSDcardListener.ErrorOccur(ErrorMSG.ERROR_MODEL_1007.name());
                        return;
                    }
                    return;
                }
            }
            if (SDcardUtility.this.HavePrintingPhotoListener()) {
                SDcardUtility.this.m_PrintSDcardListener.EndCheckPrintInfo(substring, SDcardUtility.this.m_strProductIDString);
            }
            String GetAttrSerialNumber = SDcardUtility.this.m_HitiPPR_GetPrinterInfo.GetAttrSerialNumber();
            if (GetAttrSerialNumber != null) {
                SDcardUtility.this.m_GVUploadInfo.RestoreGlobalVariable();
                SDcardUtility.this.m_GVUploadInfo.SetSerialNumber(GetAttrSerialNumber);
                SDcardUtility.this.m_GVUploadInfo.SaveGlobalVariableForever();
                SDcardUtility.this.m_GVTotalPrintedRecord.RestoreGlobalVariable();
                SDcardUtility.this.m_GVTotalPrintedRecord.SetSerialNumber(GetAttrSerialNumber);
                SDcardUtility.this.m_GVTotalPrintedRecord.SaveGlobalVariable();
            }
            if (IsStop()) {
                return;
            }
            SDcardUtility.this.StartPrint();
        }

        private int PrinterSumOfCopies(boolean z) {
            int GetPrintedCount = SDcardUtility.this.printCommand.GetPrintedCount();
            SDcardUtility sDcardUtility = SDcardUtility.this;
            sDcardUtility.m_iLastCp = sDcardUtility.printCommand.GetPrintedLastCopies();
            int i = 0;
            for (int i2 = 0; i2 < GetPrintedCount; i2++) {
                i += ((Integer) SDcardUtility.this.m_iPhotoCopiesList.get(i2)).intValue();
            }
            return !z ? i + SDcardUtility.this.m_iLastCp : i;
        }

        private void SetTotalPrintedRecord() {
            if (SDcardUtility.this.printCommand != null) {
                HashMap<String, Integer> GetTotalPrintedFrameRecord = SDcardUtility.this.printCommand.GetTotalPrintedFrameRecord();
                SDcardUtility.this.LOG.e("SetTotalPrintedRecord_done", String.valueOf(GetTotalPrintedFrameRecord));
                if (GetTotalPrintedFrameRecord != null) {
                    SDcardUtility sDcardUtility = SDcardUtility.this;
                    sDcardUtility.m_GVTotalPrintedRecord = new GlobalVariable_TotalPrintedRecord(sDcardUtility.m_Context, SDcardUtility.this.m_strModel);
                    SDcardUtility.this.m_GVTotalPrintedRecord.RestoreGlobalVariable();
                    SDcardUtility.this.m_GVTotalPrintedRecord.ClearGlobalVariable();
                    SDcardUtility.this.m_GVTotalPrintedRecord.SetPrintOutList(GetTotalPrintedFrameRecord);
                    SDcardUtility.this.m_GVTotalPrintedRecord.SaveGlobalVariable();
                    SDcardUtility.this.printCommand.InitTotalPrintedCountList();
                }
            }
        }
    }

    public void EjectPaperJam(Job job) {
        HitiPPR_PaperJamRun hitiPPR_PaperJamRun = new HitiPPR_PaperJamRun(this.m_Context, job.IP, job.port, this.m_QPrintSDcardHandler);
        this.m_PaperJamRun = hitiPPR_PaperJamRun;
        hitiPPR_PaperJamRun.SetSocket(getSocket());
        this.m_PaperJamRun.start();
    }

    public void StopPaperJam() {
        HitiPPR_PaperJamRun hitiPPR_PaperJamRun = this.m_PaperJamRun;
        if (hitiPPR_PaperJamRun != null) {
            hitiPPR_PaperJamRun.Stop();
        }
    }
}
