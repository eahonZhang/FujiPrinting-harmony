package com.asdc.fushi.ui.template;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.MediaScannerConnection;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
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
import com.asdc.fushi.databinding.LocalTemplateEditsLayoutBinding;
import com.asdc.fushi.operate.OperateUtils;
import com.asdc.fushi.operate.OperateView;
import com.asdc.fushi.operate.TextObject;
import com.asdc.fushi.operate.colorpicker.ColorPickerDialog;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.ui.template.fragment.AddTextFragment;
import com.asdc.fushi.ui.template.fragment.FilterTempFragment;
import com.asdc.fushi.ui.template.fragment.TypographyTempFragment;
import com.asdc.fushi.utils.BitmapBmpUtil;
import com.asdc.fushi.utils.DateUtil;
import com.asdc.fushi.utils.FileUtils;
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
import org.apache.commons.net.ftp.FTPReply;

/* loaded from: classes.dex */
public class TemplateAlbumEditActivity extends BaseFragmentActivity implements ViewPager.OnPageChangeListener, View.OnClickListener, AddTextFragment.AddTextListener, AddTextFragment.UpdateTextListener, AddTextFragment.FontTextListener, ColorPickerDialog.OnColorChangedListener {
    LocalTemplateEditsLayoutBinding binding;
    private String currentFileName;
    private Drawable drawable20;
    private Drawable drawable21;
    private Drawable drawable30;
    private Drawable drawable31;
    private Drawable drawable40;
    private Drawable drawable41;
    private String filePathName;
    public AddTextFragment mAddTextFragment;
    private String mClass;
    private CropImageView mCropPanel;
    private ImageViewTouch mCustomVp;
    public FilterTempFragment mFilterFragment;
    private List<Fragment> mFragments;
    private Handler mHandler;
    private List<String> mImage2SaveList;
    public List<LocalFile> mImageUrl;
    public List<LocalFile> mImageUrlResult;
    private LoadImageTask mLoadImageTask;
    private ViewPagerBottomAdapter mPagerBottomAdapter;
    private StickerView mStickerView;
    public TypographyTempFragment mTypogrphyFrament;
    private Bitmap mainBitmap;
    OperateUtils operateUtils;
    private OperateView operateView;
    private TextObject textObj1;
    public int mode = 0;
    private int mListgvCurrentItem = 0;
    protected int location_position = 0;
    public boolean isBeenSaved = false;
    private boolean isEdited = false;
    private boolean isEditedText = false;
    public boolean isRotate = false;
    public boolean isClickFullView = false;
    public String normalprint_edit_filter = "";
    public String normalprint_saturation = "";

    @Override // com.asdc.fushi.operate.colorpicker.ColorPickerDialog.OnColorChangedListener
    public void onColorChanged(int i) {
    }

    @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
    public void onPageScrollStateChanged(int i) {
    }

    @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
    public void onPageScrolled(int i, float f, int i2) {
    }

    @Override // com.asdc.fushi.ui.template.fragment.AddTextFragment.FontTextListener
    public void showFonts() {
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseFragmentActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (LocalTemplateEditsLayoutBinding) DataBindingUtil.setContentView(this, R.layout.local_template_edits_layout);
        this.operateUtils = new OperateUtils(this);
        this.mHandler = new Handler();
        this.mImageUrl = (List) getIntent().getSerializableExtra("list");
        this.mClass = getIntent().getStringExtra("classType");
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
        this.mFilterFragment = FilterTempFragment.newInstance();
        this.mTypogrphyFrament = TypographyTempFragment.newInstance();
        AddTextFragment newInstance = AddTextFragment.newInstance();
        this.mAddTextFragment = newInstance;
        newInstance.setAddTextListener(this);
        this.mAddTextFragment.setUpdateTextListener(this);
        this.mAddTextFragment.setFontTextListener(this);
        this.mFragments.add(this.mTypogrphyFrament);
        this.mFragments.add(this.mFilterFragment);
        this.mFragments.add(this.mAddTextFragment);
        ImageViewTouch imageViewTouch = (ImageViewTouch) findViewById(R.id.edit_Custom_vp);
        this.mCustomVp = imageViewTouch;
        imageViewTouch.setCanZoom(false);
        this.mStickerView = (StickerView) findViewById(R.id.sticker_panel);
        this.mCropPanel = (CropImageView) findViewById(R.id.crop_panel);
        this.binding.editLayout.topNext.setVisibility(0);
        this.binding.editLayout.topTitle.setText(R.string.photo_edit);
        this.binding.editLayout.topNext.setText(R.string.complete);
        this.binding.editLayout.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                TemplateAlbumEditActivity.this.mBackClick(view);
            }
        });
        Drawable drawable = getResources().getDrawable(R.mipmap.edit_unselete_filter);
        this.drawable20 = drawable;
        drawable.setBounds(0, 0, drawable.getMinimumWidth(), this.drawable20.getMinimumHeight());
        Drawable drawable2 = getResources().getDrawable(R.mipmap.edit_selete_filter);
        this.drawable21 = drawable2;
        drawable2.setBounds(0, 0, drawable2.getMinimumWidth(), this.drawable21.getMinimumHeight());
        Drawable drawable3 = getResources().getDrawable(R.mipmap.edit_unselect_light);
        this.drawable30 = drawable3;
        drawable3.setBounds(0, 0, drawable3.getMinimumWidth(), this.drawable30.getMinimumHeight());
        Drawable drawable4 = getResources().getDrawable(R.mipmap.edit_select_light);
        this.drawable31 = drawable4;
        drawable4.setBounds(0, 0, drawable4.getMinimumWidth(), this.drawable31.getMinimumHeight());
        Drawable drawable5 = getResources().getDrawable(R.mipmap.add_text_unselect_light);
        this.drawable40 = drawable5;
        drawable5.setBounds(0, 0, drawable5.getMinimumWidth(), this.drawable40.getMinimumHeight());
        Drawable drawable6 = getResources().getDrawable(R.mipmap.add_text_select_light);
        this.drawable41 = drawable6;
        drawable6.setBounds(0, 0, drawable6.getMinimumWidth(), this.drawable41.getMinimumHeight());
        this.mPagerBottomAdapter = new ViewPagerBottomAdapter(getSupportFragmentManager());
        this.binding.editListVp.setAdapter(this.mPagerBottomAdapter);
        this.binding.editListVp.setOffscreenPageLimit(2);
        this.binding.editListVp.setOnPageChangeListener(this);
        this.binding.editListVp.setCurrentItem(0);
        this.binding.editTextPan.setCompoundDrawables(null, this.drawable31, null, null);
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
        if (MyProgressUtil.isShowing()) {
            return;
        }
        switch (view.getId()) {
            case R.id.edit_cancel_text /* 2131296467 */:
                if (!this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_edit_please));
                    return;
                }
                this.isClickFullView = false;
                this.isRotate = false;
                if (this.operateView != null) {
                    this.mAddTextFragment.clearEditText();
                    this.operateView.clean();
                    this.operateView.destroyDrawingCache();
                }
                setIsBeenSaved(false);
                initData();
                return;
            case R.id.edit_image_left /* 2131296471 */:
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                }
                if (this.operateView != null) {
                    this.mAddTextFragment.clearEditText();
                    this.operateView.clean();
                    this.operateView.destroyDrawingCache();
                    this.operateView = null;
                    this.binding.mainLayout.removeAllViews();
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
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                }
                if (this.operateView != null) {
                    this.mAddTextFragment.clearEditText();
                    this.operateView.clean();
                    this.operateView.destroyDrawingCache();
                    this.operateView = null;
                    this.binding.mainLayout.removeAllViews();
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
                if (!this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_edit_please));
                    return;
                }
                OperateView operateView = this.operateView;
                if (operateView != null) {
                    if (operateView.getSelected() != null) {
                        ((TextObject) this.operateView.getSelected()).setSelected(false);
                    }
                    this.mAddTextFragment.clearEditText();
                }
                SubmitMTAKVEvent("templateprint", "name", "编辑");
                MyProgressUtil.showProgress(this);
                this.binding.editLayout.topNext.setEnabled(false);
                this.mHandler.postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.1
                    @Override // java.lang.Runnable
                    public void run() {
                        TemplateAlbumEditActivity.this.initSavePhoto();
                    }
                }, 100L);
                return;
            case R.id.edit_text_bian /* 2131296481 */:
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                }
                this.mListgvCurrentItem = 1;
                resetBtn();
                this.binding.editTextBian.setCompoundDrawables(null, this.drawable21, null, null);
                this.binding.editListVp.setCurrentItem(1);
                return;
            case R.id.edit_text_moudle /* 2131296483 */:
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                }
                this.mListgvCurrentItem = 2;
                resetBtn();
                this.binding.editTextMoudle.setCompoundDrawables(null, this.drawable41, null, null);
                this.binding.editListVp.setCurrentItem(2);
                fillContent();
                return;
            case R.id.edit_text_pan /* 2131296484 */:
                if (this.isBeenSaved) {
                    ToastUtil.showToast(this, getString(R.string.photo_save_please));
                    return;
                }
                this.mListgvCurrentItem = 0;
                resetBtn();
                this.binding.editTextPan.setCompoundDrawables(null, this.drawable31, null, null);
                this.binding.editListVp.setCurrentItem(0);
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

    /* JADX INFO: Access modifiers changed from: private */
    public void fillContent() {
        this.binding.mainLayout.setVisibility(0);
        this.binding.mainLayout.removeAllViews();
        this.binding.mainLayout.post(new Runnable() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.2
            @Override // java.lang.Runnable
            public void run() {
                Bitmap bitmapByView;
                if (!TemplateAlbumEditActivity.this.isEditedText || TemplateAlbumEditActivity.this.operateView == null) {
                    bitmapByView = BitmapBmpUtil.getBitmapByView(TemplateAlbumEditActivity.this.mCustomVp);
                } else {
                    bitmapByView = BitmapBmpUtil.getBitmapByView(TemplateAlbumEditActivity.this.operateView);
                    TemplateAlbumEditActivity.this.destoryView();
                }
                TemplateAlbumEditActivity.this.operateView = new OperateView(TemplateAlbumEditActivity.this, bitmapByView);
                TemplateAlbumEditActivity.this.operateView.setLayoutParams(new LinearLayout.LayoutParams(bitmapByView.getWidth(), bitmapByView.getHeight()));
                TemplateAlbumEditActivity.this.binding.mainLayout.addView(TemplateAlbumEditActivity.this.operateView);
                TemplateAlbumEditActivity.this.operateView.setMultiAdd(true);
                TemplateAlbumEditActivity.this.operateView.setOnListener(new OperateView.MyListener() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.2.1
                    @Override // com.asdc.fushi.operate.OperateView.MyListener
                    public void onClick(TextObject textObject) {
                        if (textObject == null) {
                            TemplateAlbumEditActivity.this.mAddTextFragment.clearEditText();
                        } else if (textObject.isSelected()) {
                            TemplateAlbumEditActivity.this.mAddTextFragment.setTextObject(textObject);
                        }
                    }

                    @Override // com.asdc.fushi.operate.OperateView.MyListener
                    public void onCreateNew(TextObject textObject) {
                        if (TemplateAlbumEditActivity.this.mAddTextFragment.mTextAlign == 0) {
                            TemplateAlbumEditActivity.this.textObj1 = TemplateAlbumEditActivity.this.operateUtils.getTextObject(textObject.getSrcBm(), textObject.getText(), TemplateAlbumEditActivity.this.operateView, 0, textObject.getX(), textObject.getY() + textObject.getHeight(), TemplateAlbumEditActivity.this.mAddTextFragment.mTextAlign);
                        } else {
                            TemplateAlbumEditActivity.this.textObj1 = TemplateAlbumEditActivity.this.operateUtils.getTextObject(textObject.getSrcBm(), textObject.getText(), TemplateAlbumEditActivity.this.operateView, 0, textObject.getX() + textObject.getWidth(), textObject.getY(), TemplateAlbumEditActivity.this.mAddTextFragment.mTextAlign);
                        }
                        if (TemplateAlbumEditActivity.this.textObj1 != null) {
                            TemplateAlbumEditActivity.this.setMode(3);
                            TemplateAlbumEditActivity.this.textObj1.setScale(textObject.getScale());
                            TemplateAlbumEditActivity.this.textObj1.setRotation(textObject.getRotation());
                            TemplateAlbumEditActivity.this.textObj1.setColor(textObject.getColor());
                            TemplateAlbumEditActivity.this.textObj1.setTypeface(textObject.getTypeface());
                            TemplateAlbumEditActivity.this.textObj1.setTextAlign(textObject.getTextAlign());
                            TemplateAlbumEditActivity.this.textObj1.setText(textObject.getText());
                            TemplateAlbumEditActivity.this.textObj1.setTextSize(textObject.getTextSize());
                            TemplateAlbumEditActivity.this.textObj1.setSelected(true);
                            TemplateAlbumEditActivity.this.textObj1.commit();
                            TemplateAlbumEditActivity.this.operateView.addItem(TemplateAlbumEditActivity.this.textObj1);
                            TemplateAlbumEditActivity.this.setIsBeenSaved(true);
                        }
                    }
                });
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void destoryView() {
        OperateView operateView = this.operateView;
        if (operateView != null) {
            operateView.destroyDrawingCache();
            this.binding.mainLayout.removeView(this.operateView);
            this.binding.mainLayout.destroyDrawingCache();
            this.operateView = null;
            this.isEditedText = false;
        }
    }

    @Override // com.asdc.fushi.ui.template.fragment.AddTextFragment.AddTextListener
    public void addText(String str) {
        TextObject textObject = this.operateUtils.getTextObject(str, this.operateView, 5, FTPReply.FILE_STATUS_OK, 100, this.mAddTextFragment.mTextAlign);
        this.textObj1 = textObject;
        if (textObject != null) {
            setMode(3);
            this.textObj1.setColor(this.mAddTextFragment.mColor);
            this.textObj1.setTypeface(this.mAddTextFragment.mTypeface);
            this.textObj1.setTextAlign(this.mAddTextFragment.mTextAlign);
            this.textObj1.setText(str);
            this.textObj1.setSelected(true);
            this.textObj1.commit();
            this.operateView.addItem(this.textObj1);
            setIsBeenSaved(true);
        }
    }

    @Override // com.asdc.fushi.ui.template.fragment.AddTextFragment.UpdateTextListener
    public boolean isExistOperateView() {
        OperateView operateView = this.operateView;
        return (operateView == null || operateView.getSelected() == null) ? false : true;
    }

    @Override // com.asdc.fushi.ui.template.fragment.AddTextFragment.UpdateTextListener
    public void updateText(String str) {
        OperateView operateView = this.operateView;
        if (operateView != null) {
            TextObject textObject = (TextObject) operateView.getSelected();
            this.textObj1 = textObject;
            if (textObject == null) {
                TextObject textObject2 = this.operateUtils.getTextObject(str, this.operateView, 5, FTPReply.FILE_STATUS_OK, 100, this.mAddTextFragment.mTextAlign);
                this.textObj1 = textObject2;
                if (textObject2 != null) {
                    setMode(3);
                    this.textObj1.setColor(this.mAddTextFragment.mColor);
                    this.textObj1.setTypeface(this.mAddTextFragment.mTypeface);
                    this.textObj1.setTextAlign(this.mAddTextFragment.mTextAlign);
                    this.textObj1.setText(str);
                    this.textObj1.setSelected(true);
                    this.textObj1.commit();
                    this.operateView.addItem(this.textObj1);
                }
            }
            if (this.textObj1 != null) {
                setMode(3);
                this.textObj1.setColor(this.mAddTextFragment.mColor);
                this.textObj1.setTypeface(this.mAddTextFragment.mTypeface);
                this.textObj1.setTextAlign(this.mAddTextFragment.mTextAlign);
                this.textObj1.setText(str);
                this.textObj1.commit();
                this.operateView.invalidate();
                setIsBeenSaved(true);
            }
        }
    }

    @Override // com.asdc.fushi.ui.template.fragment.AddTextFragment.UpdateTextListener
    public void updateTextAndRerotation(String str) {
        OperateView operateView = this.operateView;
        if (operateView != null) {
            TextObject textObject = (TextObject) operateView.getSelected();
            this.textObj1 = textObject;
            float scale = textObject.getScale();
            float rotation = this.textObj1.getRotation();
            int textSize = this.textObj1.getTextSize();
            int x = this.textObj1.getX();
            int y = this.textObj1.getY();
            this.operateView.removeItem(this.textObj1);
            this.textObj1 = null;
            TextObject textObject2 = this.operateUtils.getTextObject(str, this.operateView, 0, x, y, this.mAddTextFragment.mTextAlign);
            this.textObj1 = textObject2;
            if (textObject2 != null) {
                setMode(3);
                this.textObj1.setColor(this.mAddTextFragment.mColor);
                this.textObj1.setTypeface(this.mAddTextFragment.mTypeface);
                this.textObj1.setTextAlign(this.mAddTextFragment.mTextAlign);
                this.textObj1.setText(str);
                this.textObj1.setScale(scale);
                this.textObj1.setRotation(rotation);
                this.textObj1.setTextSize(textSize);
                this.textObj1.setSelected(true);
                this.textObj1.commit();
                this.operateView.addItem(this.textObj1);
            }
            if (this.textObj1 != null) {
                setMode(3);
                this.textObj1.setColor(this.mAddTextFragment.mColor);
                this.textObj1.setTypeface(this.mAddTextFragment.mTypeface);
                this.textObj1.setTextAlign(this.mAddTextFragment.mTextAlign);
                this.textObj1.setText(str);
                this.textObj1.setScale(scale);
                this.textObj1.setRotation(rotation);
                this.textObj1.setTextSize(textSize);
                this.textObj1.commit();
                this.operateView.invalidate();
                setIsBeenSaved(true);
            }
        }
    }

    public void showToastSavePleast() {
        ToastUtil.showToast(this, getString(R.string.photo_save_please));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initSavePhoto() {
        if (getMode() == 1) {
            this.filePathName = AppFileManager.getInstance().getPrintFilePath(this) + this.currentFileName + "filter.jpg";
            FileUtils.storeInSD(this.mainBitmap, AppFileManager.getInstance().getPrintFilePath(this), this.currentFileName + "filter.jpg");
            this.mImageUrlResult.get(this.location_position).setOriginalData(this.filePathName);
            this.mImageUrlResult.get(this.location_position).setWidth(this.mainBitmap.getWidth());
            this.mImageUrlResult.get(this.location_position).setHeight(this.mainBitmap.getHeight());
            this.mImageUrlResult.get(this.location_position).setDate(this.mImageUrl.get(this.location_position).getDate());
            ToastUtil.showToast(this, getResources().getString(R.string.edit_save));
            initData(this.filePathName);
            setIsBeenSaved(false);
            SubmitMTAKVEvent("templateprint", "name", "编辑滤镜");
            if (!this.normalprint_edit_filter.isEmpty()) {
                SubmitMTAKVEvent("templateprint_edit_filter", "name", this.normalprint_edit_filter);
            }
            this.mImage2SaveList.set(this.location_position, this.filePathName);
            MyProgressUtil.hideProgress();
            this.isEdited = true;
            return;
        }
        if (getMode() == 2) {
            this.filePathName = AppFileManager.getInstance().getPrintFilePath(this) + this.currentFileName + "enhancement.jpg";
            FileUtils.storeInSD(this.mainBitmap, AppFileManager.getInstance().getPrintFilePath(this), this.currentFileName + "enhancement.jpg");
            this.mImageUrlResult.get(this.location_position).setOriginalData(this.filePathName);
            this.mImageUrlResult.get(this.location_position).setWidth(this.mainBitmap.getWidth());
            this.mImageUrlResult.get(this.location_position).setHeight(this.mainBitmap.getHeight());
            this.mImageUrlResult.get(this.location_position).setDate(this.mImageUrl.get(this.location_position).getDate());
            ToastUtil.showToast(this, getResources().getString(R.string.edit_save));
            initData(this.filePathName);
            setIsBeenSaved(false);
            SubmitMTAKVEvent("templateprint", "name", "编辑饱和度");
            if (!this.normalprint_saturation.isEmpty()) {
                if (this.normalprint_saturation.contains("饱和度")) {
                    SubmitMTAKVEvent("templateprint_saturation", "name", "饱和度");
                }
                if (this.normalprint_saturation.contains("亮度")) {
                    SubmitMTAKVEvent("templateprint_saturation", "name", "亮度");
                }
                if (this.normalprint_saturation.contains("对比度")) {
                    SubmitMTAKVEvent("templateprint_saturation", "name", "对比度");
                }
            }
            this.mImage2SaveList.set(this.location_position, this.filePathName);
            MyProgressUtil.hideProgress();
            this.isEdited = true;
            return;
        }
        if (getMode() == 3) {
            OperateView operateView = this.operateView;
            if (operateView != null) {
                operateView.save();
                float width = this.mainBitmap.getWidth() / this.mCustomVp.getBitmapRect().width();
                Bitmap bitmapByArea = BitmapBmpUtil.getBitmapByArea(BitmapBmpUtil.getBitmapByView(this.operateView), this.mCustomVp.getBitmapRect());
                this.mainBitmap = bitmapByArea;
                this.mainBitmap = BitmapBmpUtil.zoomBitmapByScale(bitmapByArea, width);
                this.filePathName = AppFileManager.getInstance().getPrintFilePath(this) + this.currentFileName + "enhancement.jpg";
                FileUtils.storeInSD(this.mainBitmap, AppFileManager.getInstance().getPrintFilePath(this), this.currentFileName + "enhancement.jpg");
                this.mImageUrlResult.get(this.location_position).setOriginalData(this.filePathName);
                this.mImageUrlResult.get(this.location_position).setWidth(this.mainBitmap.getWidth());
                this.mImageUrlResult.get(this.location_position).setHeight(this.mainBitmap.getHeight());
                this.mImageUrlResult.get(this.location_position).setDate(this.mImageUrl.get(this.location_position).getDate());
                ToastUtil.showToast(this, getResources().getString(R.string.edit_save));
                initData(this.filePathName);
                setIsBeenSaved(false);
                SubmitMTAKVEvent("templateprint", "name", "编辑添加文本");
                this.mImage2SaveList.set(this.location_position, this.filePathName);
                MyProgressUtil.hideProgress();
                this.isEdited = true;
                return;
            }
            ToastUtil.showToast(this, getResources().getString(R.string.photo_edit_please));
        }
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                TemplateAlbumEditActivity.this.finish();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                TemplateAlbumEditActivity.this.mCustomVp.setImageBitmap(TemplateAlbumEditActivity.this.mainBitmap);
                TemplateAlbumEditActivity.this.mCustomVp.setDisplayType(ImageViewTouchBase.DisplayType.FIT_TO_SCREEN);
                TemplateAlbumEditActivity.this.mListgvCurrentItem = 0;
                TemplateAlbumEditActivity.this.resetBtn();
                TemplateAlbumEditActivity.this.binding.editListVp.setCurrentItem(0);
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                TemplateAlbumEditActivity.this.binding.editImageLeft.setVisibility(0);
                if (TemplateAlbumEditActivity.this.location_position == TemplateAlbumEditActivity.this.mImageUrl.size() - 1) {
                    TemplateAlbumEditActivity.this.location_position = 0;
                } else {
                    TemplateAlbumEditActivity.this.location_position++;
                }
                TemplateAlbumEditActivity.this.setIsBeenSaved(false);
                TemplateAlbumEditActivity.this.initData();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.6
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.7
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
                if (TemplateAlbumEditActivity.this.location_position == 0) {
                    TemplateAlbumEditActivity.this.location_position = r2.mImageUrl.size() - 1;
                } else {
                    TemplateAlbumEditActivity templateAlbumEditActivity = TemplateAlbumEditActivity.this;
                    templateAlbumEditActivity.location_position--;
                }
                TemplateAlbumEditActivity.this.setIsBeenSaved(false);
                TemplateAlbumEditActivity.this.initData();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.8
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                create.dismiss();
            }
        });
    }

    @Override // androidx.viewpager.widget.ViewPager.OnPageChangeListener
    public void onPageSelected(int i) {
        if (i == 0) {
            this.binding.editImageRevoleTest.setVisibility(8);
            this.mCropPanel.setVisibility(8);
            this.mCustomVp.setCanZoom(false);
            setMode(2);
        } else if (i == 1) {
            this.binding.editImageRevoleTest.setVisibility(8);
            this.mCropPanel.setVisibility(8);
            this.mCustomVp.setCanZoom(false);
            setMode(1);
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
            Bitmap bitmap;
            try {
                String str = strArr[0];
                String str2 = AppFileManager.getInstance().getPrintFilePath(TemplateAlbumEditActivity.this) + str.substring(str.lastIndexOf("/") + 1);
                if (!str.equals(str2)) {
                    NativeUtil.compressBitmap(str, str2);
                }
                bitmap = NativeUtil.getBitmapFromFile(str2);
            } catch (Exception unused) {
                TemplateAlbumEditActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.LoadImageTask.1
                    @Override // java.lang.Runnable
                    public void run() {
                        Toast.makeText(TemplateAlbumEditActivity.this, R.string.toast31, 0).show();
                        MyProgressUtil.hideProgress();
                        TemplateAlbumEditActivity.this.finish();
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
            super.onPostExecute((LoadImageTask) bitmap);
            if (TemplateAlbumEditActivity.this.mainBitmap != null) {
                TemplateAlbumEditActivity.this.mainBitmap = null;
            }
            TemplateAlbumEditActivity.this.mainBitmap = bitmap;
            TemplateAlbumEditActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.LoadImageTask.2
                @Override // java.lang.Runnable
                public void run() {
                    if (TemplateAlbumEditActivity.this.mainBitmap != null) {
                        Log.d("onPostExecute---BITMAP", "height : " + TemplateAlbumEditActivity.this.mainBitmap.getHeight() + ", width : " + TemplateAlbumEditActivity.this.mainBitmap.getWidth());
                        TemplateAlbumEditActivity.this.mCustomVp.setLayerType(1, null);
                        TemplateAlbumEditActivity.this.mCustomVp.setImageBitmap(TemplateAlbumEditActivity.this.mainBitmap);
                        TemplateAlbumEditActivity.this.mCustomVp.setDisplayType(ImageViewTouchBase.DisplayType.FIT_TO_SCREEN);
                        TemplateAlbumEditActivity.this.binding.editListVp.setAdapter(TemplateAlbumEditActivity.this.mPagerBottomAdapter);
                        TemplateAlbumEditActivity.this.binding.editListVp.setCurrentItem(TemplateAlbumEditActivity.this.mListgvCurrentItem);
                        EventBus.getDefault().postSticky(EventMessage.SUCESS);
                        TemplateAlbumEditActivity.this.binding.editLayout.topNext.setEnabled(true);
                        TemplateAlbumEditActivity.this.binding.editImageLeft.setEnabled(true);
                        TemplateAlbumEditActivity.this.binding.editImageRight.setEnabled(true);
                        if (TemplateAlbumEditActivity.this.mListgvCurrentItem == 2) {
                            TemplateAlbumEditActivity.this.isEditedText = true;
                            TemplateAlbumEditActivity.this.fillContent();
                        }
                    }
                    MyProgressUtil.hideProgress();
                }
            });
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            super.onPreExecute();
            MyProgressUtil.showProgress(TemplateAlbumEditActivity.this);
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
            return (Fragment) TemplateAlbumEditActivity.this.mFragments.get(i);
        }

        @Override // androidx.viewpager.widget.PagerAdapter
        public int getCount() {
            return TemplateAlbumEditActivity.this.mFragments.size();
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
        this.binding.editTextBian.setCompoundDrawables(null, this.drawable20, null, null);
        this.binding.editTextPan.setCompoundDrawables(null, this.drawable30, null, null);
        this.binding.editTextMoudle.setCompoundDrawables(null, this.drawable40, null, null);
        int i = this.mListgvCurrentItem;
        if (i == 0) {
            destoryView();
            this.binding.mainLayout.setVisibility(8);
            this.binding.editTextPan.setCompoundDrawables(null, this.drawable31, null, null);
        } else if (i == 1) {
            destoryView();
            this.binding.mainLayout.setVisibility(8);
            this.binding.editTextBian.setCompoundDrawables(null, this.drawable21, null, null);
        } else {
            if (i != 2) {
                return;
            }
            destoryView();
            this.binding.mainLayout.setVisibility(8);
            this.binding.editTextMoudle.setCompoundDrawables(null, this.drawable41, null, null);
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

    @Override // android.app.Activity
    public boolean onTouchEvent(MotionEvent motionEvent) {
        InputMethodManager inputMethodManager = (InputMethodManager) getSystemService("input_method");
        if (motionEvent.getAction() == 0 && getCurrentFocus() != null && getCurrentFocus().getWindowToken() != null) {
            inputMethodManager.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 2);
        }
        return super.onTouchEvent(motionEvent);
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
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                TemplateAlbumEditActivity.this.toNextPage();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.template.TemplateAlbumEditActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                TemplateAlbumEditActivity.this.savePicture();
                TemplateAlbumEditActivity.this.toNextPage();
            }
        });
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
