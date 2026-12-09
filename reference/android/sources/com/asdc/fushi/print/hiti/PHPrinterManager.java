package com.asdc.fushi.print.hiti;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Handler;
import android.util.Log;
import com.asdc.fushi.contans.PrinterMessage;
import com.hiti.printerprotocol.WirelessType;
import com.hiti.printerprotocol.printercommand.BasicCommand;
import com.hiti.printerprotocol.printercommand.ICommand;
import com.hiti.printerprotocol.printercommand.Job;
import com.hiti.printerprotocol.printercommand.PrintCommand;
import com.hiti.printerprotocol.printercommand.PrintSend;
import com.hiti.printerprotocol.request.HitiPPR_SetAutoPowerOff;
import com.hiti.printerprotocol.utility.IMobile;
import com.hiti.printerprotocol.utility.ISDcard;
import com.hiti.printerprotocol.utility.MobileUtility;
import com.hiti.utility.mdns.DeviceScan;
import com.hiti.utility.mdns.IMdns;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class PHPrinterManager {
    private static String TAG = "printermanager";
    public static final int WIFI_MODE_AP = 0;
    public static final int WIFI_MODE_INFRA = 1;
    private static Context mContext = null;
    private static Job mJob = null;
    private static PHPrinterManager mPHPrinterManager = null;
    private static String productName = "";
    public IMdns.Type mConnType;
    private DeviceScan mDeviceScan;
    private PrintSend mPrintSend;
    private PrintCommand mPrinterCommand;
    private PrintCommand mPrinterSettingCommand;
    public boolean isConnecting = false;
    public int autoPowerOffTimer = -1;
    private boolean isScanning = false;
    private boolean isGettingPrinterSetting = false;

    /* loaded from: classes.dex */
    public enum EventType {
        all,
        main,
        addprint
    }

    /* loaded from: classes.dex */
    public static class PrintInfo {
        public String productName;
        public String serialNumber;
        public String sirmwareVersion;
    }

    /* loaded from: classes.dex */
    public interface PrinterCommandCallback {
        void onGetAlbumIdListFinished(ArrayList<Job> arrayList);

        void onGetAlbumInfoFinished(Job job);

        void onGetThumbnailFinished(Job job, boolean z);

        void onGetThumbnailIdListFinished(ArrayList<Job> arrayList);

        void onPrinterInfo(String str, String str2, String str3);
    }

    public static PHPrinterManager getInstance(Context context) {
        if (mPHPrinterManager == null) {
            mPHPrinterManager = new PHPrinterManager(context);
        }
        return mPHPrinterManager;
    }

    private PHPrinterManager(Context context) {
        mContext = context;
        BasicCommand.setPrinterModel(context, WirelessType.TYPE_P462);
        this.mPrinterCommand = new PrintCommand(mContext);
        this.mPrintSend = new PrintSend(mContext, PrintSend.Type.mobile);
    }

    public boolean modifyPrinterSecurityInfo(String str, String str2, ICommand.IBasic iBasic) {
        if (!this.isConnecting) {
            return false;
        }
        this.mPrinterCommand.reStart(mContext);
        this.mPrinterCommand.setListener(iBasic);
        Job job = mJob;
        if (job == null) {
            job = new Job();
        }
        job.SSID = str;
        job.Password = str2;
        return this.mPrinterCommand.setSecurityInfo(job);
    }

    public boolean closeInfraMode(ICommand.IBasic iBasic, String str, String str2) {
        if (!this.isConnecting) {
            return false;
        }
        this.mPrinterCommand.reStart(mContext);
        this.mPrinterCommand.setListener(iBasic);
        Job job = mJob;
        if (job == null) {
            job = new Job();
        }
        job.SSID = str;
        job.Password = str2;
        Log.d(TAG, "closeInfraMode, SSID is " + str + ", pwd is " + str2);
        return this.mPrinterCommand.setWifiMode(job, 0);
    }

    public boolean openInfraMode(String str, String str2, ICommand.IBasic iBasic) {
        if (!this.isConnecting) {
            return false;
        }
        this.mPrinterCommand.reStart(mContext);
        this.mPrinterCommand.setListener(iBasic);
        Job job = mJob;
        if (job == null) {
            job = new Job();
        }
        job.SSID = str;
        job.Password = str2;
        return this.mPrinterCommand.setWifiMode(job, 1);
    }

    public void setPrinterCommandListener(ICommand.IAlbum iAlbum) {
        PrintCommand printCommand = this.mPrinterCommand;
        if (printCommand != null) {
            printCommand.setListener(iAlbum);
        }
    }

    public void jamPaperPrecess() {
        PrintSend printSend = this.mPrintSend;
        if (printSend != null) {
            printSend.ejectPaperJam(mJob);
        } else {
            Log.e(TAG, "jamPaperPrecess;mPrintSend is null");
        }
    }

    public void stopPrint() {
        PrintSend printSend = this.mPrintSend;
        if (printSend != null) {
            printSend.stop();
        }
    }

    public void setCommandListener(ICommand.IBasic iBasic) {
        PrintCommand printCommand = this.mPrinterCommand;
        if (printCommand != null) {
            printCommand.setListener(iBasic);
        }
    }

    public void relaseCommandListener() {
        PrintCommand printCommand = this.mPrinterCommand;
        if (printCommand != null) {
            printCommand.setListener(null);
        }
    }

    public void stopCommand() {
        PrintCommand printCommand = this.mPrinterCommand;
        if (printCommand != null) {
            printCommand.Stop();
        }
    }

    public boolean updateFirmware(String str) {
        return this.mPrinterCommand.updateFirmware(mJob, str);
    }

    public String getFirmwareInAppVersion(Context context) {
        this.mPrinterCommand.Stop();
        this.mPrinterCommand.reStart(context);
        String firmwareInAppVersion = this.mPrinterCommand.getFirmwareInAppVersion(context);
        this.mPrinterCommand.Stop();
        return firmwareInAppVersion;
    }

    public void scanPrinter(Context context, final EventType eventType) {
        if (this.isScanning) {
            Log.d(TAG, "scanPrinter refused,repeat scan");
            return;
        }
        Log.d(TAG, "scanPrinter ex");
        this.isScanning = true;
        DeviceScan deviceScan = new DeviceScan(mContext);
        this.mDeviceScan = deviceScan;
        deviceScan.setTimeout(8000);
        this.mDeviceScan.setListener(new IMdns.IScan() { // from class: com.asdc.fushi.print.hiti.PHPrinterManager.1
            @Override // com.hiti.utility.mdns.IMdns.IScan
            public void getDevicePassword(String str, String str2, String str3, int i) {
            }

            @Override // com.hiti.utility.mdns.IMdns.IScan
            public void showProgressBar(boolean z) {
            }

            @Override // com.hiti.utility.mdns.IMdns.IScan
            public void updatedItem(int i, String str, String str2) {
                Log.d(PHPrinterManager.TAG, "updatedItem, find printer: " + str + "s1 : " + str2);
                PHPrinterManager.this.mConnType = IMdns.Type.Infra;
                EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.FIND_ROUTE, String.valueOf(i), str2, str));
            }

            @Override // com.hiti.utility.mdns.IMdns.IScan
            public void deviceConnected(String str, String str2, int i, IMdns.Type type) {
                Log.i(PHPrinterManager.TAG, "printer connected");
                PHPrinterManager.this.isScanning = false;
                PHPrinterManager.this.mConnType = type;
                if (PHPrinterManager.mJob == null) {
                    Job unused = PHPrinterManager.mJob = new Job();
                }
                PHPrinterManager.mJob.IP = str2;
                PHPrinterManager.mJob.port = i;
                PHPrinterManager.this.isConnecting = true;
                if (eventType == EventType.addprint) {
                    EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.FIND_PRINT, str, null, null));
                    EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.PRINTER_CONNECT, str, null, null));
                } else {
                    EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.PRINTER_CONNECT, str, null, null));
                }
            }

            @Override // com.hiti.utility.mdns.IMdns.IScan
            public void showError(IMdns.Connect connect, String str) {
                PHPrinterManager.this.isScanning = false;
                PHPrinterManager.this.isConnecting = false;
                Log.i(PHPrinterManager.TAG, "printer scan showError: " + connect + ", " + str);
                EventBus.getDefault().postSticky(new PrinterMessage(PrinterMessage.Type.PRINTER_DISCONNECT, str, null, null));
            }
        });
        new Handler(context.getMainLooper()).postDelayed(new Runnable() { // from class: com.asdc.fushi.print.hiti.PHPrinterManager.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    PHPrinterManager.this.mDeviceScan.scan();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 1000L);
    }

    public void stopScan() {
        this.isScanning = false;
        try {
            DeviceScan deviceScan = this.mDeviceScan;
            if (deviceScan != null) {
                deviceScan.stop();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void routeSelectItem(int i) {
        this.mDeviceScan.selectItem(i);
    }

    public void recovery() {
        this.mPrinterCommand.recovery(mJob);
    }

    public void restart() {
        this.mPrinterCommand.reStart(mContext);
    }

    public void getPrinterInfo(BasicCommand.InfoType infoType) {
        this.mPrinterCommand.getPrinterInfo(mJob, infoType);
    }

    public void setWifiMode(String str, String str2, int i, boolean z) {
        Job job = new Job();
        job.SSID = str;
        job.Password = str2;
        PrintCommand printCommand = this.mPrinterCommand;
        if (z) {
            printCommand.setSecurityInfo(job);
        } else {
            printCommand.setWifiMode(job, i);
        }
    }

    public void getOriginalImage(Job job) {
        this.mPrinterCommand.getOriginalImage(job);
    }

    public void getSDAlbumList() {
        this.mPrinterCommand.getAlbumIdList(mJob);
    }

    public void getSDAlbumListCheck() {
        this.mPrinterCommand.checkSdCardPlugged(mJob, "getSDAlbumList");
    }

    public void checkSdCardPlugged(String str) {
        this.mPrinterCommand.checkSdCardPlugged(mJob, str);
    }

    public void getSDPicIDList(Job job) {
        this.mPrinterCommand.getPhotoIdList(job);
    }

    public void getSDThumbnail(Job job) {
        this.mPrinterCommand.getThumbnail(job, true);
    }

    public void getSDAlbumInfo(Job job) {
        this.mPrinterCommand.getAlbumInfo(job);
    }

    public boolean printPhotoFromMobile(String str, int i, boolean z, boolean z2, IMobile iMobile) {
        if (str == null || str.length() == 0 || iMobile == null) {
            return false;
        }
        if (mJob == null) {
            mJob = new Job();
        }
        setJobBasicValue(mJob, i, z, z2, 4);
        mJob.setPhotoPath(str);
        PrintSend printSend = new PrintSend(mContext, PrintSend.Type.mobile);
        this.mPrintSend = printSend;
        printSend.prepare(MobileUtility.PhotoType.Path, iMobile);
        this.mPrintSend.addPhoto(mJob.getPhotoPath(), mJob.copies);
        this.mPrintSend.setPrintSetting(mJob.isTexture, mJob.isFine, mJob.sharpenValue);
        this.mPrintSend.send(mJob);
        return true;
    }

    public boolean printPhotoFromMobileByByte(byte[] bArr, int i, boolean z, boolean z2, IMobile iMobile) {
        if (mJob == null) {
            mJob = new Job();
        }
        setJobBasicValue(mJob, i, z, z2, 4);
        PrintSend printSend = new PrintSend(mContext, PrintSend.Type.mobile);
        this.mPrintSend = printSend;
        printSend.prepare(MobileUtility.PhotoType.Byte, iMobile);
        this.mPrintSend.addPhoto(bArr, mJob.copies);
        this.mPrintSend.setPrintSetting(mJob.isTexture, mJob.isFine, mJob.sharpenValue);
        this.mPrintSend.send(mJob);
        return true;
    }

    public boolean printPhotoFromMobileByByte(List<byte[]> list, int i, boolean z, boolean z2, IMobile iMobile) {
        if (mJob == null) {
            mJob = new Job();
        }
        setJobBasicValue(mJob, i, z, z2, 4);
        PrintSend printSend = new PrintSend(mContext, PrintSend.Type.mobile);
        this.mPrintSend = printSend;
        printSend.prepare(MobileUtility.PhotoType.Byte, iMobile);
        Iterator<byte[]> it = list.iterator();
        while (it.hasNext()) {
            this.mPrintSend.addPhoto(it.next(), mJob.copies);
        }
        this.mPrintSend.setPrintSetting(mJob.isTexture, mJob.isFine, mJob.sharpenValue);
        this.mPrintSend.send(mJob);
        return true;
    }

    public boolean printPhotoFromMobileByBitmap(Bitmap bitmap, int i, boolean z, boolean z2, IMobile iMobile) {
        if (mJob == null) {
            mJob = new Job();
        }
        setJobBasicValue(mJob, i, z, z2, 4);
        PrintSend printSend = new PrintSend(mContext, PrintSend.Type.mobile);
        this.mPrintSend = printSend;
        printSend.prepare(MobileUtility.PhotoType.Byte, iMobile);
        this.mPrintSend.addPhoto(bitmap, mJob.copies);
        this.mPrintSend.setPrintSetting(mJob.isTexture, mJob.isFine, mJob.sharpenValue);
        this.mPrintSend.send(mJob);
        return true;
    }

    public void addPhotoToPrintSend(String str, int i) {
        this.mPrintSend.addPhoto(str, i);
    }

    public void addPhotoToPrintSend(byte[] bArr, int i) {
        this.mPrintSend.addPhoto(bArr, i);
        Log.d(TAG, "addPhotoToPrintSend,copies: " + i);
    }

    public static void setJobBasicValue(Job job, int i, boolean z, boolean z2, int i2) {
        job.copies = i;
        job.isTexture = z;
        job.isFine = z2;
        job.sharpenValue = i2;
    }

    public void printPhotoFromMobile(ArrayList<String> arrayList, ArrayList<Integer> arrayList2, boolean z, boolean z2, IMobile iMobile) {
        if (arrayList == null || arrayList2 == null || iMobile == null) {
            return;
        }
        Job job = new Job();
        setJobBasicValue(job, 0, z, z2, 4);
        PrintSend printSend = new PrintSend(mContext, PrintSend.Type.mobile);
        this.mPrintSend = printSend;
        printSend.prepare(MobileUtility.PhotoType.Path, iMobile);
        for (int i = 0; i < arrayList.size(); i++) {
            this.mPrintSend.addPhoto(arrayList.get(i), arrayList2.get(i).intValue());
        }
        this.mPrintSend.setPrintSetting(z, z2, job.sharpenValue);
        this.mPrintSend.send(job);
    }

    private void pathToJPEGPath(List<String> list, List<String> list2) {
        for (int i = 0; i < list2.size(); i++) {
            list.add(i, ImagePrepress.createLocalBitmap(mContext, list2.get(i)));
        }
    }

    public void printPhotoFromSDCard(Job job, int i, boolean z, boolean z2, ISDcard iSDcard) {
        setJobBasicValue(job, 1, z, z2, 4);
        job.copies = i;
        PrintSend printSend = new PrintSend(mContext, PrintSend.Type.sdCard);
        this.mPrintSend = printSend;
        printSend.prepare(job, i, iSDcard);
        this.mPrintSend.setPrintSetting(z, z2, 4);
        this.mPrintSend.send(job);
    }

    public void printPhotoFromSDCard(ArrayList<Job> arrayList, ArrayList<Integer> arrayList2, boolean z, boolean z2, ISDcard iSDcard) {
        this.mPrintSend = new PrintSend(mContext, PrintSend.Type.sdCard);
        ArrayList<Integer> arrayList3 = new ArrayList<>();
        Iterator<Job> it = arrayList.iterator();
        while (it.hasNext()) {
            arrayList3.add(Integer.valueOf(it.next().getThumbnailId()));
        }
        this.mPrintSend.prepare(arrayList.get(0), arrayList3, arrayList2, iSDcard);
        this.mPrintSend.setPrintSetting(z, z2, 4);
        this.mPrintSend.send(arrayList.get(0));
    }

    public void getPrinterSetting(ICommand.ISetting iSetting) {
        if (this.isGettingPrinterSetting) {
            return;
        }
        this.isGettingPrinterSetting = true;
        PrintCommand printCommand = new PrintCommand(mContext);
        this.mPrinterSettingCommand = printCommand;
        printCommand.reStart(mContext);
        this.mPrinterSettingCommand.setListener(iSetting);
        this.mPrinterSettingCommand.getPrinterSetting(mJob);
    }

    public void stopPrintSettingCommand() {
        this.isGettingPrinterSetting = false;
        PrintCommand printCommand = this.mPrinterSettingCommand;
        if (printCommand != null) {
            printCommand.Stop();
        }
    }

    public void setAutoPowerOffTime(HitiPPR_SetAutoPowerOff.AUTO_POWER_OFF auto_power_off, ICommand.ISetting iSetting) {
        this.mPrinterCommand.reStart(mContext);
        this.mPrinterCommand.setListener(iSetting);
        this.mPrinterCommand.setAutuPowerOffTime(mJob, auto_power_off);
        Log.i(TAG, "setAutoPowerOffTime");
    }

    public void cleanPrinter(boolean z, ICommand.IPrinter iPrinter) {
        if (this.isConnecting) {
            this.mPrinterCommand.setListener(iPrinter);
            this.mPrinterCommand.runCleanMode(mJob, z);
        }
    }

    public static String getProductName() {
        return productName;
    }

    public static void setProductName(String str) {
        productName = str;
    }
}
