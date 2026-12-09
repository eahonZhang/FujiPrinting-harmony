package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.utility.ByteConvertUtility;

/* loaded from: classes.dex */
public class HitiPPR_SetWifiModeSetting extends HitiPPR_PrinterCommandNew {
    private static final int AP_MODE = 0;
    private static final int INFRA_MODE = 1;
    private String m_AttrSSID;
    private String m_AttrSecurityKey;
    private int m_iConnMode;

    public HitiPPR_SetWifiModeSetting(Context context, String str, int i, int i2, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_AttrSSID = "";
        this.m_AttrSecurityKey = "";
        this.m_iConnMode = i2;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        ConfigureNetworkInfo();
    }

    public void ConfigureNetworkInfo() {
        this.LOG.i("ConfigureNetworkInfo", "" + GetCurrentStep());
        if (IsRunning()) {
            int i = AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()];
            if (i == 1) {
                SendMessage(RequestState.REQUEST_SET_WIFI_MODE_SETTING, null);
                StopForNextCommand();
            } else if (i != 2) {
                if (i != 3) {
                    if (i != 4) {
                        if (i == 5) {
                            if (ReadResponse(5000)) {
                                this.LOG.e("Step_ConfigureNetworkSettingResponse", ByteConvertUtility.ByteToString(this.m_lpReadData, 0, 4));
                                if (IsReadComplete()) {
                                    if (CheckCommandSuccess()) {
                                        this.LOG.e("ChangeOK", "OK");
                                        DecideNextStep(SettingStep.Step_Complete);
                                    } else {
                                        this.LOG.e("ChangeFail", "Fail");
                                        DecideNextStep(SettingStep.Step_Error);
                                    }
                                }
                            } else {
                                DecideErrorStatus();
                            }
                        }
                    } else if (this.m_iConnMode == 1) {
                        if (Configure_Infra_NetWork_Setting_Request(1, this.m_AttrSSID, this.m_AttrSecurityKey)) {
                            DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_ConfigureNetworkSettingResponse);
                        } else {
                            DecideNextStep(SettingStep.Step_Error);
                        }
                    } else if (Configure_AP_NetWork_Setting_Request(0)) {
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
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_SetWifiModeSetting$1, reason: invalid class name */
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

    public String getSSID() {
        return this.m_AttrSSID;
    }

    public String getPassword() {
        return this.m_AttrSecurityKey;
    }
}
