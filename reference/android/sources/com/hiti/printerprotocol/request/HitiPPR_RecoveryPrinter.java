package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.printercommand.Job;

/* loaded from: classes.dex */
public class HitiPPR_RecoveryPrinter extends HitiPPR_PrinterCommand {
    Job mJob;
    private boolean m_boSilent;

    public HitiPPR_RecoveryPrinter(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_boSilent = false;
        this.mJob = null;
    }

    public void putJob(Job job) {
        if (job != null) {
            this.mJob = job;
        }
    }

    public Job getJob() {
        return this.mJob;
    }

    public void SetSilentMode() {
        this.m_boSilent = true;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        RecoveryPrinter();
    }

    public void RecoveryPrinter() {
        if (IsRunning()) {
            this.LOG.d("RecoveryPrinter", "step: " + GetCurrentStep());
            int i = AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()];
            if (i == 1) {
                SendMessage(305, null);
                StopForNextCommand();
            } else if (i != 2) {
                if (i != 3) {
                    if (i != 4) {
                        if (i == 5) {
                            if (ReadResponse(5000)) {
                                if (IsReadComplete()) {
                                    if (CheckCommandSuccess()) {
                                        DecideNextStep(SettingStep.Step_Complete);
                                    } else {
                                        DecideNextStep(SettingStep.Step_Error);
                                    }
                                }
                            } else {
                                DecideErrorStatus();
                            }
                        }
                    } else if (Error_Recovery_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_RecoveryPrinterResponse);
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                    }
                } else if (ReadResponse(5000)) {
                    if (IsReadComplete()) {
                        if (CheckCommandSuccess()) {
                            DecideNextStep(SettingStep.Step_RecoveryPrinterRequest);
                        } else {
                            DecideNextStep(SettingStep.Step_Error);
                        }
                    }
                } else {
                    DecideErrorStatus();
                }
            } else if (Authentication_Request()) {
                DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_AuthenticationResponse);
            } else {
                DecideNextStep(SettingStep.Step_Error);
            }
            if (IsConnectError()) {
                if (this.m_boSilent) {
                    SendMessage(RequestState.REQUEST_RECOVERY_PRINTER_ERROR, null);
                    Stop();
                    return;
                }
                StopTimerOut();
                String GetErrorMSGConnectFail = GetErrorMSGConnectFail();
                if (this.m_ErrorString != null) {
                    GetErrorMSGConnectFail = this.m_ErrorString;
                }
                SendMessage(RequestState.REQUEST_RECOVERY_PRINTER_ERROR, GetErrorMSGConnectFail);
                Stop();
                return;
            }
            if (IsTimeoutError()) {
                if (this.m_boSilent) {
                    SendMessage(RequestState.REQUEST_RECOVERY_PRINTER_ERROR, null);
                    Stop();
                } else {
                    SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut());
                    Stop();
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_RecoveryPrinter$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_RecoveryPrinterRequest.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_RecoveryPrinterResponse.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
        }
    }
}
