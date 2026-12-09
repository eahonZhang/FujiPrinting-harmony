package com.hiti.printerprotocol.printercommand;

import android.content.Context;
import android.os.Message;
import com.hiti.jumpinfo.JumpPreferenceKey;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.printercommand.ICommand;
import com.hiti.printerprotocol.request.HitiPPR_CleanModeRun;
import com.hiti.printerprotocol.request.HitiPPR_GetImageData;
import com.hiti.printerprotocol.request.HitiPPR_GetPSC;
import com.hiti.printerprotocol.request.HitiPPR_GetPrinterInfo;
import com.hiti.printerprotocol.request.HitiPPR_GetStorageId;
import com.hiti.printerprotocol.request.HitiPPR_GetThumbData;
import com.hiti.printerprotocol.request.HitiPPR_GetThumbMeta;
import com.hiti.printerprotocol.request.HitiPPR_GetUnCleanNumber;
import com.hiti.printerprotocol.request.HitiPPR_PaperJamRun;
import com.hiti.printerprotocol.request.HitiPPR_RecoveryPrinter;
import com.hiti.printerprotocol.request.HitiPPR_SendPhotoPrinbiz;
import com.hiti.printerprotocol.utility.ErrorMSG;
import com.hiti.printerprotocol.utility.PrinterInfo;
import com.hiti.printerprotocol.utility.SendPhotoInfo;
import com.hiti.printerprotocol.utility.SendPhotoListener;
import com.hiti.utility.LogManager;
import java.net.Socket;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class BasicCommand {
    LogManager LOG;
    Context mContext = null;
    protected ICommand.IBasic mCallBack = null;
    protected PrintHandler mPrinterHandler = null;
    HitiPPR_CleanModeRun mHitiPPR_CleanModeRun = null;
    HitiPPR_GetUnCleanNumber mHitiPPR_GetUnCleanNumber = null;
    HitiPPR_GetPrinterInfo mHitiPPR_GetPrinterInfo = null;
    HitiPPR_GetThumbData mHitiPPR_GetThumbData = null;
    HitiPPR_GetImageData mHitiPPR_GetImageData = null;
    HitiPPR_GetThumbMeta mHitiPPR_GetThumbMeta = null;
    HitiPPR_RecoveryPrinter mHitiPPR_RecoveryPrinter = null;
    HitiPPR_PaperJamRun mHitiPPR_PaperJamRun = null;
    HitiPPR_GetPSC mHitiPPR_GetPSC = null;
    HitiPPR_SendPhotoPrinbiz mHitiPPR_SendPhoto = null;
    HitiPPR_GetStorageId mHitiPPR_GetStorageId = null;
    String IP = "192.168.5.1";
    int mPort = 54321;
    boolean m_bThreadStop = false;
    protected String mPrinterModel = "";
    private Socket mSocket = null;
    String TAG = "BasicCommand";

    /* loaded from: classes.dex */
    public enum InfoType {
        FirmwareVersion,
        SerialNumber,
        ProductName
    }

    public static byte GetSarpenValue(int i) {
        switch (i) {
            case 0:
                return Byte.MIN_VALUE;
            case 1:
            default:
                return (byte) -120;
            case 2:
                return (byte) -112;
            case 3:
                return (byte) -104;
            case 4:
                return (byte) -96;
            case 5:
                return (byte) -88;
            case 6:
                return (byte) -80;
            case 7:
                return (byte) -72;
            case 8:
                return (byte) -64;
        }
    }

    public void setSocket(Socket socket) {
        this.mSocket = socket;
    }

    public Socket getSocket() {
        return this.mSocket;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public BasicCommand(Context context) {
        this.LOG = null;
        this.LOG = new LogManager(0);
        init(context);
    }

    protected void init(Context context) {
        startRun();
        this.mContext = context;
        this.mPrinterHandler = new PrintHandler();
        this.mPrinterModel = getModel(context);
    }

    public static String getPrinterModel(Context context) {
        return getModel(context);
    }

    private static String getModel(Context context) {
        return new JumpPreferenceKey(context).GetModelPreference();
    }

    public static void setPrinterModel(Context context, String str) {
        setModel(context, str);
    }

    private static void setModel(Context context, String str) {
        new JumpPreferenceKey(context).SetPreference(JumpPreferenceKey.PRINTER_MODEL, str);
    }

    public void setListener(ICommand.IBasic iBasic) {
        this.mCallBack = iBasic;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean HaveListener() {
        return this.mCallBack != null;
    }

    public void reStart(Context context) {
        this.LOG.i(this.TAG, "reStart");
        init(context);
    }

    public boolean isStop() {
        if (this.mPrinterHandler != null) {
            this.LOG.i(this.TAG, "isStop: " + this.mPrinterHandler.IsStop());
            return this.mPrinterHandler.IsStop();
        }
        this.LOG.i(this.TAG, "isStop null");
        return false;
    }

    protected void startRun() {
        this.m_bThreadStop = false;
        if (HaveListener()) {
            this.mCallBack.onShowWaitingDialog(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void ShowError(ICommand.Error error, String str) {
        this.LOG.i(this.TAG, "ShowError " + str);
        this.LOG.i(this.TAG, "ShowError m_bThreadStop: " + this.m_bThreadStop);
        this.LOG.i(this.TAG, "ShowError HaveListener: " + HaveListener());
        if (this.m_bThreadStop) {
            return;
        }
        Stop();
        if (HaveListener()) {
            this.mCallBack.onErrorResponse(error, str);
        }
    }

    public void Stop() {
        this.LOG.i(this.TAG, "Stop!");
        this.m_bThreadStop = true;
        this.mPrinterHandler.SetStop(true);
        setSocket(null);
        KillThread();
    }

    protected void KillThread() {
        this.LOG.i(this.TAG, "KillThread");
        HitiPPR_GetStorageId hitiPPR_GetStorageId = this.mHitiPPR_GetStorageId;
        if (hitiPPR_GetStorageId != null) {
            hitiPPR_GetStorageId.StopTag("GetStorageId");
        }
        HitiPPR_GetPrinterInfo hitiPPR_GetPrinterInfo = this.mHitiPPR_GetPrinterInfo;
        if (hitiPPR_GetPrinterInfo != null) {
            hitiPPR_GetPrinterInfo.StopTag("GetPrinterInfo");
        }
        HitiPPR_GetThumbData hitiPPR_GetThumbData = this.mHitiPPR_GetThumbData;
        if (hitiPPR_GetThumbData != null) {
            hitiPPR_GetThumbData.StopTag("GetThumbData");
        }
        HitiPPR_GetThumbMeta hitiPPR_GetThumbMeta = this.mHitiPPR_GetThumbMeta;
        if (hitiPPR_GetThumbMeta != null) {
            hitiPPR_GetThumbMeta.StopTag("GetThumbMeta");
        }
        HitiPPR_CleanModeRun hitiPPR_CleanModeRun = this.mHitiPPR_CleanModeRun;
        if (hitiPPR_CleanModeRun != null) {
            hitiPPR_CleanModeRun.StopTag("CleanModeRun");
        }
        HitiPPR_GetUnCleanNumber hitiPPR_GetUnCleanNumber = this.mHitiPPR_GetUnCleanNumber;
        if (hitiPPR_GetUnCleanNumber != null) {
            hitiPPR_GetUnCleanNumber.StopTag("GetUnCleanNumber");
        }
        HitiPPR_GetImageData hitiPPR_GetImageData = this.mHitiPPR_GetImageData;
        if (hitiPPR_GetImageData != null) {
            hitiPPR_GetImageData.StopTag("GetImageData");
        }
        HitiPPR_RecoveryPrinter hitiPPR_RecoveryPrinter = this.mHitiPPR_RecoveryPrinter;
        if (hitiPPR_RecoveryPrinter != null) {
            hitiPPR_RecoveryPrinter.StopTag("RecoveryPrinter");
        }
        HitiPPR_PaperJamRun hitiPPR_PaperJamRun = this.mHitiPPR_PaperJamRun;
        if (hitiPPR_PaperJamRun != null) {
            hitiPPR_PaperJamRun.StopTag("PaperJamRun");
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public void checkIPAddress(Job job) {
        if (job != null && job.IP != null) {
            this.IP = job.IP;
        }
        if (job == null || job.port == 0) {
            return;
        }
        this.mPort = job.port;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public boolean checkSSIDandPassword(Job job) {
        return (job == null || job.SSID == null || job.Password == null) ? false : true;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: classes.dex */
    public class PrintHandler extends MSGHandler {
        InfoType mInfoType = InfoType.FirmwareVersion;

        /* JADX INFO: Access modifiers changed from: protected */
        public PrintHandler() {
        }

        public void setInfoType(InfoType infoType) {
            this.mInfoType = infoType;
        }

        @Override // android.os.Handler
        public void handleMessage(Message message) {
            int i;
            if (message.what != 377) {
                BasicCommand.this.LOG.i(BasicCommand.this.TAG, "basic step  m_bThreadStop: " + message.what);
            }
            if (BasicCommand.this.m_bThreadStop) {
                return;
            }
            if (BasicCommand.this.HaveListener()) {
                BasicCommand.this.mCallBack.onShowWaitingDialog(false);
            }
            int i2 = message.what;
            if (i2 == 305) {
                BasicCommand basicCommand = BasicCommand.this;
                basicCommand.setSocket(basicCommand.mHitiPPR_RecoveryPrinter.GetSocket());
                Job job = BasicCommand.this.mHitiPPR_RecoveryPrinter.getJob();
                if (BasicCommand.this.HaveListener()) {
                    ((ICommand.IPrinter) BasicCommand.this.mCallBack).onRecoveryFinished(job);
                    return;
                }
                return;
            }
            if (i2 == 356) {
                BasicCommand basicCommand2 = BasicCommand.this;
                basicCommand2.setSocket(basicCommand2.mHitiPPR_GetPSC.GetSocket());
                int GetLastCopies = BasicCommand.this.mHitiPPR_GetPSC != null ? BasicCommand.this.mHitiPPR_GetPSC.GetLastCopies() : 0;
                i = GetLastCopies > 0 ? GetLastCopies : 0;
                if (BasicCommand.this.HaveListener()) {
                    ((ICommand.IPrinter) BasicCommand.this.mCallBack).onGetPrinterStatusFinished(ICommand.JobStatus.Killed, i, "");
                    return;
                }
                return;
            }
            if (i2 != 377) {
                if (i2 != 380) {
                    if (i2 == 397) {
                        BasicCommand basicCommand3 = BasicCommand.this;
                        basicCommand3.setSocket(basicCommand3.mHitiPPR_GetThumbData.GetSocket());
                        Job job2 = BasicCommand.this.mHitiPPR_GetThumbData.getJob(false);
                        if (BasicCommand.this.HaveListener()) {
                            ((ICommand.IList) BasicCommand.this.mCallBack).onGetThumbnailFinished(job2, false);
                            return;
                        }
                        return;
                    }
                    if (i2 != 358 && i2 != 359) {
                        switch (i2) {
                            case 307:
                                BasicCommand basicCommand4 = BasicCommand.this;
                                basicCommand4.setSocket(basicCommand4.mHitiPPR_SendPhoto.GetSocket());
                                int GetJobId = BasicCommand.this.mHitiPPR_SendPhoto.GetJobId();
                                if (BasicCommand.this.HaveListener()) {
                                    ((ICommand.IPrinter) BasicCommand.this.mCallBack).onSendPhotoFinished(GetJobId, ICommand.Error.Step_send_Photo_done);
                                    return;
                                }
                                return;
                            case RequestState.REQUEST_SEND_PHOTO_ERROR /* 308 */:
                                BasicCommand.this.setSocket(null);
                                String string = message.getData().getString(MSGHandler.MSG);
                                if (BasicCommand.this.HaveListener()) {
                                    BasicCommand.this.mCallBack.onErrorResponse(ICommand.Error.Error_send_photo_error, string);
                                    return;
                                }
                                return;
                            case RequestState.REQUEST_SEND_PHOTO_ERROR_DUETO_PRINTER /* 309 */:
                                break;
                            case RequestState.REQUEST_GET_PRINTER_INFO /* 310 */:
                                BasicCommand basicCommand5 = BasicCommand.this;
                                basicCommand5.setSocket(basicCommand5.mHitiPPR_GetPrinterInfo.GetSocket());
                                String GetAttrFirmwareVersionString = BasicCommand.this.mHitiPPR_GetPrinterInfo.GetAttrFirmwareVersionString();
                                String GetAttrSerialNumber = BasicCommand.this.mHitiPPR_GetPrinterInfo.GetAttrSerialNumber();
                                String GetAttrProductIDString = BasicCommand.this.mHitiPPR_GetPrinterInfo.GetAttrProductIDString();
                                String GetProductName = BasicCommand.this.mHitiPPR_GetPrinterInfo.GetProductName();
                                if (GetAttrProductIDString != null && !GetAttrProductIDString.equals(BasicCommand.this.mPrinterModel)) {
                                    BasicCommand.this.ShowError(ICommand.Error.Error_Printer_Model_Not_Match, ErrorMSG.ERROR_MODEL_1007.name());
                                    return;
                                }
                                if (GetAttrProductIDString == null) {
                                    BasicCommand.this.ShowError(ICommand.Error.Error_Printer_Model_Not_Match, ErrorMSG.ERROR_MODEL_1007.name());
                                    return;
                                }
                                String str = this.mInfoType == InfoType.FirmwareVersion ? GetAttrFirmwareVersionString : null;
                                if (this.mInfoType != InfoType.SerialNumber) {
                                    GetAttrSerialNumber = str;
                                }
                                if (this.mInfoType != InfoType.ProductName) {
                                    GetProductName = GetAttrSerialNumber;
                                }
                                if (BasicCommand.this.HaveListener()) {
                                    ((ICommand.IPrinter) BasicCommand.this.mCallBack).onGetInfoResult(this.mInfoType, GetProductName);
                                    return;
                                }
                                return;
                            case RequestState.REQUEST_GET_PRINTER_INFO_ERROR /* 311 */:
                                BasicCommand.this.setSocket(null);
                                BasicCommand.this.ShowError(ICommand.Error.Error_Get_info_fail, message.getData().getString(MSGHandler.MSG));
                                return;
                            case RequestState.REQUEST_TIMEOUT_ERROR /* 312 */:
                                BasicCommand.this.setSocket(null);
                                BasicCommand.this.ShowError(ICommand.Error.Error_Printer_timeout_fail, message.getData().getString(MSGHandler.MSG));
                                return;
                            default:
                                switch (i2) {
                                    case RequestState.REQUEST_GET_THUMBNAILS_META /* 348 */:
                                        BasicCommand basicCommand6 = BasicCommand.this;
                                        basicCommand6.setSocket(basicCommand6.mHitiPPR_GetThumbMeta.GetSocket());
                                        ArrayList<Job> jobList = BasicCommand.this.mHitiPPR_GetThumbMeta.getJobList();
                                        if (BasicCommand.this.HaveListener()) {
                                            ((ICommand.IList) BasicCommand.this.mCallBack).onGetThumbnailIdListFinished(jobList);
                                            return;
                                        }
                                        return;
                                    case RequestState.REQUEST_GET_THUMBNAILS_META_ERROR /* 349 */:
                                        BasicCommand.this.setSocket(null);
                                        BasicCommand.this.ShowError(ICommand.Error.Error_Get_thumbnail_fail, message.getData().getString(MSGHandler.MSG));
                                        return;
                                    case 350:
                                        BasicCommand basicCommand7 = BasicCommand.this;
                                        basicCommand7.setSocket(basicCommand7.mHitiPPR_GetThumbData.GetSocket());
                                        Job job3 = BasicCommand.this.mHitiPPR_GetThumbData.getJob(false);
                                        if (BasicCommand.this.HaveListener()) {
                                            ((ICommand.IList) BasicCommand.this.mCallBack).onGetThumbnailFinished(job3, true);
                                            return;
                                        }
                                        return;
                                    case RequestState.REQUEST_GET_THUMBNAILS_DATA_ERROR /* 351 */:
                                        BasicCommand.this.setSocket(null);
                                        BasicCommand.this.ShowError(ICommand.Error.Error_Get_thumbnail_fail, message.getData().getString(MSGHandler.MSG));
                                        return;
                                    default:
                                        switch (i2) {
                                            case RequestState.REQUEST_GET_IMAGE_DATA /* 370 */:
                                                BasicCommand basicCommand8 = BasicCommand.this;
                                                basicCommand8.setSocket(basicCommand8.mHitiPPR_GetImageData.GetSocket());
                                                Job job4 = BasicCommand.this.mHitiPPR_GetImageData.getJob(false);
                                                if (BasicCommand.this.HaveListener()) {
                                                    ((ICommand.IPrinter) BasicCommand.this.mCallBack).onGetOriginalImageFinished(job4);
                                                    return;
                                                }
                                                return;
                                            case RequestState.REQUEST_GET_IMAGE_DATA_ERROR /* 371 */:
                                                BasicCommand.this.setSocket(null);
                                                BasicCommand.this.ShowError(ICommand.Error.Error_Get_image_fail, message.getData().getString(MSGHandler.MSG));
                                                return;
                                            case RequestState.REQUEST_PRINTER_BUSY_OR_PRINTING /* 372 */:
                                                break;
                                            default:
                                                switch (i2) {
                                                    case RequestState.REQUEST_PAPER_NOT_MATCH /* 387 */:
                                                        break;
                                                    case RequestState.REQUEST_GET_UN_CLEAN_NUMBER /* 388 */:
                                                    case RequestState.REQUEST_GET_UN_CLEAN_NUMBER_ERROR /* 389 */:
                                                        BasicCommand.this.setSocket(null);
                                                        String string2 = message.getData().getString(MSGHandler.MSG);
                                                        if (string2.contains("error")) {
                                                            string2 = "-1";
                                                        }
                                                        if (BasicCommand.this.HaveListener()) {
                                                            ((ICommand.IPrinter) BasicCommand.this.mCallBack).onGetUnCleanNumber(Integer.parseInt(string2));
                                                            return;
                                                        }
                                                        return;
                                                    case RequestState.REQUEST_CLEAN_MODE_RUN /* 390 */:
                                                        BasicCommand basicCommand9 = BasicCommand.this;
                                                        basicCommand9.setSocket(basicCommand9.mHitiPPR_CleanModeRun.GetSocket());
                                                        if (BasicCommand.this.HaveListener()) {
                                                            ((ICommand.IPrinter) BasicCommand.this.mCallBack).onCleanDone();
                                                            return;
                                                        }
                                                        return;
                                                    case RequestState.REQUEST_CLEAN_MODE_RUN_ERROR /* 391 */:
                                                        BasicCommand.this.setSocket(null);
                                                        String string3 = message.getData().getString(MSGHandler.MSG);
                                                        if (BasicCommand.this.HaveListener()) {
                                                            BasicCommand.this.mCallBack.onErrorResponse(ICommand.Error.Error_Clean_Mode_fail, string3);
                                                            return;
                                                        }
                                                        return;
                                                    case RequestState.REQUEST_CLEAN_MODE_RUN_ERROR_DUETO_PRINTER /* 392 */:
                                                    case RequestState.REQUEST_PAPER_JAM_RUN_ERROR_DUETO_PRINTER /* 395 */:
                                                        BasicCommand.this.setSocket(null);
                                                        String string4 = message.getData().getString(MSGHandler.MSG);
                                                        if (BasicCommand.this.HaveListener()) {
                                                            BasicCommand.this.mCallBack.onErrorResponse(ICommand.Error.Error_printer_error, string4);
                                                            return;
                                                        }
                                                        return;
                                                    case RequestState.REQUEST_PAPER_JAM_RUN /* 393 */:
                                                        BasicCommand basicCommand10 = BasicCommand.this;
                                                        basicCommand10.setSocket(basicCommand10.mHitiPPR_PaperJamRun.GetSocket());
                                                        if (BasicCommand.this.HaveListener()) {
                                                            ((ICommand.IPrinter) BasicCommand.this.mCallBack).onEjectPaperJamDone();
                                                            return;
                                                        }
                                                        return;
                                                    case RequestState.REQUEST_PAPER_JAM_RUN_ERROR /* 394 */:
                                                        BasicCommand.this.setSocket(null);
                                                        String string5 = message.getData().getString(MSGHandler.MSG);
                                                        if (BasicCommand.this.HaveListener()) {
                                                            BasicCommand.this.mCallBack.onErrorResponse(ICommand.Error.Error_Eject_Paper_Jam, string5);
                                                            return;
                                                        }
                                                        return;
                                                    default:
                                                        switch (i2) {
                                                            case 401:
                                                                BasicCommand.this.setSocket(null);
                                                                String string6 = message.getData().getString(MSGHandler.MSG);
                                                                if (string6 == SettingStep.Step_GetImageRequest.name()) {
                                                                    if (BasicCommand.this.mHitiPPR_GetImageData != null) {
                                                                        BasicCommand.this.getOriginalImageCommand(BasicCommand.this.mHitiPPR_GetImageData.getJob(true), BasicCommand.this.mHitiPPR_GetImageData.getRetryTimes());
                                                                        return;
                                                                    }
                                                                    return;
                                                                } else {
                                                                    if (string6 != SettingStep.Step_GetThumbnailRequest.name() || BasicCommand.this.mHitiPPR_GetThumbData == null) {
                                                                        return;
                                                                    }
                                                                    BasicCommand.this.getThumbnailCommand(BasicCommand.this.mHitiPPR_GetThumbData.getJob(true), BasicCommand.this.mHitiPPR_GetThumbData.getIsNeedName(), BasicCommand.this.mHitiPPR_GetThumbData.getRetryTimes());
                                                                    return;
                                                                }
                                                            case 402:
                                                                BasicCommand basicCommand11 = BasicCommand.this;
                                                                basicCommand11.setSocket(basicCommand11.mHitiPPR_GetStorageId.GetSocket());
                                                                Job job5 = BasicCommand.this.mHitiPPR_GetStorageId.getJob();
                                                                String tag = BasicCommand.this.mHitiPPR_GetStorageId.getTag();
                                                                job5.setStorageId(BasicCommand.this.mHitiPPR_GetStorageId.GetStorageID());
                                                                if (BasicCommand.this.HaveListener()) {
                                                                    BasicCommand.this.mCallBack.onCheckSdCardPlugged(job5, tag);
                                                                    return;
                                                                }
                                                                return;
                                                            case 403:
                                                                BasicCommand.this.setSocket(null);
                                                                BasicCommand.this.ShowError(ICommand.Error.Error_check_sdcard_fail, message.getData().getString(MSGHandler.MSG));
                                                                return;
                                                            default:
                                                                return;
                                                        }
                                                }
                                        }
                                }
                        }
                    }
                }
                if (message.what == 358 || message.what == 372) {
                    BasicCommand basicCommand12 = BasicCommand.this;
                    basicCommand12.setSocket(basicCommand12.mHitiPPR_GetPSC.GetSocket());
                } else {
                    BasicCommand.this.setSocket(null);
                }
                String string7 = message.getData().getString(MSGHandler.MSG);
                byte GetNowJobIdState = BasicCommand.this.mHitiPPR_GetPSC != null ? BasicCommand.this.mHitiPPR_GetPSC.GetNowJobIdState() : (byte) -1;
                int GetLastCopies2 = BasicCommand.this.mHitiPPR_GetPSC != null ? BasicCommand.this.mHitiPPR_GetPSC.GetLastCopies() : 0;
                i = GetLastCopies2 > 0 ? GetLastCopies2 : 0;
                ICommand.JobStatus jobStatus = GetNowJobIdState == Byte.MIN_VALUE ? ICommand.JobStatus.Busy : ICommand.JobStatus.Idle;
                if (BasicCommand.this.HaveListener()) {
                    ((ICommand.IPrinter) BasicCommand.this.mCallBack).onGetPrinterStatusFinished(jobStatus, i, string7);
                    return;
                }
                return;
            }
            String string8 = message.getData().getString(MSGHandler.MSG);
            if (BasicCommand.this.HaveListener()) {
                ((ICommand.IList) BasicCommand.this.mCallBack).onFetchImageRatio(Float.parseFloat(string8));
            }
        }
    }

    public boolean getPrinterInfo(Job job, InfoType infoType) {
        return getPrinterInfoCommand(job, infoType);
    }

    private boolean getPrinterInfoCommand(Job job, InfoType infoType) {
        this.LOG.i(this.TAG, "getPrinterInfoCommand isStop():" + isStop());
        if (isStop()) {
            return false;
        }
        checkIPAddress(job);
        this.mPrinterHandler.setInfoType(infoType);
        HitiPPR_GetPrinterInfo hitiPPR_GetPrinterInfo = new HitiPPR_GetPrinterInfo(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_GetPrinterInfo = hitiPPR_GetPrinterInfo;
        hitiPPR_GetPrinterInfo.SetRetry(false);
        this.mHitiPPR_GetPrinterInfo.SetSocket(getSocket());
        this.mHitiPPR_GetPrinterInfo.start();
        return true;
    }

    public boolean getPhotoIdList(Job job) {
        return getPhotoIdListCommand(job);
    }

    private boolean getPhotoIdListCommand(Job job) {
        if (isStop()) {
            return false;
        }
        checkIPAddress(job);
        HitiPPR_GetThumbMeta hitiPPR_GetThumbMeta = new HitiPPR_GetThumbMeta(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_GetThumbMeta = hitiPPR_GetThumbMeta;
        hitiPPR_GetThumbMeta.putJob(job);
        this.mHitiPPR_GetThumbMeta.SetSocket(getSocket());
        this.mHitiPPR_GetThumbMeta.start();
        return true;
    }

    public boolean checkSdCardPlugged(Job job, String str) {
        return getStorageId(job, str);
    }

    private boolean getStorageId(Job job, String str) {
        if (job == null || isStop()) {
            return false;
        }
        checkIPAddress(job);
        HitiPPR_GetStorageId hitiPPR_GetStorageId = new HitiPPR_GetStorageId(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_GetStorageId = hitiPPR_GetStorageId;
        hitiPPR_GetStorageId.SetSocket(getSocket());
        this.mHitiPPR_GetStorageId.putJob(job, str);
        this.mHitiPPR_GetStorageId.start();
        return true;
    }

    public boolean getThumbnail(Job job, boolean z) {
        return getThumbnailCommand(job, z, -1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean getThumbnailCommand(Job job, boolean z, int i) {
        if (isStop()) {
            return false;
        }
        checkIPAddress(job);
        HitiPPR_GetThumbData hitiPPR_GetThumbData = new HitiPPR_GetThumbData(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_GetThumbData = hitiPPR_GetThumbData;
        hitiPPR_GetThumbData.putJob(job, z);
        this.mHitiPPR_GetThumbData.SetSocket(getSocket());
        if (i != -1) {
            this.mHitiPPR_GetThumbData.setRetryTimes(i);
        }
        this.mHitiPPR_GetThumbData.start();
        return true;
    }

    public boolean getOriginalImage(Job job) {
        return getOriginalImageCommand(job, -1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean getOriginalImageCommand(Job job, int i) {
        if (isStop()) {
            return false;
        }
        checkIPAddress(job);
        HitiPPR_GetImageData hitiPPR_GetImageData = new HitiPPR_GetImageData(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_GetImageData = hitiPPR_GetImageData;
        hitiPPR_GetImageData.putJob(job);
        this.mHitiPPR_GetImageData.SetSocket(getSocket());
        if (i != -1) {
            this.mHitiPPR_GetImageData.setRetryTimes(i);
        }
        this.mHitiPPR_GetImageData.start();
        return true;
    }

    public boolean recovery(Job job) {
        return recoveryCommand(job);
    }

    private boolean recoveryCommand(Job job) {
        this.LOG.i(this.TAG, "recoveryCommand " + isStop());
        if (isStop()) {
            return false;
        }
        checkIPAddress(job);
        HitiPPR_RecoveryPrinter hitiPPR_RecoveryPrinter = new HitiPPR_RecoveryPrinter(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_RecoveryPrinter = hitiPPR_RecoveryPrinter;
        hitiPPR_RecoveryPrinter.putJob(job);
        this.mHitiPPR_RecoveryPrinter.start();
        return true;
    }

    public boolean ejectPaperJam(Job job) {
        return ejectPaperJamCommand(job);
    }

    private boolean ejectPaperJamCommand(Job job) {
        if (isStop()) {
            return false;
        }
        checkIPAddress(job);
        HitiPPR_PaperJamRun hitiPPR_PaperJamRun = new HitiPPR_PaperJamRun(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_PaperJamRun = hitiPPR_PaperJamRun;
        hitiPPR_PaperJamRun.start();
        return true;
    }

    public boolean getUnCleanNumber(Job job) {
        return getUnCleanNumberCommand(job);
    }

    private boolean getUnCleanNumberCommand(Job job) {
        if (isStop()) {
            return false;
        }
        checkIPAddress(job);
        HitiPPR_GetUnCleanNumber hitiPPR_GetUnCleanNumber = new HitiPPR_GetUnCleanNumber(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_GetUnCleanNumber = hitiPPR_GetUnCleanNumber;
        hitiPPR_GetUnCleanNumber.SetSocket(getSocket());
        this.mHitiPPR_GetUnCleanNumber.start();
        return true;
    }

    public boolean runCleanMode(Job job, boolean z) {
        return runCleanModeCommand(job, z);
    }

    private boolean runCleanModeCommand(Job job, boolean z) {
        if (isStop()) {
            return false;
        }
        checkIPAddress(job);
        HitiPPR_CleanModeRun hitiPPR_CleanModeRun = new HitiPPR_CleanModeRun(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_CleanModeRun = hitiPPR_CleanModeRun;
        hitiPPR_CleanModeRun.SetCheckCoverOpen(z);
        this.mHitiPPR_CleanModeRun.SetSocket(getSocket());
        this.mHitiPPR_CleanModeRun.start();
        return true;
    }

    public static HitiPPR_SendPhotoPrinbiz sendPhoto(Socket socket, Context context, SendPhotoInfo sendPhotoInfo, Job job, MSGHandler mSGHandler, SendPhotoListener sendPhotoListener) {
        return sendPhotoCommand(socket, null, context, sendPhotoInfo, job, mSGHandler, sendPhotoListener);
    }

    private static HitiPPR_SendPhotoPrinbiz sendPhotoCommand(Socket socket, HitiPPR_SendPhotoPrinbiz hitiPPR_SendPhotoPrinbiz, Context context, SendPhotoInfo sendPhotoInfo, Job job, MSGHandler mSGHandler, SendPhotoListener sendPhotoListener) {
        if (sendPhotoListener != null) {
            sendPhotoListener.sendingPhoto();
        }
        if (hitiPPR_SendPhotoPrinbiz == null) {
            hitiPPR_SendPhotoPrinbiz = new HitiPPR_SendPhotoPrinbiz(context, job.IP, job.port, mSGHandler);
        }
        hitiPPR_SendPhotoPrinbiz.SetTextTurePrint(sendPhotoInfo.GetTexture());
        hitiPPR_SendPhotoPrinbiz.SetMediaSize(sendPhotoInfo.GetMediaSize());
        hitiPPR_SendPhotoPrinbiz.SetPrintout(sendPhotoInfo.GetPrintout());
        hitiPPR_SendPhotoPrinbiz.SetMethodQTY(sendPhotoInfo.GetQuality());
        hitiPPR_SendPhotoPrinbiz.SetSharpenValue(sendPhotoInfo.GetSharpen());
        hitiPPR_SendPhotoPrinbiz.SetDuplex(sendPhotoInfo.GetDuplex());
        hitiPPR_SendPhotoPrinbiz.SetListener(sendPhotoListener);
        hitiPPR_SendPhotoPrinbiz.SetSocket(socket);
        if (sendPhotoListener != null) {
            hitiPPR_SendPhotoPrinbiz.SetCopies(sendPhotoListener.getCopies());
        }
        if (sendPhotoListener != null) {
            sendPhotoListener.setCommand(hitiPPR_SendPhotoPrinbiz);
        }
        hitiPPR_SendPhotoPrinbiz.setPhotoData(job.imageData);
        hitiPPR_SendPhotoPrinbiz.start();
        return hitiPPR_SendPhotoPrinbiz;
    }

    public boolean getPrinterStatus(Job job, int i, int i2) {
        return getPrinterStatusCommand(job, i, i2);
    }

    private boolean getPrinterStatusCommand(Job job, int i, int i2) {
        if (isStop()) {
            return false;
        }
        checkIPAddress(job);
        String GetPrintoutItem = PrinterInfo.GetPrintoutItem(this.mContext, 2);
        HitiPPR_GetPSC hitiPPR_GetPSC = new HitiPPR_GetPSC(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_GetPSC = hitiPPR_GetPSC;
        hitiPPR_GetPSC.SetSocket(getSocket());
        this.mHitiPPR_GetPSC.setPaperSize(GetPrintoutItem);
        this.mHitiPPR_GetPSC.setNowJobId(i);
        this.mHitiPPR_GetPSC.setLastCopies(i2);
        this.mHitiPPR_GetPSC.setProductID(this.mPrinterModel);
        this.mHitiPPR_GetPSC.start();
        return true;
    }

    public static SendPhotoInfo setPrinterInfo(String str, int i, boolean z, boolean z2, int i2, int i3) {
        return getPrinterInfo(str, i, z, z2, i2, i3);
    }

    private static SendPhotoInfo getPrinterInfo(String str, int i, boolean z, boolean z2, int i2, int i3) {
        SendPhotoInfo sendPhotoInfo = new SendPhotoInfo(str);
        sendPhotoInfo.SetPhotoSize(PrinterInfo.GetMediaSize(i), PrinterInfo.GetPrintLayout(i), z2, i);
        sendPhotoInfo.SetPhotoFace(z, (byte) i2, GetSarpenValue(i3));
        return sendPhotoInfo;
    }
}
