package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.utility.ByteConvertUtility;
import io.netty.handler.codec.memcache.binary.BinaryMemcacheOpcodes;

/* loaded from: classes.dex */
public class HitiPPR_SetAutoPowerOff extends HitiPPR_PrinterCommand {
    private byte[] m_bAutoPowerOffSeconds;

    /* loaded from: classes.dex */
    public enum AUTO_POWER_OFF {
        OFF,
        OFF_30_SECONDS,
        OFF_01_MINUTE,
        OFF_02_MINUTES,
        OFF_03_MINUTES,
        OFF_20_MINUTES,
        OFF_60_MINUTES
    }

    public static AUTO_POWER_OFF IntToAUTO_POWER_OFF(int i) {
        if (i == 0) {
            return AUTO_POWER_OFF.OFF;
        }
        if (i == 1) {
            return AUTO_POWER_OFF.OFF_30_SECONDS;
        }
        if (i == 2) {
            return AUTO_POWER_OFF.OFF_01_MINUTE;
        }
        if (i == 3) {
            return AUTO_POWER_OFF.OFF_02_MINUTES;
        }
        if (i == 4) {
            return AUTO_POWER_OFF.OFF_03_MINUTES;
        }
        if (i == 5) {
            return AUTO_POWER_OFF.OFF_20_MINUTES;
        }
        if (i == 6) {
            return AUTO_POWER_OFF.OFF_60_MINUTES;
        }
        return AUTO_POWER_OFF.OFF;
    }

    public void SetAutoPowerOffSeconds(AUTO_POWER_OFF auto_power_off) {
        if (auto_power_off == AUTO_POWER_OFF.OFF) {
            byte[] bArr = this.m_bAutoPowerOffSeconds;
            bArr[0] = 0;
            bArr[1] = 0;
        } else if (auto_power_off == AUTO_POWER_OFF.OFF_30_SECONDS) {
            byte[] bArr2 = this.m_bAutoPowerOffSeconds;
            bArr2[0] = 0;
            bArr2[1] = BinaryMemcacheOpcodes.GATQ;
        } else if (auto_power_off == AUTO_POWER_OFF.OFF_01_MINUTE) {
            byte[] bArr3 = this.m_bAutoPowerOffSeconds;
            bArr3[0] = 0;
            bArr3[1] = 60;
        } else if (auto_power_off == AUTO_POWER_OFF.OFF_02_MINUTES) {
            byte[] bArr4 = this.m_bAutoPowerOffSeconds;
            bArr4[0] = 0;
            bArr4[1] = 120;
        } else if (auto_power_off == AUTO_POWER_OFF.OFF_03_MINUTES) {
            byte[] bArr5 = this.m_bAutoPowerOffSeconds;
            bArr5[0] = 0;
            bArr5[1] = -76;
        } else if (auto_power_off == AUTO_POWER_OFF.OFF_20_MINUTES) {
            byte[] bArr6 = this.m_bAutoPowerOffSeconds;
            bArr6[0] = 4;
            bArr6[1] = -80;
        } else if (auto_power_off == AUTO_POWER_OFF.OFF_60_MINUTES) {
            byte[] bArr7 = this.m_bAutoPowerOffSeconds;
            bArr7[0] = BinaryMemcacheOpcodes.APPEND;
            bArr7[1] = BinaryMemcacheOpcodes.STAT;
        }
        this.LOG.i("Set Auto Power Off AutoPowerOffSeconds", String.valueOf(auto_power_off));
        this.LOG.i("Set Auto Power Off", String.valueOf((int) this.m_bAutoPowerOffSeconds[1]));
    }

    public HitiPPR_SetAutoPowerOff(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_bAutoPowerOffSeconds = new byte[]{-1, -1};
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        byte[] bArr = this.m_bAutoPowerOffSeconds;
        if (bArr[0] == -1 && bArr[1] == -1) {
            Stop();
        } else {
            SetAutoPowerOff();
        }
    }

    public void SetAutoPowerOff() {
        if (IsRunning()) {
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    SendMessage(340, null);
                    Stop();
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
                                DecideNextStep(SettingStep.Step_SetAutoPowerOffRequest);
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
                    if (Auto_Power_off_Request(this.m_bAutoPowerOffSeconds)) {
                        DecideNextStepAndPrepareReadBuff(13, 0, SettingStep.Step_SetAutoPowerOffResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 5:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (ByteConvertUtility.CheckBit(this.m_lpReadData[10], Byte.MIN_VALUE) == 0) {
                                DecideNextStep(SettingStep.Step_GetPrinterCapabilitiesRequest);
                                this.LOG.i("Set Auto Power Off Response", "Step_SetAutoPowerOffResponse");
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
                    if (Get_Printer_Capabilities_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetPrinterCapabilitiesResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 7:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(6, 0, SettingStep.Step_GetPrinterCapabilitiesResponseSuccess);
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
                case 8:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_lpReadData[3] == this.m_bAutoPowerOffSeconds[0] && this.m_lpReadData[4] == this.m_bAutoPowerOffSeconds[1]) {
                                DecideNextStep(SettingStep.Step_Complete);
                            } else {
                                DecideNextStep(SettingStep.Step_Error);
                            }
                            this.LOG.i("Set Auto Power Off", String.valueOf((int) this.m_lpReadData[4]));
                            break;
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
            }
            if (IsConnectError()) {
                StopTimerOut();
                SendMessage(RequestState.REQUEST_AUTO_POWER_OFF_ERROR, GetErrorMSGConnectFail());
                Stop();
            } else if (IsTimeoutError()) {
                SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut());
                Stop();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_SetAutoPowerOff$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_SetAutoPowerOffRequest.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_SetAutoPowerOffResponse.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesRequest.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesResponse.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesResponseSuccess.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
        }
    }
}
