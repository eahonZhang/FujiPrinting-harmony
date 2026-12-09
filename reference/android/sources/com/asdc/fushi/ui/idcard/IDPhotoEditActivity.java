package com.asdc.fushi.ui.idcard;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;
import androidx.viewpager.widget.ViewPager;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseFragmentActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.contans.EventMessage;
import com.asdc.fushi.databinding.ActivityIdPhotoEditLayoutBinding;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.ui.idcard.fragment.CropIdPhotoFragment;
import com.asdc.fushi.ui.idcard.fragment.FilterIdPhotoFragment;
import com.asdc.fushi.ui.idcard.fragment.TypographyIdPhotoFragment;
import com.asdc.fushi.ui.majorfunction.PhotoPreviewActivity;
import com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity;
import com.asdc.fushi.utils.DateUtil;
import com.asdc.fushi.utils.FileUtils;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.PhotoUtils;
import com.asdc.fushi.utils.StringUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.xinlan.imageeditlibrary.editimage.view.CropImageView;
import com.xinlan.imageeditlibrary.editimage.view.StickerView;
import com.xinlan.imageeditlibrary.editimage.view.imagezoom.ImageViewTouch;
import com.xinlan.imageeditlibrary.editimage.view.imagezoom.ImageViewTouchBase;
import de.greenrobot.event.EventBus;
import io.netty.handler.codec.rtsp.RtspHeaders;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.bither.util.NativeUtil;

/* loaded from: classes.dex */
public class IDPhotoEditActivity extends BaseFragmentActivity implements ViewPager.OnPageChangeListener, View.OnClickListener {
    ActivityIdPhotoEditLayoutBinding binding;
    private String classPage;
    private String currentFileName;
    private Drawable drawable10;
    private Drawable drawable11;
    private Drawable drawable20;
    private Drawable drawable21;
    private Drawable drawable30;
    private Drawable drawable31;
    private String filePathName;
    private int imgHeight;
    private int imgWidth;
    private String mClass;
    public CropIdPhotoFragment mCropFragment;
    public CropImageView mCropPanel;
    public ImageViewTouch mCustomVp;
    public FilterIdPhotoFragment mFilterFragment;
    private List<Fragment> mFragments;
    private Handler mHandler;
    private List<String> mImage2SaveList;
    public List<LocalFile> mImageUrl;
    public List<LocalFile> mImageUrlResult;
    private LoadImageTask mLoadImageTask;
    private ViewPagerBottomAdapter mPagerBottomAdapter;
    public StickerView mStickerView;
    public TypographyIdPhotoFragment mTypogrphyFrament;
    public Bitmap mainBitmap;
    public int mode = 0;
    private int mListgvCurrentItem = 0;
    protected int location_position = 0;
    public boolean isBeenSaved = false;
    private boolean isEdited = false;
    public boolean isRotate = false;
    public boolean isClickFullView = false;
    public String normalprint_edit_cuting = "";
    public String normalprint_edit_filter = "";
    public String normalprint_saturation = "";

    @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
    public void onPageScrollStateChanged(int i) {
    }

    @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
    public void onPageScrolled(int i, float f, int i2) {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseFragmentActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityIdPhotoEditLayoutBinding) DataBindingUtil.setContentView(this, R.layout.activity_id_photo_edit_layout);
        this.mImageUrl = (List) getIntent().getExtras().getSerializable("list");
        this.mClass = getIntent().getStringExtra("classType");
        this.classPage = getIntent().getStringExtra("class_page");
        this.mImageUrlResult = new ArrayList();
        Iterator<LocalFile> it = this.mImageUrl.iterator();
        while (it.hasNext()) {
            this.mImageUrlResult.add((LocalFile) it.next().clone());
        }
        this.mImage2SaveList = new ArrayList();
        for (int i = 0; i < this.mImageUrl.size(); i++) {
            this.mImage2SaveList.add(null);
        }
        this.mHandler = new Handler();
        initView();
        initShow();
        initData();
    }

    private void initShow() {
        if (this.mImageUrl.size() < 0) {
            this.binding.editImageRight.setVisibility(0);
            this.binding.editImageLeft.setVisibility(8);
        } else if (this.mImageUrl.size() == 1) {
            this.binding.editImageRight.setVisibility(8);
            this.binding.editImageLeft.setVisibility(8);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initData() {
        this.mCropPanel.setVisibility(8);
        LoadImageTask loadImageTask = this.mLoadImageTask;
        if (loadImageTask != null) {
            loadImageTask.cancel(true);
        }
        this.currentFileName = DateUtil.getCurrentDateTimeString();
        this.imgWidth = this.mImageUrl.get(this.location_position).getWidth();
        this.imgHeight = this.mImageUrl.get(this.location_position).getHeight();
        MyProgressUtil.showProgress(this);
        LoadImageTask loadImageTask2 = new LoadImageTask();
        this.mLoadImageTask = loadImageTask2;
        loadImageTask2.execute(this.mImageUrlResult.get(this.location_position).getOriginalData());
    }

    private void initData(String str) {
        LoadImageTask loadImageTask = this.mLoadImageTask;
        if (loadImageTask != null) {
            loadImageTask.cancel(true);
        }
        LoadImageTask loadImageTask2 = new LoadImageTask();
        this.mLoadImageTask = loadImageTask2;
        loadImageTask2.execute(str);
    }

    public int getMode() {
        return this.mode;
    }

    public void setMode(int i) {
        this.mode = i;
    }

    public void setIsBeenSaved(boolean z) {
        this.isBeenSaved = z;
    }

    private void initView() {
        this.mFragments = new ArrayList();
        this.mCropFragment = CropIdPhotoFragment.newInstance();
        this.mFilterFragment = FilterIdPhotoFragment.newInstance();
        this.mTypogrphyFrament = TypographyIdPhotoFragment.newInstance();
        this.mFragments.add(this.mCropFragment);
        this.mFragments.add(this.mFilterFragment);
        this.mFragments.add(this.mTypogrphyFrament);
        ImageViewTouch imageViewTouch = (ImageViewTouch) findViewById(R.id.edit_Custom_vp);
        this.mCustomVp = imageViewTouch;
        imageViewTouch.setCanZoom(false);
        this.mStickerView = (StickerView) findViewById(R.id.sticker_panel);
        this.mCropPanel = (CropImageView) findViewById(R.id.crop_panel);
        this.binding.editLayout.topNext.setVisibility(0);
        this.binding.editLayout.topTitle.setText(R.string.photo_edit);
        this.binding.editLayout.topNext.setText(R.string.complete);
        this.binding.editLayout.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                IDPhotoEditActivity.this.mBackClick(view);
            }
        });
        Drawable drawable = getResources().getDrawable(R.mipmap.edit_unselect_zhuan);
        this.drawable10 = drawable;
        drawable.setBounds(0, 0, drawable.getMinimumWidth(), this.drawable10.getMinimumHeight());
        Drawable drawable2 = getResources().getDrawable(R.mipmap.edit_select_zhuan);
        this.drawable11 = drawable2;
        drawable2.setBounds(0, 0, drawable2.getMinimumWidth(), this.drawable11.getMinimumHeight());
        Drawable drawable3 = getResources().getDrawable(R.mipmap.edit_unselete_filter);
        this.drawable20 = drawable3;
        drawable3.setBounds(0, 0, drawable3.getMinimumWidth(), this.drawable20.getMinimumHeight());
        Drawable drawable4 = getResources().getDrawable(R.mipmap.edit_selete_filter);
        this.drawable21 = drawable4;
        drawable4.setBounds(0, 0, drawable4.getMinimumWidth(), this.drawable21.getMinimumHeight());
        Drawable drawable5 = getResources().getDrawable(R.mipmap.edit_unselect_light);
        this.drawable30 = drawable5;
        drawable5.setBounds(0, 0, drawable5.getMinimumWidth(), this.drawable30.getMinimumHeight());
        Drawable drawable6 = getResources().getDrawable(R.mipmap.edit_select_light);
        this.drawable31 = drawable6;
        drawable6.setBounds(0, 0, drawable6.getMinimumWidth(), this.drawable31.getMinimumHeight());
        this.binding.editTextLv.setCompoundDrawables(null, this.drawable11, null, null);
        this.mPagerBottomAdapter = new ViewPagerBottomAdapter(getSupportFragmentManager());
        this.binding.editListVp.setAdapter(this.mPagerBottomAdapter);
        this.binding.editListVp.setOffscreenPageLimit(2);
        this.binding.editListVp.setOnPageChangeListener(this);
        this.binding.editListVp.setCurrentItem(0);
        this.binding.editTextLv.setOnClickListener(this);
        this.binding.editTextBian.setOnClickListener(this);
        this.binding.editTextPan.setOnClickListener(this);
        this.binding.editLayout.topNext.setOnClickListener(this);
        this.binding.editImageLeft.setOnClickListener(this);
        this.binding.editImageRight.setOnClickListener(this);
        this.binding.editSaveText.setOnClickListener(this);
        this.binding.editCancelText.setOnClickListener(this);
        this.binding.editImageRevoleTest.setOnClickListener(this);
        this.binding.editTextMoudle.setOnClickListener(this);
        this.binding.editTextReplaceBack.setOnClickListener(this);
    }

    public void mBackClick(View view) {
        if (this.isBeenSaved) {
            initDialog(R.string.photo_unsave_tip);
        } else {
            finish();
        }
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (keyEvent.getAction() != 0 || i != 4) {
            return false;
        }
        if (this.isBeenSaved) {
            initDialog(R.string.photo_unsave_tip);
            return false;
        }
        finish();
        return false;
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
                this.isClickFullView = false;
                this.isRotate = false;
                initData();
                return;
            case R.id.edit_image_left /* 2131296471 */:
                if (MyProgressUtil.isShowing()) {
                    return;
                }
                Log.i("jia", "boolean=" + this.isBeenSaved);
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                }
                this.binding.editImageLeft.setEnabled(false);
                int i = this.location_position;
                if (i == 0) {
                    this.location_position = this.mImageUrl.size() - 1;
                } else {
                    this.location_position = i - 1;
                }
                initData();
                return;
            case R.id.edit_image_revoleTest /* 2131296472 */:
                if (!this.isRotate && this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                }
                Bitmap rotateImage = PhotoUtils.rotateImage(this.mainBitmap, 90);
                this.mainBitmap = rotateImage;
                this.mCustomVp.setImageBitmap(rotateImage);
                this.isRotate = true;
                setIsBeenSaved(true);
                setMode(1);
                return;
            case R.id.edit_image_right /* 2131296473 */:
                if (MyProgressUtil.isShowing()) {
                    return;
                }
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                }
                this.binding.editImageRight.setEnabled(false);
                this.binding.editImageLeft.setVisibility(0);
                if (this.location_position == this.mImageUrl.size() - 1) {
                    this.location_position = 0;
                } else {
                    this.location_position++;
                }
                initData();
                return;
            case R.id.edit_save_text /* 2131296477 */:
                if (MyProgressUtil.isShowing()) {
                    return;
                }
                if (!this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_edit_please));
                    return;
                }
                SubmitMTAKVEvent("identificationphotoprint", "name", "编辑");
                MyProgressUtil.showProgress(this);
                this.binding.editLayout.topNext.setEnabled(false);
                this.mHandler.postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity.1
                    @Override // java.lang.Runnable
                    public void run() {
                        IDPhotoEditActivity.this.initSavePhoto();
                    }
                }, 100L);
                return;
            case R.id.edit_text_bian /* 2131296481 */:
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    resetBtn();
                    this.binding.editListVp.setCurrentItem(this.mListgvCurrentItem);
                    return;
                } else {
                    this.mListgvCurrentItem = 1;
                    resetBtn();
                    this.binding.editTextBian.setCompoundDrawables(null, this.drawable21, null, null);
                    this.binding.editListVp.setCurrentItem(1);
                    return;
                }
            case R.id.edit_text_lv /* 2131296482 */:
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    resetBtn();
                    this.binding.editListVp.setCurrentItem(this.mListgvCurrentItem);
                    return;
                } else {
                    this.mListgvCurrentItem = 0;
                    resetBtn();
                    this.binding.editTextLv.setCompoundDrawables(null, this.drawable11, null, null);
                    this.binding.editListVp.setCurrentItem(0);
                    return;
                }
            case R.id.edit_text_pan /* 2131296484 */:
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    resetBtn();
                    this.binding.editListVp.setCurrentItem(this.mListgvCurrentItem);
                    return;
                } else {
                    this.mListgvCurrentItem = 2;
                    resetBtn();
                    this.binding.editTextPan.setCompoundDrawables(null, this.drawable31, null, null);
                    this.binding.editListVp.setCurrentItem(2);
                    return;
                }
            case R.id.edit_text_replace_back /* 2131296485 */:
                Intent intent = new Intent(this, (Class<?>) IdPhotoReplaceBackActivity.class);
                Bundle bundle = new Bundle();
                bundle.putSerializable("listUrl", (Serializable) this.mImageUrlResult);
                intent.putExtra("diff", "0");
                intent.putExtras(bundle);
                startActivityForResult(intent, 0);
                SubmitMTAKVEvent("identificationphotoprint", "name", "更换背景");
                return;
            case R.id.top_next /* 2131296872 */:
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                }
                boolean z = false;
                for (int i2 = 0; i2 < this.mImage2SaveList.size(); i2++) {
                    if (this.mImage2SaveList.get(i2) != null) {
                        z = true;
                    }
                }
                if (z) {
                    imageSaveDialog();
                    return;
                } else {
                    toNextPage();
                    return;
                }
            default:
                return;
        }
    }

    public void showToastSavePleast() {
        ToastUtil.showToast(this, getString(R.string.photo_save_please));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initSavePhoto() {
        if (getMode() == 2) {
            this.filePathName = AppFileManager.getInstance().getPrintFilePath(this) + this.currentFileName + "filter.jpg";
            FileUtils.storeInSD(this.mainBitmap, AppFileManager.getInstance().getPrintFilePath(this), this.currentFileName + "filter.jpg");
            this.mImageUrlResult.get(this.location_position).setOriginalData(this.filePathName);
            this.mImageUrlResult.get(this.location_position).setWidth(this.mainBitmap.getWidth());
            this.mImageUrlResult.get(this.location_position).setHeight(this.mainBitmap.getHeight());
            this.mImageUrlResult.get(this.location_position).setDate(this.mImageUrl.get(this.location_position).getDate());
            ToastUtil.showToast(this, getResources().getString(R.string.edit_save));
            initData(this.filePathName);
            setIsBeenSaved(false);
            SubmitMTAKVEvent("identificationphotoprint", "name", "编辑滤镜");
            if (!this.normalprint_edit_filter.isEmpty()) {
                SubmitMTAKVEvent("identificationphotoprint_edit_filter", "name", this.normalprint_edit_filter);
            }
        } else if (getMode() == 3) {
            this.filePathName = AppFileManager.getInstance().getPrintFilePath(this) + this.currentFileName + "enhancement.jpg";
            FileUtils.storeInSD(this.mainBitmap, AppFileManager.getInstance().getPrintFilePath(this), this.currentFileName + "enhancement.jpg");
            this.mImageUrlResult.get(this.location_position).setOriginalData(this.filePathName);
            this.mImageUrlResult.get(this.location_position).setWidth(this.mainBitmap.getWidth());
            this.mImageUrlResult.get(this.location_position).setHeight(this.mainBitmap.getHeight());
            this.mImageUrlResult.get(this.location_position).setDate(this.mImageUrl.get(this.location_position).getDate());
            ToastUtil.showToast(this, getResources().getString(R.string.edit_save));
            initData(this.filePathName);
            setIsBeenSaved(false);
            SubmitMTAKVEvent("identificationphotoprint", "name", "编辑饱和度");
            if (!this.normalprint_saturation.isEmpty()) {
                if (this.normalprint_saturation.contains("饱和度")) {
                    SubmitMTAKVEvent("identificationphotoprint_saturation", "name", "饱和度");
                }
                if (this.normalprint_saturation.contains("亮度")) {
                    SubmitMTAKVEvent("identificationphotoprint_saturation", "name", "亮度");
                }
                if (this.normalprint_saturation.contains("对比度")) {
                    SubmitMTAKVEvent("identificationphotoprint_saturation", "name", "对比度");
                }
            }
        } else if (getMode() == 1) {
            if (this.isRotate) {
                this.isRotate = false;
            } else {
                if (this.mCropFragment.mPosition == 0) {
                    this.normalprint_edit_cuting = "1:1";
                    this.mainBitmap = this.mCropFragment.applyCropImage();
                    SubmitMTAKVEvent("identificationphotoprint", "name", "编辑剪切");
                    SubmitMTAKVEvent("identificationphotoprint_edit_cuting", "name", this.normalprint_edit_cuting);
                } else if (this.mCropFragment.mPosition == 1) {
                    this.normalprint_edit_cuting = "2:3";
                    this.mainBitmap = this.mCropFragment.applyCropImage();
                    SubmitMTAKVEvent("identificationphotoprint", "name", "编辑剪切");
                    SubmitMTAKVEvent("identificationphotoprint_edit_cuting", "name", this.normalprint_edit_cuting);
                } else if (this.mCropFragment.mPosition == 2) {
                    this.normalprint_edit_cuting = "3:4";
                    this.mainBitmap = this.mCropFragment.applyCropImage();
                    SubmitMTAKVEvent("identificationphotoprint", "name", "编辑剪切");
                    SubmitMTAKVEvent("identificationphotoprint_edit_cuting", "name", this.normalprint_edit_cuting);
                } else if (this.mCropFragment.mPosition == 3) {
                    this.normalprint_edit_cuting = "9:16";
                    this.mainBitmap = this.mCropFragment.applyCropImage();
                    SubmitMTAKVEvent("identificationphotoprint", "name", "编辑剪切");
                    SubmitMTAKVEvent("identificationphotoprint_edit_cuting", "name", this.normalprint_edit_cuting);
                } else {
                    this.mainBitmap = this.mCropFragment.applyCropImage();
                }
                this.mImageUrlResult.get(this.location_position).setAction(1);
            }
            FileUtils.storeInSD(this.mainBitmap, AppFileManager.getInstance().getPrintFilePath(this), this.currentFileName + "crop.jpg");
            this.filePathName = AppFileManager.getInstance().getPrintFilePath(this) + this.currentFileName + "crop.jpg";
            this.mImageUrlResult.get(this.location_position).setOriginalData(this.filePathName);
            this.mImageUrlResult.get(this.location_position).setWidth(this.mainBitmap.getWidth());
            this.mImageUrlResult.get(this.location_position).setHeight(this.mainBitmap.getHeight());
            this.mImageUrlResult.get(this.location_position).setDate(this.mImageUrl.get(this.location_position).getDate());
            ToastUtil.showToast(this, getResources().getString(R.string.edit_save));
            initData(this.filePathName);
            this.mCropPanel.setVisibility(8);
            setIsBeenSaved(false);
        }
        this.mImage2SaveList.set(this.location_position, this.filePathName);
        MyProgressUtil.hideProgress();
        this.isEdited = true;
    }

    private void sendBroadcast() {
        if (getMode() == 2) {
            this.filePathName = "file://" + AppFileManager.getInstance().getBaseFilePath(this) + this.currentFileName + "filter.jpg";
            sendBroadcast(new Intent("android.intent.action.MEDIA_SCANNER_SCAN_FILE", Uri.parse(this.filePathName)));
        } else if (getMode() == 3) {
            this.filePathName = "file://" + AppFileManager.getInstance().getBaseFilePath(this) + this.currentFileName + "enhancement.jpg";
            sendBroadcast(new Intent("android.intent.action.MEDIA_SCANNER_SCAN_FILE", Uri.parse(this.filePathName)));
        } else if (getMode() == 1) {
            this.filePathName = "file://" + AppFileManager.getInstance().getBaseFilePath(this) + this.currentFileName + "crop.jpg";
            sendBroadcast(new Intent("android.intent.action.MEDIA_SCANNER_SCAN_FILE", Uri.parse(this.filePathName)));
        } else {
            ToastUtil.showToast(this, getString(R.string.photo_save_please));
            return;
        }
        initData();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 != 200 || intent == null) {
            return;
        }
        String stringExtra = intent.getStringExtra("mUrl");
        intent.getStringExtra(RtspHeaders.Values.TIME);
        this.mImageUrlResult.get(this.location_position).setOriginalData(stringExtra);
        this.mImageUrlResult.get(this.location_position).setDate(this.mImageUrl.get(this.location_position).getDate());
        initData(stringExtra);
        setIsBeenSaved(false);
    }

    private void initDialog(int i) {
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                IDPhotoEditActivity.this.finish();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                IDPhotoEditActivity.this.mCustomVp.setImageBitmap(IDPhotoEditActivity.this.mainBitmap);
                IDPhotoEditActivity.this.mCustomVp.setDisplayType(ImageViewTouchBase.DisplayType.FIT_TO_SCREEN);
                IDPhotoEditActivity.this.mListgvCurrentItem = 0;
                IDPhotoEditActivity.this.resetBtn();
                IDPhotoEditActivity.this.binding.editListVp.setCurrentItem(0);
            }
        });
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                IDPhotoEditActivity.this.binding.editImageLeft.setVisibility(0);
                if (IDPhotoEditActivity.this.location_position == IDPhotoEditActivity.this.mImageUrl.size() - 1) {
                    IDPhotoEditActivity.this.location_position = 0;
                } else {
                    IDPhotoEditActivity.this.location_position++;
                }
                IDPhotoEditActivity.this.setIsBeenSaved(false);
                IDPhotoEditActivity.this.initData();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity.5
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                if (IDPhotoEditActivity.this.location_position == 0) {
                    IDPhotoEditActivity.this.location_position = r2.mImageUrl.size() - 1;
                } else {
                    IDPhotoEditActivity iDPhotoEditActivity = IDPhotoEditActivity.this;
                    iDPhotoEditActivity.location_position--;
                }
                IDPhotoEditActivity.this.setIsBeenSaved(false);
                IDPhotoEditActivity.this.initData();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
            }
        });
    }

    @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
    public void onPageSelected(int i) {
        if (i == 0) {
            this.binding.editImageRevoleTest.setVisibility(0);
            this.mCropPanel.setVisibility(8);
            this.mCustomVp.setCanZoom(false);
            setMode(1);
        } else if (i == 1) {
            this.binding.editImageRevoleTest.setVisibility(8);
            this.mCropPanel.setVisibility(8);
            this.mCustomVp.setCanZoom(false);
            setMode(2);
        } else if (i == 2) {
            this.binding.editImageRevoleTest.setVisibility(8);
            this.mCropPanel.setVisibility(8);
            this.mCustomVp.setCanZoom(false);
            setMode(3);
        }
        this.mListgvCurrentItem = i;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public final class LoadImageTask extends AsyncTask<String, Void, Bitmap> {
        private LoadImageTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Bitmap doInBackground(String... strArr) {
            try {
                String str = strArr[0];
                String str2 = AppFileManager.getInstance().getPrintFilePath(IDPhotoEditActivity.this) + str.substring(str.lastIndexOf("/") + 1);
                if (!str.equals(str2)) {
                    NativeUtil.compressBitmap(str, str2);
                }
                return NativeUtil.getBitmapFromFile(str2);
            } catch (Exception unused) {
                IDPhotoEditActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity.LoadImageTask.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Toast.makeText(IDPhotoEditActivity.this, R.string.toast31, 0).show();
                        MyProgressUtil.hideProgress();
                        IDPhotoEditActivity.this.finish();
                    }
                });
                return null;
            }
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Bitmap bitmap) {
            super.onPostExecute((LoadImageTask) bitmap);
            if (IDPhotoEditActivity.this.mainBitmap != null) {
                IDPhotoEditActivity.this.mainBitmap = null;
            }
            IDPhotoEditActivity.this.mainBitmap = bitmap;
            IDPhotoEditActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity.LoadImageTask.2
                @Override // java.lang.Runnable
                public void run() {
                    if (IDPhotoEditActivity.this.mainBitmap != null) {
                        Log.d("onPostExecute---BITMAP", "height : " + IDPhotoEditActivity.this.mainBitmap.getHeight() + ", width : " + IDPhotoEditActivity.this.mainBitmap.getWidth());
                        IDPhotoEditActivity.this.mCustomVp.setLayerType(1, null);
                        IDPhotoEditActivity.this.mCustomVp.setImageBitmap(IDPhotoEditActivity.this.mainBitmap);
                        IDPhotoEditActivity.this.mCustomVp.setDisplayType(ImageViewTouchBase.DisplayType.FIT_TO_SCREEN);
                        IDPhotoEditActivity.this.binding.editListVp.setAdapter(IDPhotoEditActivity.this.mPagerBottomAdapter);
                        IDPhotoEditActivity.this.binding.editListVp.setCurrentItem(IDPhotoEditActivity.this.mListgvCurrentItem);
                        EventBus.getDefault().postSticky(EventMessage.SUCESS);
                        IDPhotoEditActivity.this.binding.editLayout.topNext.setEnabled(true);
                        IDPhotoEditActivity.this.binding.editImageLeft.setEnabled(true);
                        IDPhotoEditActivity.this.binding.editImageRight.setEnabled(true);
                    }
                    MyProgressUtil.hideProgress();
                }
            });
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            MyProgressUtil.showProgress(IDPhotoEditActivity.this);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* loaded from: classes.dex */
    public class ViewPagerBottomAdapter extends FragmentPagerAdapter {
        private int currentPageIndex;
        private FragmentManager fragmentManager;

        public ViewPagerBottomAdapter(FragmentManager fragmentManager) {
            super(fragmentManager);
            this.currentPageIndex = 0;
            this.fragmentManager = fragmentManager;
        }

        @Override // androidx.fragment.app.FragmentPagerAdapter
        public Fragment getItem(int i) {
            return (Fragment) IDPhotoEditActivity.this.mFragments.get(i);
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            return IDPhotoEditActivity.this.mFragments.size();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseFragmentActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        Bitmap bitmap = this.mainBitmap;
        if (bitmap != null && !bitmap.isRecycled()) {
            this.mainBitmap.recycle();
        }
        this.mainBitmap = null;
        LoadImageTask loadImageTask = this.mLoadImageTask;
        if (loadImageTask != null) {
            loadImageTask.cancel(true);
        }
        System.gc();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetBtn() {
        this.binding.editTextLv.setCompoundDrawables(null, this.drawable10, null, null);
        this.binding.editTextBian.setCompoundDrawables(null, this.drawable20, null, null);
        this.binding.editTextPan.setCompoundDrawables(null, this.drawable30, null, null);
        int i = this.mListgvCurrentItem;
        if (i == 0) {
            this.binding.editTextLv.setCompoundDrawables(null, this.drawable11, null, null);
        } else if (i == 1) {
            this.binding.editTextBian.setCompoundDrawables(null, this.drawable21, null, null);
        } else {
            if (i != 2) {
                return;
            }
            this.binding.editTextPan.setCompoundDrawables(null, this.drawable31, null, null);
        }
    }

    public ImageViewTouch getCustomVp() {
        return this.mCustomVp;
    }

    public CropImageView getCropPanel() {
        return this.mCropPanel;
    }

    public Bitmap getMainBitmap() {
        return this.mainBitmap;
    }

    public void setMainBitmap(Bitmap bitmap) {
        this.mainBitmap = bitmap;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseFragmentActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseFragmentActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    private void imageSaveDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_print_dialog_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        ((ImageView) inflate.findViewById(R.id.dialog_close)).setVisibility(4);
        textView.setText(getString(R.string.is_save_photos));
        button.setText(getString(R.string.toast5));
        button2.setText(getString(R.string.toast4));
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        if (!isFinishing()) {
            dialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                IDPhotoEditActivity.this.toNextPage();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.IDPhotoEditActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                IDPhotoEditActivity.this.savePicture();
                IDPhotoEditActivity.this.toNextPage();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void toNextPage() {
        if (!StringUtil.isEmpty(this.classPage) && this.classPage.equals("PhotoPreviewActivity")) {
            Intent intent = new Intent(this, (Class<?>) PhotoPreviewActivity.class);
            Bundle bundle = new Bundle();
            bundle.putSerializable("list", (Serializable) this.mImageUrlResult);
            intent.putExtras(bundle);
            setResult(-1, intent);
            finish();
            return;
        }
        Intent intent2 = new Intent(this, (Class<?>) UndeterminedPhotosActivity.class);
        Bundle bundle2 = new Bundle();
        bundle2.putSerializable("list", (Serializable) this.mImageUrlResult);
        intent2.putExtras(bundle2);
        setResult(-1, intent2);
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void savePicture() {
        String filePath = AppFileManager.getFilePath(this);
        List<String> list = this.mImage2SaveList;
        if (list == null || list.size() <= 0) {
            return;
        }
        for (int i = 0; i < this.mImage2SaveList.size(); i++) {
            if (this.mImage2SaveList.get(i) != null) {
                FileUtils.copyFile(this.mImage2SaveList.get(i), filePath);
                String[] split = this.mImage2SaveList.get(i).split("/");
                String str = filePath + split[split.length - 1];
                LocalImageHelper.getInstance().addPicture(AppFileManager.outFolderName, str);
                MediaScannerConnection.scanFile(this, new String[]{str}, null, null);
            }
        }
    }
}
