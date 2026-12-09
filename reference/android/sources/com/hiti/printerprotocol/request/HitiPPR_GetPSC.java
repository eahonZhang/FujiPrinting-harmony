package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.PrinterErrorCode;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.WirelessType;
import com.hiti.printerprotocol.utility.PrinterInfo;
import com.hiti.utility.ByteConvertUtility;
import java.util.ArrayList;
import java.util.HashMap;

/* loaded from: classes.dex */
public class HitiPPR_GetPSC extends HitiPPR_PrinterCommandNew {
    String TAG;
    ArrayList<Byte> mFrameTypeList;
    private byte m_AttrCurrentMediaSize;
    private String m_AttrErrorDescription;
    private int m_AttrErrorDescriptionLength;
    private int m_AttrPrintFrameLength;
    private long m_AttrPrintFrameNumber;
    private Byte m_AttrPrinterStatus;
    private byte[] m_AttrPrinterStatusFlag;
    private Boolean m_AttrTexturePrint;
    private String m_Err001;
    boolean m_bCheckCapabilty;
    private boolean m_bCopiesPlus;
    private boolean m_bCpAttrGet;
    private boolean m_bNext;
    private byte m_byteJobStatus;
    private int m_iCopiesOfJob;
    HashMap<String, Integer> m_iFrameCountList;
    private int m_iJobId;
    private int m_iLastCopies;
    private int m_iTypeCnt;
    private String m_strChooseMediaSize;
    private String m_strProductIDString;

    public HitiPPR_GetPSC(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_AttrPrinterStatusFlag = null;
        this.m_AttrPrinterStatus = (byte) -1;
        this.m_AttrErrorDescriptionLength = -1;
        this.m_AttrErrorDescription = null;
        this.m_bCheckCapabilty = false;
        this.m_AttrCurrentMediaSize = (byte) -1;
        this.m_AttrTexturePrint = null;
        this.m_strChooseMediaSize = null;
        this.m_iJobId = -1;
        this.m_byteJobStatus = (byte) -1;
        this.m_iCopiesOfJob = -1;
        this.m_iLastCopies = 0;
        this.m_bCpAttrGet = false;
        this.m_bNext = false;
        this.m_Err001 = null;
        this.m_AttrPrintFrameLength = -1;
        this.m_AttrPrintFrameNumber = -1L;
        this.m_iTypeCnt = -1;
        this.m_strProductIDString = null;
        this.m_bCopiesPlus = false;
        this.m_iFrameCountList = null;
        this.mFrameTypeList = null;
        this.TAG = "HitiPPR_GetPSC";
        this.LOG.i(this.TAG, "Construct");
    }

    private void InitialVariable() {
        this.m_AttrPrinterStatusFlag = null;
        this.m_AttrPrinterStatus = (byte) -1;
        this.m_AttrErrorDescriptionLength = -1;
        this.m_AttrErrorDescription = null;
        this.m_AttrCurrentMediaSize = (byte) -1;
        this.m_AttrTexturePrint = null;
        this.m_AttrPrintFrameLength = -1;
        this.m_AttrPrintFrameNumber = -1L;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        GetPrinterStatusAndCapability();
    }

    public void GetPrinterStatusAndCapability() {
        if (IsRunning()) {
            this.LOG.i("HitiPPR_GetPSC step: ", String.valueOf(GetCurrentStep()));
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    SendMessage(RequestState.REQUEST_GET_PRINT_STAUTS, this.m_Context.getString(this.R_STRING_PRINT_DONE));
                    StopForNextCommand();
                    break;
                case 2:
                    String string = this.m_Context.getString(this.R_STRING_ERROR_PRINTER_UNKNOWN);
                    if (this.m_ErrorString != null) {
                        string = this.m_ErrorString;
                    }
                    SendMessage(RequestState.REQUEST_SEND_PHOTO_ERROR_DUETO_PRINTER, string);
                    Stop();
                    break;
                case 3:
                    InitialVariable();
                    if (this.m_bDirectConnect) {
                        if (this.m_bCheckCapabilty) {
                            DecideNextStep(SettingStep.Step_GetPrinterCapabilitiesRequest);
                            break;
                        } else {
                            DecideNextStep(SettingStep.Step_GetJobStatusRequest);
                            break;
                        }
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
                                if (this.m_bCheckCapabilty) {
                                    DecideNextStep(SettingStep.Step_GetPrinterCapabilitiesRequest);
                                    break;
                                } else {
                                    DecideNextStep(SettingStep.Step_GetJobStatusRequest);
                                    break;
                                }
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
                    int i = this.m_iJobId;
                    if (i == -1) {
                        DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                        break;
                    } else if (Get_Job_Status_Request(i)) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetJobStatusResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 6:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(5, 0, SettingStep.Step_GetJobStatusResponseSuccess);
                                break;
                            } else if (this.m_lpReadData[2] == 66 && this.m_lpReadData[3] == 2) {
                                this.m_bNext = true;
                                DecideNextStep(SettingStep.Step_GetPrintFrameRequest);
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
                            if (this.m_byteJobStatus == -1) {
                                this.m_byteJobStatus = this.m_lpReadData[3];
                                if (this.m_lpReadData[4] != -1) {
                                    this.m_bCpAttrGet = true;
                                    DecideNextStepAndPrepareReadBuff(12, 0, null);
                                    break;
                                }
                            }
                            this.LOG.d(this.TAG, "m_bCpAttrGet " + this.m_bCpAttrGet);
                            if (this.m_bCpAttrGet) {
                                this.m_bCpAttrGet = false;
                                this.m_iCopiesOfJob = ByteConvertUtility.ByteToInt(this.m_lpReadData, 3, 4);
                                this.LOG.d(this.TAG, "m_iCopiesOfJob/m_iLastCopies " + this.m_iCopiesOfJob + "/" + this.m_iLastCopies);
                                int i2 = this.m_iCopiesOfJob;
                                if (i2 > 0 && i2 == this.m_iLastCopies + 1) {
                                    this.m_iLastCopies = i2;
                                    this.m_bCopiesPlus = true;
                                    DecideNextStep(SettingStep.Step_GetPrintFrameRequest);
                                    break;
                                } else {
                                    DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                    break;
                                }
                            } else {
                                DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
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
                                if (this.m_lpReadData[16] != -1) {
                                    DecideNextStepAndPrepareReadBuff(3, 0, null);
                                    break;
                                } else {
                                    try {
                                        sleep(1000L);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                    if (this.m_AttrPrinterStatus.byteValue() != 1) {
                                        if (this.m_byteJobStatus != Byte.MIN_VALUE) {
                                            SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_PRINTER_BUSY));
                                        } else {
                                            SetErrorMSG(this.m_Context.getString(this.R_STRING_PRINT_BUSY));
                                        }
                                        DecideNextStep(SettingStep.Step_Error);
                                        break;
                                    } else if (ByteConvertUtility.CheckBit(this.m_AttrPrinterStatusFlag[0], Byte.MIN_VALUE) == 0) {
                                        this.m_AttrErrorDescriptionLength = -1;
                                        this.m_AttrErrorDescription = null;
                                        DecideNextStep(SettingStep.Step_Complete);
                                        break;
                                    } else {
                                        if (this.m_byteJobStatus != Byte.MIN_VALUE) {
                                            SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_PRINTER_BUSY));
                                        } else {
                                            SetErrorMSG(this.m_Context.getString(this.R_STRING_PRINT_BUSY));
                                        }
                                        DecideNextStep(SettingStep.Step_Error);
                                        break;
                                    }
                                }
                            } else if (this.m_AttrErrorDescriptionLength == -1) {
                                byte b = this.m_lpReadData[2];
                                this.m_AttrErrorDescriptionLength = b;
                                DecideNextStepAndPrepareReadBuff(b + 1, 0, null);
                                break;
                            } else if (this.m_AttrErrorDescription == null) {
                                String ByteToString = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrErrorDescriptionLength);
                                this.m_AttrErrorDescription = ByteToString;
                                if (ByteToString.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0001)) {
                                    this.LOG.e("Err0001_JobStatus", Integer.toHexString(this.m_AttrPrinterStatus.byteValue()));
                                    if (this.m_byteJobStatus == Byte.MIN_VALUE) {
                                        String string2 = this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0001);
                                        this.m_Err001 = string2;
                                        SetErrorMSG(string2);
                                        DecideNextStep(SettingStep.Step_Error);
                                        break;
                                    } else {
                                        SetErrorMSG(this.m_Context.getString(this.R_STRING_PRINT_BUSY));
                                        DecideNextStep(SettingStep.Step_Error);
                                        break;
                                    }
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
                    if (Get_Printer_Capabilities_For_QuickPrint_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetPrinterCapabilitiesResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 12:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(5, 0, SettingStep.Step_GetPrinterCapabilitiesResponseSuccess);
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
                case 13:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_AttrCurrentMediaSize == -1) {
                                this.m_AttrCurrentMediaSize = this.m_lpReadData[3];
                                DecideNextStepAndPrepareReadBuff(5, 0, null);
                                break;
                            } else if (this.m_AttrTexturePrint == null) {
                                if (this.m_lpReadData[3] == 1) {
                                    this.m_AttrTexturePrint = true;
                                }
                                String str = this.m_strChooseMediaSize;
                                if (str != null) {
                                    if (this.m_strProductIDString.equals(WirelessType.TYPE_P530D)) {
                                        str = "6x8";
                                    }
                                    this.LOG.i(this.TAG, "strMediaSize: " + this.m_strChooseMediaSize);
                                    if (!str.equals(GetPrinterMediaSize(this.m_AttrCurrentMediaSize))) {
                                        Stop();
                                        SendMessage(RequestState.REQUEST_PAPER_NOT_MATCH, this.m_Context.getString(this.R_STRING_SIZE_NOT_MATCH));
                                        break;
                                    }
                                }
                                DecideNextStep(SettingStep.Step_GetJobStatusRequest);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 14:
                    if (this.m_iFrameCountList == null) {
                        this.m_iFrameCountList = new HashMap<>();
                    }
                    this.LOG.i(this.TAG, "PID: " + this.m_strProductIDString);
                    String str2 = this.m_strProductIDString;
                    if (str2 != null) {
                        this.mFrameTypeList = PrinterInfo.SetFrameType(str2);
                    }
                    GetPrintFrameCount();
                    break;
                case 15:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(3, 0, SettingStep.Step_GetPrintFrameResponseSuccess);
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
                case 16:
                    this.LOG.v("m_bNext: ", String.valueOf(this.m_bNext));
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            int i3 = this.m_AttrPrintFrameLength;
                            if (i3 != -1) {
                                if (this.m_AttrPrintFrameNumber == -1) {
                                    if (i3 == 7) {
                                        long ByteToLong = ByteConvertUtility.ByteToLong(this.m_lpReadData, 3, 4);
                                        this.m_AttrPrintFrameNumber = ByteToLong;
                                        int GetPrinterPageNumber = GetPrinterPageNumber(this.m_strProductIDString, ByteToLong);
                                        if (GetPrinterPageNumber > 0) {
                                            String GetFrameName = PrinterInfo.GetFrameName(this.m_Context, this.mFrameTypeList.get(0).byteValue());
                                            this.m_iFrameCountList.put(GetFrameName, Integer.valueOf(GetPrinterPageNumber));
                                            this.mFrameTypeList.remove(0);
                                            this.LOG.v("m_iFrameCountList: ", String.valueOf(this.m_iFrameCountList));
                                            if (String.valueOf(GetFrameName).equals(this.m_strChooseMediaSize) && this.m_bCopiesPlus) {
                                                this.m_bCopiesPlus = false;
                                                SendMessage(RequestState.REQUEST_CHECK_COPIES, String.valueOf(GetPrinterPageNumber));
                                            }
                                        }
                                        this.m_AttrPrintFrameNumber = -1L;
                                        this.m_AttrPrintFrameLength = -1;
                                        if (this.mFrameTypeList.size() > 0) {
                                            this.mFrameTypeList.remove(0);
                                        }
                                        if (this.mFrameTypeList.size() > 0) {
                                            GetPrintFrameCount();
                                            break;
                                        } else if (this.m_bNext) {
                                            this.m_bNext = false;
                                            SendMessage(RequestState.REQUEST_QUICK_PRINT_NEXT, String.valueOf(this.m_iFrameCountList.get(this.m_strChooseMediaSize)));
                                            StopForNextCommand();
                                            break;
                                        } else {
                                            SendMessage(RequestState.REQUEST_GPS_TOTAL_PRINTED_COUNT, null);
                                            DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                            break;
                                        }
                                    } else {
                                        DecideNextStep(SettingStep.Step_Error);
                                        break;
                                    }
                                }
                            } else {
                                int i4 = (this.m_lpReadData[1] << 8) | this.m_lpReadData[2];
                                this.m_AttrPrintFrameLength = i4;
                                DecideNextStepAndPrepareReadBuff(i4, 0, null);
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
                this.LOG.i("GetPSC_IsConnectError", String.valueOf(GetErrorMSGConnectFail));
                if (GetErrorMSGConnectFail.equals(this.m_Context.getString(this.R_STRING_ERROR_PRINTER_BUSY)) || GetErrorMSGConnectFail.equals(this.m_Context.getString(this.R_STRING_PRINT_BUSY))) {
                    StopForNextCommand();
                    SendMessage(RequestState.REQUEST_PRINTER_BUSY_OR_PRINTING, GetErrorMSGConnectFail);
                    return;
                } else {
                    if (GetErrorMSGConnectFail.equals(this.m_Context.getString(this.R_STRING_ERROR_PRINTER_0001))) {
                        Stop();
                        SendMessage(RequestState.REQUEST_ERROR_0001, GetErrorMSGConnectFail);
                        return;
                    }
                    this.LOG.i("m_iResponseErrorTimes", String.valueOf(this.m_iResponseErrorTimes));
                    this.m_iResponseErrorTimes++;
                    if (this.m_iResponseErrorTimes < 10 ? Reconnection() : false) {
                        return;
                    }
                    Stop();
                    SendMessage(RequestState.REQUEST_GET_PRINT_STAUTS_ERROR, GetErrorMSGConnectFail);
                    return;
                }
            }
            if (IsTimeoutError()) {
                this.m_iResponseErrorTimes++;
                if (this.m_iResponseErrorTimes < 10) {
                    Reconnection();
                }
                if (Reconnection()) {
                    return;
                }
                Stop();
                SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_GetPSC$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetJobStatusRequest.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetJobStatusResponse.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetJobStatusResponseSuccess.ordinal()] = 7;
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesRequest.ordinal()] = 11;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesResponse.ordinal()] = 12;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesResponseSuccess.ordinal()] = 13;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrintFrameRequest.ordinal()] = 14;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrintFrameResponse.ordinal()] = 15;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrintFrameResponseSuccess.ordinal()] = 16;
            } catch (NoSuchFieldError unused16) {
            }
        }
    }

    private String GetPrinterMediaSize(byte b) {
        return b == 1 ? "4x6" : b == 2 ? "5x7" : b == 3 ? "6x8" : b == 4 ? "6x9" : b == 5 ? "2x3" : this.m_strProductIDString.equals(WirelessType.TYPE_P530D) ? "6x8" : "4x6";
    }

    public String GetPrinterMediaSize() {
        return GetPrinterMediaSize(this.m_AttrCurrentMediaSize);
    }

    public String getSetPaperSize() {
        return this.m_strChooseMediaSize;
    }

    public void setPaperSize(String str) {
        this.m_strChooseMediaSize = str;
    }

    public void setNowJobId(int i) {
        this.m_iJobId = i;
    }

    public void setLastCopies(int i) {
        this.m_iLastCopies = i;
    }

    public byte GetNowJobIdState() {
        return this.m_byteJobStatus;
    }

    public int GetLastCopies() {
        return this.m_iLastCopies;
    }

    public HashMap<String, Integer> GetTotalPrintedFrame() {
        return this.m_iFrameCountList;
    }

    public void setProductID(String str) {
        this.m_strProductIDString = str;
    }

    private void GetPrintFrameCount() {
        ArrayList<Byte> arrayList;
        this.LOG.i("Get_PSC", "GetPrintFrameCount");
        if (this.m_strProductIDString == null || (arrayList = this.mFrameTypeList) == null || arrayList.isEmpty()) {
            return;
        }
        if (Get_Print_Frame_Or_Page_Request(this.mFrameTypeList.get(0).byteValue())) {
            DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetPrintFrameResponse);
        } else {
            DecideNextStep(SettingStep.Step_Error);
        }
    }
}
