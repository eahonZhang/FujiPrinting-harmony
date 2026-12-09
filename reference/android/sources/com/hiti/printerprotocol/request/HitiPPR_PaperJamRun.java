package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.PrinterErrorCode;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.utility.ErrorMSG;
import com.hiti.utility.ByteConvertUtility;

/* loaded from: classes.dex */
public class HitiPPR_PaperJamRun extends HitiPPR_PrinterCommandNew {
    private String m_AttrErrorDescription;
    private int m_AttrErrorDescriptionLength;
    private int m_AttrPaperJamLength;
    private byte[] m_AttrPrinterStatusFlag;
    private boolean m_bEjectJamDone;

    public HitiPPR_PaperJamRun(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_AttrPrinterStatusFlag = null;
        this.m_AttrErrorDescriptionLength = -1;
        this.m_AttrErrorDescription = null;
        this.m_AttrPaperJamLength = -1;
        this.m_bEjectJamDone = false;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        PaperJamRun();
    }

    public void PaperJamRun() {
        if (IsRunning()) {
            this.LOG.i("PaperJamRun", String.valueOf(GetCurrentStep()));
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    SendMessage(RequestState.REQUEST_PAPER_JAM_RUN, null);
                    StopForNextCommand();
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
                                this.LOG.i("m_AttrPrinterStatusFlag[0]", String.valueOf((int) this.m_AttrPrinterStatusFlag[0]));
                                this.LOG.i("m_AttrPrinterStatusFlag[1]", String.valueOf((int) this.m_AttrPrinterStatusFlag[1]));
                                this.LOG.i("m_AttrPrinterStatusFlag[2]", String.valueOf((int) this.m_AttrPrinterStatusFlag[2]));
                                if (this.m_lpReadData[16] != -1) {
                                    DecideNextStepAndPrepareReadBuff(3, 0, null);
                                    break;
                                } else {
                                    SetErrorMSG(ErrorMSG.NEED_COVER_OPEN_FOR_EJECT_JAM_1008.name());
                                    DecideNextStep(SettingStep.Step_SendDataErrorDueToPrinter);
                                    break;
                                }
                            } else if (this.m_AttrErrorDescriptionLength == -1) {
                                byte b = this.m_lpReadData[2];
                                this.m_AttrErrorDescriptionLength = b;
                                DecideNextStepAndPrepareReadBuff(b + 1, 0, null);
                                break;
                            } else if (this.m_AttrErrorDescription == null) {
                                String ByteToString = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrErrorDescriptionLength);
                                this.m_AttrErrorDescription = ByteToString;
                                SetErrorMSG(ByteToString);
                                this.LOG.i("Printer error, eject jam done: " + this.m_bEjectJamDone, String.valueOf(this.m_AttrErrorDescription));
                                if (!CheckPrinterStatusNotBusy(this.m_AttrPrinterStatusFlag)) {
                                    try {
                                        sleep(500L);
                                    } catch (InterruptedException e) {
                                        e.printStackTrace();
                                    }
                                    DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                } else if (!CheckPrinterStatusCoverOpen(this.m_AttrPrinterStatusFlag)) {
                                    SetErrorMSG(ErrorMSG.NEED_COVER_OPEN_FOR_EJECT_JAM_1008.name());
                                    DecideNextStep(SettingStep.Step_SendDataErrorDueToPrinter);
                                } else if (!this.m_bEjectJamDone) {
                                    this.m_bEjectJamDone = true;
                                    DecideNextStep(SettingStep.Step_PaperJamRunRequest);
                                } else if (this.m_AttrErrorDescription.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0100)) {
                                    DecideNextStep(SettingStep.Step_Complete);
                                } else {
                                    DecideNextStep(SettingStep.Step_SendDataErrorDueToPrinter);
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
                    if (Paper_Jam_Run_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_PaperJamRunResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 8:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(3, 0, SettingStep.Step_PaperJamRunResponseSuccess);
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
                            if (this.m_AttrPaperJamLength == -1) {
                                byte b2 = this.m_lpReadData[2];
                                this.m_AttrPaperJamLength = b2;
                                DecideNextStepAndPrepareReadBuff(b2, 0, null);
                                break;
                            } else if (this.m_lpReadData[1] == -32 && this.m_lpReadData[2] == 52 && CheckPrinterStatusNotBusy(this.m_lpReadData)) {
                                DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                break;
                            }
                        }
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 10:
                    String string = this.m_Context.getString(this.R_STRING_ERROR_PRINTER_UNKNOWN);
                    if (this.m_ErrorString != null) {
                        string = this.m_ErrorString;
                    }
                    SendMessage(RequestState.REQUEST_PAPER_JAM_RUN_ERROR_DUETO_PRINTER, string);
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
                SendMessage(RequestState.REQUEST_PAPER_JAM_RUN_ERROR, GetErrorMSGConnectFail);
                return;
            }
            if (IsTimeoutError()) {
                Stop();
                SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_PaperJamRun$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_PaperJamRunRequest.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_PaperJamRunResponse.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_PaperJamRunResponseSuccess.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_SendDataErrorDueToPrinter.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
        }
    }

    private boolean CheckPrinterStatusPaperJam(byte[] bArr) {
        this.LOG.i("CheckPrinterStatusPaperJam", "" + ((int) bArr[1]));
        return ByteConvertUtility.CheckBit(bArr[1], (byte) 2) != 0;
    }

    private boolean CheckPrinterStatusCoverOpen(byte[] bArr) {
        this.LOG.i("CheckPrinterStatusCoverOpen", "" + ((int) bArr[2]));
        return ByteConvertUtility.CheckBit(bArr[2], (byte) 8) != 0;
    }

    private boolean CheckPrinterStatusNotBusy(byte[] bArr) {
        this.LOG.i("CheckPrinterStatusNotBusy", "" + ((int) bArr[0]));
        return ByteConvertUtility.CheckBit(bArr[0], Byte.MIN_VALUE) == 0;
    }

    public static boolean IsPaperJamErrorType(String str) {
        if (str == null) {
            return false;
        }
        return str.contains("050") || str.contains("051") || str.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0301) || str.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0600);
    }
}
