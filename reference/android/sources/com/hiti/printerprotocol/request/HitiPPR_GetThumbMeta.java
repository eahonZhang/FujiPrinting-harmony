package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.printercommand.Job;
import com.hiti.utility.ByteConvertUtility;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class HitiPPR_GetThumbMeta extends HitiPPR_PrinterCommandNew {
    private static int SD_TEST_TIMES = 10;
    private Job mJob;
    ArrayList<byte[]> m_PhotoIdList;
    int m_PhotoNum;
    private byte[] m_StorageID;
    private byte[] m_albumID;
    int m_cntPhoto;
    int m_iBusyTestTime;
    int m_iLastRead;
    int m_iRead;
    int m_readNum;

    byte CheckBit(byte b, byte b2) {
        return (byte) (b & b2);
    }

    public HitiPPR_GetThumbMeta(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_iBusyTestTime = SD_TEST_TIMES;
        this.m_PhotoNum = -1;
        this.m_cntPhoto = 1;
        this.m_iRead = -1;
        this.m_iLastRead = -1;
        this.m_readNum = 0;
        this.m_PhotoIdList = null;
        this.m_albumID = null;
        this.m_StorageID = null;
        this.mJob = null;
        this.LOG.e(this.TAG, "HitiPPR_GetThumbMeta " + str);
    }

    public void PutIDs(byte[] bArr, byte[] bArr2) {
        this.m_albumID = bArr;
        this.m_StorageID = bArr2;
    }

    public void putJob(Job job) {
        this.mJob = job;
        PutIDs(ByteConvertUtility.IntToByte(job.getAlbumId()), ByteConvertUtility.IntToByte(job.getStorageId()));
    }

    public ArrayList<Job> getJobList() {
        ArrayList<Job> arrayList = new ArrayList<>();
        if (this.mJob != null) {
            Iterator<byte[]> it = this.m_PhotoIdList.iterator();
            while (it.hasNext()) {
                byte[] next = it.next();
                Job job = new Job();
                job.setStorageId(this.mJob.getStorageId());
                job.setThumbnailId(ByteConvertUtility.ByteToInt(next, 0, 4));
                job.IP = this.m_IP;
                job.port = this.m_iPort;
                arrayList.add(job);
            }
        }
        return arrayList;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        GetThumbnails();
    }

    private void GetThumbnails() {
        if (IsRunning()) {
            this.LOG.i("GetThumbnailMeta ", String.valueOf(GetCurrentStep()));
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    SendMessage(RequestState.REQUEST_GET_THUMBNAILS_META, null);
                    StopForNextCommand();
                    break;
                case 2:
                    if (this.m_bDirectConnect) {
                        DecideNextStep(SettingStep.Step_GetObjectHandleRequest);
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
                                DecideNextStep(SettingStep.Step_GetObjectHandleRequest);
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
                    this.m_PhotoIdList = new ArrayList<>();
                    if (Get_Object_Handle_Request(this.m_StorageID, this.m_albumID, new byte[]{56, 1})) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetObjectHandleResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 5:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(4, 0, SettingStep.Step_GetObjectHandleResponseSuccess);
                                this.m_iBusyTestTime = SD_TEST_TIMES;
                                break;
                            } else {
                                if (this.m_lpReadData[2] == 71 && this.m_lpReadData[3] == 1) {
                                    SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_FIND_NO_STORAGEID));
                                } else if (this.m_lpReadData[2] == 70 && this.m_lpReadData[3] == 5) {
                                    SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_NOT_SUPPORT_STORAGE));
                                } else if (this.m_lpReadData[2] == 70 && this.m_lpReadData[3] == 6) {
                                    int i = this.m_iBusyTestTime - 1;
                                    this.m_iBusyTestTime = i;
                                    if (i > 0) {
                                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetThumbnailRequest);
                                    } else {
                                        SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_STORAGE_ACCESS_DENIED));
                                    }
                                }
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
                    this.m_lpReadData = new byte[1024];
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_PhotoNum == -1) {
                                int ByteToInt = ByteConvertUtility.ByteToInt(this.m_lpReadData, 0, 4);
                                this.m_PhotoNum = ByteToInt;
                                int i2 = ByteToInt * 4;
                                int length = this.m_lpReadData.length / 2;
                                if (i2 <= length) {
                                    this.m_iRead = i2;
                                    this.m_readNum = 0;
                                } else {
                                    this.m_iRead = length;
                                    this.m_readNum = i2 / length;
                                    this.m_iLastRead = i2 % length;
                                }
                                DecideNextStepAndPrepareReadBuff(this.m_iRead, 0, null);
                                break;
                            } else {
                                int i3 = this.m_iRead / 4;
                                for (int i4 = 0; i4 < i3; i4++) {
                                    byte[] bArr = new byte[4];
                                    for (int i5 = 0; i5 < 4; i5++) {
                                        bArr[i5] = this.m_lpReadData[(i4 * 4) + i5];
                                    }
                                    this.m_PhotoIdList.add(bArr);
                                }
                                int i6 = this.m_readNum;
                                if (i6 == 0) {
                                    DecideNextStep(SettingStep.Step_Complete);
                                    break;
                                } else if (i6 == 1) {
                                    int i7 = this.m_iLastRead;
                                    this.m_iRead = i7;
                                    DecideNextStepAndPrepareReadBuff(i7, 0, null);
                                    this.m_readNum = 0;
                                    break;
                                } else {
                                    int i8 = this.m_cntPhoto + 1;
                                    this.m_cntPhoto = i8;
                                    if (i8 == i6 + 1) {
                                        int i9 = this.m_iLastRead;
                                        this.m_iRead = i9;
                                        DecideNextStepAndPrepareReadBuff(i9, 0, null);
                                        this.m_readNum = 0;
                                        break;
                                    } else {
                                        DecideNextStepAndPrepareReadBuff(this.m_iRead, 0, null);
                                        break;
                                    }
                                }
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
                SendMessage(RequestState.REQUEST_GET_THUMBNAILS_META_ERROR, GetErrorMSGConnectFail);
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
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_GetThumbMeta$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectHandleRequest.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectHandleResponse.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectHandleResponseSuccess.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }
}
