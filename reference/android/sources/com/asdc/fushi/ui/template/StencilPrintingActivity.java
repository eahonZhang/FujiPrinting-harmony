package com.asdc.fushi.ui.template;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.databinding.ActivityStencilPrintingBinding;
import com.asdc.fushi.ui.adapter.StencilPrintingAdapter;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.utils.ImageUtils;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.StringUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.asdc.fushi.widget.MyImageView;
import com.xinlan.imageeditlibrary.editimage.utils.Matrix3;
import com.xinlan.imageeditlibrary.editimage.view.imagezoom.ImageViewTouchBase;
import id.zelory.compressor.Compressor;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.bither.util.NativeUtil;

/* loaded from: classes.dex */
public class StencilPrintingActivity extends BaseActivity implements View.OnClickListener {
    public static Bitmap mBitmap;
    ActivityStencilPrintingBinding binding;
    private Bitmap mBitmap2;
    private List<LocalFile> mBitmapList;
    private List<LocalFile> mBitmapResultList;
    private String mClass;
    private List<String> mImageList;
    private List<String> mImageList2;
    private LoadImageTask mLoadImageTask;
    private LoadImageTasks mLoadImageTasks;
    private StickerTask mSaveTask;
    StencilPrintingAdapter stencilAdapter;
    private final String TAG = "模板打印";
    public boolean isBeenSaved = false;
    protected int location_position = 0;
    private String mTemplate = "";
    private Handler handler = new Handler() { // from class: com.asdc.fushi.ui.template.StencilPrintingActivity.1
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            try {
                StencilPrintingActivity.this.initPhoto();
            } catch (Exception e) {
                Log.i("jia", e.toString());
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityStencilPrintingBinding) DataBindingUtil.setContentView(this, R.layout.activity_stencil_printing);
        this.mClass = getIntent().getStringExtra("classType");
        List<LocalFile> list = (List) getIntent().getSerializableExtra("list");
        this.mBitmapList = list;
        if (list == null) {
            ToastUtil.showToast(this, getString(R.string.toast60));
            finish();
            return;
        }
        if (list.size() == 0) {
            ToastUtil.showToast(this, getString(R.string.toast60));
            finish();
            return;
        }
        this.mBitmapResultList = new ArrayList();
        Iterator<LocalFile> it = this.mBitmapList.iterator();
        while (it.hasNext()) {
            this.mBitmapResultList.add((LocalFile) it.next().clone());
        }
        BitmapSingleton.getInstance().setBitmapList(this.mBitmapList.size());
        initView();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        MyProgressUtil.showProgress(this);
        this.handler.sendEmptyMessage(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initPhoto() {
        if (this.mBitmapResultList.get(this.location_position) == null) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast60));
            return;
        }
        if (StringUtil.isEmpty(this.mBitmapResultList.get(this.location_position).getOriginalData())) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast60));
            return;
        }
        if (BitmapSingleton.getInstance().isSpecifiedItemNull(this.location_position)) {
            LoadImageTask loadImageTask = new LoadImageTask(this.mBitmapResultList.get(this.location_position));
            this.mLoadImageTask = loadImageTask;
            loadImageTask.execute(new String[0]);
        } else {
            this.isBeenSaved = false;
            mBitmap = BitmapSingleton.getInstance().getBitmapList().get(this.location_position);
            this.binding.stencilStickerPanel.addBitImage(mBitmap);
            this.binding.stencilCustomVp.setVisibility(4);
            this.binding.editSwitchText.setVisibility(4);
        }
        MyProgressUtil.hideProgress();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public final class LoadImageTask extends AsyncTask<String, Void, Bitmap> {
        private LocalFile mLocalFile;

        public LoadImageTask(LocalFile localFile) {
            this.mLocalFile = localFile;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Bitmap doInBackground(String... strArr) {
            try {
                String originalData = this.mLocalFile.getOriginalData();
                String str = AppFileManager.getInstance().getPrintFilePath(StencilPrintingActivity.this) + originalData.substring(originalData.lastIndexOf("/") + 1);
                if (!originalData.equals(str)) {
                    NativeUtil.compressBitmap(originalData, str);
                }
                String printFilePath = AppFileManager.getInstance().getPrintFilePath(StencilPrintingActivity.this);
                if (!originalData.contains(printFilePath)) {
                    StencilPrintingActivity.mBitmap = ImageUtils.getBitmap(StencilPrintingActivity.this, new Compressor(StencilPrintingActivity.this).setMaxHeight(1800).setMaxWidth(1200).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(printFilePath).compressToFile(new File(originalData)).getPath());
                } else {
                    StencilPrintingActivity.mBitmap = ImageUtils.getBitmap(StencilPrintingActivity.this, originalData);
                }
                return StencilPrintingActivity.mBitmap;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            } catch (OutOfMemoryError e2) {
                e2.printStackTrace();
                return null;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Bitmap bitmap) {
            super.onPostExecute((LoadImageTask) bitmap);
            if (bitmap != null) {
                StencilPrintingActivity.this.binding.stencilStickerPanel.addBitImage(bitmap);
                StencilPrintingActivity.this.binding.stencilCustomVp.clearAnimation();
                StencilPrintingActivity.this.binding.stencilCustomVp.setImageBitmap(StencilPrintingActivity.this.mBitmap2);
                StencilPrintingActivity.this.binding.stencilCustomVp.setDisplayType(ImageViewTouchBase.DisplayType.FIT_TO_SCREEN);
                StencilPrintingActivity.this.binding.stencilCustomVp.setVisibility(0);
                StencilPrintingActivity.this.binding.stencilCustomVp.setOnTouchListener(new View.OnTouchListener() { // from class: com.asdc.fushi.ui.template.StencilPrintingActivity.LoadImageTask.1
                    @Override // android.view.View.OnTouchListener
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        StencilPrintingActivity.this.binding.stencilStickerPanel.dispatchTouchEvent(motionEvent);
                        return true;
                    }
                });
            } else {
                StencilPrintingActivity stencilPrintingActivity = StencilPrintingActivity.this;
                ToastUtil.showToast(stencilPrintingActivity, stencilPrintingActivity.getString(R.string.image_processing_failure));
            }
            MyProgressUtil.hideProgress();
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            MyProgressUtil.showProgress(StencilPrintingActivity.this);
        }
    }

    /* loaded from: classes.dex */
    private final class LoadImageTasks extends AsyncTask<String, Void, Bitmap> {
        private Bitmap bitmaps;

        public LoadImageTasks(Bitmap bitmap) {
            this.bitmaps = bitmap;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Bitmap doInBackground(String... strArr) {
            try {
                return this.bitmaps;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            } catch (OutOfMemoryError e2) {
                e2.printStackTrace();
                return null;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Bitmap bitmap) {
            super.onPostExecute((LoadImageTasks) bitmap);
            if (bitmap != null) {
                StencilPrintingActivity.this.binding.stencilStickerPanel.addBitImage(bitmap);
                StencilPrintingActivity.this.binding.stencilCustomVp.clearAnimation();
                StencilPrintingActivity.this.binding.stencilCustomVp.setImageBitmap(StencilPrintingActivity.this.mBitmap2);
                StencilPrintingActivity.this.binding.stencilCustomVp.setDisplayType(ImageViewTouchBase.DisplayType.FIT_TO_SCREEN);
                StencilPrintingActivity.this.binding.stencilCustomVp.setVisibility(0);
                StencilPrintingActivity.this.binding.stencilCustomVp.setOnTouchListener(new View.OnTouchListener() { // from class: com.asdc.fushi.ui.template.StencilPrintingActivity.LoadImageTasks.1
                    @Override // android.view.View.OnTouchListener
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        StencilPrintingActivity.this.binding.stencilStickerPanel.dispatchTouchEvent(motionEvent);
                        return true;
                    }
                });
            } else {
                StencilPrintingActivity stencilPrintingActivity = StencilPrintingActivity.this;
                ToastUtil.showToast(stencilPrintingActivity, stencilPrintingActivity.getString(R.string.image_processing_failure));
            }
            MyProgressUtil.hideProgress();
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            MyProgressUtil.showProgress(StencilPrintingActivity.this);
        }
    }

    private void initView() {
        this.binding.stencilPrintingTop.topTitle.setText(R.string.stencil_printing);
        this.binding.stencilPrintingTop.topNext.setVisibility(0);
        this.binding.stencilPrintingTop.topNext.setOnClickListener(this);
        this.binding.stencilPrintingTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.StencilPrintingActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                StencilPrintingActivity.this.mBackClick(view);
            }
        });
        this.binding.editImageLeft.setOnClickListener(this);
        this.binding.editImageRight.setOnClickListener(this);
        this.binding.editSaveText.setOnClickListener(this);
        this.binding.editCancelText.setOnClickListener(this);
        this.binding.editSwitchText.setOnClickListener(this);
        if (this.mBitmapList.size() == 1) {
            this.binding.editImageLeft.setVisibility(4);
            this.binding.editImageRight.setVisibility(4);
        }
        this.binding.stencilStickerPanel.init();
        this.binding.stencilStickerPanel.setOnActionListener(new MyImageView.OnActionListener() { // from class: com.asdc.fushi.ui.template.StencilPrintingActivity.2
            @Override // com.asdc.fushi.widget.MyImageView.OnActionListener
            public void onAction() {
                if (StencilPrintingActivity.this.binding.stencilCustomVp.getVisibility() == 0) {
                    StencilPrintingActivity.this.isBeenSaved = true;
                    Log.d("jia", "OnActionListener isBeenSaved: " + StencilPrintingActivity.this.isBeenSaved);
                }
            }
        });
        this.binding.stencilCustomVp.setVisibility(8);
        this.mImageList = new ArrayList();
        this.mImageList2 = new ArrayList();
        try {
            for (String str : getAssets().list("template")) {
                this.mImageList.add("template" + File.separator + str);
            }
            for (String str2 : getAssets().list("template2")) {
                this.mImageList2.add(str2.substring(0, str2.indexOf(".")));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.stencilAdapter = new StencilPrintingAdapter(this, this.mImageList);
        this.binding.stencilPrintingList.setHasFixedSize(true);
        this.binding.stencilPrintingList.setLayoutManager(new StaggeredGridLayoutManager(1, 0));
        this.binding.stencilPrintingList.setAdapter(this.stencilAdapter);
        mStickerItem(this.mImageList.get(0));
    }

    public void setIsBeenSaved(boolean z) {
        this.isBeenSaved = z;
        Log.d("jia", "setIsBeenSaved isBeenSaved: " + this.isBeenSaved);
    }

    public void mStickerItem(final String str) {
        this.mTemplate = str;
        runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.template.StencilPrintingActivity.3
            @Override // java.lang.Runnable
            public void run() {
                StencilPrintingActivity stencilPrintingActivity = StencilPrintingActivity.this;
                stencilPrintingActivity.mBitmap2 = stencilPrintingActivity.getImageFromAssetsFile(str);
                StencilPrintingActivity.this.binding.stencilCustomVp.setImageBitmap(StencilPrintingActivity.this.mBitmap2);
                StencilPrintingActivity.this.binding.stencilCustomVp.setDisplayType(ImageViewTouchBase.DisplayType.FIT_TO_SCREEN);
                StencilPrintingActivity.this.binding.stencilCustomVp.setVisibility(0);
                String str2 = str;
                String substring = str2.substring(str2.indexOf("/") + 1, str.indexOf("."));
                if (str.contains("template2")) {
                    StencilPrintingActivity.this.SubmitMTAKVEvent("templateprint_template", "name", substring + "_竖");
                } else if (str.contains("template")) {
                    StencilPrintingActivity.this.SubmitMTAKVEvent("templateprint_template", "name", substring);
                }
                if (StencilPrintingActivity.this.mImageList2.contains(substring)) {
                    StencilPrintingActivity.this.binding.editSwitchText.setVisibility(0);
                } else {
                    StencilPrintingActivity.this.binding.editSwitchText.setVisibility(4);
                }
            }
        });
    }

    public Bitmap getImageFromAssetsFile(String str) {
        Bitmap bitmap = null;
        try {
            InputStream open = getResources().getAssets().open(str);
            bitmap = BitmapFactory.decodeStream(open);
            open.close();
            return bitmap;
        } catch (IOException e) {
            e.printStackTrace();
            return bitmap;
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.edit_cancel_text /* 2131296467 */:
                if (!this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_edit_please));
                    return;
                }
                setIsBeenSaved(false);
                if (BitmapSingleton.getInstance().isSpecifiedItemNull(this.location_position)) {
                    LoadImageTask loadImageTask = new LoadImageTask(this.mBitmapList.get(this.location_position));
                    this.mLoadImageTask = loadImageTask;
                    loadImageTask.execute(new String[0]);
                    this.binding.stencilCustomVp.setVisibility(0);
                    return;
                }
                LoadImageTasks loadImageTasks = new LoadImageTasks(BitmapSingleton.getInstance().getBitmap(this.location_position));
                this.mLoadImageTasks = loadImageTasks;
                loadImageTasks.execute(new String[0]);
                this.binding.stencilCustomVp.setVisibility(4);
                return;
            case R.id.edit_image_left /* 2131296471 */:
                if (MyProgressUtil.isShowing()) {
                    return;
                }
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                }
                if (BitmapSingleton.getInstance().isSpecifiedItemNull(this.location_position)) {
                    ToastUtil.showToast(this, getResources().getString(R.string.photo_save_please));
                    return;
                }
                int i = this.location_position;
                if (i == 0) {
                    this.location_position = this.mBitmapList.size() - 1;
                } else {
                    this.location_position = i - 1;
                }
                initPhoto();
                return;
            case R.id.edit_image_right /* 2131296473 */:
                if (MyProgressUtil.isShowing()) {
                    return;
                }
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                }
                if (BitmapSingleton.getInstance().isSpecifiedItemNull(this.location_position)) {
                    ToastUtil.showToast(this, getResources().getString(R.string.photo_save_please));
                    return;
                }
                if (this.location_position == this.mBitmapList.size() - 1) {
                    this.location_position = 0;
                } else {
                    this.location_position++;
                }
                initPhoto();
                return;
            case R.id.edit_save_text /* 2131296477 */:
                if (MyProgressUtil.isShowing()) {
                    return;
                }
                if (this.binding.stencilCustomVp.getVisibility() != 0) {
                    ToastUtil.showToast(this, getString(R.string.photo_select_template_please));
                    return;
                } else {
                    MyProgressUtil.showProgress(this);
                    applyStickers();
                    return;
                }
            case R.id.edit_switch_text /* 2131296479 */:
                if (this.mTemplate.contains("template2")) {
                    mStickerItem(this.mTemplate.replace("template2", "template"));
                    return;
                } else {
                    if (this.mTemplate.contains("template")) {
                        mStickerItem(this.mTemplate.replace("template", "template2"));
                        return;
                    }
                    return;
                }
            case R.id.top_next /* 2131296872 */:
                if (BitmapSingleton.getInstance().isSpecifiedItemNull(this.location_position)) {
                    ToastUtil.showToast(this, getResources().getString(R.string.photo_save_please));
                    return;
                }
                if (this.mBitmapList.size() > 1 && BitmapSingleton.getInstance().isExistNull()) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_all_please));
                    return;
                }
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                } else {
                    if (BitmapSingleton.getInstance().isExistNull()) {
                        ToastUtil.showToast(this, getResources().getString(R.string.photo_save_please));
                        return;
                    }
                    Intent intent = new Intent(this, (Class<?>) StencilPreViewActivity.class);
                    intent.putExtra("classType", this.mClass);
                    startActivity(intent);
                    return;
                }
            default:
                return;
        }
    }

    public void mBackClick(View view) {
        BitmapSingleton.getInstance().release();
        this.mBitmapResultList.clear();
        finish();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (keyEvent.getAction() != 0 || i != 4) {
            return false;
        }
        BitmapSingleton.getInstance().release();
        this.mBitmapResultList.clear();
        finish();
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class StickerTask extends AsyncTask<Bitmap, Void, Bitmap> {
        private Matrix stickerItemMatrx;
        private Matrix touchMatrix;

        public StickerTask() {
            this.touchMatrix = StencilPrintingActivity.this.binding.stencilCustomVp.getImageViewMatrix();
            this.stickerItemMatrx = StencilPrintingActivity.this.binding.stencilStickerPanel.getImageMatrix();
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            if (StencilPrintingActivity.this.isFinishing()) {
                return;
            }
            MyProgressUtil.showProgress(StencilPrintingActivity.this);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Bitmap doInBackground(Bitmap... bitmapArr) {
            Bitmap createBitmap;
            try {
                boolean z = StencilPrintingActivity.this.mBitmap2.getWidth() > StencilPrintingActivity.this.mBitmap2.getHeight();
                if (z) {
                    createBitmap = Bitmap.createBitmap(1800, 1200, Bitmap.Config.ARGB_8888);
                } else {
                    createBitmap = Bitmap.createBitmap(1200, 1800, Bitmap.Config.ARGB_8888);
                }
                Canvas canvas = new Canvas(createBitmap);
                canvas.drawColor(-1);
                float[] fArr = new float[9];
                this.touchMatrix.getValues(fArr);
                Matrix3 inverseMatrix = new Matrix3(fArr).inverseMatrix();
                Matrix matrix = new Matrix();
                matrix.setValues(inverseMatrix.getValues());
                this.stickerItemMatrx.postConcat(matrix);
                if (z) {
                    this.stickerItemMatrx.postTranslate(4.0f, 1.5f);
                } else {
                    this.stickerItemMatrx.postTranslate(1.5f, 4.0f);
                }
                canvas.drawBitmap(StencilPrintingActivity.mBitmap, this.stickerItemMatrx, null);
                Matrix matrix2 = new Matrix();
                matrix2.postScale(1.0f, 1.0f);
                if (z) {
                    matrix2.postTranslate(0.0f, -1.0f);
                } else {
                    matrix2.postTranslate(-1.0f, 0.0f);
                }
                canvas.drawBitmap(StencilPrintingActivity.this.mBitmap2, matrix2, null);
                return createBitmap;
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Bitmap bitmap) {
            super.onPostExecute((StickerTask) bitmap);
            MyProgressUtil.hideProgress();
            if (bitmap != null) {
                StencilPrintingActivity.mBitmap = bitmap;
                BitmapSingleton.getInstance().setBitmapList(StencilPrintingActivity.this.location_position, bitmap);
                StencilPrintingActivity stencilPrintingActivity = StencilPrintingActivity.this;
                ToastUtil.showToast(stencilPrintingActivity, stencilPrintingActivity.getString(R.string.edit_save));
                StencilPrintingActivity.this.isBeenSaved = false;
                StencilPrintingActivity.this.initPhoto();
                return;
            }
            StencilPrintingActivity stencilPrintingActivity2 = StencilPrintingActivity.this;
            ToastUtil.showToast(stencilPrintingActivity2, stencilPrintingActivity2.getString(R.string.edit_save_failure2));
        }
    }

    public void applyStickers() {
        StickerTask stickerTask = this.mSaveTask;
        if (stickerTask != null) {
            stickerTask.cancel(true);
        }
        StickerTask stickerTask2 = new StickerTask();
        this.mSaveTask = stickerTask2;
        stickerTask2.execute(mBitmap);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Bitmap bitmap = mBitmap;
        if (bitmap != null && !bitmap.isRecycled()) {
            mBitmap.recycle();
        }
        mBitmap = null;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    private void initNextDialog(int i) {
        final AlertDialog create = new AlertDialog.Builder(this, R.style.custom_alertDialog).create();
        create.show();
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        create.setCanceledOnTouchOutside(false);
        create.setContentView(inflate);
        textView.setText(i);
        create.show();
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.StencilPrintingActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                StencilPrintingActivity.this.binding.editImageLeft.setVisibility(0);
                if (StencilPrintingActivity.this.location_position == StencilPrintingActivity.this.mBitmapList.size() - 1) {
                    StencilPrintingActivity.this.location_position = 0;
                } else {
                    StencilPrintingActivity.this.location_position++;
                }
                StencilPrintingActivity.this.isBeenSaved = false;
                StencilPrintingActivity.this.initPhoto();
                if (BitmapSingleton.getInstance().isSpecifiedItemNull(StencilPrintingActivity.this.location_position)) {
                    StencilPrintingActivity.this.binding.stencilCustomVp.setVisibility(0);
                } else {
                    StencilPrintingActivity.this.binding.stencilCustomVp.setVisibility(4);
                }
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.StencilPrintingActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
            }
        });
    }

    private void initPrivousDialog(int i) {
        final AlertDialog create = new AlertDialog.Builder(this, R.style.custom_alertDialog).create();
        create.show();
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        create.setCanceledOnTouchOutside(false);
        create.setContentView(inflate);
        textView.setText(i);
        create.show();
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.StencilPrintingActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                if (StencilPrintingActivity.this.location_position == 0) {
                    StencilPrintingActivity.this.location_position = r3.mBitmapList.size() - 1;
                } else {
                    StencilPrintingActivity stencilPrintingActivity = StencilPrintingActivity.this;
                    stencilPrintingActivity.location_position--;
                }
                StencilPrintingActivity.this.isBeenSaved = false;
                StencilPrintingActivity.this.initPhoto();
                if (BitmapSingleton.getInstance().isSpecifiedItemNull(StencilPrintingActivity.this.location_position)) {
                    StencilPrintingActivity.this.binding.stencilCustomVp.setVisibility(0);
                } else {
                    StencilPrintingActivity.this.binding.stencilCustomVp.setVisibility(4);
                }
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.StencilPrintingActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
            }
        });
    }
}
