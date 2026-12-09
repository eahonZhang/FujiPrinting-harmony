package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.JobInfo;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.PrinterErrorCode;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.utility.ErrorMSG;
import com.hiti.printerprotocol.utility.SendPhotoListener;
import com.hiti.utility.ByteConvertUtility;

/* loaded from: classes.dex */
public class HitiPPR_SendPhotoPrinbiz extends HitiPPR_PrinterCommand {
    private String m_AttrErrorDescription;
    private int m_AttrErrorDescriptionLength;
    private Byte m_AttrErrorType;
    private Byte m_AttrPrinterStatus;
    private byte[] m_AttrPrinterStatusFlag;
    private String m_AttrSSID;
    private int m_AttrSSIDLength;
    private Byte m_AttrSecurityAlgorithm;
    private String m_AttrSecurityKey;
    private int m_AttrSecurityKeyLength;
    private SendPhotoListener m_SendPhotoListner;
    private byte m_bDuplex;
    private byte m_bTextTure;
    private byte m_boMaskColor;
    private byte m_byteJobQTY;
    private byte m_byteMediaSize;
    private byte m_bytePrintout;
    private byte m_byteSharpen;
    private int m_iCopoes;
    private int m_iJobId;

    public HitiPPR_SendPhotoPrinbiz(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_AttrSSIDLength = -1;
        this.m_AttrSSID = null;
        this.m_AttrSecurityAlgorithm = (byte) -1;
        this.m_AttrSecurityKeyLength = -1;
        this.m_AttrSecurityKey = null;
        this.m_AttrPrinterStatusFlag = null;
        this.m_AttrPrinterStatus = (byte) -1;
        this.m_AttrErrorType = (byte) -1;
        this.m_AttrErrorDescriptionLength = -1;
        this.m_AttrErrorDescription = null;
        this.m_boMaskColor = (byte) 0;
        this.m_iCopoes = 0;
        this.m_byteMediaSize = (byte) -1;
        this.m_bytePrintout = (byte) -1;
        this.m_bTextTure = (byte) 0;
        this.m_bDuplex = (byte) 0;
        this.m_byteJobQTY = (byte) 0;
        this.m_byteSharpen = (byte) -120;
        this.m_SendPhotoListner = null;
        this.m_iJobId = 0;
        this.m_OneJob = new JobInfo();
    }

    private void InitialPrinterVariable() {
        this.m_AttrSSIDLength = -1;
        this.m_AttrSSID = null;
        this.m_AttrSecurityAlgorithm = (byte) -1;
        this.m_AttrSecurityKeyLength = -1;
        this.m_AttrSecurityKey = null;
        this.m_AttrPrinterStatusFlag = null;
        this.m_AttrPrinterStatus = (byte) -1;
        this.m_AttrErrorType = (byte) -1;
        this.m_AttrErrorDescriptionLength = -1;
        this.m_AttrErrorDescription = null;
    }

    public void SetListener(SendPhotoListener sendPhotoListener) {
        this.m_SendPhotoListner = sendPhotoListener;
    }

    private boolean HaveSendPhotoListener() {
        return this.m_SendPhotoListner != null;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        SendPhoto();
    }

    public void SendPhoto() {
        if (IsRunning()) {
            this.LOG.i("SendPhoto_step", String.valueOf(GetCurrentStep()));
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    StopForNextCommand();
                    SendMessage(307, String.valueOf(this.m_OneJob.shJobId));
                    break;
                case 2:
                    String string = this.m_Context.getString(this.R_STRING_ERROR_PRINTER_UNKNOWN);
                    if (this.m_ErrorString != null && !this.m_ErrorString.isEmpty()) {
                        string = this.m_ErrorString;
                    }
                    Stop();
                    SendMessage(RequestState.REQUEST_SEND_PHOTO_ERROR_DUETO_PRINTER, string);
                    break;
                case 3:
                    InitialPrinterVariable();
                    if (this.m_bDirectConnect) {
                        DecideNextStep(SettingStep.Step_GetNetworkInfoRequest);
                        break;
                    } else if (Authentication_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_AuthenticationResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 4:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStep(SettingStep.Step_GetNetworkInfoRequest);
                                break;
                            } else {
                                DecideNextStep(SettingStep.Step_Error);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 5:
                    if (Get_NetWork_Info_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetNetworkInfoResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 6:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(3, 0, SettingStep.Step_GetNetworkInfoResponseSuccess);
                                break;
                            } else {
                                DecideNextStep(SettingStep.Step_Error);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 7:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_AttrSSIDLength == -1) {
                                byte b = this.m_lpReadData[2];
                                this.m_AttrSSIDLength = b;
                                DecideNextStepAndPrepareReadBuff(b + 1, 0, null);
                                break;
                            } else if (this.m_AttrSSID == null) {
                                this.m_AttrSSID = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrSSIDLength);
                                if (this.m_lpReadData[this.m_AttrSSIDLength] == -1) {
                                    DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                    this.m_AttrSSIDLength = -1;
                                    this.m_AttrSSID = null;
                                    break;
                                } else {
                                    DecideNextStepAndPrepareReadBuff(4, 0, null);
                                    break;
                                }
                            } else if (this.m_AttrSecurityAlgorithm.byteValue() == -1) {
                                this.m_AttrSecurityAlgorithm = Byte.valueOf(this.m_lpReadData[3]);
                                DecideNextStepAndPrepareReadBuff(4, 0, null);
                                break;
                            } else if (this.m_AttrSecurityKeyLength == -1) {
                                byte b2 = this.m_lpReadData[3];
                                this.m_AttrSecurityKeyLength = b2;
                                DecideNextStepAndPrepareReadBuff(b2 + 1, 0, null);
                                break;
                            } else if (this.m_AttrSecurityKey == null) {
                                this.m_AttrSecurityKey = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrSecurityKeyLength);
                                DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                this.m_AttrSSIDLength = -1;
                                this.m_AttrSSID = null;
                                this.m_AttrSecurityAlgorithm = (byte) -1;
                                this.m_AttrSecurityKeyLength = -1;
                                this.m_AttrSecurityKey = null;
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 8:
                    if (Get_Printer_Status_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetPrinterStatusResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 9:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(17, 0, SettingStep.Step_GetPrinterStatusResponseSuccess);
                                break;
                            } else {
                                DecideNextStep(SettingStep.Step_Error);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 10:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_AttrPrinterStatusFlag == null) {
                                this.m_AttrPrinterStatusFlag = r0;
                                byte[] bArr = {this.m_lpReadData[3]};
                                this.m_AttrPrinterStatusFlag[1] = this.m_lpReadData[4];
                                this.m_AttrPrinterStatusFlag[2] = this.m_lpReadData[5];
                                this.m_AttrPrinterStatus = Byte.valueOf(this.m_lpReadData[10]);
                                this.m_AttrErrorType = Byte.valueOf(this.m_lpReadData[15]);
                                this.LOG.i("m_AttrPrinterStatusFlag", Integer.toHexString(this.m_AttrPrinterStatusFlag[0]) + " " + String.valueOf((int) this.m_AttrPrinterStatusFlag[1]) + " " + String.valueOf((int) this.m_AttrPrinterStatusFlag[2]));
                                this.LOG.e("m_AttrPrinterStatus", Integer.toHexString(this.m_AttrPrinterStatus.byteValue()));
                                this.LOG.i("m_AttrErrorType", Integer.toHexString(this.m_AttrErrorType.byteValue()));
                                this.LOG.i("m_lpReadData[16]", Integer.toHexString(this.m_lpReadData[16]));
                                if (this.m_lpReadData[16] != -1) {
                                    DecideNextStepAndPrepareReadBuff(3, 0, null);
                                    break;
                                } else {
                                    if (this.m_AttrPrinterStatus.byteValue() != 1) {
                                        if (HaveSendPhotoListener() ? this.m_SendPhotoListner.isQueueJobEmpty() : false) {
                                            SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_PRINTER_BUSY));
                                            DecideNextStep(SettingStep.Step_Error);
                                            break;
                                        }
                                    }
                                    if (ByteConvertUtility.CheckBit(this.m_AttrPrinterStatusFlag[0], Byte.MIN_VALUE) == 0) {
                                        this.m_AttrErrorDescriptionLength = 0;
                                        this.m_AttrErrorDescription = null;
                                        DecideNextStep(SettingStep.Step_PrepareCreateJobRequest);
                                        break;
                                    } else {
                                        SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_PRINTER_BUSY));
                                        DecideNextStep(SettingStep.Step_Error);
                                        break;
                                    }
                                }
                            } else if (this.m_AttrErrorDescriptionLength == -1) {
                                byte b3 = this.m_lpReadData[2];
                                this.m_AttrErrorDescriptionLength = b3;
                                DecideNextStepAndPrepareReadBuff(b3 + 1, 0, null);
                                break;
                            } else if (this.m_AttrErrorDescription == null) {
                                this.m_AttrErrorDescription = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrErrorDescriptionLength);
                                this.LOG.i("m_AttrErrorDescription", this.m_AttrErrorDescription);
                                if (this.m_AttrErrorDescription.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0001)) {
                                    SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0001));
                                    DecideNextStep(SettingStep.Step_Error);
                                    break;
                                } else {
                                    SetErrorMSG(this.m_AttrErrorDescription);
                                    DecideNextStep(SettingStep.Step_SendDataErrorDueToPrinter);
                                    break;
                                }
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 11:
                    if (this.m_imageData != null) {
                        this.m_OneJob.shJobId = 0;
                        this.m_OneJob.bFrmt = (byte) 1;
                        this.m_OneJob.shCopies = (short) this.m_iCopoes;
                        this.m_OneJob.lSize = this.m_imageData.length;
                        this.m_OneJob.bQlty = this.m_byteJobQTY;
                        this.m_OneJob.bType = (byte) 1;
                        this.m_OneJob.bMSize = this.m_byteMediaSize;
                        this.m_OneJob.bPrintLayout = this.m_bytePrintout;
                        this.m_OneJob.bTxtr = this.m_bTextTure;
                        this.m_OneJob.boDuplex = this.m_bDuplex;
                        this.m_offsetWrite = 0L;
                        this.m_OneJob.iTotal = 1;
                        this.m_OneJob.iMaskSize = 0;
                        this.m_OneJob.iTotalSize = 0;
                        this.m_OneJob.bSharpen = this.m_byteSharpen;
                        this.m_OneJob.boMaskColor = this.m_boMaskColor;
                        if (this.m_maskData != null) {
                            this.m_OneJob.iTotal = 2;
                            this.m_OneJob.iMaskSize = this.m_maskData.length;
                        }
                        if (this.m_duplexData != null) {
                            this.m_OneJob.iTotal = 2;
                            this.m_OneJob.iDuplexSize = this.m_duplexData.length;
                        }
                        int[] iArr = new int[this.m_OneJob.iTotal];
                        iArr[0] = (int) this.m_OneJob.lSize;
                        if (this.m_OneJob.iTotal > 1) {
                            iArr[1] = this.m_maskData != null ? this.m_OneJob.iMaskSize : 0;
                            iArr[2] = this.m_duplexData != null ? this.m_OneJob.iDuplexSize : 0;
                        }
                        this.m_OneJob.iTotalSize = GetTotalSize(this.m_OneJob.iTotal, iArr);
                        this.LOG.i(this.TAG, "m_OneJob.iTotalSize: " + this.m_OneJob.iTotalSize);
                        if (this.m_OneJob.iTotalSize < 10485760) {
                            DecideNextStep(SettingStep.Step_CreateJobRequest);
                            break;
                        } else {
                            SetErrorMSG(ErrorMSG.PHOTO_OVER_MAX_SIZE_1010.name());
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        }
                    } else {
                        Stop();
                        break;
                    }
                case 12:
                    if (Create_Job_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_CreateJobResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 13:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(8, 0, SettingStep.Step_CreateJobResponseSuccess);
                                break;
                            } else {
                                DecideNextStep(SettingStep.Step_Error);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 14:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_lpReadData[7] == -1) {
                                this.m_OneJob.shJobId = ByteConvertUtility.ByteToInt(this.m_lpReadData, 3, 4);
                                this.m_iJobId = this.m_OneJob.shJobId;
                                DecideNextStep(SettingStep.Step_StartJobRequest);
                                break;
                            } else {
                                DecideNextStep(SettingStep.Step_Error);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 15:
                    if (Start_Job_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_StartJobResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 16:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStep(SettingStep.Step_SendDataRequest);
                                break;
                            } else {
                                DecideNextStep(SettingStep.Step_Error);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 17:
                    if (this.m_OneJob.iTotalSize > 0) {
                        long j = this.m_OneJob.iTotalSize < 10485760 ? this.m_OneJob.iTotalSize : 0L;
                        this.LOG.i("Send data size: " + String.valueOf(j), "Step_SendDataRequest");
                        long Send_Data_Request = Send_Data_Request(j);
                        this.m_offsetWrite = this.m_offsetWrite + Send_Data_Request;
                        this.m_OneJob.iTotalSize = (int) (r0.iTotalSize - Send_Data_Request);
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_SendDataResponse);
                        break;
                    } else {
                        Stop();
                        break;
                    }
                case 18:
                    if (ReadResponse(15000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                if (this.m_OneJob.iTotalSize > 0) {
                                    DecideNextStep(SettingStep.Step_SendDataRequest);
                                    break;
                                } else {
                                    DecideNextStep(SettingStep.Step_Complete);
                                    break;
                                }
                            } else {
                                if (Integer.toHexString(this.m_lpReadData[2]).equals("42") && Integer.toHexString(this.m_lpReadData[3]).equals("6")) {
                                    SetErrorMSG(ErrorMSG.PHOTO_OVER_MAX_SIZE_1010.name());
                                }
                                this.LOG.i(this.TAG, "getError " + this.m_ErrorString);
                                DecideNextStep(SettingStep.Step_Error);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
            }
            if (IsConnectError()) {
                StopTimerOut();
                String GetErrorMSGConnectFail = GetErrorMSGConnectFail();
                if (this.m_ErrorString != null) {
                    GetErrorMSGConnectFail = this.m_ErrorString;
                }
                this.LOG.d(this.TAG, "strMSG: " + GetErrorMSGConnectFail);
                if (GetErrorMSGConnectFail.equals(this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0001))) {
                    SendMessage(RequestState.REQUEST_ERROR_0001, GetErrorMSGConnectFail);
                    return;
                }
                if (GetErrorMSGConnectFail.equals(this.m_Context.getString(this.R_STRING_ERROR_PRINTER_BUSY))) {
                    StopForNextCommand();
                    SendMessage(RequestState.REQUEST_PRINTER_BUSY_OR_PRINTING, GetErrorMSGConnectFail);
                    return;
                } else {
                    if (GetErrorMSGConnectFail.equals(ErrorMSG.PHOTO_OVER_MAX_SIZE_1010.name())) {
                        Stop();
                        SendMessage(RequestState.REQUEST_SEND_PHOTO_ERROR, GetErrorMSGConnectFail);
                        return;
                    }
                    Stop();
                    this.m_iResponseErrorTimes++;
                    if (this.m_iResponseErrorTimes < 5 ? Reconnection() : false) {
                        return;
                    }
                    SendMessage(RequestState.REQUEST_SEND_PHOTO_ERROR, GetErrorMSGConnectFail);
                    return;
                }
            }
            if (IsTimeoutError()) {
                Stop();
                String GetErrorMSGTimeOut = GetErrorMSGTimeOut();
                this.LOG.e("SendPhoto_IsTimeoutError_", "=" + String.valueOf(GetErrorMSGTimeOut));
                this.m_iResponseErrorTimes = this.m_iResponseErrorTimes + 1;
                if (this.m_iResponseErrorTimes < 10 ? Reconnection() : false) {
                    return;
                }
                SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_SendPhotoPrinbiz$1, reason: invalid class name */
    /* loaded from: classes.dex */
    public static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$hiti$printerprotocol$SettingStep;

        static {
            int[] iArr = new int[SettingStep.values().length];
            $SwitchMap$com$hiti$printerprotocol$SettingStep = iArr;
            try {
                iArr[SettingStep.Step_Complete.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_SendDataErrorDueToPrinter.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_AuthenticationRequest.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_AuthenticationResponse.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetNetworkInfoRequest.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetNetworkInfoResponse.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetNetworkInfoResponseSuccess.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusRequest.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusResponse.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusResponseSuccess.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_PrepareCreateJobRequest.ordinal()] = 11;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_CreateJobRequest.ordinal()] = 12;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_CreateJobResponse.ordinal()] = 13;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_CreateJobResponseSuccess.ordinal()] = 14;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_StartJobRequest.ordinal()] = 15;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_StartJobResponse.ordinal()] = 16;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_SendDataRequest.ordinal()] = 17;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_SendDataResponse.ordinal()] = 18;
            } catch (NoSuchFieldError unused18) {
            }
        }
    }

    public String GetAttrSSID() {
        return this.m_AttrSSID;
    }

    public String GetAttrSecurityKey() {
        return this.m_AttrSecurityKey;
    }

    public void SetMaskColor(byte b) {
        this.m_boMaskColor = b;
    }

    public byte GetMaskColor() {
        return this.m_boMaskColor;
    }

    public int GetCopies() {
        return this.m_iCopoes;
    }

    public void SetCopies(int i) {
        this.m_iCopoes = i;
    }

    public void SetTextTurePrint(boolean z) {
        if (z) {
            this.m_bTextTure = (byte) 1;
        }
        this.LOG.i("SetTextTurePrint_" + z, String.valueOf((int) this.m_bTextTure));
    }

    public void SetDuplex(boolean z) {
        if (z) {
            this.m_bDuplex = (byte) 1;
        }
    }

    public void SetMediaSize(byte b) {
        this.m_byteMediaSize = b;
    }

    public void SetPrintout(byte b) {
        this.m_bytePrintout = b;
    }

    public void SetMethodQTY(byte b) {
        this.m_byteJobQTY = b;
    }

    public void SetSharpenValue(byte b) {
        this.m_byteSharpen = b;
    }

    public int GetJobId() {
        if (this.m_OneJob != null) {
            this.LOG.e("SendPhoto_GetJobId", "oneJob=" + String.valueOf(this.m_OneJob.shJobId));
        } else {
            this.LOG.e("SendPhoto_GetJobId!!!", "oneJob=" + String.valueOf(this.m_OneJob));
        }
        return this.m_iJobId;
    }
}
