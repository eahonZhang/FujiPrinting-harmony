package com.hiti.printerprotocol.utility;

import android.content.Context;
import android.net.Uri;
import android.os.AsyncTask;
import android.util.Log;
import com.hiti.bitmapmanager.BitmapMonitor;
import com.hiti.bitmapmanager.BitmapMonitorResult;

/* loaded from: classes.dex */
public class SnapPrintCrop extends AsyncTask<String, String, BitmapMonitorResult> {
    Context m_Context;
    int m_iHeight;
    int m_iWidth;
    String m_strOriPhotoUri = null;
    boolean m_bCropSuceess = false;
    SnapCropListener m_listener = null;

    /* loaded from: classes.dex */
    public interface SnapCropListener {
        void CropFail(String str);

        void CropSuccess(BitmapMonitorResult bitmapMonitorResult);

        void SetProgress(boolean z);
    }

    @Override // android.os.AsyncTask
    public void onProgressUpdate(String... strArr) {
    }

    public SnapPrintCrop(Context context, int i, int i2) {
        this.m_Context = context;
        this.m_iWidth = i;
        this.m_iHeight = i2;
    }

    public void SetSnapListener(SnapCropListener snapCropListener) {
        this.m_listener = snapCropListener;
    }

    @Override // android.os.AsyncTask
    protected void onPreExecute() {
        SnapCropListener snapCropListener = this.m_listener;
        if (snapCropListener != null) {
            snapCropListener.SetProgress(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public BitmapMonitorResult doInBackground(String... strArr) {
        Uri parse;
        String str = strArr[0];
        this.m_strOriPhotoUri = str;
        if (!str.contains("file://")) {
            parse = Uri.parse("file://" + this.m_strOriPhotoUri);
        } else {
            parse = Uri.parse(this.m_strOriPhotoUri);
        }
        try {
            BitmapMonitorResult CreateCroppedBitmapNew = BitmapMonitor.CreateCroppedBitmapNew(this.m_Context, parse, this.m_iWidth, this.m_iHeight);
            if (!CreateCroppedBitmapNew.IsSuccess()) {
                return CreateCroppedBitmapNew;
            }
            SnapCropListener snapCropListener = this.m_listener;
            if (snapCropListener != null) {
                snapCropListener.SetProgress(false);
            }
            this.m_bCropSuceess = true;
            this.m_listener.CropSuccess(CreateCroppedBitmapNew);
            return CreateCroppedBitmapNew;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // android.os.AsyncTask
    public void onPostExecute(BitmapMonitorResult bitmapMonitorResult) {
        Log.v("SnapCrop", "result:" + bitmapMonitorResult);
        if (this.m_bCropSuceess) {
            return;
        }
        SnapCropListener snapCropListener = this.m_listener;
        if (snapCropListener != null) {
            snapCropListener.SetProgress(false);
        }
        if (bitmapMonitorResult != null) {
            Log.v("SnapCrop", "resultCode:" + bitmapMonitorResult.GetError(this.m_Context));
            if (bitmapMonitorResult.IsSuccess()) {
                return;
            }
            this.m_listener.CropFail(bitmapMonitorResult.GetError(this.m_Context));
            return;
        }
        this.m_listener.CropFail(BitmapMonitorResult.GetError(this.m_Context, 99));
    }
}
