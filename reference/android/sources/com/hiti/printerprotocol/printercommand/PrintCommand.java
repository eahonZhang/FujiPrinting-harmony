package com.hiti.printerprotocol.printercommand;

import android.content.Context;
import android.os.Bundle;
import android.os.Message;
import android.util.Pair;
import com.hiti.printerprotocol.MSGHandler;
import com.hiti.printerprotocol.RequestState;
import com.hiti.printerprotocol.SettingStep;
import com.hiti.printerprotocol.printercommand.BasicCommand;
import com.hiti.printerprotocol.printercommand.ICommand;
import com.hiti.printerprotocol.request.HitiPPR_BurnFirmware;
import com.hiti.printerprotocol.request.HitiPPR_GetAlbumData;
import com.hiti.printerprotocol.request.HitiPPR_GetAlbumMeta;
import com.hiti.printerprotocol.request.HitiPPR_GetAllSetting;
import com.hiti.printerprotocol.request.HitiPPR_SetAutoPowerOff;
import com.hiti.printerprotocol.request.HitiPPR_SetWifiModeSetting;
import com.hiti.printerprotocol.request.HitiPPR_SetWifiSetting;
import com.hiti.printerprotocol.utility.BurnFWUtility;
import com.hiti.utility.ByteConvertUtility;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;

/* loaded from: classes.dex */
public class PrintCommand extends BasicCommand {
    HitiPPR_BurnFirmware mHitiPPR_BurnFirmware;
    HitiPPR_GetAlbumData mHitiPPR_GetAlbumData;
    HitiPPR_GetAlbumMeta mHitiPPR_GetAlbumMeta;
    HitiPPR_GetAllSetting mHitiPPR_GetAllSetting;
    HitiPPR_SetAutoPowerOff mHitiPPR_SetAutoPowerOff;
    HitiPPR_SetWifiModeSetting mHitiPPR_SetWifiModeSetting;
    HitiPPR_SetWifiSetting mHitiPPR_SetWifiSetting;
    private ArrayList<byte[]> m_AlbumIDList;
    private ArrayList<byte[]> m_AlbumSIDList;

    public PrintCommand(Context context) {
        super(context);
        this.mHitiPPR_GetAlbumMeta = null;
        this.mHitiPPR_GetAlbumData = null;
        this.mHitiPPR_GetAllSetting = null;
        this.mHitiPPR_SetWifiSetting = null;
        this.mHitiPPR_SetWifiModeSetting = null;
        this.mHitiPPR_SetAutoPowerOff = null;
        this.mHitiPPR_BurnFirmware = null;
        this.m_AlbumIDList = null;
        this.m_AlbumSIDList = null;
        initial();
        this.m_AlbumIDList = new ArrayList<>();
        this.m_AlbumSIDList = new ArrayList<>();
        this.TAG = "PrintCommand";
    }

    private void initial() {
        this.mPrinterHandler = new PrinterHandler();
    }

    @Override // com.hiti.printerprotocol.printercommand.BasicCommand
    public void reStart(Context context) {
        super.reStart(context);
        initial();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class PrinterHandler extends BasicCommand.PrintHandler {
        private PrinterHandler() {
            super();
        }

        @Override // com.hiti.printerprotocol.printercommand.BasicCommand.PrintHandler, android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
            if (message.what != 377) {
                PrintCommand.this.LOG.i(PrintCommand.this.TAG, "print step  m_bThreadStop: " + message.what);
            }
            if (PrintCommand.this.m_bThreadStop) {
                return;
            }
            if (PrintCommand.this.mCallBack != null) {
                PrintCommand.this.mCallBack.onShowWaitingDialog(false);
            }
            int i = message.what;
            if (i == 306) {
                PrintCommand.this.setSocket(null);
                PrintCommand.this.ShowError(ICommand.Error.Error_recovery_fail, message.getData().getString(MSGHandler.MSG));
                return;
            }
            if (i == 401) {
                if (PrintCommand.this.mHitiPPR_GetAlbumData != null) {
                    PrintCommand.this.setSocket(null);
                    if (message.getData().getString(MSGHandler.MSG).equals(SettingStep.Step_Album_Data_reconnection.name())) {
                        PrintCommand printCommand = PrintCommand.this;
                        printCommand.getAlbumInfoCommand(printCommand.mHitiPPR_GetAlbumData.getJob(true), PrintCommand.this.mHitiPPR_GetAlbumData.getRetryTimes());
                        return;
                    }
                    return;
                }
                return;
            }
            if (i == 327) {
                PrintCommand printCommand2 = PrintCommand.this;
                printCommand2.setSocket(printCommand2.mHitiPPR_SetWifiSetting.GetSocket());
                String GetSSID = PrintCommand.this.mHitiPPR_SetWifiSetting.GetSSID();
                String GetSSID2 = PrintCommand.this.mHitiPPR_SetWifiSetting.GetSSID();
                if (PrintCommand.this.HaveListener()) {
                    ((ICommand.ISetting) PrintCommand.this.mCallBack).setSecurityInfoDone(GetSSID, GetSSID2);
                    return;
                }
                return;
            }
            if (i == 328) {
                PrintCommand.this.setSocket(null);
                PrintCommand.this.ShowError(ICommand.Error.Error_Set_Security_info_fail, message.getData().getString(MSGHandler.MSG));
                return;
            }
            if (i == 346) {
                PrintCommand printCommand3 = PrintCommand.this;
                printCommand3.setSocket(printCommand3.mHitiPPR_GetAlbumData.GetSocket());
                if (PrintCommand.this.HaveListener()) {
                    ((ICommand.IAlbum) PrintCommand.this.mCallBack).onGetAlbumInfoFinished(PrintCommand.this.mHitiPPR_GetAlbumData.getJob(false));
                    return;
                }
                return;
            }
            if (i == 347) {
                PrintCommand.this.setSocket(null);
                PrintCommand.this.ShowError(ICommand.Error.Error_Get_album_name_and_numbers_of_photo_fail, message.getData().getString(MSGHandler.MSG));
                return;
            }
            if (i == 398) {
                PrintCommand printCommand4 = PrintCommand.this;
                printCommand4.setSocket(printCommand4.mHitiPPR_SetWifiModeSetting.GetSocket());
                String ssid = PrintCommand.this.mHitiPPR_SetWifiModeSetting.getSSID();
                String password = PrintCommand.this.mHitiPPR_SetWifiModeSetting.getPassword();
                if (PrintCommand.this.HaveListener()) {
                    ((ICommand.ISetting) PrintCommand.this.mCallBack).setWifiModeDone(ssid, password);
                    return;
                }
                return;
            }
            if (i == 399) {
                PrintCommand.this.setSocket(null);
                PrintCommand.this.ShowError(ICommand.Error.Error_Set_wifi_mode_fail, message.getData().getString(MSGHandler.MSG));
                return;
            }
            switch (i) {
                case RequestState.REQUEST_COMPLETE_DUETO_SAME_VERSION /* 313 */:
                    PrintCommand.this.setSocket(null);
                    PrintCommand.this.ShowError(ICommand.Error.Error_firmware_same_version_fail, "");
                    return;
                case RequestState.REQUEST_COMPLETE_DUETO_CHECK_SUM_ERROR /* 314 */:
                    PrintCommand.this.setSocket(null);
                    PrintCommand.this.ShowError(ICommand.Error.Error_firmware_check_sum_fail, "");
                    return;
                case RequestState.REQUEST_BURN_FIRMWARE /* 315 */:
                    PrintCommand.this.setSocket(null);
                    if (PrintCommand.this.HaveListener()) {
                        ((ICommand.ISetting) PrintCommand.this.mCallBack).updateFirmwareSentDone();
                        return;
                    }
                    return;
                case RequestState.REQUEST_BURN_FIRMWARE_PROGRESS /* 316 */:
                    Bundle data = message.getData();
                    String string = data != null ? data.getString(MSGHandler.MSG) : "0";
                    if (PrintCommand.this.HaveListener()) {
                        ((ICommand.ISetting) PrintCommand.this.mCallBack).showUpdateFirmwareProgress(Integer.parseInt(string));
                        return;
                    }
                    return;
                case RequestState.REQUEST_BURN_FIRMWARE_ERROR /* 317 */:
                    PrintCommand.this.setSocket(null);
                    PrintCommand.this.ShowError(ICommand.Error.Error_firmware_update_fail, message.getData().getString(MSGHandler.MSG));
                    return;
                default:
                    switch (i) {
                        case RequestState.REQUEST_SETTING_ITEM_ALL /* 338 */:
                            PrintCommand printCommand5 = PrintCommand.this;
                            printCommand5.setSocket(printCommand5.mHitiPPR_GetAllSetting.GetSocket());
                            String GetAttrSSID = PrintCommand.this.mHitiPPR_GetAllSetting.GetAttrSSID();
                            String GetAttrSecurityKey = PrintCommand.this.mHitiPPR_GetAllSetting.GetAttrSecurityKey() != null ? PrintCommand.this.mHitiPPR_GetAllSetting.GetAttrSecurityKey() : "";
                            int GetAttrAutoPowerOffSeconds = PrintCommand.this.mHitiPPR_GetAllSetting.GetAttrAutoPowerOffSeconds();
                            if (PrintCommand.this.HaveListener()) {
                                ((ICommand.ISetting) PrintCommand.this.mCallBack).getSettingInfo(GetAttrSSID, GetAttrSecurityKey, GetAttrAutoPowerOffSeconds);
                                return;
                            }
                            return;
                        case RequestState.REQUEST_SETTING_ITEM_ALL_ERROR /* 339 */:
                            PrintCommand.this.setSocket(null);
                            PrintCommand.this.ShowError(ICommand.Error.Error_Get_Security_info_fail, message.getData().getString(MSGHandler.MSG));
                            return;
                        case 340:
                            PrintCommand.this.setSocket(null);
                            if (PrintCommand.this.HaveListener()) {
                                ((ICommand.ISetting) PrintCommand.this.mCallBack).setAutoPowerOffDone();
                                return;
                            }
                            return;
                        case RequestState.REQUEST_AUTO_POWER_OFF_ERROR /* 341 */:
                            PrintCommand.this.setSocket(null);
                            PrintCommand.this.ShowError(ICommand.Error.Error_Set_auto_power_off_fail, message.getData().getString(MSGHandler.MSG));
                            return;
                        case RequestState.REQUEST_GET_ALBUM_ID_META /* 342 */:
                            PrintCommand.this.LOG.i(PrintCommand.this.TAG, " REQUEST_GET_ALBUM_ID_META");
                            PrintCommand.this.m_AlbumIDList.clear();
                            PrintCommand.this.m_AlbumSIDList.clear();
                            if (PrintCommand.this.mHitiPPR_GetAlbumMeta != null) {
                                PrintCommand printCommand6 = PrintCommand.this;
                                printCommand6.setSocket(printCommand6.mHitiPPR_GetAlbumMeta.GetSocket());
                                PrintCommand.this.mHitiPPR_GetAlbumMeta.GetAlbumID(PrintCommand.this.m_AlbumIDList, PrintCommand.this.m_AlbumSIDList);
                                byte[] bArr = (byte[]) PrintCommand.this.m_AlbumSIDList.get(0);
                                PrintCommand.this.LOG.i(PrintCommand.this.TAG, "REQUEST_GET_ALBUM_ID_META mStorageID:" + ByteConvertUtility.ByteToLong(bArr, 0, 4));
                                ArrayList<Job> arrayList = new ArrayList<>();
                                Iterator it = PrintCommand.this.m_AlbumIDList.iterator();
                                while (it.hasNext()) {
                                    byte[] bArr2 = (byte[]) it.next();
                                    Job job = new Job();
                                    int ByteToInt = ByteConvertUtility.ByteToInt(bArr2, 0, 4);
                                    int ByteToInt2 = ByteConvertUtility.ByteToInt(bArr, 0, 4);
                                    job.setAlbumId(ByteToInt);
                                    job.setStorageId(ByteToInt2);
                                    job.IP = PrintCommand.this.IP;
                                    job.port = PrintCommand.this.mPort;
                                    arrayList.add(job);
                                }
                                if (PrintCommand.this.HaveListener()) {
                                    ((ICommand.IAlbum) PrintCommand.this.mCallBack).onGetAlbumIdListFinished(arrayList);
                                    return;
                                }
                                return;
                            }
                            return;
                        case RequestState.REQUEST_GET_ALBUM_ID_META_ERROR /* 343 */:
                            PrintCommand.this.setSocket(null);
                            PrintCommand.this.ShowError(ICommand.Error.Error_Get_album_Id_fail, message.getData().getString(MSGHandler.MSG));
                            return;
                        default:
                            return;
                    }
            }
        }
    }

    @Override // com.hiti.printerprotocol.printercommand.BasicCommand
    public void Stop() {
        HitiPPR_GetAlbumData hitiPPR_GetAlbumData = this.mHitiPPR_GetAlbumData;
        if (hitiPPR_GetAlbumData != null) {
            hitiPPR_GetAlbumData.StopTag("GetAlbumData");
        }
        HitiPPR_GetAlbumMeta hitiPPR_GetAlbumMeta = this.mHitiPPR_GetAlbumMeta;
        if (hitiPPR_GetAlbumMeta != null) {
            hitiPPR_GetAlbumMeta.StopTag("GetAlbumMeta");
        }
        HitiPPR_GetAllSetting hitiPPR_GetAllSetting = this.mHitiPPR_GetAllSetting;
        if (hitiPPR_GetAllSetting != null) {
            hitiPPR_GetAllSetting.StopTag("GetAllSetting");
        }
        HitiPPR_SetWifiSetting hitiPPR_SetWifiSetting = this.mHitiPPR_SetWifiSetting;
        if (hitiPPR_SetWifiSetting != null) {
            hitiPPR_SetWifiSetting.Stop();
        }
        HitiPPR_SetWifiModeSetting hitiPPR_SetWifiModeSetting = this.mHitiPPR_SetWifiModeSetting;
        if (hitiPPR_SetWifiModeSetting != null) {
            hitiPPR_SetWifiModeSetting.Stop();
        }
        HitiPPR_SetAutoPowerOff hitiPPR_SetAutoPowerOff = this.mHitiPPR_SetAutoPowerOff;
        if (hitiPPR_SetAutoPowerOff != null) {
            hitiPPR_SetAutoPowerOff.Stop();
        }
        HitiPPR_BurnFirmware hitiPPR_BurnFirmware = this.mHitiPPR_BurnFirmware;
        if (hitiPPR_BurnFirmware != null) {
            hitiPPR_BurnFirmware.Stop();
        }
        super.Stop();
    }

    public void getAlbumIdList(Job job) {
        getAlbumIdListCommand(job);
    }

    private void getAlbumIdListCommand(Job job) {
        checkIPAddress(job);
        HitiPPR_GetAlbumMeta hitiPPR_GetAlbumMeta = new HitiPPR_GetAlbumMeta(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_GetAlbumMeta = hitiPPR_GetAlbumMeta;
        hitiPPR_GetAlbumMeta.SetSocket(null);
        this.mHitiPPR_GetAlbumMeta.start();
    }

    public void getAlbumInfo(Job job) {
        getAlbumInfoCommand(job, -1);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getAlbumInfoCommand(Job job, int i) {
        checkIPAddress(job);
        HitiPPR_GetAlbumData hitiPPR_GetAlbumData = new HitiPPR_GetAlbumData(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_GetAlbumData = hitiPPR_GetAlbumData;
        hitiPPR_GetAlbumData.putJob(job);
        this.mHitiPPR_GetAlbumData.SetSocket(getSocket());
        if (i != -1) {
            this.mHitiPPR_GetAlbumData.setRetryTimes(i);
        }
        this.mHitiPPR_GetAlbumData.start();
    }

    public void getPrinterSetting(Job job) {
        checkIPAddress(job);
        HitiPPR_GetAllSetting hitiPPR_GetAllSetting = new HitiPPR_GetAllSetting(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_GetAllSetting = hitiPPR_GetAllSetting;
        hitiPPR_GetAllSetting.SetSocket(getSocket());
        this.mHitiPPR_GetAllSetting.start();
    }

    public boolean setSecurityInfo(Job job) {
        if (!checkSSIDandPassword(job)) {
            return false;
        }
        checkIPAddress(job);
        HitiPPR_SetWifiSetting hitiPPR_SetWifiSetting = new HitiPPR_SetWifiSetting(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_SetWifiSetting = hitiPPR_SetWifiSetting;
        hitiPPR_SetWifiSetting.SetSSID(job.SSID);
        this.mHitiPPR_SetWifiSetting.SetPassword(job.Password);
        this.mHitiPPR_SetWifiSetting.SetSocket(getSocket());
        this.mHitiPPR_SetWifiSetting.start();
        return true;
    }

    public boolean setWifiMode(Job job, int i) {
        if (!checkSSIDandPassword(job)) {
            return false;
        }
        checkIPAddress(job);
        HitiPPR_SetWifiModeSetting hitiPPR_SetWifiModeSetting = new HitiPPR_SetWifiModeSetting(this.mContext, this.IP, this.mPort, i, this.mPrinterHandler);
        this.mHitiPPR_SetWifiModeSetting = hitiPPR_SetWifiModeSetting;
        if (i == 1) {
            hitiPPR_SetWifiModeSetting.SetSSID(job.SSID);
            this.mHitiPPR_SetWifiModeSetting.SetPassword(job.Password);
        }
        this.mHitiPPR_SetWifiModeSetting.SetSocket(getSocket());
        this.mHitiPPR_SetWifiModeSetting.start();
        return true;
    }

    public void setAutuPowerOffTime(Job job, HitiPPR_SetAutoPowerOff.AUTO_POWER_OFF auto_power_off) {
        checkIPAddress(job);
        HitiPPR_SetAutoPowerOff hitiPPR_SetAutoPowerOff = new HitiPPR_SetAutoPowerOff(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
        this.mHitiPPR_SetAutoPowerOff = hitiPPR_SetAutoPowerOff;
        hitiPPR_SetAutoPowerOff.SetAutoPowerOffSeconds(auto_power_off);
        this.mHitiPPR_SetAutoPowerOff.SetSocket(getSocket());
        this.mHitiPPR_SetAutoPowerOff.start();
    }

    public String getFirmwareInAppVersion(Context context) {
        return (String) BurnFWUtility.GetTheNewestFWVersion(context, BasicCommand.getPrinterModel(context)).second;
    }

    public boolean updateFirmware(Job job, String str) {
        checkIPAddress(job);
        try {
            this.mHitiPPR_BurnFirmware = new HitiPPR_BurnFirmware(this.mContext, this.IP, this.mPort, this.mPrinterHandler);
            Pair<Integer, String> GetTheNewestFWVersion = BurnFWUtility.GetTheNewestFWVersion(this.mContext, this.mPrinterModel);
            if (str.contains(".")) {
                str = str.replace(".", "");
            }
            if (Integer.parseInt(str.substring(0, 4)) > Integer.parseInt(((String) GetTheNewestFWVersion.second).substring(0, 4))) {
                return false;
            }
            if (((Integer) GetTheNewestFWVersion.first).intValue() != 0) {
                return true;
            }
            this.mHitiPPR_BurnFirmware.SetFirmwareInputStream(BurnFWUtility.getAppFWFileName(this.mContext, this.mPrinterModel));
            this.mHitiPPR_BurnFirmware.SetSocket(getSocket());
            this.mHitiPPR_BurnFirmware.start();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
