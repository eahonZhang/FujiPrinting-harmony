package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.utility.ByteConvertUtility;

/* loaded from: classes.dex */
public class HitiPPR_GetUnCleanNumber extends HitiPPR_PrinterCommandNew {
    private int m_AttrCleanLength;
    private int m_AttrUnCleanNumber;

    public HitiPPR_GetUnCleanNumber(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_AttrUnCleanNumber = -1;
        this.m_AttrCleanLength = -1;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        CheckUnCleanNuber();
    }

    public void CheckUnCleanNuber() {
        this.LOG.i("CheckUnCleanNuber", "" + GetCurrentStep());
        if (IsRunning()) {
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    StopForNextCommand();
                    SendMessage(RequestState.REQUEST_GET_UN_CLEAN_NUMBER, String.valueOf(this.m_AttrUnCleanNumber));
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
                                DecideNextStep(SettingStep.Step_GetUnCleanNumberRequest);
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
                case 4:
                    if (Get_UnClean_Number_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetUnCleanNumberResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 5:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(3, 0, SettingStep.Step_GetUnCleanNumberResponseSuccess);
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
                            if (this.m_AttrCleanLength == -1) {
                                this.m_AttrCleanLength = this.m_lpReadData[2];
                                this.LOG.i("m_AttrCleanLength", "" + this.m_AttrCleanLength);
                                DecideNextStepAndPrepareReadBuff(this.m_AttrCleanLength, 0, null);
                                break;
                            } else {
                                byte b = this.m_lpReadData[0];
                                this.LOG.i("Get Clean Flag", "" + ((int) b));
                                if ((b & 128) == 0 && this.m_AttrUnCleanNumber == -1) {
                                    int ByteToInt = ByteConvertUtility.ByteToInt(this.m_lpReadData, 3, 4);
                                    this.LOG.i("iUnCleanFrame", "" + ByteToInt);
                                    if (ByteToInt != -1) {
                                        this.m_AttrUnCleanNumber = ByteToInt / 4;
                                        DecideNextStep(SettingStep.Step_Complete);
                                        break;
                                    }
                                }
                            }
                        }
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
            }
            if (IsConnectError()) {
                StopTimerOut();
                Stop();
                GetErrorMSGConnectFail();
                if (this.m_ErrorString != null) {
                    String str = this.m_ErrorString;
                }
                SendMessage(RequestState.REQUEST_GET_UN_CLEAN_NUMBER_ERROR, "error");
                return;
            }
            if (IsTimeoutError()) {
                Stop();
                GetErrorMSGTimeOut();
                SendMessage(RequestState.REQUEST_GET_UN_CLEAN_NUMBER_ERROR, "error");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_GetUnCleanNumber$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetUnCleanNumberRequest.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetUnCleanNumberResponse.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetUnCleanNumberResponseSuccess.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }

    public int GetUnCleanNumber() {
        return this.m_AttrUnCleanNumber;
    }
}
