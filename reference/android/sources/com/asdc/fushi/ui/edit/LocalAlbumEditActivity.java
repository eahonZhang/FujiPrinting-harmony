package com.asdc.fushi.ui.edit;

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
import android.view.WindowManager;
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
import com.asdc.fushi.databinding.LocalAlbumEditLayoutBinding;
import com.asdc.fushi.print.hannto.PSPrinterManager;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.ui.edit.fragment.CropFragment;
import com.asdc.fushi.ui.edit.fragment.FilterFragment;
import com.asdc.fushi.ui.edit.fragment.TypographyFragment;
import com.asdc.fushi.utils.CalcPositionUtil;
import com.asdc.fushi.utils.DateUtil;
import com.asdc.fushi.utils.FileUtils;
import com.asdc.fushi.utils.ImageUtils;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.PhotoUtils;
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
public class LocalAlbumEditActivity extends BaseFragmentActivity implements ViewPager.OnPageChangeListener, View.OnClickListener {
    LocalAlbumEditLayoutBinding binding;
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
    public CropFragment mCropFragment;
    private CropImageView mCropPanel;
    private ImageViewTouch mCustomVp;
    public FilterFragment mFilterFragment;
    private List<Fragment> mFragments;
    private Handler mHandler;
    private List<String> mImage2SaveList;
    public List<LocalFile> mImageUrl;
    public List<LocalFile> mImageUrlResult;
    private LoadImageTask mLoadImageTask;
    private ViewPagerBottomAdapter mPagerBottomAdapter;
    private StickerView mStickerView;
    public TypographyFragment mTypogrphyFrament;
    private Bitmap mainBitmap;
    public int mode = 0;
    private int mListgvCurrentItem = 0;
    protected int mOpTimes = 0;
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
        this.binding = (LocalAlbumEditLayoutBinding) DataBindingUtil.setContentView(this, R.layout.local_album_edit_layout);
        this.mHandler = new Handler();
        List<LocalFile> list = (List) getIntent().getSerializableExtra("list");
        this.mImageUrl = list;
        Log.i("jia_edit", list.toString());
        this.mImageUrlResult = new ArrayList();
        Iterator<LocalFile> it = this.mImageUrl.iterator();
        while (it.hasNext()) {
            this.mImageUrlResult.add((LocalFile) it.next().clone());
        }
        this.mImage2SaveList = new ArrayList();
        for (int i = 0; i < this.mImageUrl.size(); i++) {
            this.mImage2SaveList.add(null);
        }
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
        LoadImageTask loadImageTask2 = new LoadImageTask(this.mImageUrlResult.get(this.location_position).getOriginalData(), this.mImageUrlResult.get(this.location_position).getOrientation());
        this.mLoadImageTask = loadImageTask2;
        loadImageTask2.execute(new String[0]);
    }

    private void initData(String str, int i) {
        LoadImageTask loadImageTask = this.mLoadImageTask;
        if (loadImageTask != null) {
            loadImageTask.cancel(true);
        }
        LoadImageTask loadImageTask2 = new LoadImageTask(str, i);
        this.mLoadImageTask = loadImageTask2;
        loadImageTask2.execute(new String[0]);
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
        this.mCropFragment = CropFragment.newInstance();
        this.mFilterFragment = FilterFragment.newInstance();
        this.mTypogrphyFrament = TypographyFragment.newInstance();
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
        this.binding.editLayout.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LocalAlbumEditActivity.this.mBackClick(view);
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
        this.mPagerBottomAdapter = new ViewPagerBottomAdapter(getSupportFragmentManager());
        this.binding.editListVp.setAdapter(this.mPagerBottomAdapter);
        this.binding.editListVp.setOffscreenPageLimit(2);
        this.binding.editListVp.setOnPageChangeListener(this);
        this.binding.editListVp.setCurrentItem(0);
        this.binding.editTextLv.setCompoundDrawables(null, this.drawable11, null, null);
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
        int id2 = view.getId();
        if (id2 == R.id.edit_cancel_text) {
            if (!this.isBeenSaved) {
                ToastUtil.showToast(this, getString(R.string.photo_edit_please));
                return;
            }
            setIsBeenSaved(false);
            this.isClickFullView = false;
            this.isRotate = false;
            initData();
            return;
        }
        if (id2 == R.id.edit_save_text) {
            if (MyProgressUtil.isShowing()) {
                return;
            }
            if (!this.isBeenSaved) {
                ToastUtil.showToast(this, getString(R.string.photo_edit_please));
                return;
            }
            SubmitMTAKVEvent("normalprint", "name", "编辑");
            MyProgressUtil.showProgress(this);
            this.binding.editLayout.topNext.setEnabled(false);
            this.mHandler.postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity.1
                @Override // java.lang.Runnable
                public void run() {
                    LocalAlbumEditActivity.this.initSavePhoto();
                }
            }, 100L);
            return;
        }
        if (id2 == R.id.top_next) {
            if (this.isBeenSaved) {
                ToastUtil.showToast(this, getString(R.string.photo_save_please));
                return;
            }
            boolean z = false;
            for (int i = 0; i < this.mImage2SaveList.size(); i++) {
                if (this.mImage2SaveList.get(i) != null) {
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
        }
        switch (id2) {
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
                int i2 = this.location_position;
                if (i2 == 0) {
                    this.location_position = this.mImageUrl.size() - 1;
                } else {
                    this.location_position = i2 - 1;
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
            default:
                switch (id2) {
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
                    case R.id.edit_text_moudle /* 2131296483 */:
                        if (this.isBeenSaved) {
                            ToastUtil.showToast(this, getString(R.string.photo_save_please));
                            return;
                        }
                        SubmitMTAKVEvent("normalprint", "name", "编辑拼图");
                        ArrayList arrayList = new ArrayList();
                        arrayList.add(this.mImageUrlResult.get(this.location_position));
                        Intent intent = new Intent(this, (Class<?>) LayoutPuzzlueActivity.class);
                        Bundle bundle = new Bundle();
                        bundle.putSerializable(RtspHeaders.Values.URL, arrayList);
                        bundle.putSerializable("listUrl", (Serializable) this.mImageUrlResult);
                        intent.putExtra("diff", "0");
                        intent.putExtras(bundle);
                        startActivityForResult(intent, 0);
                        return;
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
                    default:
                        return;
                }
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
            initData(this.filePathName, this.mImageUrl.get(this.location_position).getOrientation());
            setIsBeenSaved(false);
            SubmitMTAKVEvent("normalprint", "name", "编辑滤镜");
            if (!this.normalprint_edit_filter.isEmpty()) {
                SubmitMTAKVEvent("normalprint_edit_filter", "name", this.normalprint_edit_filter);
            }
        } else if (getMode() == 3) {
            this.filePathName = AppFileManager.getInstance().getPrintFilePath(this) + this.currentFileName + "enhancement.jpg";
            FileUtils.storeInSD(this.mainBitmap, AppFileManager.getInstance().getPrintFilePath(this), this.currentFileName + "enhancement.jpg");
            this.mImageUrlResult.get(this.location_position).setOriginalData(this.filePathName);
            this.mImageUrlResult.get(this.location_position).setWidth(this.mainBitmap.getWidth());
            this.mImageUrlResult.get(this.location_position).setHeight(this.mainBitmap.getHeight());
            this.mImageUrlResult.get(this.location_position).setDate(this.mImageUrl.get(this.location_position).getDate());
            ToastUtil.showToast(this, getResources().getString(R.string.edit_save));
            initData(this.filePathName, this.mImageUrl.get(this.location_position).getOrientation());
            setIsBeenSaved(false);
            SubmitMTAKVEvent("normalprint", "name", "编辑饱和度");
            if (!this.normalprint_saturation.isEmpty()) {
                if (this.normalprint_saturation.contains("饱和度")) {
                    SubmitMTAKVEvent("normalprint_saturation", "name", "饱和度");
                }
                if (this.normalprint_saturation.contains("亮度")) {
                    SubmitMTAKVEvent("normalprint_saturation", "name", "亮度");
                }
                if (this.normalprint_saturation.contains("对比度")) {
                    SubmitMTAKVEvent("normalprint_saturation", "name", "对比度");
                }
            }
        } else if (getMode() == 1) {
            if (this.isRotate) {
                this.isRotate = false;
            } else if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                if (this.mCropFragment.mPosition == 0) {
                    this.normalprint_edit_cuting = "1:1";
                    Bitmap applyCropImage = this.mCropFragment.applyCropImage();
                    this.mainBitmap = applyCropImage;
                    this.mainBitmap = CalcPositionUtil.convertScalcLForHalf(applyCropImage);
                    SubmitMTAKVEvent("normalprint", "name", "编辑剪切");
                    SubmitMTAKVEvent("normalprint_edit_cuting", "name", this.normalprint_edit_cuting);
                }
            } else {
                if (this.mCropFragment.mPosition == 0) {
                    this.isClickFullView = false;
                    SubmitMTAKVEvent("normalprint", "name", "编辑全景");
                } else if (this.mCropFragment.mPosition == 1) {
                    this.normalprint_edit_cuting = "1:1";
                    this.mainBitmap = this.mCropFragment.applyCropImage();
                    if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                        this.mainBitmap = CalcPositionUtil.convertScalcLForHalf(this.mainBitmap);
                    } else {
                        Bitmap zoomBitmap = ImageUtils.zoomBitmap(this.mainBitmap, 1196, 1196);
                        this.mainBitmap = zoomBitmap;
                        this.mainBitmap = CalcPositionUtil.convertScalcL2(zoomBitmap, 1212, 1818, 2);
                    }
                    SubmitMTAKVEvent("normalprint", "name", "编辑剪切");
                    SubmitMTAKVEvent("normalprint_edit_cuting", "name", this.normalprint_edit_cuting);
                } else if (this.mCropFragment.mPosition == 2) {
                    this.normalprint_edit_cuting = "2:3";
                    this.mainBitmap = this.mCropFragment.applyCropImage();
                    if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                        this.mainBitmap = CalcPositionUtil.convertScalcLForHalf(this.mainBitmap);
                    } else {
                        this.mainBitmap = ImageUtils.zoomBitmap(this.mainBitmap, 1212, 1818);
                    }
                    SubmitMTAKVEvent("normalprint", "name", "编辑剪切");
                    SubmitMTAKVEvent("normalprint_edit_cuting", "name", this.normalprint_edit_cuting);
                } else if (this.mCropFragment.mPosition == 3) {
                    this.normalprint_edit_cuting = "3:4";
                    this.mainBitmap = this.mCropFragment.applyCropImage();
                    if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                        this.mainBitmap = CalcPositionUtil.convertScalcLForHalf(this.mainBitmap);
                    } else {
                        Bitmap zoomBitmap2 = ImageUtils.zoomBitmap(this.mainBitmap, 1196, 1595);
                        this.mainBitmap = zoomBitmap2;
                        this.mainBitmap = CalcPositionUtil.convertScalcL2(zoomBitmap2, 1212, 1818, 2);
                    }
                    SubmitMTAKVEvent("normalprint", "name", "编辑剪切");
                    SubmitMTAKVEvent("normalprint_edit_cuting", "name", this.normalprint_edit_cuting);
                } else if (this.mCropFragment.mPosition == 4) {
                    this.normalprint_edit_cuting = "9:16";
                    this.mainBitmap = this.mCropFragment.applyCropImage();
                    if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                        this.mainBitmap = CalcPositionUtil.convertScalcLForHalf(this.mainBitmap);
                    } else {
                        Bitmap zoomBitmap3 = ImageUtils.zoomBitmap(this.mainBitmap, 1022, 1818);
                        this.mainBitmap = zoomBitmap3;
                        this.mainBitmap = CalcPositionUtil.convertScalcL2(zoomBitmap3, 1212, 1818, 0);
                    }
                    SubmitMTAKVEvent("normalprint", "name", "编辑剪切");
                    SubmitMTAKVEvent("normalprint_edit_cuting", "name", this.normalprint_edit_cuting);
                } else {
                    this.mainBitmap = this.mCropFragment.applyCropImage();
                    if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                        this.mainBitmap = CalcPositionUtil.convertScalcLForHalf(this.mainBitmap);
                    } else {
                        this.mainBitmap = CalcPositionUtil.convertScalcL(this.mainBitmap);
                    }
                }
                this.mImageUrlResult.get(this.location_position).setAction(1);
            }
            FileUtils.storeInSD(this.mainBitmap, AppFileManager.getInstance().getPrintFilePath(this), this.currentFileName + "crop.jpg");
            this.filePathName = AppFileManager.getInstance().getPrintFilePath(this) + this.currentFileName + "crop.jpg";
            this.mImageUrlResult.get(this.location_position).setOriginalData(this.filePathName);
            this.mImageUrlResult.get(this.location_position).setWidth(this.mainBitmap.getWidth());
            this.mImageUrlResult.get(this.location_position).setHeight(this.mainBitmap.getHeight());
            this.mImageUrlResult.get(this.location_position).setDate(this.mImageUrl.get(this.location_position).getDate());
            this.mImageUrlResult.get(this.location_position).setOrientation(0);
            this.mImageUrlResult.get(this.location_position).setAction(this.mImageUrl.get(this.location_position).getAction());
            ToastUtil.showToast(this, getResources().getString(R.string.edit_save));
            initData(this.filePathName, this.mImageUrl.get(this.location_position).getOrientation());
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
        initData(stringExtra, this.mImageUrlResult.get(this.location_position).getOrientation());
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                LocalAlbumEditActivity.this.finish();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                LocalAlbumEditActivity.this.mCustomVp.setImageBitmap(LocalAlbumEditActivity.this.mainBitmap);
                LocalAlbumEditActivity.this.mCustomVp.setDisplayType(ImageViewTouchBase.DisplayType.FIT_TO_SCREEN);
                LocalAlbumEditActivity.this.mListgvCurrentItem = 0;
                LocalAlbumEditActivity.this.resetBtn();
                LocalAlbumEditActivity.this.binding.editListVp.setCurrentItem(0);
            }
        });
        if (create == null || create.getWindow() == null) {
            return;
        }
        WindowManager.LayoutParams attributes = create.getWindow().getAttributes();
        attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
        attributes.height = -2;
        create.getWindow().setAttributes(attributes);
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                LocalAlbumEditActivity.this.binding.editImageLeft.setVisibility(0);
                if (LocalAlbumEditActivity.this.location_position == LocalAlbumEditActivity.this.mImageUrl.size() - 1) {
                    LocalAlbumEditActivity.this.location_position = 0;
                } else {
                    LocalAlbumEditActivity.this.location_position++;
                }
                LocalAlbumEditActivity.this.setIsBeenSaved(false);
                LocalAlbumEditActivity.this.initData();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity.5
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                if (LocalAlbumEditActivity.this.location_position == 0) {
                    LocalAlbumEditActivity.this.location_position = r2.mImageUrl.size() - 1;
                } else {
                    LocalAlbumEditActivity localAlbumEditActivity = LocalAlbumEditActivity.this;
                    localAlbumEditActivity.location_position--;
                }
                LocalAlbumEditActivity.this.setIsBeenSaved(false);
                LocalAlbumEditActivity.this.initData();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity.7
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

    public void resetBitmapWithWhiteEdge() {
        if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
            this.mainBitmap = CalcPositionUtil.convertScalcLForHalf(this.mainBitmap);
        } else if (this.mainBitmap.getWidth() == this.mainBitmap.getHeight()) {
            Bitmap zoomBitmap = ImageUtils.zoomBitmap(this.mainBitmap, 1196, 1196);
            this.mainBitmap = zoomBitmap;
            this.mainBitmap = CalcPositionUtil.convertScalcL2(zoomBitmap, 1212, 1818, 2);
        } else {
            this.mainBitmap = CalcPositionUtil.convertScalcL3(this.mainBitmap);
        }
        this.mCustomVp.setImageBitmap(this.mainBitmap);
        this.mCustomVp.setDisplayType(ImageViewTouchBase.DisplayType.FIT_TO_SCREEN);
        this.isClickFullView = true;
        this.binding.editListVp.setAdapter(this.mPagerBottomAdapter);
        this.binding.editListVp.setCurrentItem(this.mListgvCurrentItem);
        EventBus.getDefault().postSticky(EventMessage.SUCESS);
        this.binding.editLayout.topNext.setEnabled(true);
        this.binding.editImageLeft.setEnabled(true);
        this.binding.editImageRight.setEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public final class LoadImageTask extends AsyncTask<String, Void, Bitmap> {
        private int orientation;
        private String srcFile;

        public LoadImageTask(String str, int i) {
            this.srcFile = str;
            this.orientation = i;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Bitmap doInBackground(String... strArr) {
            Bitmap bitmap;
            try {
                StringBuilder sb = new StringBuilder();
                sb.append(AppFileManager.getInstance().getPrintFilePath(LocalAlbumEditActivity.this));
                String str = this.srcFile;
                sb.append(str.substring(str.lastIndexOf("/") + 1));
                String sb2 = sb.toString();
                if (!this.srcFile.equals(sb2)) {
                    NativeUtil.compressBitmap(this.srcFile, sb2);
                }
                bitmap = NativeUtil.getBitmapFromFile(sb2);
            } catch (Exception unused) {
                LocalAlbumEditActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity.LoadImageTask.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Toast.makeText(LocalAlbumEditActivity.this, R.string.toast31, 0).show();
                        MyProgressUtil.hideProgress();
                        LocalAlbumEditActivity.this.finish();
                    }
                });
                bitmap = null;
            }
            if (bitmap != null) {
                Log.d("doInBackground---BITMAP", "height : " + bitmap.getHeight() + ", width : " + bitmap.getWidth());
            }
            return bitmap;
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Bitmap bitmap) {
            if (LocalAlbumEditActivity.this.mainBitmap != null) {
                LocalAlbumEditActivity.this.mainBitmap = null;
            }
            LocalAlbumEditActivity.this.mainBitmap = bitmap;
            LocalAlbumEditActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity.LoadImageTask.2
                @Override // java.lang.Runnable
                public void run() {
                    if (LocalAlbumEditActivity.this.mainBitmap != null) {
                        Log.d("onPostExecute---BITMAP", "height : " + LocalAlbumEditActivity.this.mainBitmap.getHeight() + ", width : " + LocalAlbumEditActivity.this.mainBitmap.getWidth());
                        LocalAlbumEditActivity.this.mCustomVp.setLayerType(1, null);
                        LocalAlbumEditActivity.this.mCustomVp.setImageBitmap(LocalAlbumEditActivity.this.mainBitmap);
                        LocalAlbumEditActivity.this.mCustomVp.setDisplayType(ImageViewTouchBase.DisplayType.FIT_TO_SCREEN);
                        LocalAlbumEditActivity.this.binding.editListVp.setAdapter(LocalAlbumEditActivity.this.mPagerBottomAdapter);
                        LocalAlbumEditActivity.this.binding.editListVp.setCurrentItem(LocalAlbumEditActivity.this.mListgvCurrentItem);
                        EventBus.getDefault().postSticky(EventMessage.SUCESS);
                        LocalAlbumEditActivity.this.binding.editLayout.topNext.setEnabled(true);
                        LocalAlbumEditActivity.this.binding.editImageLeft.setEnabled(true);
                        LocalAlbumEditActivity.this.binding.editImageRight.setEnabled(true);
                    }
                    MyProgressUtil.hideProgress();
                }
            });
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            MyProgressUtil.showProgress(LocalAlbumEditActivity.this);
        }
    }

    public void increaseOpTimes() {
        this.mOpTimes++;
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
            return (Fragment) LocalAlbumEditActivity.this.mFragments.get(i);
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            return LocalAlbumEditActivity.this.mFragments.size();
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
        Log.i("LocalAlbumEditActivity", "onDestory");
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

    public ImageViewTouch getCustomVp() {
        return this.mCustomVp;
    }

    public StickerView getStickerView() {
        return this.mStickerView;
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                LocalAlbumEditActivity.this.toNextPage();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.edit.LocalAlbumEditActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                LocalAlbumEditActivity.this.savePicture();
                LocalAlbumEditActivity.this.toNextPage();
            }
        });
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

    /* JADX INFO: Access modifiers changed from: private */
    public void toNextPage() {
        Intent intent = new Intent();
        Bundle bundle = new Bundle();
        bundle.putSerializable("list", (Serializable) this.mImageUrlResult);
        intent.putExtras(bundle);
        setResult(-1, intent);
        finish();
    }
}
