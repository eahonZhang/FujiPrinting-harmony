package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.WirelessType;
import com.hiti.utility.ByteConvertUtility;

/* loaded from: classes.dex */
public class HitiPPR_GetAllSetting extends HitiPPR_PrinterCommand {
    String IP;
    private int m_AttrAutoPowerOffSeconds;
    private String m_AttrBatteryLevel;
    private String m_AttrErrorDescription;
    private int m_AttrErrorDescriptionLength;
    private Byte m_AttrErrorType;
    private String m_AttrFirmwareVersionString;
    private int m_AttrFirmwareVersionStringLength;
    private Byte m_AttrPrinterStatus;
    private byte[] m_AttrPrinterStatusFlag;
    private String m_AttrProductIDString;
    private String m_AttrProductName;
    private int m_AttrProductNameLength;
    private String m_AttrSSID;
    private int m_AttrSSIDLength;
    private Byte m_AttrSecurityAlgorithm;
    private String m_AttrSecurityKey;
    private int m_AttrSecurityKeyLength;
    private String m_AttrSerialNumber;
    private int m_AttrSerialNumberStringLength;
    int port;

    public HitiPPR_GetAllSetting(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_AttrSSIDLength = -1;
        this.m_AttrSSID = null;
        this.m_AttrSecurityAlgorithm = (byte) -1;
        this.m_AttrSecurityKeyLength = -1;
        this.m_AttrSecurityKey = null;
        this.m_AttrProductIDString = null;
        this.m_AttrProductNameLength = -1;
        this.m_AttrProductName = null;
        this.m_AttrFirmwareVersionStringLength = -1;
        this.m_AttrFirmwareVersionString = null;
        this.m_AttrSerialNumberStringLength = -1;
        this.m_AttrSerialNumber = null;
        this.m_AttrBatteryLevel = null;
        this.m_AttrPrinterStatusFlag = null;
        this.m_AttrPrinterStatus = (byte) -1;
        this.m_AttrErrorType = (byte) -1;
        this.m_AttrErrorDescriptionLength = -1;
        this.m_AttrErrorDescription = null;
        this.m_AttrAutoPowerOffSeconds = 0;
        this.IP = str;
        this.port = i;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        GetAllSetting();
    }

    public void GetAllSetting() {
        if (IsRunning()) {
            this.LOG.d("GetAllSetting", "" + GetCurrentStep());
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    StopForNextCommand();
                    SendMessage(RequestState.REQUEST_SETTING_ITEM_ALL, null);
                    break;
                case 2:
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
                case 3:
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
                case 4:
                    if (Get_NetWork_Info_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetNetworkInfoResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 5:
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
                case 6:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_AttrSSIDLength == -1) {
                                this.m_AttrSSIDLength = this.m_lpReadData[2];
                                this.LOG.i("m_AttrSSIDLength", String.valueOf(this.m_AttrSSIDLength));
                                DecideNextStepAndPrepareReadBuff(this.m_AttrSSIDLength + 1, 0, null);
                                break;
                            } else if (this.m_AttrSSID == null) {
                                this.m_AttrSSID = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrSSIDLength);
                                this.LOG.i("m_AttrSSID", this.m_AttrSSID);
                                if (this.m_lpReadData[this.m_AttrSSIDLength] == -1) {
                                    DecideNextStep(SettingStep.Step_GetProductIDRequest);
                                    break;
                                } else {
                                    DecideNextStepAndPrepareReadBuff(4, 0, null);
                                    break;
                                }
                            } else if (this.m_AttrSecurityAlgorithm.byteValue() == -1) {
                                this.m_AttrSecurityAlgorithm = Byte.valueOf(this.m_lpReadData[3]);
                                this.LOG.i("m_AttrSecurityAlgorithm", String.valueOf(this.m_AttrSecurityAlgorithm));
                                DecideNextStepAndPrepareReadBuff(4, 0, null);
                                break;
                            } else if (this.m_AttrSecurityKeyLength == -1) {
                                this.m_AttrSecurityKeyLength = this.m_lpReadData[3];
                                this.LOG.i("m_AttrSecurityKeyLength", String.valueOf(this.m_AttrSecurityKeyLength));
                                DecideNextStepAndPrepareReadBuff(this.m_AttrSecurityKeyLength + 1, 0, null);
                                break;
                            } else if (this.m_AttrSecurityKey == null) {
                                this.m_AttrSecurityKey = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrSecurityKeyLength);
                                this.LOG.i("m_AttrSecurityKey", this.m_AttrSecurityKey);
                                DecideNextStep(SettingStep.Step_GetProductIDRequest);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 7:
                    if (Get_Product_ID_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetProductIDResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 8:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(6, 0, SettingStep.Step_GetProductIDResponseSuccess);
                                break;
                            } else {
                                DecideErrorStatus();
                                break;
                            }
                        }
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                    break;
                case 9:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete() && this.m_AttrProductIDString == null) {
                            this.m_AttrProductIDString = GetWirelessType(this.m_lpReadData, 3);
                            this.LOG.i("m_AttrProductIDString", this.m_AttrProductIDString);
                            DecideNextStep(SettingStep.Step_GetPrinterInfoRequest);
                            break;
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 10:
                    if (Get_Printer_Info_Request(this.m_AttrProductIDString)) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetPrinterInfoResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 11:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(6, 0, SettingStep.Step_GetPrinterInfoResponseSuccess);
                                this.m_AttrProductIDString = null;
                                break;
                            } else {
                                DecideErrorStatus();
                                break;
                            }
                        }
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                    break;
                case 12:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            String str = this.m_AttrProductIDString;
                            if (str == null) {
                                this.m_AttrProductIDString = GetWirelessType(this.m_lpReadData, 3);
                                this.LOG.i("m_AttrProductIDString", this.m_AttrProductIDString);
                                DecideNextStepAndPrepareReadBuff(3, 0, null);
                                break;
                            } else if (this.m_AttrProductNameLength == -1) {
                                this.m_AttrProductNameLength = this.m_lpReadData[2];
                                this.LOG.i("m_AttrProductNameLength", String.valueOf(this.m_AttrProductNameLength));
                                DecideNextStepAndPrepareReadBuff(this.m_AttrProductNameLength, 0, null);
                                break;
                            } else if (this.m_AttrProductName == null) {
                                this.m_AttrProductName = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrProductNameLength);
                                this.LOG.i("m_AttrProductName!!", String.valueOf(this.m_AttrProductName));
                                DecideNextStepAndPrepareReadBuff(4, 0, null);
                                break;
                            } else if (this.m_AttrFirmwareVersionStringLength == -1) {
                                this.m_AttrFirmwareVersionStringLength = this.m_lpReadData[3];
                                this.LOG.i("m_AttrFirmwareVersionStringLength", String.valueOf(this.m_AttrFirmwareVersionStringLength));
                                DecideNextStepAndPrepareReadBuff(this.m_AttrFirmwareVersionStringLength, 0, null);
                                break;
                            } else if (this.m_AttrFirmwareVersionString == null) {
                                this.m_AttrFirmwareVersionString = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrFirmwareVersionStringLength);
                                this.LOG.i("m_AttrFirmwareVersionString", this.m_AttrFirmwareVersionString);
                                DecideNextStepAndPrepareReadBuff(4, 0, null);
                                break;
                            } else if (this.m_AttrSerialNumberStringLength == -1) {
                                this.m_AttrSerialNumberStringLength = this.m_lpReadData[3];
                                this.LOG.i("m_AttrSerialNumberStringLength", String.valueOf((int) this.m_lpReadData[3]));
                                DecideNextStepAndPrepareReadBuff(this.m_AttrSerialNumberStringLength, 0, null);
                                break;
                            } else if (this.m_AttrSerialNumber == null) {
                                int i = 0;
                                for (int i2 = 0; i2 < this.m_AttrSerialNumberStringLength && this.m_lpReadData[i2] != 0; i2++) {
                                    i++;
                                }
                                if (i > 0) {
                                    this.m_AttrSerialNumberStringLength = i;
                                    this.m_AttrSerialNumber = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrSerialNumberStringLength);
                                } else {
                                    this.m_AttrSerialNumberStringLength = 14;
                                    this.m_AttrSerialNumber = "00000000000000";
                                }
                                this.LOG.i("m_AttrSerialNumber", this.m_AttrSerialNumber);
                                this.LOG.i("m_AttrSerialNumberStringLength", String.valueOf(this.m_AttrSerialNumberStringLength));
                                if (this.m_AttrProductIDString.equals(WirelessType.TYPE_P231) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P232)) {
                                    DecideNextStepAndPrepareReadBuff(13, 0, null);
                                    break;
                                } else if (this.m_AttrProductIDString.equals(WirelessType.TYPE_P520L) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P310W) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P750L) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P461) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P462) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P530D)) {
                                    DecideNextStepAndPrepareReadBuff(1, 0, null);
                                    break;
                                }
                            } else if (this.m_AttrBatteryLevel == null) {
                                if (str.equals(WirelessType.TYPE_P520L) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P310W) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P750L) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P461) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P462) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P530D)) {
                                    this.m_AttrBatteryLevel = "100";
                                } else {
                                    float ByteToInt = ByteConvertUtility.ByteToInt(this.m_lpReadData, 4, 4);
                                    this.LOG.i("CurrentSize", String.valueOf(ByteToInt));
                                    float ByteToInt2 = ByteConvertUtility.ByteToInt(this.m_lpReadData, 8, 4);
                                    this.LOG.i("MaxSize", String.valueOf(ByteToInt2));
                                    this.m_AttrBatteryLevel = Integer.toString((int) ((ByteToInt / ByteToInt2) * 100.0f)) + "%";
                                }
                                this.LOG.i("m_BatteryLevel", this.m_AttrBatteryLevel);
                                DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 13:
                    if (Get_Printer_Status_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetPrinterStatusResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 14:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(17, 0, SettingStep.Step_GetPrinterStatusResponseSuccess);
                                break;
                            } else {
                                DecideErrorStatus();
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 15:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_AttrPrinterStatusFlag == null) {
                                this.m_AttrPrinterStatusFlag = r0;
                                byte[] bArr = {this.m_lpReadData[3]};
                                this.m_AttrPrinterStatusFlag[1] = this.m_lpReadData[4];
                                this.m_AttrPrinterStatusFlag[2] = this.m_lpReadData[5];
                                this.m_AttrPrinterStatus = Byte.valueOf(this.m_lpReadData[10]);
                                this.m_AttrErrorType = Byte.valueOf(this.m_lpReadData[15]);
                                this.LOG.i("m_AttrPrinterStatus", String.valueOf((int) this.m_AttrPrinterStatus.byteValue()));
                                this.LOG.i("m_AttrPrinterStatusFlag", String.valueOf((int) this.m_AttrPrinterStatusFlag[0]) + " " + String.valueOf((int) this.m_AttrPrinterStatusFlag[1]) + " " + String.valueOf((int) this.m_AttrPrinterStatusFlag[2]));
                                this.LOG.i("m_AttrErrorType", String.valueOf((int) this.m_AttrErrorType.byteValue()));
                                this.LOG.i("m_lpReadData[16]", String.valueOf((int) this.m_lpReadData[16]));
                                if (this.m_lpReadData[16] != -1) {
                                    DecideNextStepAndPrepareReadBuff(3, 0, null);
                                    break;
                                } else {
                                    this.m_AttrErrorDescriptionLength = 0;
                                    this.m_AttrErrorDescription = null;
                                    this.LOG.i("Step_GetPrinterStatusResponseSuccess", "Step_GetPrinterStatusResponseSuccess");
                                    DecideNextStep(SettingStep.Step_GetPrinterCapabilitiesRequest);
                                    break;
                                }
                            } else if (this.m_AttrErrorDescriptionLength == -1) {
                                byte b = this.m_lpReadData[2];
                                this.m_AttrErrorDescriptionLength = b;
                                DecideNextStepAndPrepareReadBuff(b + 1, 0, null);
                                break;
                            } else if (this.m_AttrErrorDescription == null) {
                                this.m_AttrErrorDescription = ByteConvertUtility.ByteToString(this.m_lpReadData, 0, this.m_AttrErrorDescriptionLength);
                                this.LOG.i("m_AttrErrorDescription", this.m_AttrErrorDescription);
                                DecideNextStep(SettingStep.Step_GetPrinterCapabilitiesRequest);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 16:
                    if (this.m_AttrProductIDString.equals(WirelessType.TYPE_P231) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P232) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P310W) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P462) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P461)) {
                        if (Get_Printer_Capabilities_Request()) {
                            DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetPrinterCapabilitiesResponse);
                            break;
                        } else {
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        }
                    } else if (this.m_AttrProductIDString.equals(WirelessType.TYPE_P520L) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P750L) || this.m_AttrProductIDString.equals(WirelessType.TYPE_P530D)) {
                        this.m_AttrAutoPowerOffSeconds = 0;
                        DecideNextStep(SettingStep.Step_Complete);
                        break;
                    }
                    break;
                case 17:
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
                case 18:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            byte[] bArr2 = {0, 0, 0, 0};
                            bArr2[2] = this.m_lpReadData[3];
                            bArr2[3] = this.m_lpReadData[4];
                            int ByteToInt3 = ByteConvertUtility.ByteToInt(bArr2, 0, 4);
                            this.m_AttrAutoPowerOffSeconds = 0;
                            if (ByteToInt3 == 0 || ByteToInt3 == 30 || ByteToInt3 == 60 || ByteToInt3 == 120 || ByteToInt3 == 180 || ByteToInt3 == 1200 || ByteToInt3 == 3600) {
                                this.m_AttrAutoPowerOffSeconds = ByteToInt3;
                            }
                            DecideNextStep(SettingStep.Step_Complete);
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
                String GetErrorMSGConnectFail = GetErrorMSGConnectFail();
                Stop();
                if (this.m_ErrorString != null) {
                    GetErrorMSGConnectFail = this.m_ErrorString;
                }
                if (this.m_iResponseErrorTimes < 10 ? Reconnection() : false) {
                    SendMessage(RequestState.REQUEST_SETTING_ITEM_ALL_ERROR, GetErrorMSGConnectFail);
                    return;
                }
                return;
            }
            if (IsTimeoutError()) {
                Stop();
                boolean Reconnection = this.m_iResponseErrorTimes < 10 ? Reconnection() : false;
                String GetErrorMSGTimeOut = GetErrorMSGTimeOut();
                if (Reconnection) {
                    SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_GetAllSetting$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetNetworkInfoRequest.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetNetworkInfoResponse.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetNetworkInfoResponseSuccess.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetProductIDRequest.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetProductIDResponse.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetProductIDResponseSuccess.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterInfoRequest.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterInfoResponse.ordinal()] = 11;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterInfoResponseSuccess.ordinal()] = 12;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusRequest.ordinal()] = 13;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusResponse.ordinal()] = 14;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusResponseSuccess.ordinal()] = 15;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesRequest.ordinal()] = 16;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesResponse.ordinal()] = 17;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesResponseSuccess.ordinal()] = 18;
            } catch (NoSuchFieldError unused18) {
            }
        }
    }

    public String GetAttrSSID() {
        return this.m_AttrSSID;
    }

    public String getIP() {
        return this.IP;
    }

    public int getPort() {
        return this.port;
    }

    public Byte GetAttrSecurityAlgorithm() {
        return this.m_AttrSecurityAlgorithm;
    }

    public String GetAttrSecurityKey() {
        return this.m_AttrSecurityKey;
    }

    public String GetAttrFirmwareVersionString() {
        return this.m_AttrFirmwareVersionString;
    }

    public String GetAttrSerialNumber() {
        return this.m_AttrSerialNumber;
    }

    public String GetAttrBatteryLevel() {
        return this.m_AttrBatteryLevel;
    }

    public byte[] GetAttrPrinterStatusFlag() {
        return this.m_AttrPrinterStatusFlag;
    }

    public Byte GetAttrPrinterStatus() {
        return this.m_AttrPrinterStatus;
    }

    public Byte GetAttrErrorType() {
        return this.m_AttrErrorType;
    }

    public String GetAttrErrorDescription() {
        return this.m_AttrErrorDescription;
    }

    public int GetAttrAutoPowerOffSeconds() {
        return this.m_AttrAutoPowerOffSeconds;
    }

    public String GetAttrProductIDString() {
        return this.m_AttrProductIDString;
    }
}
