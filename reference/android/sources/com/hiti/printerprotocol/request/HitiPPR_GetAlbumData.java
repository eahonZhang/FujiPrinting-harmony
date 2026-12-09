package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.printercommand.Job;
import com.hiti.utility.ByteConvertUtility;
import org.apache.http.protocol.HTTP;
import org.apache.http.util.EncodingUtils;

/* loaded from: classes.dex */
public class HitiPPR_GetAlbumData extends HitiPPR_PrinterCommandNew {
    private static int SD_TEST_TIMES = 10;
    Job mJob;
    int[] m_AlbumDate;
    byte[] m_AlbumId;
    String m_AlbumName;
    byte m_AttrAlbumNameEncode;
    int m_LenOfAlbumName;
    byte[] m_OnePhotoId;
    int m_iBusyTestTime;
    int m_iNumOfPhotoId;
    int m_index;
    byte[] m_storageId;

    byte CheckBit(byte b, byte b2) {
        return (byte) (b & b2);
    }

    public HitiPPR_GetAlbumData(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_storageId = null;
        this.m_AlbumId = null;
        this.m_LenOfAlbumName = -1;
        this.m_AlbumName = null;
        this.m_AlbumDate = null;
        this.m_AttrAlbumNameEncode = (byte) -1;
        this.m_iNumOfPhotoId = -1;
        this.m_OnePhotoId = null;
        this.m_index = -1;
        this.m_iBusyTestTime = SD_TEST_TIMES;
        this.mJob = null;
        this.LOG.e("HitiPPR_GetAlbumData", "contructor");
    }

    public void PutIDs(byte[] bArr, byte[] bArr2) {
        this.m_storageId = bArr;
        this.m_AlbumId = bArr2;
    }

    public void putJob(Job job) {
        this.mJob = job;
        PutIDs(ByteConvertUtility.IntToByte(job.getStorageId()), ByteConvertUtility.IntToByte(job.getAlbumId()));
    }

    public Job getJob(boolean z) {
        Job job;
        if (!z && (job = this.mJob) != null) {
            byte[] bArr = this.m_OnePhotoId;
            if (bArr != null) {
                job.setThumbnailId(ByteConvertUtility.ByteToInt(bArr, 0, 4));
            }
            this.mJob.AlbumName = this.m_AlbumName;
            this.mJob.AlbumDate = this.m_AlbumDate;
            this.mJob.PhotoNumber = this.m_iNumOfPhotoId;
        }
        return this.mJob;
    }

    public void PutIndex(int i) {
        this.m_index = i;
    }

    public int GetIndex() {
        return this.m_index;
    }

    public byte[] GetOneThumbID() {
        return this.m_OnePhotoId;
    }

    public String GetAlbumName() {
        return this.m_AlbumName;
    }

    public int[] GetAlbumDate() {
        return this.m_AlbumDate;
    }

    public byte[] GetStorageID() {
        return this.m_storageId;
    }

    public int GetNumberOfPhoto() {
        return this.m_iNumOfPhotoId;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        GetAlbumNameAndOneThumb();
    }

    private void GetAlbumNameAndOneThumb() {
        if (IsRunning()) {
            this.LOG.i(this.m_bDirectConnect + " HitiPPR_GetAlbumData", String.valueOf(GetCurrentStep()));
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    SendMessage(RequestState.REQUEST_GET_ALBUM_DATA, null);
                    StopForNextCommand();
                    break;
                case 2:
                    if (this.m_bDirectConnect) {
                        DecideNextStep(SettingStep.Step_GetObjectInfoRequest);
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
                                DecideNextStep(SettingStep.Step_GetObjectInfoRequest);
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
                    int ByteToInt = ByteConvertUtility.ByteToInt(this.m_AlbumId, 0, 4);
                    this.LOG.i("m_AlbumId", Integer.toHexString(ByteToInt));
                    if (ByteToInt == -1) {
                        this.m_AlbumName = this.m_Context.getString(this.R_STRING_ROOT_FOLDER);
                        this.LOG.e("m_AlbumName", "" + this.m_AlbumName);
                        DecideNextStep(SettingStep.Step_GetObjectNumberRequest);
                        break;
                    } else if (Get_Object_Info_Request(this.m_storageId, this.m_AlbumId)) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetObjectInfoResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 5:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(4, 0, SettingStep.Step_GetObjectInfoResponseSuccess);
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
                                        DecideNextStep(SettingStep.Step_GetObjectInfoRequest);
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
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_LenOfAlbumName == -1) {
                                int ByteToInt2 = ByteConvertUtility.ByteToInt(this.m_lpReadData, 0, 4) - 4;
                                this.m_LenOfAlbumName = ByteToInt2;
                                DecideNextStepAndPrepareReadBuff(ByteToInt2, 0, null);
                                break;
                            } else {
                                byte b = this.m_lpReadData[2];
                                this.m_AttrAlbumNameEncode = b;
                                String str = b == 16 ? "UNICODE" : HTTP.ASCII;
                                if (this.m_AlbumDate == null) {
                                    this.m_AlbumDate = ByteConvertUtility.getDate(this.m_lpReadData);
                                }
                                if (this.m_AlbumName == null) {
                                    if (str.equals("UNICODE")) {
                                        byte[] bArr = new byte[this.m_LenOfAlbumName - 32];
                                        ByteConvertUtility.EdienChange(this.m_lpReadData, 32, this.m_LenOfAlbumName - 32, bArr);
                                        String string = EncodingUtils.getString(bArr, 0, this.m_LenOfAlbumName - 32, str);
                                        this.m_AlbumName = string;
                                        this.m_AlbumName = string.substring(0, string.length() - 1);
                                    } else {
                                        this.m_AlbumName = EncodingUtils.getString(this.m_lpReadData, 32, this.m_LenOfAlbumName - 32, str);
                                    }
                                    this.LOG.e("m_AlbumName", "" + this.m_AlbumName);
                                    DecideNextStep(SettingStep.Step_GetObjectNumberRequest);
                                    break;
                                }
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 7:
                    if (Get_Object_Number_Request(this.m_storageId, this.m_AlbumId, new byte[]{56, 1})) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetObjectNumberResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 8:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(8, 0, SettingStep.Step_GetObjectNumberResponseSuccess);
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
                case 9:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete() && this.m_iNumOfPhotoId == -1) {
                            this.m_iNumOfPhotoId = ByteConvertUtility.ByteToInt(this.m_lpReadData, 3, 4);
                            DecideNextStep(SettingStep.Step_GetObjectHandleRequest);
                            break;
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 10:
                    byte[] Short2Byte = ByteConvertUtility.Short2Byte((short) (this.m_iNumOfPhotoId - 1));
                    if (Get_Object_Handle_With_Range_Index_Request(this.m_storageId, this.m_AlbumId, new byte[]{Short2Byte[0], Short2Byte[1], Short2Byte[0], Short2Byte[1]})) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetObjectHandleResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 11:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(8, 0, SettingStep.Step_GetObjectHandleResponseSuccess);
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
                case 12:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete() && this.m_OnePhotoId == null) {
                            this.m_OnePhotoId = new byte[4];
                            for (int i2 = 0; i2 < 4; i2++) {
                                this.m_OnePhotoId[i2] = this.m_lpReadData[i2 + 4];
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
                if (this.m_ErrorString != null) {
                    GetErrorMSGConnectFail = this.m_ErrorString;
                }
                if (isNeedRetry()) {
                    reconnection(SettingStep.Step_Album_Data_reconnection);
                    return;
                } else {
                    Stop();
                    SendMessage(RequestState.REQUEST_GET_ALBUM_DATA_ERROR, GetErrorMSGConnectFail);
                    return;
                }
            }
            if (IsTimeoutError()) {
                if (isNeedRetry()) {
                    reconnection(SettingStep.Step_Album_Data_reconnection);
                } else {
                    Stop();
                    SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_GetAlbumData$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectInfoRequest.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectInfoResponse.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectInfoResponseSuccess.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectNumberRequest.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectNumberResponse.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectNumberResponseSuccess.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectHandleRequest.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectHandleResponse.ordinal()] = 11;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectHandleResponseSuccess.ordinal()] = 12;
            } catch (NoSuchFieldError unused12) {
            }
        }
    }
}
