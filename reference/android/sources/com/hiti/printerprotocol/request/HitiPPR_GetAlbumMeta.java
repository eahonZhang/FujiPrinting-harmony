package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.utility.ByteConvertUtility;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class HitiPPR_GetAlbumMeta extends HitiPPR_PrinterCommandNew {
    ArrayList<byte[]> m_AlbumIdList;
    int m_AlbumIdNum;
    ArrayList<byte[]> m_AlbumStorageIdList;
    String m_AttrSSID;
    int m_AttrSSIDLength;
    byte m_AttrSecurityAlgorithm;
    String m_AttrSecurityKey;
    int m_AttrSecurityKeyLength;
    ArrayList<byte[]> m_AttrStorageIdList;
    int m_AttrStorageIdNum;
    byte[] m_NowStorageId;
    int m_cntPhoto;
    int m_iLastRead;
    int m_iRead;
    int m_readNum;
    int m_storageIdNum;

    byte CheckBit(byte b, byte b2) {
        return (byte) (b & b2);
    }

    public HitiPPR_GetAlbumMeta(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_AttrSSIDLength = -1;
        this.m_AttrSSID = null;
        this.m_AttrSecurityAlgorithm = (byte) -1;
        this.m_AttrSecurityKeyLength = -1;
        this.m_AttrSecurityKey = null;
        this.m_storageIdNum = -1;
        this.m_AttrStorageIdNum = -1;
        this.m_AttrStorageIdList = null;
        this.m_AlbumStorageIdList = null;
        this.m_AlbumIdNum = -1;
        this.m_NowStorageId = null;
        this.m_AlbumIdList = null;
        this.m_cntPhoto = 1;
        this.m_iRead = -1;
        this.m_iLastRead = -1;
        this.m_readNum = 0;
        this.LOG.i("HitiPPR_GetAlbumMeta", "HitiPPR_GetAlbumMeta");
    }

    public void GetAlbumID(ArrayList<byte[]> arrayList, ArrayList<byte[]> arrayList2) {
        this.LOG.i("HitiPPR_GetAlbumMeta", "m_AlbumIdList: " + this.m_AlbumIdList);
        ArrayList<byte[]> arrayList3 = this.m_AlbumIdList;
        if (arrayList3 == null || this.m_AlbumStorageIdList == null) {
            return;
        }
        Iterator<byte[]> it = arrayList3.iterator();
        while (it.hasNext()) {
            arrayList.add(it.next());
        }
        Iterator<byte[]> it2 = this.m_AlbumStorageIdList.iterator();
        while (it2.hasNext()) {
            arrayList2.add(it2.next());
        }
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        GetAlbumId();
    }

    private void GetAlbumId() {
        if (IsRunning()) {
            this.LOG.i("HitiPPR_GetAlbumMeta", String.valueOf(GetCurrentStep()));
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    this.LOG.d("HitiPPR_GetAlbumMeta", "Step_Complete m_AlbumIdNum: " + this.m_AlbumIdNum);
                    if (this.m_AlbumIdNum == 0) {
                        Stop();
                        SendMessage(RequestState.REQUEST_GET_ALBUM_ID_META_ERROR, this.m_Context.getString(this.R_STRING_ERROR_NOPHOTO));
                        this.m_AlbumIdNum = -1;
                        break;
                    } else {
                        this.LOG.i("HitiPPR_GetAlbumMeta", "REQUEST_GET_ALBUM_ID_META");
                        SendMessage(RequestState.REQUEST_GET_ALBUM_ID_META, null);
                        StopForNextCommand();
                        break;
                    }
                case 2:
                    this.LOG.i("HitiPPR_GetAlbumMeta", "Step_AuthenticationRequest");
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
                    this.LOG.i("HitiPPR_GetAlbumMeta", "Step_AuthenticationResponse");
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
                    this.LOG.i("HitiPPR_GetAlbumMeta", "Step_GetStorageIdRequest");
                    if (Get_Storage_Id_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetStorageIdResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 5:
                    this.LOG.i("HitiPPR_GetAlbumMeta", "Step_GetStorageIdResponse");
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
                    this.LOG.i("HitiPPR_GetAlbumMeta", "Step_GetStorageIdResponseSuccess");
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
                                DecideNextStep(SettingStep.Step_GetObjectHandleRequest);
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
                case 7:
                    this.LOG.i("HitiPPR_GetAlbumMeta", "Step_GetObjectHandleRequest");
                    int i3 = this.m_storageIdNum;
                    if (i3 == 0) {
                        DecideNextStep(SettingStep.Step_Complete);
                        break;
                    } else {
                        if (i3 == -1) {
                            this.m_storageIdNum = this.m_AttrStorageIdList.size();
                            this.m_AlbumIdList = new ArrayList<>();
                            this.m_AlbumStorageIdList = new ArrayList<>();
                        }
                        ArrayList<byte[]> arrayList = this.m_AttrStorageIdList;
                        int i4 = this.m_storageIdNum - 1;
                        this.m_storageIdNum = i4;
                        byte[] bArr2 = arrayList.get(i4);
                        this.m_NowStorageId = bArr2;
                        if (Get_Object_Handle_Request(bArr2, new byte[]{-1, -1, -1, -1}, new byte[]{48, 2})) {
                            DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetObjectHandleResponse);
                            break;
                        } else {
                            DecideNextStep(SettingStep.Step_Error);
                            break;
                        }
                    }
                case 8:
                    this.LOG.i("HitiPPR_GetAlbumMeta", "Step_GetObjectHandleResponse");
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(4, 0, SettingStep.Step_GetObjectHandleResponseSuccess);
                                break;
                            } else {
                                if (this.m_lpReadData[2] == 70 && this.m_lpReadData[3] == 5) {
                                    SetErrorMSG(this.m_Context.getString(this.R_STRING_ERROR_NOPHOTO));
                                }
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
                    this.LOG.i("HitiPPR_GetAlbumMeta", "Step_GetObjectHandleResponseSuccess");
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            this.LOG.i("HitiPPR_GetAlbumMeta m_AlbumIdNum", String.valueOf(this.m_AlbumIdNum));
                            if (this.m_AlbumIdNum == -1) {
                                this.m_AlbumIdNum = ByteConvertUtility.ByteToInt(this.m_lpReadData, 0, 4);
                                this.LOG.e("HitiPPR_GetAlbumMeta **m_AlbumIdNum", String.valueOf(this.m_AlbumIdNum));
                                int i5 = this.m_AlbumIdNum;
                                if (i5 == 0) {
                                    DecideNextStep(SettingStep.Step_Complete);
                                    break;
                                } else {
                                    this.m_lpReadData = new byte[i5 * 4];
                                    int i6 = this.m_AlbumIdNum * 4;
                                    this.m_iRead = i6;
                                    DecideNextStepAndPrepareReadBuff(i6, 0, null);
                                    break;
                                }
                            } else {
                                int i7 = this.m_iRead / 4;
                                this.LOG.i("HitiPPR_GetAlbumMeta num of ID this time", String.valueOf(i7));
                                for (int i8 = 0; i8 < i7; i8++) {
                                    byte[] bArr3 = new byte[4];
                                    for (int i9 = 0; i9 < 4; i9++) {
                                        bArr3[i9] = this.m_lpReadData[(i8 * 4) + i9];
                                    }
                                    this.m_AlbumIdList.add(bArr3);
                                    this.m_AlbumStorageIdList.add(this.m_NowStorageId);
                                    this.LOG.i("HitiPPR_GetAlbumMeta Add albumId", "" + Integer.toHexString(ByteConvertUtility.ByteToInt(bArr3, 0, 4)));
                                }
                                this.LOG.i("HitiPPR_GetAlbumMeta", "m_readNum " + this.m_readNum);
                                int i10 = this.m_readNum;
                                if (i10 == 0) {
                                    DecideNextStep(SettingStep.Step_GetObjectHandleRequest);
                                    this.m_AlbumIdNum = -1;
                                    this.m_cntPhoto = 1;
                                    this.m_iRead = -1;
                                    this.m_iLastRead = -1;
                                    this.m_readNum = 0;
                                    break;
                                } else if (i10 == 1) {
                                    int i11 = this.m_iLastRead;
                                    this.m_iRead = i11;
                                    DecideNextStepAndPrepareReadBuff(i11, 0, null);
                                    this.m_iLastRead = 0;
                                    this.m_readNum = 0;
                                    break;
                                } else {
                                    int i12 = this.m_cntPhoto + 1;
                                    this.m_cntPhoto = i12;
                                    if (i12 == i10 + 1) {
                                        int i13 = this.m_iLastRead;
                                        if (i13 == 0) {
                                            DecideNextStep(SettingStep.Step_GetObjectHandleRequest);
                                            this.m_AlbumIdNum = -1;
                                            this.m_cntPhoto = 1;
                                            this.m_iRead = -1;
                                            this.m_iLastRead = -1;
                                            this.m_readNum = 0;
                                            break;
                                        } else {
                                            this.m_iRead = i13;
                                            DecideNextStepAndPrepareReadBuff(i13, 0, null);
                                            this.m_readNum = 0;
                                            break;
                                        }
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
                SendMessage(RequestState.REQUEST_GET_ALBUM_ID_META_ERROR, GetErrorMSGConnectFail);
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
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_GetAlbumMeta$1, reason: invalid class name */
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
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectHandleRequest.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectHandleResponse.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetObjectHandleResponseSuccess.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
        }
    }
}
