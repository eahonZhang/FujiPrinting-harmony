package com.asdc.fushi.ui.majorfunction;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.databinding.DataBindingUtil;
import androidx.fragment.app.FragmentActivity;
import com.asdc.fushi.R;
import com.asdc.fushi.base.ActivityStackManager;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivityPhotoPreviewBinding;
import com.asdc.fushi.print.hannto.PSPrinterManager;
import com.asdc.fushi.print.hiti.ImagePrepress;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.ui.edit.LocalAlbumEditActivity;
import com.asdc.fushi.ui.idcard.DocumentLayoutActivity;
import com.asdc.fushi.ui.idcard.IDPhotoEditActivity;
import com.asdc.fushi.ui.idcard.LayoutPreviewActivity;
import com.asdc.fushi.ui.idcard.SavePreviewStateSingleton;
import com.asdc.fushi.ui.puzzleprint.AlbumEditActivity;
import com.asdc.fushi.ui.puzzleprint.PuzzlueActivity;
import com.asdc.fushi.ui.puzzleprint.SavePuzzlueStateSingleton;
import com.asdc.fushi.ui.sdcardprint.SDImageHelper;
import com.asdc.fushi.ui.template.StencilPrintingActivity;
import com.asdc.fushi.ui.template.TemplateAlbumEditActivity;
import com.asdc.fushi.utils.CalcPositionUtil;
import com.asdc.fushi.utils.I2SharedPreference;
import com.asdc.fushi.utils.ImageUtils;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.ShareDataLocal;
import com.asdc.fushi.utils.StringUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.bumptech.glide.Glide;
import id.zelory.compressor.Compressor;
import io.netty.handler.codec.rtsp.RtspHeaders;
import java.io.File;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import net.bither.util.NativeUtil;

/* loaded from: classes.dex */
public class PhotoPreviewActivity extends BaseActivity implements View.OnClickListener {
    private List<Integer> Intergerlist;
    ActivityPhotoPreviewBinding binding;
    int copies;
    private String mClass;
    List<LocalFile> mList;
    private int mPuzzleNumber;
    private List<LocalFile> meijiList;
    private String photopath;
    private int themeId;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityPhotoPreviewBinding) DataBindingUtil.setContentView(this, R.layout.activity_photo_preview);
        this.photopath = getIntent().getStringExtra("photoPath");
        this.mClass = getIntent().getStringExtra("classType");
        this.mPuzzleNumber = getIntent().getIntExtra("puzzlenum", 0);
        this.themeId = getIntent().getIntExtra("themeId", 0);
        initView();
        initShow();
        if ((FunctionConstant.QuickPrint.equals(this.mClass) || FunctionConstant.NormalPrint.equals(this.mClass)) && ShareDataLocal.getInstance(this).getSelectPageTipShow()) {
            printCancleDialog();
        }
    }

    private void initShow() {
        if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            this.binding.photoEdit.setVisibility(0);
            this.binding.printCopiesLayout.setVisibility(0);
            this.copies = Integer.valueOf(this.binding.preViewCopies.getText().toString()).intValue();
            return;
        }
        if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
            this.binding.photoEdit.setVisibility(0);
            this.binding.printCopiesLayout.setVisibility(8);
            this.binding.preViewScoreText.setVisibility(8);
        } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            this.binding.photoEdit.setVisibility(0);
            this.binding.printCopiesLayout.setVisibility(8);
            this.binding.preViewScoreText.setVisibility(8);
        } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            this.binding.photoEdit.setVisibility(0);
            this.binding.printCopiesLayout.setVisibility(8);
            this.binding.preViewScoreText.setVisibility(8);
        } else {
            this.binding.photoEdit.setVisibility(8);
            this.binding.printCopiesLayout.setVisibility(8);
            this.binding.preViewScoreText.setVisibility(8);
        }
    }

    private void initView() {
        String format = new SimpleDateFormat("yyyy年MM月dd日").format(new Date(System.currentTimeMillis()));
        this.mList = new ArrayList();
        ArrayList arrayList = new ArrayList();
        this.Intergerlist = arrayList;
        arrayList.add(1);
        this.binding.photoPreviewTop.topTitle.setText(R.string.photo_preview);
        this.binding.photoPreviewTop.topNext.setVisibility(0);
        this.binding.photoPreviewTop.topNext.setText(R.string.next_step);
        this.binding.photoPreviewTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PhotoPreviewActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PhotoPreviewActivity.this.mBackClick(view);
            }
        });
        this.binding.preViewJian.setImageResource(R.mipmap.reduce_gray);
        Glide.with((FragmentActivity) this).load("file://" + this.photopath).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(this.binding.previewImage);
        LocalFile localFile = new LocalFile();
        if (!StringUtil.isEmpty(this.photopath)) {
            String replace = this.photopath.replace("file://", "");
            this.photopath = replace;
            localFile.setOriginalData(replace);
        } else {
            localFile.setOriginalData(this.photopath);
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(this.photopath, options);
        localFile.setWidth(options.outWidth);
        localFile.setHeight(options.outHeight);
        localFile.setOrientation(0);
        localFile.setDate(format);
        this.mList.add(localFile);
        this.binding.preViewScoreText.getBackground().setAlpha(60);
        this.binding.photoPreviewTop.topNext.setOnClickListener(this);
        this.binding.photoEdit.setOnClickListener(this);
        this.binding.preViewAdd.setOnClickListener(this);
        this.binding.preViewJian.setOnClickListener(this);
        this.binding.meijiExplainImage.setOnClickListener(this);
        if (this.mClass.equals(FunctionConstant.QuickPrint)) {
            this.binding.previewSwitch.setSelected(I2SharedPreference.getFastModeSwitch(getApplicationContext()));
        } else if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            this.binding.previewSwitch.setSelected(I2SharedPreference.getCommonModeSwitch(getApplicationContext()));
        } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            this.binding.previewSwitch.setSelected(I2SharedPreference.getIdModeSwitch(getApplicationContext()));
        } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            this.binding.previewSwitch.setSelected(I2SharedPreference.getTemplateModeSwitch(getApplicationContext()));
        } else if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
            this.binding.previewSwitch.setSelected(I2SharedPreference.getPuzzleSwitch(getApplicationContext()));
        }
        this.binding.previewSwitch.setOnClickListener(this);
    }

    /* loaded from: classes.dex */
    private class I2CheckChangeListener implements CompoundButton.OnCheckedChangeListener {
        private I2CheckChangeListener() {
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
            if (!PhotoPreviewActivity.this.mClass.equals(FunctionConstant.QuickPrint)) {
                if (!PhotoPreviewActivity.this.mClass.equals(FunctionConstant.NormalPrint)) {
                    if (!PhotoPreviewActivity.this.mClass.equals(FunctionConstant.IdcardPrint)) {
                        if (!PhotoPreviewActivity.this.mClass.equals(FunctionConstant.TemplatePrint)) {
                            if (PhotoPreviewActivity.this.mClass.equals(FunctionConstant.PuzzlePrint)) {
                                I2SharedPreference.setPuzzleSwitch(PhotoPreviewActivity.this.getApplicationContext(), z);
                            }
                        } else {
                            I2SharedPreference.setTemplateModeSwitch(PhotoPreviewActivity.this.getApplicationContext(), z);
                        }
                    } else {
                        I2SharedPreference.setIdModeSwitch(PhotoPreviewActivity.this.getApplicationContext(), z);
                    }
                } else {
                    I2SharedPreference.setCommonModeSwitch(PhotoPreviewActivity.this.getApplicationContext(), z);
                }
            } else {
                I2SharedPreference.setFastModeSwitch(PhotoPreviewActivity.this.getApplicationContext(), z);
            }
            I2SharedPreference.checkMasterSwitch(PhotoPreviewActivity.this.getApplicationContext());
        }
    }

    public void mBackClick(View view) {
        LocalImageHelper.getInstance().getCheckedItems().clear();
        SDImageHelper.getInstance().getCheckedItems().clear();
        if (!SavePuzzlueStateSingleton.getInstance().getIsreplace().booleanValue()) {
            SavePuzzlueStateSingleton.getInstance().release();
        }
        if (!SavePreviewStateSingleton.getInstance().getIsreplace().booleanValue()) {
            SavePreviewStateSingleton.getInstance().release();
        }
        finish();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i == 4) {
            LocalImageHelper.getInstance().getCheckedItems().clear();
            SDImageHelper.getInstance().getCheckedItems().clear();
            if (!SavePuzzlueStateSingleton.getInstance().getIsreplace().booleanValue()) {
                SavePuzzlueStateSingleton.getInstance().release();
            }
            if (!SavePreviewStateSingleton.getInstance().getIsreplace().booleanValue()) {
                SavePreviewStateSingleton.getInstance().release();
            }
            finish();
        }
        return false;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.meiji_explain_image /* 2131296634 */:
                meijiExplainDialog();
                return;
            case R.id.photo_edit /* 2131296676 */:
                if (FunctionConstant.IdcardPrint.equals(this.mClass)) {
                    Intent intent = new Intent(this, (Class<?>) IDPhotoEditActivity.class);
                    Bundle bundle = new Bundle();
                    bundle.putSerializable("list", (Serializable) this.mList);
                    bundle.putSerializable("listUrl", (Serializable) this.mList);
                    intent.putExtra("classType", this.mClass);
                    intent.putExtra("class_page", "PhotoPreviewActivity");
                    intent.putExtras(bundle);
                    startActivityForResult(intent, 0);
                    return;
                }
                if (FunctionConstant.TemplatePrint.equals(this.mClass)) {
                    Intent intent2 = new Intent(this, (Class<?>) TemplateAlbumEditActivity.class);
                    Bundle bundle2 = new Bundle();
                    bundle2.putSerializable("list", (Serializable) this.mList);
                    intent2.putExtras(bundle2);
                    startActivityForResult(intent2, 0);
                    return;
                }
                if (this.mList.size() == 0) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast8));
                    return;
                }
                if (this.mPuzzleNumber > 0) {
                    Intent intent3 = new Intent(this, (Class<?>) AlbumEditActivity.class);
                    Bundle bundle3 = new Bundle();
                    bundle3.putSerializable("list", (Serializable) this.mList);
                    intent3.putExtras(bundle3);
                    startActivityForResult(intent3, 0);
                    return;
                }
                Intent intent4 = new Intent(this, (Class<?>) LocalAlbumEditActivity.class);
                Bundle bundle4 = new Bundle();
                bundle4.putSerializable("list", (Serializable) this.mList);
                intent4.putExtras(bundle4);
                startActivityForResult(intent4, 0);
                return;
            case R.id.preView_add /* 2131296688 */:
                int i = this.copies;
                if (i > 19) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast16));
                    this.binding.preViewAdd.setImageResource(R.mipmap.edit_add_gray);
                    return;
                }
                this.copies = i + 1;
                this.binding.preViewCopies.setText(String.valueOf(this.copies));
                this.binding.preViewScoreText.setText(String.valueOf(this.copies));
                this.Intergerlist.set(0, Integer.valueOf(this.copies));
                this.binding.preViewJian.setImageResource(R.mipmap.reduce);
                if (this.copies >= 20) {
                    this.binding.preViewAdd.setImageResource(R.mipmap.edit_add_gray);
                    return;
                }
                return;
            case R.id.preView_jian /* 2131296689 */:
                int i2 = this.copies;
                if (i2 > 1) {
                    this.copies = i2 - 1;
                    this.binding.preViewAdd.setImageResource(R.mipmap.edit_add);
                }
                if (this.copies == 1) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast17));
                    this.binding.preViewJian.setImageResource(R.mipmap.reduce_gray);
                }
                this.Intergerlist.set(0, Integer.valueOf(this.copies));
                this.binding.preViewCopies.setText(String.valueOf(this.copies));
                this.binding.preViewScoreText.setText(String.valueOf(this.copies));
                return;
            case R.id.preview_switch /* 2131296693 */:
                boolean z = !this.binding.previewSwitch.isSelected();
                this.binding.previewSwitch.setSelected(z);
                if (this.mClass.equals(FunctionConstant.QuickPrint)) {
                    I2SharedPreference.setFastModeSwitch(getApplicationContext(), z);
                } else if (this.mClass.equals(FunctionConstant.NormalPrint)) {
                    I2SharedPreference.setCommonModeSwitch(getApplicationContext(), z);
                } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
                    I2SharedPreference.setIdModeSwitch(getApplicationContext(), z);
                } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
                    I2SharedPreference.setTemplateModeSwitch(getApplicationContext(), z);
                } else if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
                    I2SharedPreference.setPuzzleSwitch(getApplicationContext(), z);
                }
                I2SharedPreference.checkMasterSwitch(getApplicationContext());
                return;
            case R.id.top_next /* 2131296872 */:
                if (this.mList.size() == 0) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast8));
                    return;
                } else {
                    MyProgressUtil.showProgress(this);
                    new Thread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.PhotoPreviewActivity.1
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                if (PhotoPreviewActivity.this.binding.previewSwitch.isSelected()) {
                                    PhotoPreviewActivity.this.imageMeiji();
                                } else {
                                    PhotoPreviewActivity photoPreviewActivity = PhotoPreviewActivity.this;
                                    photoPreviewActivity.meijiList = photoPreviewActivity.mList;
                                }
                                PhotoPreviewActivity.this.compressImage();
                                PhotoPreviewActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.PhotoPreviewActivity.1.1
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        MyProgressUtil.hideProgress();
                                        PhotoPreviewActivity.this.gotoPrintActivity();
                                    }
                                });
                            } catch (Exception e) {
                                Log.i("jia_preView", e.toString());
                                PhotoPreviewActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.PhotoPreviewActivity.1.2
                                    @Override // java.lang.Runnable
                                    public void run() {
                                        ToastUtil.showToast(PhotoPreviewActivity.this, PhotoPreviewActivity.this.getString(R.string.image_processing_failure));
                                    }
                                });
                            }
                        }
                    }).start();
                    return;
                }
            default:
                return;
        }
    }

    private void meijiExplainDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        LinearLayout.LayoutParams layoutParams = (LinearLayout.LayoutParams) textView.getLayoutParams();
        layoutParams.height = -2;
        textView.setLayoutParams(layoutParams);
        textView.setGravity(3);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        View findViewById = inflate.findViewById(R.id.line);
        Button button3 = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        button2.setVisibility(8);
        button.setVisibility(8);
        findViewById.setVisibility(8);
        button3.setText(R.string.understand_the_message);
        button3.setVisibility(0);
        textView.setText(R.string.meiji_complain);
        dialog.setContentView(inflate);
        dialog.show();
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PhotoPreviewActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void gotoPrintActivity() {
        if (this.mClass.equals(FunctionConstant.QuickPrint) || this.mClass.equals(FunctionConstant.NormalPrint)) {
            Intent intent = new Intent(this, (Class<?>) PrintPreViewActivity.class);
            Bundle bundle = new Bundle();
            bundle.putSerializable("list", (Serializable) this.meijiList);
            bundle.putSerializable("integerlist", (Serializable) this.Intergerlist);
            intent.putExtras(bundle);
            intent.putExtra("classType", this.mClass);
            intent.putExtra("print_type_value", "mobile");
            startActivity(intent);
        } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            if (SavePreviewStateSingleton.getInstance().getIsreplace().booleanValue()) {
                SavePreviewStateSingleton.getInstance().setBitmapurl(this.meijiList.get(0).getOriginalData());
                SavePreviewStateSingleton.getInstance().setBitmapWidth(this.meijiList.get(0).getWidth());
                SavePreviewStateSingleton.getInstance().setBitmapHeight(this.meijiList.get(0).getHeight());
                ActivityStackManager.getInstance().finishToActivity(LayoutPreviewActivity.class, true);
            } else {
                Intent intent2 = new Intent(this, (Class<?>) DocumentLayoutActivity.class);
                intent2.putExtra("classType", this.mClass);
                Bundle bundle2 = new Bundle();
                bundle2.putSerializable("list", (Serializable) this.meijiList);
                intent2.putExtras(bundle2);
                startActivity(intent2);
            }
        } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            Intent intent3 = new Intent(this, (Class<?>) StencilPrintingActivity.class);
            Bundle bundle3 = new Bundle();
            intent3.putExtra("classType", this.mClass);
            bundle3.putSerializable("list", (Serializable) this.meijiList);
            intent3.putExtras(bundle3);
            startActivity(intent3);
        } else if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
            if (SavePuzzlueStateSingleton.getInstance().getIsreplace().booleanValue()) {
                SavePuzzlueStateSingleton.getInstance().setBitmapurl(this.meijiList.get(0).getOriginalData());
                SavePuzzlueStateSingleton.getInstance().setBitmapWidth(this.meijiList.get(0).getWidth());
                SavePuzzlueStateSingleton.getInstance().setBitmapHeight(this.meijiList.get(0).getHeight());
                ActivityStackManager.getInstance().finishToActivity(PuzzlueActivity.class, true);
            } else {
                Intent intent4 = new Intent(this, (Class<?>) PuzzlueActivity.class);
                Bundle bundle4 = new Bundle();
                bundle4.putSerializable(RtspHeaders.Values.URL, (Serializable) this.meijiList);
                bundle4.putSerializable("listUrl", (Serializable) this.meijiList);
                intent4.putExtra("diff", "0");
                intent4.putExtra("classType", this.mClass);
                intent4.putExtra("puzzlenum", this.mPuzzleNumber);
                intent4.putExtra("themeId", this.themeId);
                intent4.putExtra("preActivity", "PhotoPreviewActivity");
                intent4.putExtras(bundle4);
                startActivity(intent4);
            }
        }
        finish();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void imageMeiji() {
        this.meijiList = new ArrayList();
        for (int i = 0; i < this.mList.size(); i++) {
            String meijiImage = ImagePrepress.meijiImage(this, this.mList.get(i).getOriginalData());
            if (meijiImage == null || meijiImage.equals("")) {
                Log.e("PhotoPreviewActivity", meijiImage + ", meiji failed");
            } else {
                LocalFile localFile = new LocalFile();
                localFile.setDate(this.mList.get(i).getDate());
                localFile.setOrientation(this.mList.get(i).getOrientation());
                localFile.setOriginalData(meijiImage);
                localFile.setHeight(this.mList.get(i).getHeight());
                localFile.setWidth(this.mList.get(i).getWidth());
                this.meijiList.add(localFile);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void compressImage() throws Exception {
        Bitmap convertBeforePrint;
        this.meijiList = new ArrayList();
        String str = AppFileManager.getInstance().getPrintFilePath(this) + "cache";
        AppFileManager.getInstance().getPrintFilePath(this);
        for (int i = 0; i < this.mList.size(); i++) {
            String originalData = this.mList.get(i).getOriginalData();
            String str2 = AppFileManager.getInstance().getPrintFilePath(this) + originalData.substring(originalData.lastIndexOf("/") + 1);
            if (this.mClass.equals(FunctionConstant.QuickPrint) || this.mClass.equals(FunctionConstant.NormalPrint)) {
                if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                    convertBeforePrint = CalcPositionUtil.convertScalcLBigForHalf(new Compressor(this).setMaxHeight(900).setMaxWidth(900).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(str).compressToBitmap(new File(originalData)));
                } else {
                    convertBeforePrint = CalcPositionUtil.convertBeforePrint(ImageUtils.getBitmap(this, originalData));
                }
                NativeUtil.compressBitmap(convertBeforePrint, str2, true);
            } else {
                File file = new File(originalData);
                if (file.length() < PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE) {
                    str2 = originalData;
                } else if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                    str2 = new Compressor(this).setMaxHeight(900).setMaxWidth(900).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(str).compressToFile(file).getPath();
                } else {
                    str2 = new Compressor(this).setMaxHeight(1800).setMaxWidth(1200).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(str).compressToFile(file).getPath();
                }
            }
            if (str2 != null && !str2.equals("")) {
                LocalFile localFile = new LocalFile();
                localFile.setDate(this.mList.get(i).getDate());
                localFile.setOrientation(this.mList.get(i).getOrientation());
                localFile.setOriginalData(str2);
                localFile.setHeight(this.mList.get(i).getHeight());
                localFile.setWidth(this.mList.get(i).getWidth());
                this.meijiList.add(localFile);
            } else {
                Log.e("PhotoPreviewActivity", originalData + ", compressImage failed");
                throw new Exception();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 == -1 && intent != null && i == 0) {
            this.mList = (List) intent.getSerializableExtra("list");
            Glide.with((FragmentActivity) this).load("file://" + this.mList.get(0).getOriginalData()).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(this.binding.previewImage);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    private void printCancleDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_undeterminedphotos_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        final CheckBox checkBox = (CheckBox) inflate.findViewById(R.id.checkbox);
        Button button = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        checkBox.setVisibility(0);
        button.setVisibility(0);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        textView.setText(R.string.print_quality_tip);
        dialog.show();
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PhotoPreviewActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (checkBox.isChecked()) {
                    ShareDataLocal.getInstance(PhotoPreviewActivity.this).setSelectPageTipShow(false);
                }
                dialog.dismiss();
            }
        });
    }
}
