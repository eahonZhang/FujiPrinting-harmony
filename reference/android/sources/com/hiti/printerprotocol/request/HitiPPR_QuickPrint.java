package com.hiti.printerprotocol.request;

import android.content.Context;
import com.hiti.jumpinfo.JumpPreferenceKey;
import com.hiti.printerprotocol.JobInfo;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.PrinterErrorCode;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.WirelessType;
import com.hiti.printerprotocol.utility.PrinterInfo;
import com.hiti.printerprotocol.utility.SendPhotoInfo;
import com.hiti.utility.ByteConvertUtility;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

/* loaded from: classes.dex */
public class HitiPPR_QuickPrint extends HitiPPR_PrinterCommandNew {
    public static String ERROR_BUSY_INITIAL_1001 = "ERROR_BUSY_INITIAL_1001";
    public static String ERROR_DATA_DELIVERY_1003 = "ERROR_DATA_DELIVERY_1003";
    public static String ERROR_FIND_NO_STORAGEID_1005 = "ERROR_FIND_NO_STORAGEID_1005";
    public static String ERROR_MODEL_1007 = "ERROR_MODEL_1007";
    public static String ERROR_PRINT_BUSY_1002 = "ERROR_PRINT_BUSY_1002";
    public static String ERROR_SIZE_NOT_MATCH_1004 = "ERROR_SIZE_NOT_MATCH_1004";
    public static String ERROR_STORAGE_ACCESS_DENIED_1006 = "ERROR_STORAGE_ACCESS_DENIED_1006";
    ArrayList<Byte> mFrameTypeList;
    private int mOneJobPicNum;
    private int m_AttrCleanLength;
    byte m_AttrCurrentMediaSize;
    String m_AttrErrorDescription;
    int m_AttrErrorDescriptionLength;
    Byte m_AttrErrorType;
    int m_AttrLenOfDiskName;
    byte m_AttrMediaSize;
    int m_AttrNumOfConsunableRemain;
    private int m_AttrPrintFrameLength;
    private long m_AttrPrintFrameNumber;
    Byte m_AttrPrinterStatus;
    byte[] m_AttrPrinterStatusFlag;
    String m_AttrSSID;
    int m_AttrSSIDLength;
    Byte m_AttrSecurityAlgorithm;
    String m_AttrSecurityKey;
    int m_AttrSecurityKeyLength;
    boolean m_AttrSelTexture;
    Boolean m_AttrTexturePrint;
    private int m_AttrUnCleanNumber;
    Context m_Context;
    private byte[][] m_NowObjectIdList;
    private byte[][] m_NowStorageIdList;
    ArrayList<byte[]> m_ObjIdsList;
    ArrayList<byte[]> m_StorageIdsList;
    boolean m_bCheckSDcardAccess;
    boolean m_bContinueJobState;
    boolean m_bContinueState;
    private boolean m_bCopiesPlus;
    boolean m_bCpAttrGet;
    byte m_bDuplex;
    private boolean m_bErrorOccur;
    private boolean m_bNext;
    private boolean m_bNotMath;
    private byte m_bSharpenValue;
    private boolean m_bStopForCancel;
    boolean m_bStorageError;
    private byte m_boMaskColor;
    byte m_byJobQTY;
    byte m_byteJobStatus;
    byte m_bytePrintout;
    int m_iCopiesOfJob;
    int m_iLastCp;
    int m_iNowCp;
    HashMap<String, Integer> m_iPaperCountList;
    ArrayList<Integer> m_iPhotoCopiesList;
    int m_iPreCopies;
    ArrayList<Integer> m_iPrintedJobIdList;
    private int m_iPrintedJobNumber;
    ArrayList<Integer> m_iQueueJobIdList;
    int m_iStorageErrNum;
    JumpPreferenceKey m_pref;
    String m_strDiskName;
    String m_strError0001;
    String m_strModel;
    String m_strPrintOutItem;
    private String m_strProductIDString;

    byte CheckBit(byte b, byte b2) {
        return (byte) (b & b2);
    }

    public String GetMediaSize(byte b) {
        return b == 1 ? "4x6" : b == 2 ? "5x7" : b == 3 ? "6x8" : b == 4 ? "6x9" : b == 5 ? "2x3" : "4x6";
    }

    public HitiPPR_QuickPrint(Context context, String str, int i, MSGHandler mSGHandler) {
        super(context, str, i, mSGHandler);
        this.m_AttrSSIDLength = -1;
        this.m_AttrSSID = null;
        this.m_AttrSecurityAlgorithm = (byte) -1;
        this.m_AttrSecurityKeyLength = -1;
        this.m_AttrSecurityKey = null;
        this.m_AttrPrinterStatusFlag = null;
        this.m_AttrPrinterStatus = (byte) -1;
        this.m_AttrErrorType = (byte) -1;
        this.m_AttrErrorDescriptionLength = -1;
        this.m_AttrErrorDescription = null;
        this.m_AttrNumOfConsunableRemain = -1;
        this.m_AttrCurrentMediaSize = (byte) -1;
        this.m_AttrTexturePrint = null;
        this.m_AttrSelTexture = false;
        this.m_bDuplex = (byte) 0;
        this.m_AttrMediaSize = (byte) -1;
        this.m_bytePrintout = (byte) -1;
        this.m_strPrintOutItem = "";
        this.m_strDiskName = null;
        this.m_AttrLenOfDiskName = -1;
        this.m_boMaskColor = (byte) 0;
        this.m_ObjIdsList = null;
        this.m_StorageIdsList = null;
        this.m_iPhotoCopiesList = null;
        this.m_bContinueJobState = false;
        this.m_byteJobStatus = (byte) -1;
        this.m_iPrintedJobIdList = null;
        this.m_iQueueJobIdList = null;
        this.m_iPrintedJobNumber = 0;
        this.mOneJobPicNum = 1;
        this.m_NowObjectIdList = null;
        this.m_NowStorageIdList = null;
        this.m_bStopForCancel = false;
        this.m_bCpAttrGet = false;
        this.m_bContinueState = false;
        this.m_iCopiesOfJob = -1;
        this.m_iLastCp = -1;
        this.m_iPreCopies = 0;
        this.m_iNowCp = 0;
        this.m_byJobQTY = (byte) 0;
        this.m_strError0001 = null;
        this.m_pref = null;
        this.m_strModel = null;
        this.m_iStorageErrNum = 0;
        this.m_bStorageError = false;
        this.m_bCheckSDcardAccess = false;
        this.m_bSharpenValue = (byte) -120;
        this.m_AttrPrintFrameLength = -1;
        this.m_AttrPrintFrameNumber = -1L;
        this.m_bNext = false;
        this.m_bErrorOccur = false;
        this.m_bNotMath = false;
        this.m_bCopiesPlus = false;
        this.m_strProductIDString = null;
        this.m_AttrUnCleanNumber = -1;
        this.m_AttrCleanLength = -1;
        this.m_iPaperCountList = null;
        this.mFrameTypeList = null;
        this.m_Context = context;
        this.m_OneJob = new JobInfo();
        JumpPreferenceKey jumpPreferenceKey = new JumpPreferenceKey(this.m_Context);
        this.m_pref = jumpPreferenceKey;
        this.m_strModel = jumpPreferenceKey.GetModelPreference();
        this.m_iPrintedJobIdList = new ArrayList<>();
        this.m_iQueueJobIdList = new ArrayList<>();
    }

    private void InitialAllAttribute() {
        this.m_AttrSSIDLength = -1;
        this.m_AttrSSID = null;
        this.m_AttrSecurityAlgorithm = (byte) -1;
        this.m_AttrSecurityKeyLength = -1;
        this.m_AttrSecurityKey = null;
        this.m_AttrPrinterStatusFlag = null;
        this.m_AttrErrorDescriptionLength = -1;
        this.m_AttrErrorDescription = null;
        this.m_AttrNumOfConsunableRemain = -1;
        this.m_AttrCurrentMediaSize = (byte) -1;
        this.m_AttrTexturePrint = null;
        this.m_strDiskName = null;
        this.m_AttrLenOfDiskName = -1;
        this.m_byteJobStatus = (byte) -1;
        this.m_AttrPrintFrameLength = -1;
        this.m_AttrPrintFrameNumber = -1L;
    }

    public void SetSharpenValue(byte b) {
        this.m_bSharpenValue = b;
    }

    public void PutIDs(ArrayList<Integer> arrayList, ArrayList<Integer> arrayList2) {
        if (arrayList != null) {
            this.m_ObjIdsList = new ArrayList<>();
            Iterator<Integer> it = arrayList.iterator();
            while (it.hasNext()) {
                this.m_ObjIdsList.add(ByteConvertUtility.IntToByte(it.next().intValue()));
            }
        }
        if (arrayList2 != null) {
            this.m_StorageIdsList = new ArrayList<>();
            Iterator<Integer> it2 = arrayList2.iterator();
            while (it2.hasNext()) {
                this.m_StorageIdsList.add(ByteConvertUtility.IntToByte(it2.next().intValue()));
            }
        }
        this.LOG.i("PutIDs", "m_ObjIdsList size: " + this.m_ObjIdsList);
        this.LOG.i("PutIDs", "m_StorageIdsList size: " + this.m_StorageIdsList);
    }

    public void SetProductID(String str) {
        this.m_strProductIDString = str;
    }

    public void SetPrintQTY(byte b) {
        this.m_byJobQTY = b;
    }

    public void PutCopies(ArrayList<Integer> arrayList) {
        this.m_iPhotoCopiesList = new ArrayList<>();
        if (arrayList != null) {
            Iterator<Integer> it = arrayList.iterator();
            while (it.hasNext()) {
                this.m_iPhotoCopiesList.add(Integer.valueOf(it.next().intValue()));
            }
            return;
        }
        for (int i = 0; i < this.m_ObjIdsList.size(); i++) {
            this.m_iPhotoCopiesList.add(1);
        }
    }

    public void SetPrintInfo(SendPhotoInfo sendPhotoInfo) {
        this.m_AttrSelTexture = sendPhotoInfo.GetTexture();
        this.m_bDuplex = sendPhotoInfo.GetDuplex() ? (byte) 1 : (byte) 0;
        this.m_AttrMediaSize = sendPhotoInfo.GetMediaSize();
        this.m_bytePrintout = sendPhotoInfo.GetPrintout();
        int GetPaperType = sendPhotoInfo.GetPaperType();
        this.m_strPrintOutItem = PrinterInfo.GetPrintoutItem(this.m_Context, GetPaperType);
        if (GetPaperType == 6) {
            this.m_strPrintOutItem = this.m_Context.getString(this.R_STRING_PRINT_OUT_6x8_2up);
        }
        if (sendPhotoInfo.GetDuplex()) {
            if (sendPhotoInfo.GetPaperType() == 6) {
                this.m_NowObjectIdList = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 4, 4);
                this.m_NowStorageIdList = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 4, 4);
            } else {
                this.m_NowObjectIdList = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 2, 4);
                this.m_NowStorageIdList = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 2, 4);
            }
        } else if (sendPhotoInfo.GetPaperType() == 6) {
            this.m_NowObjectIdList = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 2, 4);
            this.m_NowStorageIdList = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 2, 4);
        } else {
            this.m_NowObjectIdList = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 1, 4);
            this.m_NowStorageIdList = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, 1, 4);
        }
        this.mOneJobPicNum = this.m_NowObjectIdList.length;
        this.LOG.i("SetPrintInfo", "mOneJobPicNum: " + this.mOneJobPicNum);
    }

    public void ContinuePrint(int i, int i2) {
        this.m_iPrintedJobNumber = i / this.mOneJobPicNum;
        for (int i3 = 0; i3 < this.m_iPrintedJobNumber; i3++) {
            this.m_iPrintedJobIdList.add(1);
        }
        this.m_iLastCp = i2;
        this.m_bContinueState = true;
        this.LOG.e("ContinuePrint_m_iPrintedJobIdList", String.valueOf(this.m_iPrintedJobIdList));
    }

    public String GetAttrSSID() {
        return this.m_AttrSSID;
    }

    public void cancel() {
        this.m_bStopForCancel = true;
    }

    public String GetAttrSecurityKey() {
        return this.m_AttrSecurityKey;
    }

    public void StopForCancel() {
        this.m_bStopForCancel = true;
    }

    public boolean IsStopForCancel() {
        return this.m_bStopForCancel;
    }

    @Override // com.hiti.printerprotocol.request.HitiPPR_PrinterCommand
    public void StartRequest() {
        try {
            QuickPrint();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private void QuickPrint() throws InterruptedException {
        if (IsRunning()) {
            this.LOG.i("QuickPrint Step()", String.valueOf(GetCurrentStep()));
            switch (AnonymousClass1.$SwitchMap$com$hiti$printerprotocol$SettingStep[GetCurrentStep().ordinal()]) {
                case 1:
                    Stop();
                    break;
                case 2:
                    this.LOG.e("Step_Complete", "Step_Complete");
                    SendMessage(RequestState.REQUEST_QUICK_PRINT, String.valueOf(this.m_AttrUnCleanNumber));
                    Stop();
                    break;
                case 3:
                    String str = this.m_ErrorString != null ? this.m_ErrorString : "";
                    this.m_bErrorOccur = true;
                    SendMessage(RequestState.REQUEST_SEND_PHOTO_ERROR_DUETO_PRINTER, str);
                    DecideNextStep(SettingStep.Step_GetJobStatusRequest);
                    break;
                case 4:
                    InitialAllAttribute();
                    if (Authentication_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_AuthenticationResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 5:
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
                case 6:
                    if (Get_NetWork_Info_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetNetworkInfoResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 7:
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
                case 8:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            int i = this.m_AttrSSIDLength;
                            if (i == -1) {
                                byte b = this.m_lpReadData[2];
                                this.m_AttrSSIDLength = b;
                                DecideNextStepAndPrepareReadBuff(b + 1, 0, null);
                                break;
                            } else if (this.m_AttrSSID == null) {
                                char[] cArr = new char[i];
                                for (int i2 = 0; i2 < this.m_AttrSSIDLength; i2++) {
                                    cArr[i2] = (char) this.m_lpReadData[i2];
                                }
                                this.m_AttrSSID = String.valueOf(cArr);
                                if (this.m_lpReadData[this.m_AttrSSIDLength] == -1) {
                                    DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                    break;
                                } else {
                                    DecideNextStepAndPrepareReadBuff(4, 0, null);
                                    break;
                                }
                            } else if (this.m_AttrSecurityAlgorithm.byteValue() == -1) {
                                this.m_AttrSecurityAlgorithm = Byte.valueOf(this.m_lpReadData[3]);
                                DecideNextStepAndPrepareReadBuff(4, 0, null);
                                break;
                            } else {
                                int i3 = this.m_AttrSecurityKeyLength;
                                if (i3 == -1) {
                                    byte b2 = this.m_lpReadData[3];
                                    this.m_AttrSecurityKeyLength = b2;
                                    DecideNextStepAndPrepareReadBuff(b2 + 1, 0, null);
                                    break;
                                } else if (this.m_AttrSecurityKey == null) {
                                    char[] cArr2 = new char[i3];
                                    for (int i4 = 0; i4 < this.m_AttrSecurityKeyLength; i4++) {
                                        cArr2[i4] = (char) this.m_lpReadData[i4];
                                    }
                                    this.m_AttrSecurityKey = String.valueOf(cArr2);
                                    DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                    break;
                                }
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 9:
                    Thread.sleep(2000L);
                    if (Get_Printer_Status_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetPrinterStatusResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 10:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(17, 0, SettingStep.Step_GetPrinterStatusResponseSuccess);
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
                case 11:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_AttrPrinterStatusFlag == null) {
                                this.m_AttrPrinterStatusFlag = r0;
                                byte[] bArr = {this.m_lpReadData[3]};
                                this.m_AttrPrinterStatusFlag[1] = this.m_lpReadData[4];
                                this.m_AttrPrinterStatusFlag[2] = this.m_lpReadData[5];
                                this.m_AttrPrinterStatus = Byte.valueOf(this.m_lpReadData[10]);
                                this.m_AttrErrorType = Byte.valueOf(this.m_lpReadData[15]);
                                if (this.m_lpReadData[16] != -1) {
                                    DecideNextStepAndPrepareReadBuff(3, 0, null);
                                    break;
                                } else if (this.m_strError0001 != null) {
                                    this.m_strError0001 = null;
                                    DecideNextStep(SettingStep.Step_GetJobStatusRequest);
                                    this.m_AttrPrinterStatusFlag = null;
                                    this.m_AttrErrorDescription = null;
                                    this.m_AttrErrorDescriptionLength = -1;
                                    break;
                                } else {
                                    this.LOG.i("printer status", "" + ((int) this.m_AttrPrinterStatus.byteValue()));
                                    if (this.m_AttrPrinterStatus.byteValue() == 2) {
                                        if (this.m_iQueueJobIdList.size() == 0 || this.m_bContinueState) {
                                            SendMessage(354, ERROR_BUSY_INITIAL_1001);
                                            if (this.m_iPrintedJobIdList.size() * this.mOneJobPicNum < this.m_ObjIdsList.size()) {
                                                DecideNextStep(SettingStep.Step_PrepareCreateJobRequest);
                                            } else {
                                                DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                            }
                                        } else {
                                            SendMessage(354, ERROR_PRINT_BUSY_1002);
                                            DecideNextStep(SettingStep.Step_GetJobStatusRequest);
                                        }
                                        this.m_AttrPrinterStatusFlag = null;
                                        this.m_AttrErrorDescription = null;
                                        this.m_AttrErrorDescriptionLength = -1;
                                        break;
                                    } else {
                                        this.m_bContinueState = false;
                                        if (CheckBit(this.m_AttrPrinterStatusFlag[0], Byte.MIN_VALUE) == 0) {
                                            this.LOG.i("Qucik", "Not busy");
                                            if (this.m_iPrintedJobNumber * this.mOneJobPicNum == this.m_ObjIdsList.size()) {
                                                if (!this.m_iQueueJobIdList.isEmpty()) {
                                                    DecideNextStep(SettingStep.Step_GetJobStatusRequest);
                                                } else {
                                                    DecideNextStep(SettingStep.Step_GetUnCleanNumberRequest);
                                                }
                                            } else if ((this.m_iPrintedJobNumber + 1) * this.mOneJobPicNum == this.m_ObjIdsList.size() && this.m_iQueueJobIdList.size() == 1) {
                                                DecideNextStep(SettingStep.Step_GetJobStatusRequest);
                                            } else if (this.m_bStopForCancel) {
                                                DecideNextStep(SettingStep.Step_PrintingCancel);
                                            } else {
                                                DecideNextStep(SettingStep.Step_GetPrinterCapabilitiesRequest);
                                            }
                                        } else {
                                            this.LOG.i("Qucik", "busy");
                                            DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                            SendMessage(354, ERROR_BUSY_INITIAL_1001);
                                        }
                                        this.m_AttrPrinterStatusFlag = null;
                                        this.m_AttrErrorDescription = null;
                                        this.m_AttrErrorDescriptionLength = -1;
                                        break;
                                    }
                                }
                            } else {
                                int i5 = this.m_AttrErrorDescriptionLength;
                                if (i5 == -1) {
                                    byte b3 = this.m_lpReadData[2];
                                    this.m_AttrErrorDescriptionLength = b3;
                                    DecideNextStepAndPrepareReadBuff(b3 + 1, 0, null);
                                    break;
                                } else if (this.m_AttrErrorDescription == null) {
                                    char[] cArr3 = new char[i5];
                                    for (int i6 = 0; i6 < this.m_AttrErrorDescriptionLength; i6++) {
                                        cArr3[i6] = (char) this.m_lpReadData[i6];
                                    }
                                    String valueOf = String.valueOf(cArr3);
                                    this.m_AttrErrorDescription = valueOf;
                                    SetErrorMSG(valueOf);
                                    if (this.m_AttrErrorType.byteValue() == 16 && this.m_AttrErrorDescription.contains(PrinterErrorCode.ERROR_CODE_PRINTER_0001)) {
                                        DecideNextStep(SettingStep.Step_GetJobStatusRequest);
                                        this.m_strError0001 = this.m_AttrErrorDescription;
                                        this.m_AttrPrinterStatusFlag = null;
                                        this.m_AttrErrorDescriptionLength = -1;
                                        this.m_AttrErrorDescription = null;
                                        break;
                                    } else {
                                        DecideNextStep(SettingStep.Step_SendDataErrorDueToPrinter);
                                        this.LOG.e("!!m_AttrErrorDescription", "" + this.m_AttrErrorDescription);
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
                case 12:
                    this.m_AttrCurrentMediaSize = (byte) -1;
                    this.m_AttrTexturePrint = null;
                    if (Get_Printer_Capabilities_For_QuickPrint_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetPrinterCapabilitiesResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 13:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(5, 0, SettingStep.Step_GetPrinterCapabilitiesResponseSuccess);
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
                case 14:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_AttrCurrentMediaSize == -1) {
                                this.m_AttrCurrentMediaSize = this.m_lpReadData[3];
                                this.LOG.d("m_AttrMediaSize", "" + ((int) this.m_AttrMediaSize));
                                this.LOG.d("m_AttrCurrentMediaSize", "" + ((int) this.m_AttrCurrentMediaSize));
                                String str2 = this.m_strProductIDString;
                                if (str2 != null && !str2.equals(WirelessType.TYPE_P530D) && this.m_AttrMediaSize != this.m_AttrCurrentMediaSize) {
                                    String str3 = ERROR_SIZE_NOT_MATCH_1004 + ":" + GetMediaSize(this.m_AttrMediaSize) + ":" + GetMediaSize(this.m_AttrCurrentMediaSize);
                                    this.m_bNotMath = true;
                                    SetErrorMSG(str3);
                                    DecideNextStep(SettingStep.Step_Error);
                                    break;
                                } else {
                                    DecideNextStepAndPrepareReadBuff(5, 0, null);
                                    break;
                                }
                            } else if (this.m_AttrTexturePrint == null) {
                                if (this.m_lpReadData[3] == 1) {
                                    this.m_AttrTexturePrint = true;
                                } else {
                                    this.m_AttrTexturePrint = false;
                                }
                                DecideNextStep(SettingStep.Step_PrepareCreateJobRequest);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 15:
                    int size = (this.m_iPrintedJobNumber + this.m_iQueueJobIdList.size()) * this.mOneJobPicNum;
                    int intValue = this.m_iPhotoCopiesList.get(size).intValue();
                    this.LOG.i("Step Prepare Job ", "iPrintedJobNumber: " + this.m_iPrintedJobNumber);
                    this.LOG.i("Step Prepare Job  ", "iQueue ID Number: " + this.m_iQueueJobIdList.size());
                    this.LOG.i("Step Prepare Job  ", "iNextNumber: " + size);
                    int i7 = 0;
                    while (i7 < this.mOneJobPicNum) {
                        this.m_NowObjectIdList[i7] = (byte[]) this.m_ObjIdsList.get(size).clone();
                        int i8 = size + 1;
                        this.m_NowStorageIdList[i7] = (byte[]) this.m_StorageIdsList.get(size).clone();
                        this.LOG.i("m_NowObjectIdList " + i7, "obj: " + ByteConvertUtility.ByteToInt(this.m_NowObjectIdList[i7], 0, 4));
                        this.LOG.i("m_NowStorageIdList " + i7, "objSID: " + ByteConvertUtility.ByteToInt(this.m_NowStorageIdList[i7], 0, 4));
                        i7++;
                        size = i8;
                    }
                    int i9 = this.m_iLastCp;
                    if (i9 != -1) {
                        intValue -= i9;
                    }
                    this.m_OneJob.shJobId = 0;
                    this.m_OneJob.bFrmt = (byte) 1;
                    this.m_OneJob.shCopies = (short) intValue;
                    this.m_OneJob.bQlty = this.m_byJobQTY;
                    this.m_OneJob.bType = (byte) 1;
                    this.m_OneJob.bMSize = this.m_AttrMediaSize;
                    this.m_OneJob.bPrintLayout = this.m_bytePrintout;
                    if (this.m_AttrSelTexture && this.m_AttrTexturePrint.booleanValue()) {
                        this.m_OneJob.bTxtr = (byte) 1;
                    } else {
                        this.m_OneJob.bTxtr = (byte) 0;
                    }
                    this.m_OneJob.boDuplex = this.m_bDuplex;
                    this.m_offsetWrite = 0L;
                    this.m_OneJob.iTotal = 1;
                    this.m_OneJob.iMaskSize = 0;
                    this.m_OneJob.iTotalSize = 0;
                    this.m_OneJob.boMaskColor = this.m_boMaskColor;
                    this.m_OneJob.bSharpen = this.m_bSharpenValue;
                    if (this.m_maskData != null) {
                        this.m_OneJob.iTotal = 2;
                        this.m_OneJob.iMaskSize = this.m_maskData.length;
                    }
                    DecideNextStep(SettingStep.Step_GetStorageInfoRequest);
                    break;
                case 16:
                    this.m_AttrLenOfDiskName = -1;
                    this.m_strDiskName = null;
                    if (Get_Storage_Info_Request(this.m_NowStorageIdList[0])) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetStorageInfoResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 17:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetStorageInfoResponseSuccess);
                                break;
                            } else {
                                if (this.m_lpReadData[2] == 70 && this.m_lpReadData[3] == 1) {
                                    this.m_iStorageErrNum++;
                                    this.m_bStorageError = true;
                                    SetErrorMSG(ERROR_FIND_NO_STORAGEID_1005);
                                }
                                if (this.m_lpReadData[2] == 64 && this.m_lpReadData[3] == 4) {
                                    if (!this.m_bCheckSDcardAccess) {
                                        this.m_bCheckSDcardAccess = true;
                                        DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                        break;
                                    } else {
                                        SetErrorMSG(ERROR_STORAGE_ACCESS_DENIED_1006);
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
                case 18:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            int i10 = this.m_AttrLenOfDiskName;
                            if (i10 == -1) {
                                byte b4 = this.m_lpReadData[6];
                                this.m_AttrLenOfDiskName = b4;
                                DecideNextStepAndPrepareReadBuff(b4, 0, null);
                                break;
                            } else if (this.m_strDiskName == null) {
                                try {
                                    byte[] bArr2 = new byte[i10];
                                    for (int i11 = 0; i11 < this.m_AttrLenOfDiskName; i11++) {
                                        bArr2[i11] = this.m_lpReadData[i11];
                                    }
                                    this.m_strDiskName = new String(bArr2, "BIG5");
                                    DecideNextStep(SettingStep.Step_CreateJobRequest);
                                    break;
                                } catch (UnsupportedEncodingException e) {
                                    e.printStackTrace();
                                    DecideErrorStatus();
                                    break;
                                }
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                        break;
                    }
                    break;
                case 19:
                    if (Create_Job_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_CreateJobResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                        break;
                    }
                case 20:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(8, 0, SettingStep.Step_CreateJobResponseSuccess);
                                break;
                            } else {
                                this.LOG.e("CreateJob ReadResponse", "" + ((int) this.m_lpReadData[2]) + ((int) this.m_lpReadData[3]));
                                DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                break;
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 21:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_lpReadData[7] == -1) {
                                this.m_OneJob.shJobId = ByteConvertUtility.ByteToInt(this.m_lpReadData, 3, 4);
                                DecideNextStep(SettingStep.Step_StartJobRequest);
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
                case 22:
                    if (Start_Job_For_QuickPrint_Request(this.m_NowObjectIdList, this.m_NowStorageIdList)) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_StartJobResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 23:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                SendMessage(354, ERROR_BUSY_INITIAL_1001);
                                DecideNextStep(SettingStep.Step_SendDataRequest);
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
                case 24:
                    if (Send_Data_On_Printer_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_SendDataResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 25:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStep(SettingStep.Step_GetJobStatusRequest);
                                this.m_strDiskName = null;
                                this.m_AttrLenOfDiskName = -1;
                                this.m_iQueueJobIdList.add(Integer.valueOf(this.m_OneJob.shJobId));
                                SendMessage(RequestState.REQUEST_QUICK_PRINT_SENDED_DONE, String.valueOf((this.m_iPrintedJobIdList.size() + this.m_iQueueJobIdList.size()) * this.mOneJobPicNum));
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
                case 26:
                    this.m_byteJobStatus = (byte) -1;
                    if (this.m_iQueueJobIdList.isEmpty()) {
                        DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                        break;
                    } else if (Get_Job_Status_Request(this.m_iQueueJobIdList.get(0).intValue())) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetJobStatusResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 27:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(5, 0, SettingStep.Step_GetJobStatusResponseSuccess);
                                break;
                            } else if (this.m_lpReadData[2] == 66 && this.m_lpReadData[3] == 2) {
                                this.m_strError0001 = null;
                                this.m_bNext = true;
                                this.LOG.i("Step_GetJobStatusResponse m_bNext", String.valueOf(this.m_bNext));
                                this.m_iPrintedJobIdList.add(this.m_iQueueJobIdList.get(0));
                                this.m_iPrintedJobNumber = this.m_iPrintedJobIdList.size();
                                this.m_iQueueJobIdList.remove(0);
                                if (this.m_bErrorOccur) {
                                    Stop();
                                    break;
                                } else {
                                    DecideNextStep(SettingStep.Step_GetPrintFrameRequest);
                                    break;
                                }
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
                case 28:
                    if (this.m_bStopForCancel) {
                        DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                    } else if (this.m_iPrintedJobNumber * this.mOneJobPicNum < this.m_ObjIdsList.size()) {
                        if (this.m_iQueueJobIdList.isEmpty()) {
                            DecideNextStep(SettingStep.Step_PrepareCreateJobRequest);
                        } else {
                            Thread.sleep(1500L);
                            DecideNextStep(SettingStep.Step_GetJobStatusRequest);
                        }
                    } else if (this.m_iPrintedJobNumber * this.mOneJobPicNum == this.m_ObjIdsList.size()) {
                        DecideNextStep(SettingStep.Step_GetUnCleanNumberRequest);
                    }
                    this.m_iCopiesOfJob = 0;
                    this.m_iPreCopies = 0;
                    break;
                case 29:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_byteJobStatus == -1) {
                                this.m_byteJobStatus = this.m_lpReadData[3];
                                if (this.m_lpReadData[4] != -1) {
                                    this.m_bCpAttrGet = true;
                                    DecideNextStepAndPrepareReadBuff(12, 0, null);
                                    break;
                                }
                            }
                            if (this.m_bCpAttrGet) {
                                this.m_bCpAttrGet = false;
                                int ByteToInt = ByteConvertUtility.ByteToInt(this.m_lpReadData, 3, 4);
                                this.m_iCopiesOfJob = ByteToInt;
                                if (ByteToInt > 0 && ByteToInt == this.m_iPreCopies + 1) {
                                    this.m_iPreCopies = ByteToInt;
                                    this.m_bCopiesPlus = true;
                                    this.LOG.i("m_iCopiesOfJob", String.valueOf(this.m_iCopiesOfJob));
                                    DecideNextStep(SettingStep.Step_GetPrintFrameRequest);
                                    break;
                                }
                            }
                            DecideNextStep(SettingStep.Step_GetJobStatusResponseSuccess_plus);
                            break;
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 30:
                    if (this.m_bStopForCancel) {
                        DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                        break;
                    } else {
                        byte b5 = this.m_byteJobStatus;
                        if (b5 == Byte.MIN_VALUE) {
                            String str4 = this.m_strError0001;
                            if (str4 != null) {
                                SendMessage(RequestState.REQUEST_SEND_PHOTO_ERROR_DUETO_PRINTER, str4);
                                this.m_strError0001 = null;
                            }
                            if (this.m_iPrintedJobNumber * this.mOneJobPicNum < this.m_ObjIdsList.size()) {
                                if ((this.m_iPrintedJobNumber + this.m_iQueueJobIdList.size()) * this.mOneJobPicNum >= this.m_ObjIdsList.size()) {
                                    DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                    break;
                                } else if (this.m_iQueueJobIdList.size() < 2) {
                                    DecideNextStep(SettingStep.Step_PrepareCreateJobRequest);
                                    break;
                                } else {
                                    DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                    break;
                                }
                            } else {
                                DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                break;
                            }
                        } else {
                            if (b5 != 2) {
                                this.m_strError0001 = null;
                                SendMessage(354, ERROR_BUSY_INITIAL_1001);
                            }
                            if (this.m_bErrorOccur) {
                                Stop();
                                break;
                            } else {
                                DecideNextStep(SettingStep.Step_GetPrinterStatusRequest);
                                break;
                            }
                        }
                    }
                case 31:
                    if (this.m_iPaperCountList == null) {
                        this.m_iPaperCountList = new HashMap<>();
                    }
                    String str5 = this.m_strProductIDString;
                    if (str5 != null) {
                        this.mFrameTypeList = PrinterInfo.SetFrameType(str5);
                    }
                    GetPrintFrameCount();
                    break;
                case 32:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(3, 0, SettingStep.Step_GetPrintFrameResponseSuccess);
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
                case 33:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            int i12 = this.m_AttrPrintFrameLength;
                            if (i12 == -1) {
                                int i13 = (this.m_lpReadData[1] << 8) | this.m_lpReadData[2];
                                this.m_AttrPrintFrameLength = i13;
                                DecideNextStepAndPrepareReadBuff(i13, 0, null);
                                break;
                            } else if (this.m_AttrPrintFrameNumber == -1) {
                                if (i12 == 7) {
                                    long ByteToLong = ByteConvertUtility.ByteToLong(this.m_lpReadData, 3, 4);
                                    this.m_AttrPrintFrameNumber = ByteToLong;
                                    int GetPrinterPageNumber = GetPrinterPageNumber(this.m_strProductIDString, ByteToLong);
                                    String GetFrameName = PrinterInfo.GetFrameName(this.m_Context, this.mFrameTypeList.get(0).byteValue());
                                    this.m_iPaperCountList.put(GetFrameName, Integer.valueOf(GetPrinterPageNumber));
                                    if (GetFrameName.equals(this.m_strPrintOutItem)) {
                                        if (this.m_bNext) {
                                            SendMessage(RequestState.REQUEST_QUICK_PRINT_NEXT, String.valueOf(GetPrinterPageNumber));
                                        }
                                        if (this.m_bCopiesPlus) {
                                            this.m_bCopiesPlus = false;
                                            SendMessage(RequestState.REQUEST_CHECK_COPIES, String.valueOf(GetPrinterPageNumber));
                                        }
                                    }
                                    this.m_AttrPrintFrameNumber = -1L;
                                    this.m_AttrPrintFrameLength = -1;
                                    if (this.mFrameTypeList.size() > 0) {
                                        this.mFrameTypeList.remove(0);
                                    }
                                    if (this.mFrameTypeList.size() > 0) {
                                        GetPrintFrameCount();
                                        break;
                                    } else {
                                        SendMessage(RequestState.REQUEST_GPS_TOTAL_PRINTED_COUNT, null);
                                        if (this.m_bNext) {
                                            this.m_bNext = false;
                                            DecideNextStep(SettingStep.Step_GetJobStatusResponse_plus);
                                            break;
                                        } else {
                                            DecideNextStep(SettingStep.Step_GetJobStatusResponseSuccess_plus);
                                            break;
                                        }
                                    }
                                } else {
                                    DecideNextStep(SettingStep.Step_Error);
                                    break;
                                }
                            }
                        }
                    } else {
                        DecideErrorStatus();
                        break;
                    }
                    break;
                case 34:
                    if (Get_UnClean_Number_Request()) {
                        DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetUnCleanNumberResponse);
                        break;
                    } else {
                        DecideNextStep(SettingStep.Step_Error);
                        break;
                    }
                case 35:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (CheckCommandSuccess()) {
                                DecideNextStepAndPrepareReadBuff(3, 0, SettingStep.Step_GetUnCleanNumberResponseSuccess);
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
                case 36:
                    if (ReadResponse(5000)) {
                        if (IsReadComplete()) {
                            if (this.m_AttrCleanLength == -1) {
                                this.m_AttrCleanLength = this.m_lpReadData[2];
                                this.LOG.i("m_AttrCleanLength", "" + this.m_AttrCleanLength);
                                DecideNextStepAndPrepareReadBuff(this.m_AttrCleanLength, 0, null);
                                break;
                            } else {
                                byte b6 = this.m_lpReadData[0];
                                this.LOG.i("Get Clean Flag", "" + ((int) b6));
                                if ((b6 & 128) == 0 && this.m_AttrUnCleanNumber == -1) {
                                    int ByteToInt2 = ByteConvertUtility.ByteToInt(this.m_lpReadData, 3, 4);
                                    this.LOG.i("iUnCleanFrame", "" + ByteToInt2);
                                    if (ByteToInt2 >= 0) {
                                        this.m_AttrUnCleanNumber = ByteToInt2 / 4;
                                        DecideNextStep(SettingStep.Step_Complete);
                                        break;
                                    }
                                }
                            }
                        }
                        DecideNextStep(SettingStep.Step_Error);
                        break;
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
                this.LOG.e("Quick-IsConnectError", GetErrorMSGConnectFail);
                if (!this.m_bNotMath) {
                    this.m_iResponseErrorTimes++;
                }
                if (this.m_iResponseErrorTimes < 10 ? Reconnection() : false) {
                    return;
                }
                Stop();
                SendMessage(RequestState.REQUEST_QUICK_PRINT_ERROR, GetErrorMSGConnectFail);
                return;
            }
            if (IsTimeoutError()) {
                String GetErrorMSGTimeOut = GetErrorMSGTimeOut();
                this.LOG.e("Quick-IsTimeoutError", GetErrorMSGTimeOut);
                this.m_iResponseErrorTimes++;
                if (this.m_iResponseErrorTimes < 10 ? Reconnection() : false) {
                    return;
                }
                Stop();
                SendMessage(RequestState.REQUEST_TIMEOUT_ERROR, GetErrorMSGTimeOut);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* renamed from: com.hiti.printerprotocol.request.HitiPPR_QuickPrint$1, reason: invalid class name */
    /* loaded from: classes.dex */
    public static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$hiti$printerprotocol$SettingStep;

        static {
            int[] iArr = new int[SettingStep.values().length];
            $SwitchMap$com$hiti$printerprotocol$SettingStep = iArr;
            try {
                iArr[SettingStep.Step_PrintingCancel.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_Complete.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_SendDataErrorDueToPrinter.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_AuthenticationRequest.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_AuthenticationResponse.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetNetworkInfoRequest.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetNetworkInfoResponse.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetNetworkInfoResponseSuccess.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusRequest.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusResponse.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterStatusResponseSuccess.ordinal()] = 11;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesRequest.ordinal()] = 12;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesResponse.ordinal()] = 13;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrinterCapabilitiesResponseSuccess.ordinal()] = 14;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_PrepareCreateJobRequest.ordinal()] = 15;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetStorageInfoRequest.ordinal()] = 16;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetStorageInfoResponse.ordinal()] = 17;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetStorageInfoResponseSuccess.ordinal()] = 18;
            } catch (NoSuchFieldError unused18) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_CreateJobRequest.ordinal()] = 19;
            } catch (NoSuchFieldError unused19) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_CreateJobResponse.ordinal()] = 20;
            } catch (NoSuchFieldError unused20) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_CreateJobResponseSuccess.ordinal()] = 21;
            } catch (NoSuchFieldError unused21) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_StartJobRequest.ordinal()] = 22;
            } catch (NoSuchFieldError unused22) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_StartJobResponse.ordinal()] = 23;
            } catch (NoSuchFieldError unused23) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_SendDataRequest.ordinal()] = 24;
            } catch (NoSuchFieldError unused24) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_SendDataResponse.ordinal()] = 25;
            } catch (NoSuchFieldError unused25) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetJobStatusRequest.ordinal()] = 26;
            } catch (NoSuchFieldError unused26) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetJobStatusResponse.ordinal()] = 27;
            } catch (NoSuchFieldError unused27) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetJobStatusResponse_plus.ordinal()] = 28;
            } catch (NoSuchFieldError unused28) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetJobStatusResponseSuccess.ordinal()] = 29;
            } catch (NoSuchFieldError unused29) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetJobStatusResponseSuccess_plus.ordinal()] = 30;
            } catch (NoSuchFieldError unused30) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrintFrameRequest.ordinal()] = 31;
            } catch (NoSuchFieldError unused31) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrintFrameResponse.ordinal()] = 32;
            } catch (NoSuchFieldError unused32) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetPrintFrameResponseSuccess.ordinal()] = 33;
            } catch (NoSuchFieldError unused33) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetUnCleanNumberRequest.ordinal()] = 34;
            } catch (NoSuchFieldError unused34) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetUnCleanNumberResponse.ordinal()] = 35;
            } catch (NoSuchFieldError unused35) {
            }
            try {
                $SwitchMap$com$hiti$printerprotocol$SettingStep[SettingStep.Step_GetUnCleanNumberResponseSuccess.ordinal()] = 36;
            } catch (NoSuchFieldError unused36) {
            }
        }
    }

    public void SetMaskColor(byte b) {
        this.m_boMaskColor = b;
    }

    public byte GetMaskColor() {
        return this.m_boMaskColor;
    }

    public int GetJobId() {
        return this.m_OneJob.shJobId;
    }

    public int GetPrintedLastCopies() {
        int i = this.m_iCopiesOfJob;
        if (i == -1) {
            i = 0;
        }
        int i2 = this.m_iLastCp;
        if (i2 != -1) {
            i += i2;
        }
        this.LOG.e("Get_iLastCp", String.valueOf(i));
        return i;
    }

    public int GetPrintedCount() {
        return this.m_iPrintedJobIdList.size() * this.mOneJobPicNum;
    }

    public HashMap<String, Integer> GetTotalPrintedFrameRecord() {
        return this.m_iPaperCountList;
    }

    public void InitTotalPrintedCountList() {
        HashMap<String, Integer> hashMap = this.m_iPaperCountList;
        if (hashMap != null) {
            hashMap.clear();
        }
    }

    private void GetPrintFrameCount() {
        ArrayList<Byte> arrayList;
        if (this.m_strProductIDString == null || (arrayList = this.mFrameTypeList) == null || arrayList.isEmpty()) {
            return;
        }
        if (Get_Print_Frame_Or_Page_Request(this.mFrameTypeList.get(0).byteValue())) {
            DecideNextStepAndPrepareReadBuff(7, 0, SettingStep.Step_GetPrintFrameResponse);
        } else {
            DecideNextStep(SettingStep.Step_Error);
        }
    }
}
