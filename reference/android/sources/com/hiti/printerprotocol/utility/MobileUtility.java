package com.hiti.printerprotocol.utility;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Message;
import com.hiti.jumpinfo.JumpPreferenceKey;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.WirelessType;
import com.hiti.printerprotocol.printercommand.BasicCommand;
import com.hiti.printerprotocol.printercommand.Job;
import com.hiti.printerprotocol.request.HitiPPR_GetPSC;
import com.hiti.printerprotocol.request.HitiPPR_GetPrinterInfo;
import com.hiti.printerprotocol.request.HitiPPR_GetUnCleanNumber;
import com.hiti.printerprotocol.request.HitiPPR_PaperJamRun;
import com.hiti.printerprotocol.request.HitiPPR_PrinterCommand;
import com.hiti.printerprotocol.request.HitiPPR_RecoveryPrinter;
import com.hiti.printerprotocol.request.HitiPPR_SendPhotoPrinbiz;
import com.hiti.trace.GlobalVariable_TotalPrintedRecord;
import com.hiti.trace.GlobalVariable_UploadInfo;
import com.hiti.trace.GlobalVariable_UserInfo;
import com.hiti.utility.FileUtility;
import com.hiti.utility.LogManager;
import com.hiti.utility.resource.ResourceId;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/* loaded from: classes.dex */
public abstract class MobileUtility {
    private static final int LOW_QTY_CROP = 3;
    private static final int SCALE_ADD = 2;
    private static final int SIZE_REDUCE = 1;
    private int m_iLastPrintCopies = 0;
    private Context m_Context = null;
    private String m_strProductIDString = null;
    private String m_strProductName = null;
    private MobileHandler m_MobileHandler = null;
    private IMobile m_OnMobileListener = null;
    private String m_strChooseMediaSize = null;
    private ArrayList<String> m_strPhotoPathList = null;
    private ArrayList<byte[]> m_PhotoDataList = null;
    private ArrayList<Bitmap> m_PhotoBitmapList = null;
    private ArrayList<Integer> m_iPrintedList = null;
    private ArrayList<Integer> m_iQueueJobIdList = null;
    private ArrayList<Integer> m_iPhotoCopiesList = null;
    private GlobalVariable_UploadInfo m_GVUploadInfo = null;
    private GlobalVariable_UserInfo m_GVUserInfo = null;
    private GlobalVariable_TotalPrintedRecord m_GVTotalPrintedRecord = null;
    private int m_iSQLiteID = -1;
    private HitiPPR_GetPrinterInfo m_HitiPPR_GetPrinterInfo = null;
    private HitiPPR_RecoveryPrinter m_HitiPPR_RecoveryPrinter = null;
    private HitiPPR_GetPSC m_GetPrintAndJobSatus = null;
    private HitiPPR_SendPhotoPrinbiz m_PrintSendPhoto = null;
    private JumpPreferenceKey m_pref = null;
    private String m_strModel = null;
    private boolean m_bNeedUnSharpen = false;
    private boolean m_bJobIdAdded = false;
    private String IP = "192.168.5.1";
    private int m_iPort = 54321;
    private int m_iSendedNum = 0;
    private Socket m_LastSocket = null;
    HitiPPR_GetUnCleanNumber m_GetUnCleanNuber = null;
    HitiPPR_PaperJamRun m_PaperJamRun = null;
    private boolean m_bSkipState = false;
    SendPhotoInfo mPrintinfo = null;
    ResourceId mRID = null;
    PhotoType mPhotoType = PhotoType.Path;
    LogManager LOG = null;
    String TAG = "MobileUtility";

    /* loaded from: classes.dex */
    public enum PhotoType {
        Path,
        Byte,
        Bitmap
    }

    public MobileUtility(Context context, PhotoType photoType) {
        init(context, photoType);
    }

    private void init(Context context, PhotoType photoType) {
        this.m_Context = context;
        this.m_bNeedUnSharpen = false;
        this.mPhotoType = photoType;
        int i = AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType[photoType.ordinal()];
        if (i == 1) {
            this.m_strPhotoPathList = new ArrayList<>();
        } else if (i == 2) {
            this.m_PhotoDataList = new ArrayList<>();
        } else if (i == 3) {
            this.m_PhotoBitmapList = new ArrayList<>();
        }
        this.m_iPhotoCopiesList = new ArrayList<>();
        this.m_iPrintedList = new ArrayList<>();
        this.m_iQueueJobIdList = new ArrayList<>();
        this.m_MobileHandler = new MobileHandler();
        this.m_GVUploadInfo = new GlobalVariable_UploadInfo(this.m_Context);
        this.m_GVUserInfo = new GlobalVariable_UserInfo(this.m_Context);
        this.LOG = new LogManager(0);
        this.mRID = new ResourceId(context, ResourceId.Page.MobileUtility);
        getPref(context);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.utility.MobileUtility$1, reason: invalid class name */
    /* loaded from: classes.dex */
    public static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType;

        static {
            int[] iArr = new int[PhotoType.values().length];
            $SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType = iArr;
            try {
                iArr[PhotoType.Path.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType[PhotoType.Byte.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType[PhotoType.Bitmap.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    public PhotoType getPhotoType() {
        return this.mPhotoType;
    }

    public void addPhoto(String str, int i) {
        this.m_strPhotoPathList.add(str);
        this.m_iPhotoCopiesList.add(Integer.valueOf(i));
    }

    public void addPhoto(byte[] bArr, int i) {
        this.LOG.i(this.TAG, "addPhoto " + i);
        this.m_PhotoDataList.add(bArr);
        this.m_iPhotoCopiesList.add(Integer.valueOf(i));
    }

    public void addPhoto(Bitmap bitmap, int i) {
        this.m_PhotoBitmapList.add(bitmap);
        this.m_iPhotoCopiesList.add(Integer.valueOf(i));
    }

    private void getPref(Context context) {
        JumpPreferenceKey jumpPreferenceKey = new JumpPreferenceKey(context);
        this.m_pref = jumpPreferenceKey;
        this.m_strModel = jumpPreferenceKey.GetModelPreference();
    }

    public void SetMobileListener(IMobile iMobile) {
        this.m_OnMobileListener = iMobile;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean HaveMobileListener() {
        return this.m_OnMobileListener != null;
    }

    public void SetPrinterInfo(int i, boolean z, boolean z2, int i2, int i3) {
        this.m_strChooseMediaSize = PrinterInfo.GetPrintoutItem(this.m_Context, i);
        this.mPrintinfo = BasicCommand.setPrinterInfo(new JumpPreferenceKey(this.m_Context).GetModelPreference(), i, z, z2, i2, i3);
    }

    public void Stop() {
        this.LOG.i(this.TAG, "Stop");
        SetSocket(null);
        SetStop(true);
    }

    public void closeSocket() {
        HitiPPR_GetPrinterInfo hitiPPR_GetPrinterInfo = this.m_HitiPPR_GetPrinterInfo;
        if (hitiPPR_GetPrinterInfo != null) {
            hitiPPR_GetPrinterInfo.Stop();
        }
        HitiPPR_SendPhotoPrinbiz hitiPPR_SendPhotoPrinbiz = this.m_PrintSendPhoto;
        if (hitiPPR_SendPhotoPrinbiz != null) {
            hitiPPR_SendPhotoPrinbiz.Stop();
        }
        HitiPPR_RecoveryPrinter hitiPPR_RecoveryPrinter = this.m_HitiPPR_RecoveryPrinter;
        if (hitiPPR_RecoveryPrinter != null) {
            hitiPPR_RecoveryPrinter.Stop();
        }
        HitiPPR_GetPSC hitiPPR_GetPSC = this.m_GetPrintAndJobSatus;
        if (hitiPPR_GetPSC != null) {
            hitiPPR_GetPSC.Stop();
        }
    }

    void SetStop(boolean z) {
        this.LOG.i(this.TAG, "SetStop " + z);
        MobileHandler mobileHandler = this.m_MobileHandler;
        if (mobileHandler == null) {
            return;
        }
        mobileHandler.SetStop(z);
    }

    public void SendPhoto(Job job) {
        SetStop(false);
        if (HaveMobileListener()) {
            this.m_OnMobileListener.StartCheckPrintInfo();
        }
        this.IP = job.IP;
        this.m_iPort = job.port;
        HitiPPR_GetPrinterInfo hitiPPR_GetPrinterInfo = new HitiPPR_GetPrinterInfo(this.m_Context, this.IP, this.m_iPort, this.m_MobileHandler);
        this.m_HitiPPR_GetPrinterInfo = hitiPPR_GetPrinterInfo;
        hitiPPR_GetPrinterInfo.SetRetry(false);
        this.m_HitiPPR_GetPrinterInfo.SetSocket(GetSocket());
        this.m_HitiPPR_GetPrinterInfo.start();
    }

    public void Recovery() {
        this.LOG.i(this.TAG, "Recovery");
        SetStop(false);
        HitiPPR_RecoveryPrinter hitiPPR_RecoveryPrinter = new HitiPPR_RecoveryPrinter(this.m_Context, this.IP, this.m_iPort, this.m_MobileHandler);
        this.m_HitiPPR_RecoveryPrinter = hitiPPR_RecoveryPrinter;
        hitiPPR_RecoveryPrinter.start();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public class MobileHandler extends MSGHandler {
        MobileHandler() {
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i = message.what;
            if (i == 356) {
                String string = message.getData().getString(MSGHandler.MSG);
                MobileUtility.this.m_bJobIdAdded = false;
                MobileUtility mobileUtility = MobileUtility.this;
                mobileUtility.SetSocket(mobileUtility.m_GetPrintAndJobSatus.GetSocket());
                MobileUtility.this.SetTotoalPrintedRecord();
                When_Print_Next(string);
                return;
            }
            if (i == 372) {
                String string2 = message.getData().getString(MSGHandler.MSG);
                MobileUtility.this.m_bJobIdAdded = false;
                MobileUtility mobileUtility2 = MobileUtility.this;
                mobileUtility2.SetSocket(mobileUtility2.m_GetPrintAndJobSatus.GetSocket());
                When_Printer_Is_Busy(string2, MobileUtility.this.m_GetPrintAndJobSatus.GetNowJobIdState());
                return;
            }
            if (i == 380) {
                MobileUtility.this.m_bJobIdAdded = false;
                String string3 = message.getData().getString(MSGHandler.MSG);
                MobileUtility mobileUtility3 = MobileUtility.this;
                mobileUtility3.SetSocket(mobileUtility3.m_GetPrintAndJobSatus.GetSocket());
                if (MobileUtility.this.HaveMobileListener()) {
                    MobileUtility.this.m_OnMobileListener.ErrorOccur(string3);
                }
                MobileUtility.this.GetPrinterStatus();
                return;
            }
            if (i == 383) {
                MobileUtility.this.GetPrinterStatus();
                return;
            }
            switch (i) {
                case 305:
                    MobileUtility mobileUtility4 = MobileUtility.this;
                    mobileUtility4.SetSocket(mobileUtility4.m_HitiPPR_RecoveryPrinter.GetSocket());
                    if (MobileUtility.this.m_bJobIdAdded) {
                        MobileUtility.this.m_bJobIdAdded = false;
                        MobileUtility mobileUtility5 = MobileUtility.this;
                        mobileUtility5.m_iSendedNum = mobileUtility5.m_iPrintedList.size();
                        if (MobileUtility.this.HaveMobileListener()) {
                            MobileUtility.this.m_OnMobileListener.SendingPhotoDone(MobileUtility.this.m_iSendedNum);
                        }
                    }
                    if (MobileUtility.this.HaveMobileListener()) {
                        MobileUtility.this.m_OnMobileListener.RecoveryDone();
                        return;
                    }
                    return;
                case RequestState.REQUEST_RECOVERY_PRINTER_ERROR /* 306 */:
                    break;
                case 307:
                    int GetJobId = MobileUtility.this.m_PrintSendPhoto.GetJobId();
                    MobileUtility mobileUtility6 = MobileUtility.this;
                    mobileUtility6.SetSocket(mobileUtility6.m_PrintSendPhoto.GetSocket());
                    MobileUtility.this.m_iQueueJobIdList.add(Integer.valueOf(GetJobId));
                    if (MobileUtility.this.m_iPrintedList.contains(0)) {
                        MobileUtility.this.m_iPrintedList.remove(MobileUtility.this.m_iPrintedList.indexOf(0));
                    }
                    MobileUtility.this.LOG.i("(4)Send Photo done Queue size", String.valueOf(MobileUtility.this.m_iQueueJobIdList.size()));
                    MobileUtility.this.LOG.i("(4)Send Photo done Printed size", String.valueOf(MobileUtility.this.m_iPrintedList.size()));
                    int size = MobileUtility.this.m_iQueueJobIdList.size();
                    boolean equals = MobileUtility.this.m_strModel.equals(WirelessType.TYPE_P530D);
                    if (equals) {
                        size *= MobileUtility.this.mPrintinfo.GetNumber();
                    }
                    MobileUtility mobileUtility7 = MobileUtility.this;
                    mobileUtility7.m_iSendedNum = (mobileUtility7.m_iPrintedList.size() * (equals ? MobileUtility.this.mPrintinfo.GetNumber() : 1)) + size;
                    if (MobileUtility.this.HaveMobileListener()) {
                        MobileUtility.this.m_OnMobileListener.SendingPhotoDone(MobileUtility.this.m_iSendedNum);
                    }
                    MobileUtility.this.m_bJobIdAdded = true;
                    MobileUtility.this.GetPrinterStatus();
                    return;
                case RequestState.REQUEST_SEND_PHOTO_ERROR /* 308 */:
                    String string4 = message.getData().getString(MSGHandler.MSG);
                    MobileUtility.this.LOG.i("(4)Send Photo Socket Error", String.valueOf(string4));
                    if (string4.equals(ErrorMSG.PHOTO_OVER_MAX_SIZE_1010.name())) {
                        MobileUtility.this.SetSocket(null);
                        if (MobileUtility.this.HaveMobileListener()) {
                            MobileUtility.this.m_OnMobileListener.ErrorOccur(string4);
                            return;
                        }
                        return;
                    }
                    MobileUtility mobileUtility8 = MobileUtility.this;
                    mobileUtility8.SetSocket(mobileUtility8.m_PrintSendPhoto.GetSocket());
                    MobileUtility.this.GetPrinterStatus();
                    return;
                case RequestState.REQUEST_SEND_PHOTO_ERROR_DUETO_PRINTER /* 309 */:
                    String string5 = message.getData().getString(MSGHandler.MSG);
                    MobileUtility.this.SetSocket(null);
                    String str = string5 + "\n" + MobileUtility.this.m_Context.getString(MobileUtility.this.mRID.R_STRING_ERROR_PRINTER_CHECKED);
                    int GetLastCopies = MobileUtility.this.m_GetPrintAndJobSatus != null ? MobileUtility.this.m_GetPrintAndJobSatus.GetLastCopies() : 0;
                    if (GetLastCopies > 0) {
                        MobileUtility.this.m_iLastPrintCopies = GetLastCopies;
                    } else {
                        MobileUtility.this.m_iLastPrintCopies = 0;
                    }
                    MobileUtility.this.m_iQueueJobIdList.clear();
                    if (MobileUtility.this.HaveMobileListener()) {
                        MobileUtility.this.m_OnMobileListener.ErrorOccurDueToPrinter(str);
                        return;
                    }
                    return;
                case RequestState.REQUEST_GET_PRINTER_INFO /* 310 */:
                    When_REQUEST_GET_PRINTER_INFO();
                    return;
                case RequestState.REQUEST_GET_PRINTER_INFO_ERROR /* 311 */:
                    MobileUtility.this.SetSocket(null);
                    String string6 = message.getData().getString(MSGHandler.MSG);
                    if (MobileUtility.this.HaveMobileListener()) {
                        MobileUtility.this.m_OnMobileListener.ErrorOccur(string6);
                        return;
                    }
                    return;
                case RequestState.REQUEST_TIMEOUT_ERROR /* 312 */:
                    MobileUtility.this.SetSocket(null);
                    String string7 = message.getData().getString(MSGHandler.MSG);
                    if (MobileUtility.this.HaveMobileListener()) {
                        MobileUtility.this.m_OnMobileListener.ErrorTimeOut(string7);
                        return;
                    }
                    return;
                default:
                    switch (i) {
                        case RequestState.REQUEST_GET_PRINT_STAUTS /* 358 */:
                            String string8 = message.getData().getString(MSGHandler.MSG);
                            MobileUtility.this.m_bJobIdAdded = false;
                            MobileUtility mobileUtility9 = MobileUtility.this;
                            mobileUtility9.SetSocket(mobileUtility9.m_GetPrintAndJobSatus.GetSocket());
                            When_PRINTR_IDLE(string8);
                            return;
                        case RequestState.REQUEST_GET_PRINT_STAUTS_ERROR /* 359 */:
                            break;
                        case RequestState.REQUEST_CREATE_BITMAP_SCALE_HINT /* 360 */:
                            MobileUtility.this.LOG.v(MobileUtility.this.TAG, "REQUEST_CREATE_BITMAP_SCALE_HINT");
                            String string9 = MobileUtility.this.m_Context.getString(MobileUtility.this.mRID.R_STRING_SCALE_TO_LARGE);
                            if (MobileUtility.this.HaveMobileListener()) {
                                MobileUtility.this.m_OnMobileListener.PhotoLawQty(string9, 2, null);
                                return;
                            }
                            return;
                        case RequestState.REQUEST_CREATE_BITMAP_SIZE_CHANGE /* 361 */:
                            MobileUtility.this.LOG.v(MobileUtility.this.TAG, "REQUEST_CREATE_BITMAP_SIZE_CHANGE");
                            String string10 = MobileUtility.this.m_Context.getString(MobileUtility.this.mRID.R_STRING_SIZE_TO_SMALL);
                            if (MobileUtility.this.HaveMobileListener()) {
                                MobileUtility.this.m_OnMobileListener.PhotoLawQty(string10, 1, null);
                                return;
                            }
                            return;
                        case RequestState.REQUEST_CREATE_BITMAP_LOW_QTY /* 362 */:
                            MobileUtility.this.LOG.v(MobileUtility.this.TAG, "REQUEST_CREATE_BITMAP_LOW_QTY");
                            String string11 = MobileUtility.this.m_Context.getString(MobileUtility.this.mRID.R_STRING_QTY_TO_LARGE);
                            if (MobileUtility.this.HaveMobileListener()) {
                                MobileUtility.this.m_OnMobileListener.PhotoLawQty(string11, 3, null);
                                return;
                            }
                            return;
                        case RequestState.REQUEST_CHECK_COPIES /* 363 */:
                            String string12 = message.getData().getString(MSGHandler.MSG);
                            int GetLastCopies2 = MobileUtility.this.m_GetPrintAndJobSatus.GetLastCopies();
                            int parseInt = Integer.parseInt(string12);
                            int i2 = GetLastCopies2 + MobileUtility.this.m_iLastPrintCopies;
                            When_Copies_Plus(i2 <= 90 ? i2 : 1, parseInt);
                            return;
                        default:
                            switch (i) {
                                case RequestState.REQUEST_SNAP_CROP_DONE /* 386 */:
                                    if (MobileUtility.this.HaveMobileListener()) {
                                        MobileUtility.this.m_OnMobileListener.SendingPhoto(MobileUtility.this.m_Context.getString(MobileUtility.this.mRID.R_STRING_DATA_DELIVERY));
                                    }
                                    MobileUtility.this.GetPrinterStatus();
                                    return;
                                case RequestState.REQUEST_PAPER_NOT_MATCH /* 387 */:
                                    When_SIZE_NOT_MATCH(message.getData().getString(MSGHandler.MSG));
                                    return;
                                case RequestState.REQUEST_GET_UN_CLEAN_NUMBER /* 388 */:
                                case RequestState.REQUEST_GET_UN_CLEAN_NUMBER_ERROR /* 389 */:
                                    MobileUtility.this.SetSocket(null);
                                    String string13 = message.getData().getString(MSGHandler.MSG);
                                    if (string13.contains("error")) {
                                        string13 = "0";
                                    }
                                    printDone(string13);
                                    return;
                                default:
                                    switch (i) {
                                        case RequestState.REQUEST_PAPER_JAM_RUN /* 393 */:
                                            if (MobileUtility.this.HaveMobileListener()) {
                                                MobileUtility.this.m_OnMobileListener.PaperJamDone();
                                                return;
                                            }
                                            return;
                                        case RequestState.REQUEST_PAPER_JAM_RUN_ERROR /* 394 */:
                                            break;
                                        case RequestState.REQUEST_PAPER_JAM_RUN_ERROR_DUETO_PRINTER /* 395 */:
                                            MobileUtility.this.SetSocket(null);
                                            String string14 = message.getData().getString(MSGHandler.MSG);
                                            if (MobileUtility.this.HaveMobileListener()) {
                                                MobileUtility.this.m_OnMobileListener.ErrorOccurDueToPrinter(string14);
                                                return;
                                            }
                                            return;
                                        case RequestState.REQUEST_GPS_TOTAL_PRINTED_COUNT /* 396 */:
                                            MobileUtility.this.SetTotoalPrintedRecord();
                                            return;
                                        default:
                                            return;
                                    }
                            }
                    }
            }
            MobileUtility.this.SetSocket(null);
            String string15 = message.getData().getString(MSGHandler.MSG);
            if (MobileUtility.this.HaveMobileListener()) {
                MobileUtility.this.m_OnMobileListener.ErrorOccur(string15);
            }
        }

        private void When_REQUEST_GET_PRINTER_INFO() {
            String substring = MobileUtility.this.m_HitiPPR_GetPrinterInfo.GetAttrFirmwareVersionString().replace(".", "").substring(0, 4);
            MobileUtility mobileUtility = MobileUtility.this;
            mobileUtility.m_strProductIDString = mobileUtility.m_HitiPPR_GetPrinterInfo.GetAttrProductIDString();
            MobileUtility mobileUtility2 = MobileUtility.this;
            mobileUtility2.m_strProductName = mobileUtility2.m_HitiPPR_GetPrinterInfo.GetProductName();
            if (MobileUtility.this.m_strProductIDString != null) {
                MobileUtility.this.m_GVUploadInfo.RestoreGlobalVariable();
                MobileUtility.this.m_GVUploadInfo.SaveGlobalVariableForever();
                String str = MobileUtility.this.m_strProductName == null ? MobileUtility.this.m_strProductIDString : MobileUtility.this.m_strProductName.contains("P525") ? WirelessType.TYPE_P525L : MobileUtility.this.m_strProductIDString;
                MobileUtility.this.LOG.i(MobileUtility.this.TAG, "When_REQUEST_GET_PRINTER_INFO PID: " + str);
                MobileUtility mobileUtility3 = MobileUtility.this;
                mobileUtility3.m_GVTotalPrintedRecord = new GlobalVariable_TotalPrintedRecord(mobileUtility3.m_Context, str);
                MobileUtility.this.LOG.i("APP choose m_strModel", "=" + String.valueOf(MobileUtility.this.m_strModel));
                if (!MobileUtility.this.m_strModel.equals(MobileUtility.this.m_strProductIDString)) {
                    String string = MobileUtility.this.m_Context.getString(MobileUtility.this.mRID.R_STRING_ERROR_MODEL);
                    if (MobileUtility.this.HaveMobileListener()) {
                        MobileUtility.this.m_OnMobileListener.ErrorOccur(string);
                        return;
                    }
                    return;
                }
                if (MobileUtility.this.HaveMobileListener()) {
                    MobileUtility.this.m_OnMobileListener.EndCheckPrintInfo(substring, MobileUtility.this.m_strProductIDString);
                }
            }
            MobileUtility.this.LOG.i("strGetVersion", "=" + String.valueOf(substring));
            MobileUtility.this.LOG.i("m_strProductIDString", "=" + String.valueOf(MobileUtility.this.m_strProductIDString));
            String GetAttrSerialNumber = MobileUtility.this.m_HitiPPR_GetPrinterInfo.GetAttrSerialNumber();
            MobileUtility mobileUtility4 = MobileUtility.this;
            mobileUtility4.SetSocket(mobileUtility4.m_HitiPPR_GetPrinterInfo.GetSocket());
            if (GetAttrSerialNumber != null) {
                MobileUtility.this.m_GVUploadInfo.RestoreGlobalVariable();
                MobileUtility.this.m_GVUploadInfo.SetSerialNumber(GetAttrSerialNumber);
                MobileUtility.this.m_GVUploadInfo.SaveGlobalVariableForever();
                MobileUtility.this.m_GVTotalPrintedRecord.RestoreGlobalVariable();
                MobileUtility.this.m_GVTotalPrintedRecord.SetSerialNumber(GetAttrSerialNumber);
                MobileUtility.this.m_GVTotalPrintedRecord.SaveGlobalVariable();
            }
            if (!MobileUtility.this.isPhotoSourceEmpty()) {
                MobileUtility.this.GetPrinterStatus();
            } else if (MobileUtility.this.HaveMobileListener()) {
                MobileUtility.this.m_OnMobileListener.ErrorOccur(MobileUtility.this.m_Context.getString(MobileUtility.this.mRID.R_STRING_NOPHOTO));
            }
        }

        private void When_Copies_Plus(int i, int i2) {
            MobileUtility.this.LOG.d("When_Copies_Plus frame", i + "/" + String.valueOf(i2));
            if (i > 0) {
                int MobileSumOfCopies = MobileUtility.this.MobileSumOfCopies(i);
                if (MobileUtility.this.HaveMobileListener()) {
                    MobileUtility.this.m_OnMobileListener.ChangeCopies("plus", MobileSumOfCopies);
                }
            }
        }

        private void When_PRINTR_IDLE(String str) {
            MobileUtility.this.LOG.d(MobileUtility.this.TAG, "When_PRINTR_IDLE: " + str);
            if (str.equals(MobileUtility.this.m_Context.getString(MobileUtility.this.mRID.R_STRING_PRINT_DONE))) {
                if (!MobileUtility.this.m_iQueueJobIdList.isEmpty()) {
                    MobileUtility.this.GetPrinterStatus();
                    return;
                }
                if (IsStop()) {
                    printDone("0");
                } else if (!MobileUtility.this.isPhotoSourceEmpty()) {
                    MobileUtility.this.printSendPhoto();
                } else {
                    MobileUtility.this.GetUnCleanNumber();
                }
            }
        }

        private void When_SIZE_NOT_MATCH(String str) {
            String GetPrinterMediaSize = MobileUtility.this.m_GetPrintAndJobSatus.GetPrinterMediaSize();
            String setPaperSize = MobileUtility.this.m_GetPrintAndJobSatus.getSetPaperSize();
            String[] split = str.split(":");
            String str2 = split[0] + " (" + setPaperSize + ")" + split[1] + " (" + GetPrinterMediaSize + ")";
            if (split.length == 3) {
                str2 = str2 + split[2];
            }
            if (MobileUtility.this.HaveMobileListener()) {
                MobileUtility.this.m_OnMobileListener.MediaSizeNotMatch(str2);
            }
        }

        private void When_Printer_Is_Busy(String str, byte b) {
            MobileUtility.this.LOG.d(MobileUtility.this.TAG, "When_Printer_Is_Busy: " + str);
            if (MobileUtility.this.HaveMobileListener()) {
                MobileUtility.this.m_OnMobileListener.IsPrinterBusy(str);
            }
            if (b != Byte.MIN_VALUE) {
                if (!MobileUtility.this.m_iQueueJobIdList.isEmpty()) {
                    MobileUtility.this.m_MobileHandler.sendEmptyMessageDelayed(RequestState.REQUEST_RE_CHECK_IF_BUSY, 2000L);
                    return;
                }
                if (!MobileUtility.this.isPhotoSourceEmpty()) {
                    MobileUtility.this.m_MobileHandler.sendEmptyMessageDelayed(RequestState.REQUEST_RE_CHECK_IF_BUSY, 2000L);
                    return;
                } else if (!IsStop()) {
                    MobileUtility.this.GetUnCleanNumber();
                    return;
                } else {
                    printDone("0");
                    return;
                }
            }
            if (IsStop()) {
                MobileUtility.this.m_MobileHandler.sendEmptyMessageDelayed(RequestState.REQUEST_RE_CHECK_IF_BUSY, 2000L);
            } else if (MobileUtility.this.m_iQueueJobIdList.size() < 2) {
                MobileUtility.this.printSendPhoto();
            } else {
                MobileUtility.this.m_MobileHandler.sendEmptyMessageDelayed(RequestState.REQUEST_RE_CHECK_IF_BUSY, 2000L);
            }
        }

        private void When_Print_Next(String str) {
            if (MobileUtility.this.HaveMobileListener()) {
                MobileUtility.this.LOG.v("When_Print_Next: frame: ", String.valueOf(Integer.parseInt(str)));
                if (MobileUtility.this.m_strModel.equals(WirelessType.TYPE_P530D)) {
                    if (!MobileUtility.this.mPrintinfo.IsEmpty()) {
                        MobileUtility.this.m_iPrintedList.add(Integer.valueOf(MobileUtility.this.mPrintinfo.GetNumber()));
                        MobileUtility.this.mPrintinfo.RemoveBuffer();
                        for (int i = 0; i < MobileUtility.this.mPrintinfo.GetNumber(); i++) {
                            MobileUtility.this.m_iPhotoCopiesList.remove(0);
                        }
                        MobileUtility.this.m_iQueueJobIdList.remove(0);
                    }
                } else if (!MobileUtility.this.isPhotoSourceEmpty()) {
                    MobileUtility.this.m_iPrintedList.add(Integer.valueOf(((Integer) MobileUtility.this.m_iPhotoCopiesList.get(0)).intValue()));
                    MobileUtility.this.RemoveDataList();
                }
                int MobileSumOfCopies = MobileUtility.this.MobileSumOfCopies(0);
                if (MobileUtility.this.HaveMobileListener()) {
                    MobileUtility.this.m_OnMobileListener.ChangeCopies("next", MobileSumOfCopies);
                }
                if (!MobileUtility.this.m_iQueueJobIdList.isEmpty()) {
                    MobileUtility.this.GetPrinterStatus();
                    return;
                }
                if (MobileUtility.this.m_strModel.equals(WirelessType.TYPE_P530D) && MobileUtility.this.mPrintinfo.IsEmpty()) {
                    MobileUtility.this.GetUnCleanNumber();
                    return;
                }
                if (IsStop()) {
                    printDone("0");
                } else if (MobileUtility.this.isPhotoSourceEmpty()) {
                    MobileUtility.this.GetUnCleanNumber();
                } else {
                    MobileUtility.this.printSendPhoto();
                }
            }
        }

        private void printDone(String str) {
            MobileUtility.this.LOG.i(MobileUtility.this.TAG, "printDone");
            MobileUtility.this.closeSocket();
            int MobileSumOfCopies = MobileUtility.this.MobileSumOfCopies(0);
            if (MobileUtility.this.HaveMobileListener()) {
                MobileUtility.this.m_OnMobileListener.PrintDone(MobileSumOfCopies, MobileUtility.this.m_iPrintedList.size(), Integer.parseInt(str));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void GetPrinterStatus() {
        this.LOG.v(this.TAG, "GetPrinterStatus");
        int intValue = !this.m_iQueueJobIdList.isEmpty() ? this.m_iQueueJobIdList.get(0).intValue() : -1;
        HitiPPR_GetPSC hitiPPR_GetPSC = this.m_GetPrintAndJobSatus;
        if (hitiPPR_GetPSC != null) {
            r2 = intValue != -1 ? hitiPPR_GetPSC.GetLastCopies() : 0;
            this.m_GetPrintAndJobSatus = null;
        }
        HitiPPR_GetPSC hitiPPR_GetPSC2 = new HitiPPR_GetPSC(this.m_Context, this.IP, this.m_iPort, this.m_MobileHandler);
        this.m_GetPrintAndJobSatus = hitiPPR_GetPSC2;
        hitiPPR_GetPSC2.SetSocket(GetSocket());
        this.m_GetPrintAndJobSatus.setPaperSize(this.m_strChooseMediaSize);
        this.m_GetPrintAndJobSatus.setNowJobId(intValue);
        this.m_GetPrintAndJobSatus.setLastCopies(r2);
        this.m_GetPrintAndJobSatus.setProductID(this.m_strProductIDString);
        this.m_GetPrintAndJobSatus.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int MobileSumOfCopies(int i) {
        Iterator<Integer> it = this.m_iPrintedList.iterator();
        int i2 = 0;
        while (it.hasNext()) {
            i2 += it.next().intValue();
        }
        return i2 + i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void SetTotoalPrintedRecord() {
        this.LOG.i(this.TAG, "SetTotoalPrintedRecord");
        HitiPPR_GetPSC hitiPPR_GetPSC = this.m_GetPrintAndJobSatus;
        if (hitiPPR_GetPSC != null) {
            HashMap<String, Integer> GetTotalPrintedFrame = hitiPPR_GetPSC.GetTotalPrintedFrame();
            this.LOG.i(this.TAG, "Save iPrintedCountList: " + GetTotalPrintedFrame);
            if (GetTotalPrintedFrame != null) {
                this.m_GVTotalPrintedRecord.RestoreGlobalVariable();
                this.m_GVTotalPrintedRecord.ClearGlobalVariable();
                this.m_GVTotalPrintedRecord.SetPrintOutList(GetTotalPrintedFrame);
                this.m_GVTotalPrintedRecord.SaveGlobalVariable();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void printSendPhoto() {
        this.LOG.v(this.TAG, "QueueJobIdList list: " + this.m_iQueueJobIdList);
        if (!isPhotoSourceEmpty()) {
            if (getPhotoTypeSize() > this.m_iQueueJobIdList.size()) {
                Job job = new Job();
                job.IP = this.IP;
                job.port = this.m_iPort;
                job.imageData = getPhotoData();
                if (job.imageData != null) {
                    this.m_PrintSendPhoto = BasicCommand.sendPhoto(GetSocket(), this.m_Context, this.mPrintinfo, job, this.m_MobileHandler, new PrePhotoListener());
                    return;
                } else {
                    if (HaveMobileListener()) {
                        this.m_OnMobileListener.noPhoto();
                        return;
                    }
                    return;
                }
            }
            this.m_MobileHandler.sendEmptyMessageDelayed(RequestState.REQUEST_RE_CHECK_IF_BUSY, 1500L);
            return;
        }
        this.m_MobileHandler.sendEmptyMessageDelayed(RequestState.REQUEST_RE_CHECK_IF_BUSY, 1500L);
    }

    void RemoveDataList() {
        removePhoto(0);
        this.m_iPhotoCopiesList.remove(0);
        this.m_iQueueJobIdList.remove(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void SetSocket(Socket socket) {
        this.m_LastSocket = socket;
    }

    private Socket GetSocket() {
        return this.m_LastSocket;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public class PrePhotoListener implements SendPhotoListener {
        PrePhotoListener() {
        }

        @Override // com.hiti.printerprotocol.utility.SendPhotoListener
        public boolean isQueueJobEmpty() {
            return MobileUtility.this.m_iQueueJobIdList.isEmpty();
        }

        @Override // com.hiti.printerprotocol.utility.SendPhotoListener
        public int getCopies() {
            if (MobileUtility.this.m_strModel.equals(WirelessType.TYPE_P530D)) {
                return 1;
            }
            if (MobileUtility.this.m_iQueueJobIdList.isEmpty()) {
                int intValue = ((Integer) MobileUtility.this.m_iPhotoCopiesList.get(0)).intValue();
                return MobileUtility.this.m_iLastPrintCopies > 0 ? intValue - MobileUtility.this.m_iLastPrintCopies : intValue;
            }
            return ((Integer) MobileUtility.this.m_iPhotoCopiesList.get(MobileUtility.this.m_iQueueJobIdList.size())).intValue();
        }

        @Override // com.hiti.printerprotocol.utility.SendPhotoListener
        public void sendingPhoto() {
            if (MobileUtility.this.HaveMobileListener()) {
                MobileUtility.this.m_OnMobileListener.SendingPhoto(MobileUtility.this.m_Context.getString(MobileUtility.this.mRID.R_STRING_DATA_DELIVERY));
            }
        }

        @Override // com.hiti.printerprotocol.utility.SendPhotoListener
        public void setCommand(HitiPPR_PrinterCommand hitiPPR_PrinterCommand) {
            MobileUtility.this.m_PrintSendPhoto = (HitiPPR_SendPhotoPrinbiz) hitiPPR_PrinterCommand;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void GetUnCleanNumber() {
        this.LOG.v(this.TAG, "GetUnCleanNumber");
        HitiPPR_GetUnCleanNumber hitiPPR_GetUnCleanNumber = new HitiPPR_GetUnCleanNumber(this.m_Context, this.IP, this.m_iPort, this.m_MobileHandler);
        this.m_GetUnCleanNuber = hitiPPR_GetUnCleanNumber;
        hitiPPR_GetUnCleanNumber.SetSocket(GetSocket());
        this.m_GetUnCleanNuber.start();
    }

    public void EjectPaperJam(Job job) {
        ejectPaperJamProcess(job);
    }

    private void ejectPaperJamProcess(Job job) {
        this.LOG.v(this.TAG, "EjectPaperJam");
        HitiPPR_PaperJamRun hitiPPR_PaperJamRun = new HitiPPR_PaperJamRun(this.m_Context, job.IP, job.port, this.m_MobileHandler);
        this.m_PaperJamRun = hitiPPR_PaperJamRun;
        hitiPPR_PaperJamRun.SetSocket(GetSocket());
        this.m_PaperJamRun.start();
    }

    public void StopPaperJam() {
        HitiPPR_PaperJamRun hitiPPR_PaperJamRun = this.m_PaperJamRun;
        if (hitiPPR_PaperJamRun != null) {
            hitiPPR_PaperJamRun.Stop();
        }
    }

    public boolean GetSkipState() {
        return this.m_bSkipState;
    }

    boolean isPhotoSourceEmpty() {
        if (getPhotoType() == PhotoType.Path) {
            return this.m_strPhotoPathList.isEmpty();
        }
        if (getPhotoType() == PhotoType.Byte) {
            return this.m_PhotoDataList.isEmpty();
        }
        return this.m_PhotoBitmapList.isEmpty();
    }

    int getPhotoTypeSize() {
        if (getPhotoType() == PhotoType.Path) {
            return this.m_strPhotoPathList.size();
        }
        if (getPhotoType() == PhotoType.Byte) {
            return this.m_PhotoDataList.size();
        }
        return this.m_PhotoBitmapList.size();
    }

    void removePhoto(int i) {
        int i2 = AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType[getPhotoType().ordinal()];
        if (i2 == 1) {
            this.m_strPhotoPathList.remove(i);
        } else if (i2 == 2) {
            this.m_PhotoDataList.remove(i);
        } else {
            if (i2 != 3) {
                return;
            }
            this.m_PhotoBitmapList.remove(i);
        }
    }

    private byte[] getPhotoData() {
        this.LOG.e(this.TAG, "getPhotoData jobQueueSize: " + this.m_iQueueJobIdList.size());
        int size = this.m_iQueueJobIdList.size();
        int i = AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$utility$MobileUtility$PhotoType[getPhotoType().ordinal()];
        if (i == 1) {
            return FileUtility.GetFileToByte(this.m_strPhotoPathList.get(size));
        }
        if (i == 2) {
            return this.m_PhotoDataList.get(size);
        }
        if (i != 3) {
            return null;
        }
        return FileUtility.getByteFromBitmap(this.m_PhotoBitmapList.get(size));
    }
}
