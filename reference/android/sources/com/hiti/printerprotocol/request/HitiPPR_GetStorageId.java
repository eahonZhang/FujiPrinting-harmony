package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.printercommand.Job;
import com.hiti.utility.ByteConvertUtility;
import java.util.ArrayList;

/* loaded from: classes.dex */
public class HitiPPR_GetStorageId extends HitiPPR_PrinterCommandNew {
    String mCheckTag;
    Job mJob;
    ArrayList<byte[]> m_AlbumStorageIdList;
    ArrayList<byte[]> m_AttrStorageIdList;
    int m_AttrStorageIdNum;
    int m_storageIdNum;

    byte CheckBit(byte b, byte b2) {
        return (byte) (b & b2);
    }

    public HitiPPR_GetStorageId(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_storageIdNum = -1;
        this.m_AttrStorageIdNum = -1;
        this.m_AttrStorageIdList = null;
        this.m_AlbumStorageIdList = null;
        this.mJob = null;
        this.mCheckTag = "";
        this.TAG = "HitiPPR_GetStorageId";
        this.LOG.i(this.TAG, "HitiPPR_GetStorageId");
    }

    public int GetStorageID() {
        ArrayList<byte[]> arrayList = this.m_AttrStorageIdList;
        if (arrayList == null || arrayList.size() <= 0) {
            return -1;
        }
        return ByteConvertUtility.ByteToInt(this.m_AttrStorageIdList.get(0), 0, 4);
    }

    public void putJob(Job job, String str) {
        this.mJob = job;
        this.mCheckTag = str;
    }

    public Job getJob() {
        return this.mJob;
    }

    public String getTag() {
        return this.mCheckTag;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        GetAlbumId();
    }

    private void GetAlbumId() {
        if (IsRunning()) {
            this.LOG.i(this.TAG, String.valueOf(GetCurrentStep()));
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    this.LOG.d("Step_Complete", "m_AttrStorageIdNum: " + this.m_AttrStorageIdNum);
                    SendMessage(402, null);
                    StopForNextCommand();
                    break;
                case 2:
                    if (this.m_bDirectConnect) {
                        DecideNextStep(SettingStep.Step_GetStorageIdRequest);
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
                                DecideNextStep(SettingStep.Step_GetStorageIdRequest);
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
                    if (Get_Storage_Id_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetStorageIdResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 5:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(4, 0, SettingStep.Step_GetStorageIdResponseSuccess);
                                break;
                            } else {
                                sdCardPlugCheck();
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
                            if (this.m_AttrStorageIdNum == -1) {
                                int ByteToInt = ByteConvertUtility.ByteToInt(this.m_lpReadData, 0, 4);
                                this.m_AttrStorageIdNum = ByteToInt;
                                DecideNextStepAndPrepareReadBuff(ByteToInt * 4, 0, null);
                                this.LOG.i("m_AttrStorageIdNum", String.valueOf(this.m_AttrStorageIdNum));
                                break;
                            } else if (this.m_AttrStorageIdList == null) {
                                this.m_AttrStorageIdList = new ArrayList<>();
                                for (int i = 0; i < this.m_AttrStorageIdNum; i++) {
                                    byte[] bArr = new byte[4];
                                    for (int i2 = 0; i2 < 4; i2++) {
                                        bArr[i2] = this.m_lpReadData[(i * 4) + i2];
                                    }
                                    this.m_AttrStorageIdList.add(bArr);
                                    this.LOG.i("storageID", String.valueOf(ByteConvertUtility.ByteToInt(bArr, 0, 4)));
                                }
                                DecideNextStep(SettingStep.Step_Complete);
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
            }
            if (IsConnectError()) {
                StopTimerOut();
                String GetErrorMSGConnectFail = GetErrorMSGConnectFail();
                if (this.m_ErrorString != null) {
                    GetErrorMSGConnectFail = this.m_ErrorString;
                }
                SendMessage(403, GetErrorMSGConnectFail);
                Stop();
                return;
            }
            if (IsTimeoutError()) {
                SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut());
                Stop();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_GetStorageId$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetStorageIdRequest.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetStorageIdResponse.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetStorageIdResponseSuccess.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }
}
