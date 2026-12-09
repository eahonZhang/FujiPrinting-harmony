package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;

/* loaded from: classes.dex */
public class HitiPPR_SetWifiSetting extends HitiPPR_PrinterCommand {
    private String m_AttrSSID;
    private String m_AttrSecurityKey;

    public HitiPPR_SetWifiSetting(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_AttrSSID = "";
        this.m_AttrSecurityKey = "";
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        ConfigureNetworkInfo();
    }

    public void ConfigureNetworkInfo() {
        if (IsRunning()) {
            int i = AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()];
            if (i == 1) {
                SendMessage(RequestState.REQUEST_SET_WIFI_SETTING, null);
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
                    } else if (Configure_NetWork_Setting_Request(this.m_AttrSSID, this.m_AttrSecurityKey)) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_ConfigureNetworkSettingResponse);
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                    }
                } else if (ReadResponse(5000)) {
                    if (IsReadComplete()) {
                        if (CheckCommandSuccess()) {
                            DecideNextStep(SettingStep.Step_ConfigureNetworkSettingRequest);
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
                StopTimerOut();
                SendMessage(RequestState.REQUEST_SET_WIFI_SETTING_ERROR, GetErrorMSGConnectFail());
                Stop();
            } else if (IsTimeoutError()) {
                SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut());
                Stop();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_SetWifiSetting$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_ConfigureNetworkSettingRequest.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_ConfigureNetworkSettingResponse.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
        }
    }

    public void SetSSID(String str) {
        this.m_AttrSSID = str;
    }

    public void SetPassword(String str) {
        this.m_AttrSecurityKey = str;
    }

    public String GetSSID() {
        return this.m_AttrSSID;
    }

    public String GetPassword() {
        return this.m_AttrSecurityKey;
    }
}
