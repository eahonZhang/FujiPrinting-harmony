package com.asdc.fushi.ui.sdcardprint;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;
import com.asdc.fushi.R;
import com.asdc.fushi.print.hiti.ErrorCheck;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.asdc.fushi.ui.album.LocalFile;
import com.hiti.printerprotocol.printercommand.BasicCommand;
import com.hiti.printerprotocol.printercommand.ICommand;
import com.hiti.printerprotocol.printercommand.Job;
import java.io.File;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes.dex */
public class SDImageHelper {
    private static SDImageHelper instance;
    private Timer SDTimer;
    public int currAlbum;
    private int currentSize;
    public List<String> folderNames;
    private Activity mActivity;
    private SDImageRecCallback mSDImageRecCallback;
    private PHPrinterManager phPrinterManager;
    private boolean resultOk;
    public static final List<LocalFile> paths = new ArrayList();
    public static HashMap<Integer, Job> sdAlbumMap = new HashMap<>();
    public static HashMap<Integer, Integer> sdAlbumNum = new HashMap<>();
    public static Map<Integer, List<Job>> sdPicJobMap = new HashMap();
    public static Map<String, List<LocalFile>> folderMap = new HashMap();
    public static HashMap<String, Integer> sdAlbumNameToId = new HashMap<>();
    public static HashMap<String, Job> picPathToJob = new HashMap<>();
    private static int foldSize = 0;
    public static HashMap<String, Job> folderJobMap = new HashMap<>();
    private List<LocalFile> checkedItems = new ArrayList();
    private HashMap<Integer, HashMap<Integer, Job>> sdAPMap = new HashMap<>();
    private int SD_INFO_TIMER = 8000;
    List<Integer> albumIds = new ArrayList();
    private String TAG = "SDImageHelper";
    private boolean isRunning = false;

    /* loaded from: classes.dex */
    public interface SDImageRecCallback {
        void onSDImageRecCompleted();

        void onSDimageUpdate();
    }

    private void getPrinterInfo(Context context, BasicCommand.InfoType infoType) {
    }

    public HashMap<Integer, Job> getSdAlbumMap() {
        return sdAlbumMap;
    }

    public HashMap<Integer, HashMap<Integer, Job>> getSdAPMap() {
        return this.sdAPMap;
    }

    public List<Integer> getAlbumIds() {
        return this.albumIds;
    }

    public List<String> getFolderNames() {
        Iterator<Map.Entry<String, List<LocalFile>>> it = folderMap.entrySet().iterator();
        while (it.hasNext()) {
            this.folderNames.add(it.next().getKey());
        }
        return this.folderNames;
    }

    public int getCurrentSize() {
        return this.currentSize;
    }

    public void setCurrentSize(int i) {
        this.currentSize = i;
    }

    public Map<String, List<LocalFile>> getFolderMap() {
        return folderMap;
    }

    public static SDImageHelper getInstance() {
        SDImageHelper sDImageHelper = instance;
        if (sDImageHelper != null) {
            return sDImageHelper;
        }
        SDImageHelper sDImageHelper2 = new SDImageHelper();
        instance = sDImageHelper2;
        return sDImageHelper2;
    }

    private void startSDTimer() {
        Timer timer = new Timer();
        this.SDTimer = timer;
        timer.schedule(new TimerTask() { // from class: com.asdc.fushi.ui.sdcardprint.SDImageHelper.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                Log.d(SDImageHelper.this.TAG, "获取sd相册数据超时");
                Toast.makeText(SDImageHelper.this.mActivity, R.string.GET_ALBUM_NAME_NUMBERS_FAILED, 0).show();
                SDImageHelper.this.phPrinterManager.stopCommand();
                SDImageHelper.this.mActivity.finish();
            }
        }, this.SD_INFO_TIMER);
    }

    private void cancleSDTimer() {
        Timer timer = this.SDTimer;
        if (timer != null) {
            timer.cancel();
            this.SDTimer = null;
        }
    }

    public void startGetSDAlbumCheck(Activity activity, SDImageRecCallback sDImageRecCallback, String str) {
        PHPrinterManager pHPrinterManager = PHPrinterManager.getInstance(activity);
        this.phPrinterManager = pHPrinterManager;
        this.mActivity = activity;
        this.mSDImageRecCallback = sDImageRecCallback;
        pHPrinterManager.restart();
        this.phPrinterManager.setCommandListener(new PrintCallBack());
        Log.d(this.TAG, "phPrinterManager.checkSdCardPlugged(tag)");
        this.phPrinterManager.checkSdCardPlugged(str);
    }

    public void startGetSDAlbum(Activity activity, SDImageRecCallback sDImageRecCallback) {
        if (foldSize > 0 && folderMap.size() > 0 && folderMap.size() / 2 == foldSize) {
            sDImageRecCallback.onSDImageRecCompleted();
            return;
        }
        folderMap.clear();
        this.mSDImageRecCallback = sDImageRecCallback;
        this.mActivity = activity;
        PHPrinterManager pHPrinterManager = PHPrinterManager.getInstance(activity);
        this.phPrinterManager = pHPrinterManager;
        pHPrinterManager.setCommandListener(new PrintCallBack());
        this.phPrinterManager.getSDAlbumList();
        Log.d(this.TAG, "phPrinterManager.getSDAlbumList()");
    }

    public boolean isInited() {
        return paths.size() > 0;
    }

    public List<LocalFile> getCheckedItems() {
        if (this.checkedItems == null) {
            this.checkedItems = new ArrayList();
        }
        return this.checkedItems;
    }

    public boolean isResultOk() {
        return this.resultOk;
    }

    public void setResultOk(boolean z) {
        this.resultOk = z;
    }

    public List<LocalFile> getFolder(String str) {
        List<LocalFile> list = folderMap.get(str);
        return list == null ? new ArrayList() : list;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class PrintCallBack implements ICommand.IAlbum {
        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onCleanDone() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onEjectPaperJamDone() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetOriginalImageFinished(Job job) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetPrinterStatusFinished(ICommand.JobStatus jobStatus, int i, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IList
        public void onGetThumbnailFinished(Job job, boolean z) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IList
        public void onGetThumbnailIdListFinished(ArrayList<Job> arrayList) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetUnCleanNumber(int i) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onSendPhotoFinished(int i, ICommand.Error error) {
        }

        private PrintCallBack() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onErrorResponse(ICommand.Error error, String str) {
            PHPrinterManager.getInstance(SDImageHelper.this.mActivity).stopCommand();
            String message = ErrorCheck.getMessage(SDImageHelper.this.mActivity, str);
            Log.d(SDImageHelper.this.TAG, "PrintCallBack.onErrorResponse:" + error + ", " + message);
            Toast.makeText(SDImageHelper.this.mActivity, message, 0).show();
            SDImageHelper.this.mActivity.finish();
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onShowWaitingDialog(boolean z) {
            Log.d(SDImageHelper.this.TAG, "PrintCallBack.onShowWaitingDialog: bRet: " + z);
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onCheckSdCardPlugged(Job job, String str) {
            Log.d(SDImageHelper.this.TAG, "PrintCallBack.onCheckSdCardPlugged: s: " + str);
            if (str.equals("startGetSDAlbum")) {
                SDImageHelper sDImageHelper = SDImageHelper.this;
                sDImageHelper.startGetSDAlbum(sDImageHelper.mActivity, SDImageHelper.this.mSDImageRecCallback);
            }
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetInfoResult(BasicCommand.InfoType infoType, String str) {
            new PHPrinterManager.PrintInfo();
            Log.d(SDImageHelper.this.TAG, "PrintCallBack.onGetInfoResult:" + str);
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IAlbum
        public void onGetAlbumIdListFinished(ArrayList<Job> arrayList) {
            if (arrayList == null) {
                Log.d(SDImageHelper.this.TAG, "PrintCallBack.onGetAlbumIdListFinished: jobList is null ");
                Toast.makeText(SDImageHelper.this.mActivity, R.string.ERROR_PRINTER_UNKNOWN, 0).show();
                SDImageHelper.this.mActivity.finish();
                return;
            }
            Log.d(SDImageHelper.this.TAG, "PrintCallBack.onGetAlbumIdListFinished: get album id list, length is " + arrayList.size());
            int unused = SDImageHelper.foldSize = arrayList.size();
            for (int i = 0; i < arrayList.size(); i++) {
                SDImageHelper.sdAlbumMap.put(Integer.valueOf(arrayList.get(i).getAlbumId()), arrayList.get(i));
                SDImageHelper.this.albumIds.add(i, Integer.valueOf(arrayList.get(i).getAlbumId()));
            }
            SDImageHelper.this.phPrinterManager.getSDAlbumInfo(SDImageHelper.sdAlbumMap.get(SDImageHelper.this.albumIds.get(0)));
            SDImageHelper.this.currAlbum++;
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IAlbum
        public void onGetAlbumInfoFinished(Job job) {
            if (job == null) {
                Log.d(SDImageHelper.this.TAG, "PrintCallBack.onGetAlbumInfoFinished: job is null ");
                Toast.makeText(SDImageHelper.this.mActivity, R.string.ERROR_PRINTER_UNKNOWN, 0).show();
                SDImageHelper.this.mActivity.finish();
                return;
            }
            Log.d(SDImageHelper.this.TAG, "PrintCallBack.onGetAlbumInfoFinished: album info  is  " + job.toString());
            String str = job.AlbumName + "(" + job.PhotoNumber + ")";
            SDImageHelper.sdAlbumMap.put(Integer.valueOf(job.getAlbumId()), job);
            SDImageHelper.sdAlbumNum.put(Integer.valueOf(job.getAlbumId()), Integer.valueOf(job.PhotoNumber));
            SDImageHelper.sdAlbumNameToId.put(str, Integer.valueOf(job.getAlbumId()));
            SDImageHelper.folderMap.put(str, new ArrayList());
            SDImageHelper.folderJobMap.put(str, job);
            HashMap hashMap = new HashMap();
            hashMap.put(Integer.valueOf(job.getThumbnailId()), job);
            SDImageHelper.this.sdAPMap.put(Integer.valueOf(job.getAlbumId()), hashMap);
            if (SDImageHelper.this.currAlbum < SDImageHelper.this.albumIds.size()) {
                SDImageHelper.this.phPrinterManager.getSDAlbumInfo(SDImageHelper.sdAlbumMap.get(SDImageHelper.this.albumIds.get(SDImageHelper.this.currAlbum)));
                SDImageHelper.this.currAlbum++;
            } else {
                SDImageHelper.this.setAdapter();
                SDImageHelper.this.mSDImageRecCallback.onSDImageRecCompleted();
            }
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IList
        public void onFetchImageRatio(float f) {
            Log.d(SDImageHelper.this.TAG, "onFetchImageRatio: " + f);
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onRecoveryFinished(Job job) {
            Log.d(SDImageHelper.this.TAG, "PrintCallBack.onRecoveryFinished");
        }
    }

    private void getAblumJobData(List<Job> list) {
        new ArrayList();
        Iterator<Job> it = list.iterator();
        while (it.hasNext()) {
            int[] iArr = it.next().AlbumDate;
            Calendar calendar = Calendar.getInstance();
            calendar.set(iArr[0], iArr[1], iArr[2], iArr[3], iArr[4], iArr[5]);
            calendar.getTime();
        }
    }

    private Date getAblumJobData(Job job) {
        int[] iArr;
        if (job == null || (iArr = job.AlbumDate) == null || iArr.length != 6) {
            return null;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.set(iArr[0], iArr[1], iArr[2], iArr[3], iArr[4], iArr[5]);
        return calendar.getTime();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setAdapter() {
        Iterator<Map.Entry<Integer, HashMap<Integer, Job>>> it = this.sdAPMap.entrySet().iterator();
        while (it.hasNext()) {
            HashMap<Integer, Job> value = it.next().getValue();
            ArrayList arrayList = new ArrayList();
            if (value != null) {
                String str = null;
                for (Map.Entry<Integer, Job> entry : value.entrySet()) {
                    LocalFile localFile = new LocalFile();
                    entry.getKey();
                    Job value2 = entry.getValue();
                    String str2 = value2.AlbumName;
                    localFile.setOrientation(0);
                    localFile.setOriginalData(value2.getPhotoPath());
                    arrayList.add(localFile);
                    str = str2;
                }
                folderMap.put(str, arrayList);
            }
        }
    }

    public int getImageNumByName(String str) {
        for (Map.Entry<Integer, HashMap<Integer, Job>> entry : this.sdAPMap.entrySet()) {
            entry.getKey();
            HashMap<Integer, Job> value = entry.getValue();
            new ArrayList();
            Iterator<Map.Entry<Integer, Job>> it = value.entrySet().iterator();
            if (it.hasNext()) {
                Map.Entry<Integer, Job> next = it.next();
                new LocalFile();
                next.getKey();
                Job value2 = next.getValue();
                if (str.equals(value2.AlbumName)) {
                    return value2.PhotoNumber;
                }
            }
        }
        return 0;
    }

    public static Uri getImageContentUri(Context context, File file) {
        if (file != null && file.getAbsolutePath() != null) {
            String absolutePath = file.getAbsolutePath();
            Cursor query = context.getContentResolver().query(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, new String[]{"_id"}, "_data=? ", new String[]{absolutePath}, null);
            if (query != null && query.moveToFirst()) {
                int i = query.getInt(0);
                Uri parse = Uri.parse("content://media/external/images/media");
                query.close();
                return Uri.withAppendedPath(parse, "" + i);
            }
            if (file.exists()) {
                ContentValues contentValues = new ContentValues();
                contentValues.put("_data", absolutePath);
                return context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
            }
        }
        return null;
    }
}
