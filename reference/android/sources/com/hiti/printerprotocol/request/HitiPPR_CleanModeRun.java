package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.PrinterErrorCode;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.utility.ErrorMSG;
import com.hiti.utility.ByteConvertUtility;

/* loaded from: classes.dex */
public class HitiPPR_CleanModeRun extends HitiPPR_PrinterCommandNew {
    private int m_AttrCleanLength;
    private String m_AttrErrorDescription;
    private int m_AttrErrorDescriptionLength;
    private Byte m_AttrPrinterStatus;
    private byte[] m_AttrPrinterStatusFlag;
    boolean m_bCleanAsked;
    boolean m_bCoverOpenCheck;

    public HitiPPR_CleanModeRun(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_AttrPrinterStatusFlag = null;
        this.m_AttrPrinterStatus = (byte) -1;
        this.m_AttrErrorDescriptionLength = -1;
        this.m_AttrErrorDescription = null;
        this.m_AttrCleanLength = -1;
        this.m_bCleanAsked = false;
        this.m_bCoverOpenCheck = false;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        CheckPrintComplete();
    }

    public void SetCheckCoverOpen(boolean z) {
        this.m_bCoverOpenCheck = z;
    }

    public void CheckPrintComplete() {
        if (IsRunning()) {
            this.LOG.i("HitiPPR_CleanModeRun", String.valueOf(GetCurrentStep()));
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    StopForNextCommand();
                    SendMessage(RequestState.REQUEST_CLEAN_MODE_RUN, null);
                    break;
                case 2:
                    if (Authentication_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_AuthenticationResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 3:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                break;
                            } else {
                                DecideNextStep(SettingStep.Step_Error);
                                break;
                            }
                        } else {
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                case 4:
                    if (Get_Printer_Status_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetPrinterStatusResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 5:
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
                case 6:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_AttrPrinterStatusFlag == null) {
                                this.m_AttrPrinterStatusFlag = r0;
                                byte[] bArr = {this.m_lpReadData[3]};
                                this.m_AttrPrinterStatusFlag[1] = this.m_lpReadData[4];
                                this.m_AttrPrinterStatusFlag[2] = this.m_lpReadData[5];
                                this.m_AttrPrinterStatus = Byte.valueOf(this.m_lpReadData[10]);
                                this.LOG.e("m_AttrPrinterStatusFlag", "m_lpReadData[16]: " + ((int) this.m_lpReadData[16]));
                                if (this.m_lpReadData[16] != -1) {
                                    DecideNextStepAndPrepareReadBuff(3, 0, null);
                                    break;
                                } else {
                                    SetErrorMSG(ErrorMSG.NEED_COVER_OPEN_FOR_CLEAN_MODE_1009.name());
                                    DecideNextStep(SettingStep.Step_SendDataErrorDueToPrinter);
                                    break;
                                }
                            } else if (this.m_AttrErrorDescriptionLength == -1) {
                                byte b = this.m_lpReadData[2];
                                this.m_AttrErrorDescriptionLength = b;
                                DecideNextStepAndPrepareReadBuff(b + 1, 0, null);
                                break;
                            } else if (this.m_AttrErrorDescription == null) {
                                this.m_AttrErrorDescription = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrErrorDescriptionLength);
                                this.LOG.i("Printer error", String.valueOf(this.m_AttrErrorDescription));
                                if (this.m_bCoverOpenCheck) {
                                    if (CheckPrinterStatusCoverOpen(this.m_AttrPrinterStatusFlag)) {
                                        DecideNextStep(SettingStep.Step_Complete);
                                    } else {
                                        SetErrorMSG(ErrorMSG.NEED_COVER_OPEN_FOR_CLEAN_MODE_1009.name());
                                        DecideNextStep(SettingStep.Step_SendDataErrorDueToPrinter);
                                    }
                                } else if (CheckPrinterStatusNotBusy(this.m_AttrPrinterStatusFlag)) {
                                    if (!CheckPrinterStatusCoverOpen(this.m_AttrPrinterStatusFlag)) {
                                        SetErrorMSG(ErrorMSG.NEED_COVER_OPEN_FOR_CLEAN_MODE_1009.name());
                                        DecideNextStep(SettingStep.Step_SendDataErrorDueToPrinter);
                                    } else if (!this.m_AttrErrorDescription.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0100)) {
                                        SetErrorMSG(this.m_AttrErrorDescription);
                                        DecideNextStep(SettingStep.Step_SendDataErrorDueToPrinter);
                                    } else if (!this.m_bCleanAsked) {
                                        this.m_bCleanAsked = true;
                                        DecideNextStep(SettingStep.Step_CleanModeRunRequest);
                                    } else {
                                        DecideNextStep(SettingStep.Step_Complete);
                                    }
                                } else {
                                    try {
                                        sleep(500L);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                    DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                }
                                this.m_AttrPrinterStatusFlag = null;
                                this.m_AttrErrorDescriptionLength = -1;
                                this.m_AttrErrorDescription = null;
                                break;
                            }
                        } else {
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 7:
                    if (Clean_Mode_Run_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_CleanModeRunResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 8:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(3, 0, SettingStep.Step_CleanModeRunResponseSuccess);
                                break;
                            } else {
                                DecideNextStep(SettingStep.Step_Error);
                                break;
                            }
                        } else {
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                case 9:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_AttrCleanLength == -1) {
                                byte b2 = this.m_lpReadData[2];
                                this.m_AttrCleanLength = b2;
                                DecideNextStepAndPrepareReadBuff(b2, 0, null);
                                break;
                            } else {
                                DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                break;
                            }
                        } else {
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                case 10:
                    String string = this.m_Context.getString(this.R_STRING_ERROR_PRINTER_UNKNOWN);
                    if (this.m_ErrorString != null) {
                        string = this.m_ErrorString;
                    }
                    SendMessage(RequestState.REQUEST_CLEAN_MODE_RUN_ERROR_DUETO_PRINTER, string);
                    Stop();
                    break;
            }
            if (IsConnectError()) {
                StopTimerOut();
                Stop();
                String GetErrorMSGConnectFail = GetErrorMSGConnectFail();
                if (this.m_ErrorString != null) {
                    GetErrorMSGConnectFail = this.m_ErrorString;
                }
                SendMessage(RequestState.REQUEST_CLEAN_MODE_RUN_ERROR, GetErrorMSGConnectFail);
                return;
            }
            if (IsTimeoutError()) {
                Stop();
                SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_CleanModeRun$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_AuthenticationRequest.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_AuthenticationResponse.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusRequest.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusResponse.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusResponseSuccess.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_CleanModeRunRequest.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_CleanModeRunResponse.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_CleanModeRunResponseSuccess.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_SendDataErrorDueToPrinter.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
        }
    }

    private boolean CheckPrinterStatusCoverOpen(byte[] bArr) {
        this.LOG.i("CheckPrinterStatusCoverOpen", "" + ((int) bArr[2]));
        return ByteConvertUtility.CheckBit(bArr[2], (byte) 8) != 0;
    }

    private boolean CheckPrinterStatusNotBusy(byte[] bArr) {
        this.LOG.i("CheckPrinterStatusNotBusy", "" + ((int) bArr[0]));
        return ByteConvertUtility.CheckBit(bArr[0], Byte.MIN_VALUE) == 0;
    }
}
