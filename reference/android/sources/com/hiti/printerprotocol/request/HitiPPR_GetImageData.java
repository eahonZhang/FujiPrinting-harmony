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

/* loaded from: classes.dex */
public class HitiPPR_GetImageData extends HitiPPR_PrinterCommandNew {
    private static int BUFFER_READ_LEN = 2048;
    private static int LIMIT_DATA_TRANS = 30000;
    private static int LIMIT_TIME_OUT = 5;
    String mImageFolder;
    Job mJob;
    int mNotCompleteCount;
    int mReadTimeout;
    int m_AttrLenOfDiskName;
    byte[] m_PhotoID;
    byte[] m_StorageID;
    int m_iReadSum;
    int m_sizeOfImage;
    String m_strDiskName;
    String m_strImagePath;

    public HitiPPR_GetImageData(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_PhotoID = null;
        this.m_StorageID = null;
        this.m_strImagePath = null;
        this.m_AttrLenOfDiskName = -1;
        this.m_strDiskName = null;
        this.mNotCompleteCount = LIMIT_DATA_TRANS;
        this.mReadTimeout = LIMIT_TIME_OUT;
        this.m_sizeOfImage = 0;
        this.m_iReadSum = 0;
        String str2 = this.m_Context.getExternalFilesDir(null).getAbsolutePath() + File.separator + "temp";
        this.mImageFolder = str2;
        FileUtility.CreateFolder(str2);
        this.TAG = "GetImageData";
        setTag(this.TAG);
    }

    public void PutIDs(byte[] bArr, byte[] bArr2) {
        this.m_PhotoID = bArr;
        this.m_StorageID = bArr2;
    }

    public void putJob(Job job) {
        this.mJob = job;
        PutIDs(ByteConvertUtility.IntToByte(job.getThumbnailId()), ByteConvertUtility.IntToByte(job.getStorageId()));
    }

    public Job getJob(boolean z) {
        Job job;
        if (!z && (job = this.mJob) != null) {
            job.setPhotoPath(GetImagePath());
            this.mJob.imageSize = GetSizeOfImage();
        }
        return this.mJob;
    }

    public int GetSizeOfImage() {
        return this.m_sizeOfImage;
    }

    public String GetImagePath() {
        return this.m_strImagePath;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        GetImageData();
    }

    /* JADX WARN: Removed duplicated region for block: B:169:0x0331 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:170:0x0332  */
    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:67:0x0149 -> B:26:0x032b). Please report as a decompilation issue!!! */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private void GetImageData() {
        int readNotComplete;
        if (IsRunning()) {
            this.LOG.i(this.TAG, String.valueOf(GetCurrentStep()));
            FileOutputStream fileOutputStream = null;
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    SendMessage(RequestState.REQUEST_GET_IMAGE_DATA, null);
                    StopForNextCommand();
                    break;
                case 2:
                    if (!this.m_bDirectConnect) {
                        if (!Authentication_Request()) {
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        } else {
                            DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_AuthenticationResponse);
                            break;
                        }
                    } else {
                        DecideNextStep(SettingStep.Step_GetStorageInfoRequest);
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
                        } else {
                            DecideNextStep(SettingStep.Step_GetStorageInfoRequest);
                            break;
                        }
                    }
                    break;
                case 4:
                    if (!Get_Storage_Info_Request(this.m_StorageID)) {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    } else {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetStorageInfoResponse);
                        break;
                    }
                case 5:
                    if (!ReadResponse(5000)) {
                        DecideErrorStatus();
                        break;
                    } else if (IsReadComplete()) {
                        if (!CheckCommandSuccess()) {
                            String string = (this.m_lpReadData[2] == 70 && this.m_lpReadData[3] == 1) ? this.m_Context.getString(this.R_STRING_ERROR_FIND_NO_STORAGEID) : "";
                            if (this.m_lpReadData[2] == 64 && this.m_lpReadData[3] == 4) {
                                string = this.m_Context.getString(this.R_STRING_ERROR_STORAGE_ACCESS_DENIED);
                            }
                            if (!string.isEmpty()) {
                                SetErrorMSG(string);
                            }
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        } else {
                            DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetStorageInfoResponseSuccess);
                            break;
                        }
                    }
                    break;
                case 6:
                    if (!ReadResponse(5000)) {
                        DecideErrorStatus();
                        break;
                    } else if (IsReadComplete()) {
                        if (this.m_AttrLenOfDiskName != -1) {
                            if (this.m_strDiskName == null) {
                                this.m_AttrLenOfDiskName = -1;
                                DecideNextStep(SettingStep.Step_GetImageRequest);
                                break;
                            }
                        } else {
                            byte b = this.m_lpReadData[6];
                            this.m_AttrLenOfDiskName = b;
                            this.m_strDiskName = null;
                            DecideNextStepAndPrepareReadBuff(b, 0, null);
                            break;
                        }
                    }
                    break;
                case 7:
                    this.LOG.i(this.TAG, "m_PhotoID " + Integer.toHexString(ByteConvertUtility.ByteToInt(this.m_PhotoID, 0, 4)));
                    if (!Get_Object_Request(this.m_StorageID, this.m_PhotoID)) {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    } else {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetImageResponse);
                        break;
                    }
                case 8:
                    if (!ReadResponse(25000)) {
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
                                SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_STORAGE_ACCESS_DENIED));
                            } else {
                                SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_PRINTER_UNKNOWN));
                            }
                            DecideNextStep(SettingStep.Step_response_Error);
                            break;
                        } else {
                            DecideNextStepAndPrepareReadBuff(4, 0, SettingStep.Step_GetImageResponseSuccess);
                            break;
                        }
                    }
                    break;
                case 9:
                    this.m_lpReadData = new byte[BUFFER_READ_LEN];
                    if (!ReadResponse(5000)) {
                        DecideErrorStatus();
                    } else if (IsReadComplete()) {
                        this.m_sizeOfImage = ByteConvertUtility.ByteToInt(this.m_lpReadData, 0, 4);
                        this.LOG.i(this.TAG, "m_sizeOfImage: " + this.m_sizeOfImage);
                        this.m_strImagePath = this.mImageFolder + File.separator + MobileInfo.GetHmsSStamp() + ".jpg";
                        this.LOG.i(this.TAG, "m_strImagePath: " + this.m_strImagePath);
                        try {
                            try {
                                try {
                                    FileOutputStream fileOutputStream2 = new FileOutputStream(this.m_strImagePath, false);
                                    boolean z = true;
                                    int i = 0;
                                    while (true) {
                                        if (!z) {
                                            try {
                                                if (IsReadComplete()) {
                                                }
                                            } catch (FileNotFoundException e) {
                                                e = e;
                                                fileOutputStream = fileOutputStream2;
                                                e.printStackTrace();
                                                DecideNextStep(SettingStep.Step_Error);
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
                                                DecideNextStep(SettingStep.Step_Error);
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
                                                int i2 = BUFFER_READ_LEN;
                                                i += i2;
                                                int i3 = this.m_sizeOfImage;
                                                if (i >= i3) {
                                                    int i4 = i - i2;
                                                    int i5 = i3 - i4;
                                                    DecideNextStepAndPrepareReadBuff(i5, 0, null);
                                                    i = i4 + i5;
                                                    z = false;
                                                }
                                                readNotComplete = 0;
                                            } else {
                                                int i6 = this.mNotCompleteCount - 1;
                                                this.mNotCompleteCount = i6;
                                                readNotComplete = readNotComplete(i6);
                                                if (readNotComplete == -100) {
                                                }
                                            }
                                            if (ReadResponse(10000)) {
                                                this.mReadTimeout = LIMIT_TIME_OUT;
                                                int GetOffsetRead = GetOffsetRead() - readNotComplete;
                                                fileOutputStream2.write(this.m_lpReadData, readNotComplete, GetOffsetRead);
                                                int i7 = this.m_iReadSum + GetOffsetRead;
                                                this.m_iReadSum = i7;
                                                SendMessage(RequestState.REQUEST_RATIO_OF_FETCH_IMG, String.valueOf(i7 / this.m_sizeOfImage));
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
                                } catch (Throwable th2) {
                                    th = th2;
                                }
                            } catch (FileNotFoundException e4) {
                                e = e4;
                            } catch (IOException e5) {
                                e = e5;
                            }
                        } catch (IOException e6) {
                            e6.printStackTrace();
                        }
                    }
                    break;
            }
            if (IsRunning()) {
                if (IsResponseError()) {
                    Stop();
                    SendMessage(RequestState.REQUEST_GET_IMAGE_DATA_ERROR, this.m_ErrorString);
                    return;
                }
                if (!IsConnectError()) {
                    if (IsTimeoutError()) {
                        if (isNeedRetry()) {
                            reconnection(SettingStep.Step_GetImageRequest);
                            return;
                        } else {
                            SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut());
                            Stop();
                            return;
                        }
                    }
                    return;
                }
                StopTimerOut();
                String GetErrorMSGConnectFail = GetErrorMSGConnectFail();
                if (this.m_ErrorString != null) {
                    GetErrorMSGConnectFail = this.m_ErrorString;
                }
                if (isNeedRetry()) {
                    reconnection(SettingStep.Step_GetImageRequest);
                } else {
                    Stop();
                    SendMessage(RequestState.REQUEST_GET_IMAGE_DATA_ERROR, GetErrorMSGConnectFail);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_GetImageData$1, reason: invalid class name */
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
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetStorageInfoRequest.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetStorageInfoResponse.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetStorageInfoResponseSuccess.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetImageRequest.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetImageResponse.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetImageResponseSuccess.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
        }
    }
}
