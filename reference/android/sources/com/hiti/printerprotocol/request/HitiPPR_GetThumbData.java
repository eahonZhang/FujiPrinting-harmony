package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.printercommand.Job;
import com.hiti.utility.ByteConvertUtility;
import com.hiti.utility.FileUtility;
import com.hiti.utility.MobileInfo;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import org.apache.http.protocol.HTTP;
import org.apache.http.util.EncodingUtils;

/* loaded from: classes.dex */
public class HitiPPR_GetThumbData extends HitiPPR_PrinterCommandNew {
    private static int BUFFER_READ_LEN = 1024;
    private static int LIMIT_DATA_TRANS = 2500;
    private static int SD_TEST_TIMES = 5;
    String mImageFolder;
    boolean mIsNeedName;
    Job mJob;
    int mNotCompleteCount;
    int[] mPhotoDate;
    String mPhotoName;
    int mReadTimeout;
    int m_AttrLenOfDiskName;
    int m_AttrLenOfObjName;
    int m_LenOfPhotoName;
    byte[] m_PhotoID;
    byte[] m_StorageID;
    String m_ThumbnailPath;
    int m_iBusyTestTime;
    int m_iLoadedIndex;
    String m_strAlbumName;
    String m_strImagePath;
    int sizeOfOriginalImage;
    int sizeOfThumbnail;

    public HitiPPR_GetThumbData(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_PhotoID = null;
        this.m_StorageID = null;
        this.m_ThumbnailPath = null;
        this.m_strImagePath = null;
        this.mImageFolder = null;
        this.m_AttrLenOfObjName = -1;
        this.m_AttrLenOfDiskName = -1;
        this.m_LenOfPhotoName = -1;
        this.m_strAlbumName = null;
        this.m_iLoadedIndex = -1;
        int i2 = SD_TEST_TIMES;
        this.m_iBusyTestTime = i2;
        this.mNotCompleteCount = LIMIT_DATA_TRANS;
        this.mReadTimeout = i2;
        this.mPhotoName = null;
        this.mPhotoDate = null;
        this.mIsNeedName = false;
        this.sizeOfThumbnail = 0;
        this.sizeOfOriginalImage = 0;
        this.mJob = null;
        String str2 = this.m_Context.getExternalFilesDir(null).getAbsolutePath() + File.separator + "temp";
        this.mImageFolder = str2;
        FileUtility.CreateFolder(str2);
        this.TAG = "GetThumbData";
        setTag(this.TAG);
    }

    public void PutIDs(byte[] bArr, byte[] bArr2) {
        this.m_PhotoID = bArr;
        this.m_StorageID = bArr2;
    }

    public void putJob(Job job, boolean z) {
        this.mJob = job;
        this.mIsNeedName = z;
        PutIDs(ByteConvertUtility.IntToByte(job.getThumbnailId()), ByteConvertUtility.IntToByte(job.getStorageId()));
    }

    public boolean getIsNeedName() {
        return this.mIsNeedName;
    }

    public Job getJob(boolean z) {
        Job job;
        if (!z && (job = this.mJob) != null) {
            job.setThumbnailPath(this.m_ThumbnailPath);
            this.mJob.ThumbnailName = GetPhotoName();
            this.mJob.PhotoDate = getPhotoDate();
            this.mJob.imageSize = this.sizeOfOriginalImage;
        }
        return this.mJob;
    }

    public void PutLoadedIndex(int i) {
        this.m_iLoadedIndex = i;
    }

    public int GetLoadedIndex() {
        return this.m_iLoadedIndex;
    }

    public void PutAlbumName(String str) {
        this.m_strAlbumName = str;
    }

    public String GetAlbumName() {
        return this.m_strAlbumName;
    }

    public String GetImagePath() {
        return this.m_strImagePath;
    }

    public String GetThumbPath() {
        return this.m_ThumbnailPath;
    }

    public String GetPhotoName() {
        return this.mPhotoName;
    }

    public int[] getPhotoDate() {
        return this.mPhotoDate;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        GetThumbData();
    }

    private void InitalVariable() {
        this.m_AttrLenOfObjName = -1;
        this.m_AttrLenOfDiskName = -1;
    }

    /* JADX WARN: Removed duplicated region for block: B:198:0x0400 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:199:0x0401  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:64:0x012e -> B:26:0x03fa). Please report as a decompilation issue!!! */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void GetThumbData() {
        int readNotComplete;
        if (IsRunning()) {
            this.LOG.i(this.TAG, String.valueOf(GetCurrentStep()));
            FileOutputStream fileOutputStream = null;
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    SendMessage(350, null);
                    StopForNextCommand();
                    break;
                case 2:
                    InitalVariable();
                    if (!this.m_bDirectConnect) {
                        if (!Authentication_Request()) {
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        } else {
                            DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_AuthenticationResponse);
                            break;
                        }
                    } else if (!this.mIsNeedName) {
                        DecideNextStep(SettingStep.Step_GetThumbnailRequest);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_GetObjectInfoRequest);
                        break;
                    }
                case 3:
                    if (!ReadResponse(5000)) {
                        DecideErrorStatus();
                        break;
                    } else if (IsReadComplete()) {
                        if (!CheckCommandSuccess()) {
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        } else if (!this.mIsNeedName) {
                            DecideNextStep(SettingStep.Step_GetThumbnailRequest);
                            break;
                        } else {
                            DecideNextStep(SettingStep.Step_GetObjectInfoRequest);
                            break;
                        }
                    }
                    break;
                case 4:
                    int ByteToInt = ByteConvertUtility.ByteToInt(this.m_PhotoID, 0, 4);
                    this.LOG.i(this.TAG, "m_PhotoID: " + Integer.toHexString(ByteToInt));
                    if (ByteToInt != -1) {
                        if (!Get_Object_Info_Request(this.m_StorageID, this.m_PhotoID)) {
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        } else {
                            DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetObjectInfoResponse);
                            break;
                        }
                    } else {
                        this.mPhotoName = this.m_Context.getString(this.R_STRING_ROOT_FOLDER);
                        DecideNextStep(SettingStep.Step_GetObjectNumberRequest);
                        break;
                    }
                case 5:
                    if (!ReadResponse(5000)) {
                        DecideErrorStatus();
                        break;
                    } else if (IsReadComplete()) {
                        if (!CheckCommandSuccess()) {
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
                        } else {
                            DecideNextStepAndPrepareReadBuff(4, 0, SettingStep.Step_GetObjectInfoResponseSuccess);
                            this.m_iBusyTestTime = SD_TEST_TIMES;
                            break;
                        }
                    }
                    break;
                case 6:
                    if (!ReadResponse(5000)) {
                        DecideErrorStatus();
                        break;
                    } else if (IsReadComplete()) {
                        if (this.m_LenOfPhotoName != -1) {
                            String str = this.m_lpReadData[2] == 16 ? "UNICODE" : HTTP.ASCII;
                            if (this.sizeOfOriginalImage == 0) {
                                this.sizeOfOriginalImage = ByteConvertUtility.getSize(this.m_lpReadData);
                                this.LOG.e(this.TAG, "GetObjectInfo image size: " + String.format("%.2f", Float.valueOf((this.sizeOfOriginalImage / 1024.0f) / 1024.0f)));
                            }
                            if (this.mPhotoDate == null) {
                                this.mPhotoDate = ByteConvertUtility.getDate(this.m_lpReadData);
                            }
                            if (this.mPhotoName == null) {
                                if (str.equals("UNICODE")) {
                                    byte[] bArr = new byte[this.m_LenOfPhotoName - 32];
                                    ByteConvertUtility.EdienChange(this.m_lpReadData, 32, this.m_LenOfPhotoName - 32, bArr);
                                    String string = EncodingUtils.getString(bArr, 0, this.m_LenOfPhotoName - 32, str);
                                    this.mPhotoName = string;
                                    this.mPhotoName = string.substring(0, string.length() - 1);
                                } else {
                                    this.mPhotoName = EncodingUtils.getString(this.m_lpReadData, 32, this.m_LenOfPhotoName - 32, str);
                                }
                                this.LOG.e(this.TAG, "GetObjectInfo mPhotoName: " + this.mPhotoName);
                                DecideNextStep(SettingStep.Step_GetThumbnailRequest);
                                break;
                            }
                        } else {
                            int ByteToInt2 = ByteConvertUtility.ByteToInt(this.m_lpReadData, 0, 4) - 4;
                            this.m_LenOfPhotoName = ByteToInt2;
                            DecideNextStepAndPrepareReadBuff(ByteToInt2, 0, null);
                            break;
                        }
                    }
                    break;
                case 7:
                    if (!Get_Thumbnail_Request(this.m_StorageID, this.m_PhotoID)) {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    } else {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetThumbnailResponse);
                        break;
                    }
                case 8:
                    if (!ReadResponse(5000)) {
                        DecideErrorStatus();
                        break;
                    } else if (IsReadComplete()) {
                        if (!CheckCommandSuccess()) {
                            if (this.m_lpReadData[2] == 70 && this.m_lpReadData[3] == 4) {
                                SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_NOTHUMBNAIL));
                            } else if (this.m_lpReadData[2] == 66 && this.m_lpReadData[3] == 5) {
                                SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_SIZE_OVER_25));
                            } else if (this.m_lpReadData[2] == 71 && this.m_lpReadData[3] == 1) {
                                SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_FIND_NO_STORAGEID));
                            } else if (this.m_lpReadData[2] == 70 && this.m_lpReadData[3] == 5) {
                                SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_NOT_SUPPORT_STORAGE));
                            } else if (this.m_lpReadData[2] == 70 && this.m_lpReadData[3] == 6) {
                                int i2 = this.m_iBusyTestTime - 1;
                                this.m_iBusyTestTime = i2;
                                if (i2 > 0) {
                                    DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetThumbnailRequest);
                                } else {
                                    SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_STORAGE_ACCESS_DENIED));
                                }
                            }
                            DecideNextStep(SettingStep.Step_response_Error);
                            break;
                        } else {
                            DecideNextStepAndPrepareReadBuff(4, 0, SettingStep.Step_GetThumbnailResponseSuccess);
                            this.m_iBusyTestTime = SD_TEST_TIMES;
                            break;
                        }
                    }
                    break;
                case 9:
                    this.m_lpReadData = new byte[BUFFER_READ_LEN];
                    if (!ReadResponse(5000)) {
                        DecideErrorStatus();
                    } else if (IsReadComplete()) {
                        this.sizeOfThumbnail = ByteConvertUtility.ByteToInt(this.m_lpReadData, 0, 4);
                        this.LOG.d(this.TAG, "sizeOfThumbnail: " + this.sizeOfThumbnail);
                        this.m_ThumbnailPath = this.mImageFolder + File.separator + MobileInfo.GetHmsSStamp() + ".jpg";
                        this.LOG.d(this.TAG, "m_ThumbnailPath: " + this.m_ThumbnailPath);
                        try {
                            try {
                                try {
                                    FileOutputStream fileOutputStream2 = new FileOutputStream(this.m_ThumbnailPath, false);
                                    boolean z = true;
                                    int i3 = 0;
                                    while (true) {
                                        if (!z) {
                                            try {
                                                if (IsReadComplete()) {
                                                }
                                            } catch (FileNotFoundException e) {
                                                e = e;
                                                fileOutputStream = fileOutputStream2;
                                                e.printStackTrace();
                                                if (fileOutputStream != null) {
                                                    fileOutputStream.flush();
                                                    fileOutputStream.close();
                                                }
                                                if (IsRunning()) {
                                                }
                                            } catch (IOException e2) {
                                                e = e2;
                                                fileOutputStream = fileOutputStream2;
                                                e.printStackTrace();
                                                if (fileOutputStream != null) {
                                                    fileOutputStream.flush();
                                                    fileOutputStream.close();
                                                }
                                                if (IsRunning()) {
                                                }
                                            } catch (Throwable th) {
                                                th = th;
                                                fileOutputStream = fileOutputStream2;
                                                if (fileOutputStream != null) {
                                                    try {
                                                        fileOutputStream.flush();
                                                        fileOutputStream.close();
                                                    } catch (IOException e3) {
                                                        e3.printStackTrace();
                                                    }
                                                }
                                                throw th;
                                            }
                                        }
                                        if (IsRunning()) {
                                            if (IsReadComplete()) {
                                                DecideNextStepAndPrepareReadBuff(BUFFER_READ_LEN, 0, null);
                                                int i4 = BUFFER_READ_LEN;
                                                i3 += i4;
                                                int i5 = this.sizeOfThumbnail;
                                                if (i3 >= i5) {
                                                    int i6 = i3 - i4;
                                                    int i7 = i5 - i6;
                                                    DecideNextStepAndPrepareReadBuff(i7, 0, null);
                                                    i3 = i6 + i7;
                                                    z = false;
                                                }
                                                readNotComplete = 0;
                                            } else {
                                                int i8 = this.mNotCompleteCount - 1;
                                                this.mNotCompleteCount = i8;
                                                readNotComplete = readNotComplete(i8);
                                                if (readNotComplete == -100) {
                                                }
                                            }
                                            if (ReadResponse(5000)) {
                                                this.mReadTimeout = SD_TEST_TIMES;
                                                fileOutputStream2.write(this.m_lpReadData, readNotComplete, GetOffsetRead() - readNotComplete);
                                            } else {
                                                DecideNextStep(SettingStep.Step_TimeOutError);
                                            }
                                        }
                                    }
                                    if (!z) {
                                        DecideNextStep(SettingStep.Step_Complete);
                                    }
                                    fileOutputStream2.flush();
                                    fileOutputStream2.close();
                                } catch (IOException e4) {
                                    e4.printStackTrace();
                                }
                            } catch (FileNotFoundException e5) {
                                e = e5;
                            } catch (IOException e6) {
                                e = e6;
                            }
                        } catch (Throwable th2) {
                            th = th2;
                        }
                    }
                    break;
            }
            if (IsRunning()) {
                if (IsResponseError()) {
                    String GetErrorMSGConnectFail = GetErrorMSGConnectFail();
                    if (this.m_ErrorString != null) {
                        GetErrorMSGConnectFail = this.m_ErrorString;
                    }
                    if (GetErrorMSGConnectFail.equals(this.m_Context.getString(this.R_STRING_ERROR_NOTHUMBNAIL))) {
                        StopForNextCommand();
                        SendMessage(RequestState.REQUEST_GET_THUMBNAILS_DATA_NO_THUMBNAIL, GetErrorMSGConnectFail);
                        return;
                    } else {
                        Stop();
                        SendMessage(RequestState.REQUEST_GET_THUMBNAILS_DATA_ERROR, this.m_ErrorString);
                        return;
                    }
                }
                if (!IsConnectError()) {
                    if (IsTimeoutError()) {
                        if (isNeedRetry()) {
                            reconnection(SettingStep.Step_GetThumbnailRequest);
                            return;
                        } else {
                            Stop();
                            SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut());
                            return;
                        }
                    }
                    return;
                }
                StopTimerOut();
                String GetErrorMSGConnectFail2 = GetErrorMSGConnectFail();
                if (this.m_ErrorString != null) {
                    GetErrorMSGConnectFail2 = this.m_ErrorString;
                }
                this.LOG.e(this.TAG, "IsConnectError: " + GetErrorMSGConnectFail2);
                if (isNeedRetry()) {
                    reconnection(SettingStep.Step_GetThumbnailRequest);
                } else {
                    Stop();
                    SendMessage(RequestState.REQUEST_GET_THUMBNAILS_DATA_ERROR, GetErrorMSGConnectFail2);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_GetThumbData$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetThumbnailRequest.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetThumbnailResponse.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetThumbnailResponseSuccess.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
        }
    }
}
