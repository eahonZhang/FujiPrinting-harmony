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
import android.widget.ListAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.BuildConfig;
import com.asdc.fushi.R;
import com.asdc.fushi.base.ActivityStackManager;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivityUndeterminedPhotosBinding;
import com.asdc.fushi.print.hannto.PSPrinterManager;
import com.asdc.fushi.print.hiti.ImagePrepress;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.asdc.fushi.ui.adapter.PhotoAdapter;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.ui.edit.LocalAlbumEditActivity;
import com.asdc.fushi.ui.idcard.DocumentLayoutActivity;
import com.asdc.fushi.ui.idcard.HalfLayoutPreviewActivity;
import com.asdc.fushi.ui.idcard.IDPhotoEditActivity;
import com.asdc.fushi.ui.idcard.LayoutPreviewActivity;
import com.asdc.fushi.ui.idcard.SavePreviewStateSingleton;
import com.asdc.fushi.ui.puzzleprint.AlbumEditActivity;
import com.asdc.fushi.ui.puzzleprint.PuzzlueActivity;
import com.asdc.fushi.ui.puzzleprint.PuzzlueHalfActivity;
import com.asdc.fushi.ui.puzzleprint.SavePuzzlueStateSingleton;
import com.asdc.fushi.ui.sdcardprint.SDAlbumDetail;
import com.asdc.fushi.ui.sdcardprint.SDImageHelper;
import com.asdc.fushi.ui.template.StencilPrintingActivity;
import com.asdc.fushi.ui.template.TemplateAlbumEditActivity;
import com.asdc.fushi.utils.CalcPositionUtil;
import com.asdc.fushi.utils.I2SharedPreference;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.ShareDataLocal;
import com.asdc.fushi.utils.StringUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.hiti.printerprotocol.printercommand.BasicCommand;
import com.hiti.printerprotocol.printercommand.ICommand;
import com.hiti.printerprotocol.printercommand.Job;
import id.zelory.compressor.Compressor;
import io.netty.handler.codec.rtsp.RtspHeaders;
import java.io.File;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.bither.util.NativeUtil;

/* loaded from: classes.dex */
public class UndeterminedPhotosActivity extends BaseActivity implements View.OnClickListener {
    List<String> DateList;
    List<Integer> IntegerList;
    private List<Integer> Intergerlist;
    public ActivityUndeterminedPhotosBinding binding;
    private boolean isCloseShowSmall;
    List<Job> jobList;
    private String json;
    private String mClass;
    private List<LocalFile> mImagelist;
    private List<LocalFile> mPhtotList;
    private PHPrinterManager phPrinterManager;
    private PhotoAdapter photoAdapter;
    private String print_type;
    public List<Integer> selectedlist;
    private List<Job> originalJob = new ArrayList();
    private List<Job> selectJob = new ArrayList();
    private boolean isMeiJi = false;
    private String TAG = "Undetermined";
    private int copies = 0;
    private PrintCallBack printCallBack = new PrintCallBack();
    private int mPuzzleNumber = 0;
    private int themeId = 0;
    private boolean isHalfSize = false;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityUndeterminedPhotosBinding) DataBindingUtil.setContentView(this, R.layout.activity_undetermined_photos);
        this.mClass = getIntent().getStringExtra("classType");
        this.print_type = getIntent().getStringExtra(SDAlbumDetail.print_type_key);
        this.mPuzzleNumber = getIntent().getIntExtra("puzzlenum", 0);
        this.themeId = getIntent().getIntExtra("themeId", 0);
        if (PSPrinterManager.getInstance() != null) {
            this.isHalfSize = PSPrinterManager.getInstance().isPaperSizeHalf();
        }
        initTop();
        initView();
        if ((FunctionConstant.QuickPrint.equals(this.mClass) || FunctionConstant.NormalPrint.equals(this.mClass)) && ShareDataLocal.getInstance(this).getSelectPageTipShow()) {
            printCancleDialog();
        }
    }

    private void initTop() {
        this.binding.undeterminedPhotosTop.topTitle.setText(R.string.select_photos);
        this.binding.undeterminedPhotosTop.topNext.setVisibility(0);
        this.binding.undeterminedPhotosTop.topNext.setOnClickListener(this);
        this.binding.undeterminedPhotosTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UndeterminedPhotosActivity.this.mBackClick(view);
            }
        });
        this.binding.selectAll.setOnClickListener(this);
        this.binding.photoEdit.setOnClickListener(this);
    }

    private void initShow() {
        if (FunctionConstant.NormalPrint.equals(this.mClass)) {
            this.binding.photoEdit.setVisibility(0);
            this.binding.printCopiesLayout.setVisibility(0);
        } else if (FunctionConstant.PuzzlePrint.equals(this.mClass)) {
            this.binding.photoEdit.setVisibility(0);
            this.binding.printCopiesLayout.setVisibility(8);
        } else if (FunctionConstant.TemplatePrint.equals(this.mClass)) {
            this.binding.photoEdit.setVisibility(0);
            this.binding.printCopiesLayout.setVisibility(8);
        } else if (FunctionConstant.IdcardPrint.equals(this.mClass)) {
            this.binding.photoEdit.setVisibility(0);
            this.binding.printCopiesLayout.setVisibility(8);
        } else {
            this.binding.photoEdit.setVisibility(8);
            this.binding.printCopiesLayout.setVisibility(8);
        }
        this.binding.printCopies.setText(String.valueOf(this.copies));
        this.binding.add.setImageResource(R.mipmap.edit_add_gray);
        this.binding.reduce.setImageResource(R.mipmap.reduce_gray);
        initI2Button(this.mClass);
    }

    private void initI2Button(String str) {
        if (str == null) {
            return;
        }
        if (FunctionConstant.QuickPrint.equals(str)) {
            this.binding.meiji.setSelected(I2SharedPreference.getFastModeSwitch(getApplicationContext()));
            return;
        }
        if (FunctionConstant.NormalPrint.equals(str)) {
            this.binding.meiji.setSelected(I2SharedPreference.getCommonModeSwitch(getApplicationContext()));
            return;
        }
        if (FunctionConstant.IdcardPrint.equals(str)) {
            this.binding.meiji.setSelected(I2SharedPreference.getIdModeSwitch(getApplicationContext()));
        } else if (FunctionConstant.TemplatePrint.equals(str)) {
            this.binding.meiji.setSelected(I2SharedPreference.getTemplateModeSwitch(getApplicationContext()));
        } else if (FunctionConstant.PuzzlePrint.equals(str)) {
            this.binding.meiji.setSelected(I2SharedPreference.getPuzzleSwitch(getApplicationContext()));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setI2Button(String str, boolean z) {
        if (str == null) {
            return;
        }
        if (FunctionConstant.QuickPrint.equals(str)) {
            I2SharedPreference.setFastModeSwitch(getApplicationContext(), z);
        } else if (FunctionConstant.NormalPrint.equals(str)) {
            I2SharedPreference.setCommonModeSwitch(getApplicationContext(), z);
        } else if (FunctionConstant.IdcardPrint.equals(str)) {
            I2SharedPreference.setIdModeSwitch(getApplicationContext(), z);
        } else if (FunctionConstant.TemplatePrint.equals(str)) {
            I2SharedPreference.setTemplateModeSwitch(getApplicationContext(), z);
        } else if (FunctionConstant.PuzzlePrint.equals(str)) {
            I2SharedPreference.setPuzzleSwitch(getApplicationContext(), z);
        }
        I2SharedPreference.checkMasterSwitch(getApplicationContext());
    }

    private void initView() {
        String str;
        initShow();
        this.mImagelist = new ArrayList();
        this.selectedlist = new ArrayList();
        this.mPhtotList = new ArrayList();
        this.Intergerlist = new ArrayList();
        this.IntegerList = new ArrayList();
        this.DateList = new ArrayList();
        this.jobList = new ArrayList();
        String str2 = this.mClass;
        if (str2 != null && str2.equals(FunctionConstant.QuickPrint) && (str = this.print_type) != null && str.equals(SDAlbumDetail.print_type_value)) {
            this.isCloseShowSmall = true;
        }
        this.photoAdapter = new PhotoAdapter(this, this.mPhtotList, this.Intergerlist, this.mClass, this.isCloseShowSmall);
        String str3 = this.print_type;
        if (str3 != null && str3.equals(SDAlbumDetail.print_type_value)) {
            this.photoAdapter.isUriPath = false;
        }
        this.binding.undeterminedPhotoList.setAdapter((ListAdapter) this.photoAdapter);
        this.binding.add.setOnClickListener(this);
        this.binding.reduce.setOnClickListener(this);
        this.binding.meijiExplainImage.setOnClickListener(this);
        this.binding.meiji.setOnClickListener(this);
    }

    private void initPhoto() {
        String str;
        PHPrinterManager pHPrinterManager = PHPrinterManager.getInstance(this);
        this.phPrinterManager = pHPrinterManager;
        pHPrinterManager.setPrinterCommandListener(this.printCallBack);
        String stringExtra = getIntent().getStringExtra("imageType");
        int i = 0;
        if (this.mClass.equals(FunctionConstant.PuzzlePrint) && !SavePuzzlueStateSingleton.getInstance().getIsreplace().booleanValue() && SavePuzzlueStateSingleton.getInstance().getImageList() != null) {
            int size = SavePuzzlueStateSingleton.getInstance().getImageList().size();
            this.mPhtotList.clear();
            this.Intergerlist.clear();
            ArrayList arrayList = new ArrayList();
            for (int i2 = 0; i2 < size; i2++) {
                LocalFile localFile = SavePuzzlueStateSingleton.getInstance().getImageList().get(i2);
                if (!arrayList.contains(localFile.getOriginalData())) {
                    arrayList.add(localFile.getOriginalData());
                    this.mPhtotList.add(localFile);
                    this.Intergerlist.add(1);
                }
            }
            this.selectedlist.clear();
            while (i < this.mPhtotList.size()) {
                this.selectedlist.add(Integer.valueOf(i));
                i++;
            }
            this.photoAdapter.setData(this.mPhtotList);
            return;
        }
        if (this.mClass.equals(FunctionConstant.IdcardPrint) && !SavePreviewStateSingleton.getInstance().getIsreplace().booleanValue() && SavePreviewStateSingleton.getInstance().getImageList() != null) {
            int size2 = SavePreviewStateSingleton.getInstance().getImageList().size();
            this.mPhtotList.clear();
            this.Intergerlist.clear();
            ArrayList arrayList2 = new ArrayList();
            for (int i3 = 0; i3 < size2; i3++) {
                LocalFile localFile2 = SavePreviewStateSingleton.getInstance().getImageList().get(i3);
                if (!arrayList2.contains(localFile2.getOriginalData())) {
                    arrayList2.add(localFile2.getOriginalData());
                    this.mPhtotList.add(localFile2);
                    this.Intergerlist.add(1);
                }
            }
            this.selectedlist.clear();
            while (i < this.mPhtotList.size()) {
                this.selectedlist.add(Integer.valueOf(i));
                i++;
            }
            this.photoAdapter.setData(this.mPhtotList);
            return;
        }
        if (this.mClass.equals(FunctionConstant.QuickPrint) && (str = this.print_type) != null && str.equals(SDAlbumDetail.print_type_value)) {
            this.json = getIntent().getStringExtra("joblist");
            this.jobList = (List) new Gson().fromJson(this.json, new TypeToken<List<Job>>() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.1
            }.getType());
            this.mPhtotList.clear();
            this.Intergerlist.clear();
            List list = (List) getIntent().getSerializableExtra("list");
            while (i < list.size()) {
                this.Intergerlist.add(1);
                this.mPhtotList.add((LocalFile) list.get(i));
                i++;
            }
            this.photoAdapter.setData(this.mPhtotList);
            if (list.size() == 1) {
                this.binding.selectAll.setSelected(true);
                if (!this.selectedlist.contains(0)) {
                    this.selectedlist.add(0);
                }
                this.copies = 1;
                this.binding.printCopies.setText(String.valueOf(this.copies));
                this.binding.add.setImageResource(R.mipmap.edit_add);
                this.binding.reduce.setImageResource(R.mipmap.reduce_gray);
                return;
            }
            return;
        }
        if (stringExtra != null && stringExtra.equals("fileData")) {
            if (LocalImageHelper.getInstance().isResultOk()) {
                LocalImageHelper.getInstance().setResultOk(false);
                List list2 = (List) getIntent().getSerializableExtra("list");
                this.DateList = getIntent().getStringArrayListExtra("date");
                this.mPhtotList.clear();
                this.Intergerlist.clear();
                while (i < list2.size()) {
                    this.Intergerlist.add(1);
                    this.mPhtotList.add((LocalFile) list2.get(i));
                    i++;
                }
                this.photoAdapter.setData(this.mPhtotList);
                if (list2.size() == 1) {
                    this.binding.selectAll.setSelected(true);
                    if (!this.selectedlist.contains(0)) {
                        this.selectedlist.add(0);
                    }
                    this.copies = 1;
                    this.binding.printCopies.setText(String.valueOf(this.copies));
                    this.binding.add.setImageResource(R.mipmap.edit_add);
                    this.binding.reduce.setImageResource(R.mipmap.reduce_gray);
                    return;
                }
                return;
            }
            return;
        }
        if (LocalImageHelper.getInstance() != null) {
            if (LocalImageHelper.getInstance().isResultOk()) {
                LocalImageHelper.getInstance().setResultOk(false);
                while (i < LocalImageHelper.getInstance().getCheckedItems().size()) {
                    this.mPhtotList.add(LocalImageHelper.getInstance().getCheckedItems().get(i));
                    this.DateList.add(LocalImageHelper.getInstance().getCheckedItems().get(i).getDate());
                    this.Intergerlist.add(1);
                    i++;
                }
                Log.i("jia", this.mPhtotList.toString());
                this.photoAdapter.setData(this.mPhtotList);
                if (this.mPhtotList.size() == 1) {
                    this.binding.selectAll.setSelected(true);
                    if (!this.selectedlist.contains(0)) {
                        this.selectedlist.add(0);
                    }
                    this.copies = 1;
                    this.binding.printCopies.setText(String.valueOf(this.copies));
                    this.binding.add.setImageResource(R.mipmap.edit_add);
                    this.binding.reduce.setImageResource(R.mipmap.reduce_gray);
                }
            }
            LocalImageHelper.getInstance().getCheckedItems().clear();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        initPhoto();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        this.selectJob.clear();
        this.phPrinterManager.relaseCommandListener();
    }

    private void printCancleDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_undeterminedphotos_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        final CheckBox checkBox = (CheckBox) inflate.findViewById(R.id.checkbox);
        Button button = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        button.setVisibility(0);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        textView.setText(R.string.print_quality_tip);
        if (!isFinishing()) {
            dialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (checkBox.isChecked()) {
                    ShareDataLocal.getInstance(UndeterminedPhotosActivity.this).setSelectPageTipShow(false);
                }
                dialog.dismiss();
            }
        });
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int i = 0;
        switch (view.getId()) {
            case R.id.add /* 2131296318 */:
                if (this.selectedlist.size() <= 1) {
                    if (this.selectedlist.size() != 0) {
                        int i2 = this.copies;
                        if (i2 == 20) {
                            ToastUtil.showToast(this, getResources().getString(R.string.toast16));
                            return;
                        }
                        this.copies = i2 + 1;
                        this.binding.printCopies.setText(String.valueOf(this.copies));
                        this.Intergerlist.set(this.selectedlist.get(0).intValue(), Integer.valueOf(this.copies));
                        this.photoAdapter.setSheetsData(this.Intergerlist);
                        this.binding.reduce.setImageResource(R.mipmap.reduce);
                        if (this.copies >= 20) {
                            this.binding.add.setImageResource(R.mipmap.edit_add_gray);
                            return;
                        }
                        return;
                    }
                    ToastUtil.showToast(this, getResources().getString(R.string.toast18));
                    return;
                }
                ToastUtil.showToast(this, getResources().getString(R.string.toast19));
                return;
            case R.id.meiji /* 2131296633 */:
                this.binding.meiji.setSelected(!this.binding.meiji.isSelected());
                setI2Button(this.mClass, this.binding.meiji.isSelected());
                return;
            case R.id.meiji_explain_image /* 2131296634 */:
                meijiExplainDialog();
                return;
            case R.id.photo_edit /* 2131296676 */:
                if (this.selectedlist.size() == 0 || StringUtil.isEmpty(this.selectedlist.toString())) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast8));
                    return;
                }
                this.mImagelist.clear();
                Iterator<Integer> it = this.selectedlist.iterator();
                while (it.hasNext()) {
                    this.mImagelist.add((LocalFile) this.mPhtotList.get(it.next().intValue()).clone());
                }
                preJobToEdit();
                return;
            case R.id.reduce /* 2131296736 */:
                if (this.selectedlist.size() <= 1) {
                    if (this.selectedlist.size() != 0) {
                        int i3 = this.copies;
                        if (i3 - 1 != 0) {
                            this.copies = i3 - 1;
                            this.binding.add.setImageResource(R.mipmap.edit_add);
                            this.binding.printCopies.setText(String.valueOf(this.copies));
                            this.Intergerlist.set(this.selectedlist.get(0).intValue(), Integer.valueOf(this.copies));
                            this.photoAdapter.setSheetsData(this.Intergerlist);
                        } else {
                            ToastUtil.showToast(this, getResources().getString(R.string.toast17));
                        }
                        if (this.copies == 1) {
                            this.binding.reduce.setImageResource(R.mipmap.reduce_gray);
                            return;
                        }
                        return;
                    }
                    ToastUtil.showToast(this, getResources().getString(R.string.toast18));
                    return;
                }
                ToastUtil.showToast(this, getResources().getString(R.string.toast19));
                return;
            case R.id.select_all /* 2131296767 */:
                this.binding.selectAll.setSelected(!this.binding.selectAll.isSelected());
                if (this.binding.selectAll.isSelected()) {
                    this.photoAdapter.CheckALL(this.mPhtotList.size());
                    this.IntegerList.clear();
                    while (i < this.selectedlist.size()) {
                        this.IntegerList.add(this.Intergerlist.get(this.selectedlist.get(i).intValue()));
                        i++;
                    }
                    this.copies = getCopies();
                    this.binding.printCopies.setText(String.valueOf(this.copies));
                } else {
                    this.photoAdapter.removeselected(this.mPhtotList.size());
                    this.copies = 0;
                    this.binding.printCopies.setText(String.valueOf(this.copies));
                }
                resetAddandReduceButton();
                return;
            case R.id.top_next /* 2131296872 */:
                if (isFastClick()) {
                    return;
                }
                this.binding.undeterminedPhotosTop.topNext.setEnabled(false);
                if (this.selectedlist.size() == 0 || StringUtil.isEmpty(this.selectedlist.toString())) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast8));
                    this.binding.undeterminedPhotosTop.topNext.setEnabled(true);
                    return;
                }
                this.IntegerList.clear();
                while (i < this.selectedlist.size()) {
                    this.IntegerList.add(this.Intergerlist.get(this.selectedlist.get(i).intValue()));
                    i++;
                }
                if (getCopies() > 20) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast16));
                    this.binding.undeterminedPhotosTop.topNext.setEnabled(true);
                    return;
                } else {
                    MyProgressUtil.showProgress(this);
                    toNextPage();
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
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
    }

    private void preJobToEdit() {
        MyProgressUtil.showProgress(this);
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.4
            @Override // java.lang.Runnable
            public void run() {
                if (!UndeterminedPhotosActivity.this.compressImages(false)) {
                    UndeterminedPhotosActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.4.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(UndeterminedPhotosActivity.this, UndeterminedPhotosActivity.this.getResources().getString(R.string.image_processing_failure), 0).show();
                            MyProgressUtil.hideProgress();
                            UndeterminedPhotosActivity.this.binding.undeterminedPhotosTop.topNext.setEnabled(true);
                        }
                    });
                } else {
                    MyProgressUtil.hideProgress();
                    UndeterminedPhotosActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.4.2
                        @Override // java.lang.Runnable
                        public void run() {
                            if (UndeterminedPhotosActivity.this.mPuzzleNumber == 0) {
                                if (!FunctionConstant.TemplatePrint.equals(UndeterminedPhotosActivity.this.mClass)) {
                                    if (FunctionConstant.IdcardPrint.equals(UndeterminedPhotosActivity.this.mClass)) {
                                        Intent intent = new Intent(UndeterminedPhotosActivity.this, (Class<?>) IDPhotoEditActivity.class);
                                        Bundle bundle = new Bundle();
                                        bundle.putSerializable("list", (Serializable) UndeterminedPhotosActivity.this.mImagelist);
                                        bundle.putSerializable("listUrl", (Serializable) UndeterminedPhotosActivity.this.mImagelist);
                                        intent.putExtra("classType", UndeterminedPhotosActivity.this.mClass);
                                        intent.putExtras(bundle);
                                        UndeterminedPhotosActivity.this.startActivityForResult(intent, 0);
                                        return;
                                    }
                                    Intent intent2 = new Intent(UndeterminedPhotosActivity.this, (Class<?>) LocalAlbumEditActivity.class);
                                    Bundle bundle2 = new Bundle();
                                    bundle2.putSerializable("list", (Serializable) UndeterminedPhotosActivity.this.mImagelist);
                                    intent2.putExtras(bundle2);
                                    UndeterminedPhotosActivity.this.startActivityForResult(intent2, 0);
                                    return;
                                }
                                Intent intent3 = new Intent(UndeterminedPhotosActivity.this, (Class<?>) TemplateAlbumEditActivity.class);
                                Bundle bundle3 = new Bundle();
                                bundle3.putSerializable("list", (Serializable) UndeterminedPhotosActivity.this.mImagelist);
                                intent3.putExtras(bundle3);
                                UndeterminedPhotosActivity.this.startActivityForResult(intent3, 0);
                                return;
                            }
                            Intent intent4 = new Intent(UndeterminedPhotosActivity.this, (Class<?>) AlbumEditActivity.class);
                            Bundle bundle4 = new Bundle();
                            bundle4.putSerializable("list", (Serializable) UndeterminedPhotosActivity.this.mImagelist);
                            bundle4.putInt("puzzlenum", UndeterminedPhotosActivity.this.mPuzzleNumber);
                            bundle4.putInt("themeId", UndeterminedPhotosActivity.this.themeId);
                            intent4.putExtras(bundle4);
                            UndeterminedPhotosActivity.this.startActivityForResult(intent4, 0);
                        }
                    });
                }
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean compressImages(boolean z) {
        Bitmap compressToBitmap;
        Bitmap convertBeforePrint;
        Bitmap compressToBitmap2;
        try {
            int size = this.mImagelist.size();
            String str = AppFileManager.getInstance().getPrintFilePath(this) + "cache";
            String printFilePath = AppFileManager.getInstance().getPrintFilePath(this);
            for (int i = 0; i < size; i++) {
                String originalData = this.mImagelist.get(i).getOriginalData();
                if (StringUtil.isEmpty(this.mImagelist.get(i).getOriginalData())) {
                    return false;
                }
                if (z) {
                    if (!FunctionConstant.NormalPrint.equals(this.mClass) && !FunctionConstant.QuickPrint.equals(this.mClass)) {
                        if (originalData.contains(BuildConfig.APPLICATION_ID)) {
                            this.mImagelist.get(i).setOriginalData(originalData);
                        } else {
                            File file = new File(originalData);
                            if (file.length() < PlaybackStateCompat.ACTION_SET_SHUFFLE_MODE) {
                                this.mImagelist.get(i).setOriginalData(originalData);
                            } else if (file.length() > 52428800) {
                                if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                                    compressToBitmap2 = CalcPositionUtil.convertScalcLForHalf(new Compressor(this).setMaxHeight(900).setMaxWidth(900).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(str).compressToBitmap(new File(originalData)));
                                } else {
                                    compressToBitmap2 = new Compressor(this).setMaxHeight(1800).setMaxWidth(1200).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(str).compressToBitmap(new File(originalData));
                                }
                                if (compressToBitmap2 == null) {
                                    return false;
                                }
                                String str2 = printFilePath + originalData.substring(originalData.lastIndexOf("/") + 1);
                                NativeUtil.compressBitmap(compressToBitmap2, str2);
                                this.mImagelist.get(i).setOriginalData(str2);
                            } else if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                                Bitmap compressToBitmap3 = new Compressor(this).setMaxHeight(900).setMaxWidth(900).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(str).compressToBitmap(new File(originalData));
                                if (compressToBitmap3 == null) {
                                    return false;
                                }
                                Bitmap convertScalcLForHalf = CalcPositionUtil.convertScalcLForHalf(compressToBitmap3);
                                String str3 = printFilePath + originalData.substring(originalData.lastIndexOf("/") + 1);
                                NativeUtil.compressBitmap(convertScalcLForHalf, str3);
                                this.mImagelist.get(i).setOriginalData(str3);
                            } else {
                                this.mImagelist.get(i).setOriginalData(new Compressor(this).setMaxHeight(1800).setMaxWidth(1200).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(str).compressToFile(file).getPath());
                            }
                        }
                    }
                    if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                        Bitmap compressToBitmap4 = new Compressor(this).setMaxHeight(900).setMaxWidth(900).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(str).compressToBitmap(new File(originalData));
                        if (compressToBitmap4 == null) {
                            return false;
                        }
                        convertBeforePrint = CalcPositionUtil.convertScalcLBigForHalf(compressToBitmap4);
                    } else {
                        Bitmap compressToBitmap5 = new Compressor(this).setMaxHeight(1800).setMaxWidth(1200).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(str).compressToBitmap(new File(originalData));
                        if (compressToBitmap5 == null) {
                            return false;
                        }
                        convertBeforePrint = CalcPositionUtil.convertBeforePrint(compressToBitmap5);
                    }
                    String str4 = printFilePath + originalData.substring(originalData.lastIndexOf("/") + 1);
                    NativeUtil.compressBitmap(convertBeforePrint, str4);
                    this.mImagelist.get(i).setOriginalData(str4);
                } else {
                    if (PSPrinterManager.getInstance().isPaperSizeHalf()) {
                        compressToBitmap = new Compressor(this).setMaxHeight(900).setMaxWidth(900).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(str).compressToBitmap(new File(originalData));
                    } else {
                        compressToBitmap = new Compressor(this).setMaxHeight(1800).setMaxWidth(1200).setQuality(100).setCompressFormat(Bitmap.CompressFormat.JPEG).setDestinationDirectoryPath(str).compressToBitmap(new File(originalData));
                    }
                    if (compressToBitmap == null) {
                        return false;
                    }
                    String str5 = printFilePath + originalData.substring(originalData.lastIndexOf("/") + 1);
                    NativeUtil.compressBitmap(compressToBitmap, str5);
                    this.mImagelist.get(i).setOriginalData(str5);
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.5
                @Override // java.lang.Runnable
                public void run() {
                    UndeterminedPhotosActivity undeterminedPhotosActivity = UndeterminedPhotosActivity.this;
                    ToastUtil.showToast(undeterminedPhotosActivity, undeterminedPhotosActivity.getString(R.string.image_processing_failure));
                }
            });
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void preJobToPrint() {
        MyProgressUtil.showProgress(this);
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.6
            @Override // java.lang.Runnable
            public void run() {
                if (!UndeterminedPhotosActivity.this.compressImages(true)) {
                    UndeterminedPhotosActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.6.1
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(UndeterminedPhotosActivity.this, UndeterminedPhotosActivity.this.getResources().getString(R.string.image_processing_failure), 0).show();
                            MyProgressUtil.hideProgress();
                            UndeterminedPhotosActivity.this.binding.undeterminedPhotosTop.topNext.setEnabled(true);
                        }
                    });
                    return;
                }
                if (UndeterminedPhotosActivity.this.binding.meiji.isSelected()) {
                    if (!UndeterminedPhotosActivity.this.imageMeiji()) {
                        UndeterminedPhotosActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.6.2
                            @Override // java.lang.Runnable
                            public void run() {
                                MyProgressUtil.hideProgress();
                                UndeterminedPhotosActivity.this.binding.undeterminedPhotosTop.topNext.setEnabled(true);
                                Toast.makeText(UndeterminedPhotosActivity.this, UndeterminedPhotosActivity.this.getResources().getString(R.string.toast34), 0).show();
                            }
                        });
                        return;
                    } else {
                        UndeterminedPhotosActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.6.3
                            @Override // java.lang.Runnable
                            public void run() {
                                MyProgressUtil.hideProgress();
                                UndeterminedPhotosActivity.this.binding.undeterminedPhotosTop.topNext.setEnabled(true);
                                UndeterminedPhotosActivity.this.gotoPrintActivity();
                            }
                        });
                        return;
                    }
                }
                UndeterminedPhotosActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity.6.4
                    @Override // java.lang.Runnable
                    public void run() {
                        MyProgressUtil.hideProgress();
                        UndeterminedPhotosActivity.this.binding.undeterminedPhotosTop.topNext.setEnabled(true);
                        UndeterminedPhotosActivity.this.gotoPrintActivity();
                    }
                });
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void gotoPrintActivity() {
        Log.i("jia", this.mImagelist.toString() + ",mClass" + this.mClass);
        if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            if (this.isHalfSize) {
                if (SavePreviewStateSingleton.getInstance().getIsreplace().booleanValue()) {
                    SavePreviewStateSingleton.getInstance().setBitmapurl(this.mImagelist.get(0).getOriginalData());
                    SavePreviewStateSingleton.getInstance().setBitmapWidth(this.mImagelist.get(0).getWidth());
                    SavePreviewStateSingleton.getInstance().setBitmapHeight(this.mImagelist.get(0).getHeight());
                    ActivityStackManager.getInstance().finishToActivity(HalfLayoutPreviewActivity.class, true);
                    return;
                }
                if (SavePreviewStateSingleton.getInstance().getImageList() != null && this.selectedlist.size() == this.mPhtotList.size()) {
                    Intent intent = new Intent(this, (Class<?>) DocumentLayoutActivity.class);
                    Bundle bundle = new Bundle();
                    bundle.putSerializable("list", SavePreviewStateSingleton.getInstance().getImageList());
                    intent.putExtra("classType", this.mClass);
                    intent.putExtras(bundle);
                    startActivityForResult(intent, 0);
                    return;
                }
                Intent intent2 = new Intent(this, (Class<?>) DocumentLayoutActivity.class);
                Bundle bundle2 = new Bundle();
                bundle2.putSerializable("list", (Serializable) this.mImagelist);
                intent2.putExtra("classType", this.mClass);
                intent2.putExtras(bundle2);
                startActivity(intent2);
                return;
            }
            if (SavePreviewStateSingleton.getInstance().getIsreplace().booleanValue()) {
                SavePreviewStateSingleton.getInstance().setBitmapurl(this.mImagelist.get(0).getOriginalData());
                SavePreviewStateSingleton.getInstance().setBitmapWidth(this.mImagelist.get(0).getWidth());
                SavePreviewStateSingleton.getInstance().setBitmapHeight(this.mImagelist.get(0).getHeight());
                ActivityStackManager.getInstance().finishToActivity(LayoutPreviewActivity.class, true);
                return;
            }
            if (SavePreviewStateSingleton.getInstance().getImageList() != null && this.selectedlist.size() == this.mPhtotList.size()) {
                Intent intent3 = new Intent(this, (Class<?>) DocumentLayoutActivity.class);
                Bundle bundle3 = new Bundle();
                bundle3.putSerializable("list", SavePreviewStateSingleton.getInstance().getImageList());
                intent3.putExtra("classType", this.mClass);
                intent3.putExtras(bundle3);
                startActivityForResult(intent3, 0);
                return;
            }
            Intent intent4 = new Intent(this, (Class<?>) DocumentLayoutActivity.class);
            Bundle bundle4 = new Bundle();
            bundle4.putSerializable("list", (Serializable) this.mImagelist);
            intent4.putExtra("classType", this.mClass);
            intent4.putExtras(bundle4);
            startActivity(intent4);
            return;
        }
        if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            Intent intent5 = new Intent(this, (Class<?>) StencilPrintingActivity.class);
            Bundle bundle5 = new Bundle();
            bundle5.putSerializable("list", (Serializable) this.mImagelist);
            intent5.putExtra("classType", this.mClass);
            intent5.putExtras(bundle5);
            startActivity(intent5);
            return;
        }
        if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
            if (this.isHalfSize) {
                if (SavePuzzlueStateSingleton.getInstance().getIsreplace().booleanValue()) {
                    SavePuzzlueStateSingleton.getInstance().setBitmapurl(this.mImagelist.get(0).getOriginalData());
                    SavePuzzlueStateSingleton.getInstance().setBitmapWidth(this.mImagelist.get(0).getWidth());
                    SavePuzzlueStateSingleton.getInstance().setBitmapHeight(this.mImagelist.get(0).getHeight());
                    ActivityStackManager.getInstance().finishToActivity(PuzzlueHalfActivity.class, true);
                    return;
                }
                if (SavePuzzlueStateSingleton.getInstance().getImageList() != null && this.selectedlist.size() == this.mPhtotList.size()) {
                    Intent intent6 = new Intent(this, (Class<?>) PuzzlueHalfActivity.class);
                    Bundle bundle6 = new Bundle();
                    bundle6.putSerializable(RtspHeaders.Values.URL, SavePuzzlueStateSingleton.getInstance().getImageList());
                    bundle6.putSerializable("listUrl", SavePuzzlueStateSingleton.getInstance().getImageList());
                    intent6.putExtra("diff", "0");
                    intent6.putExtra("classType", this.mClass);
                    intent6.putExtra("puzzlenum", this.mPuzzleNumber);
                    intent6.putExtra("themeId", this.themeId);
                    intent6.putExtras(bundle6);
                    startActivityForResult(intent6, 0);
                    return;
                }
                Intent intent7 = new Intent(this, (Class<?>) PuzzlueHalfActivity.class);
                Bundle bundle7 = new Bundle();
                bundle7.putSerializable(RtspHeaders.Values.URL, (Serializable) this.mImagelist);
                bundle7.putSerializable("listUrl", (Serializable) this.mImagelist);
                intent7.putExtra("diff", "0");
                intent7.putExtra("classType", this.mClass);
                intent7.putExtra("puzzlenum", this.mPuzzleNumber);
                intent7.putExtra("themeId", this.themeId);
                intent7.putExtras(bundle7);
                startActivityForResult(intent7, 0);
                return;
            }
            if (SavePuzzlueStateSingleton.getInstance().getIsreplace().booleanValue()) {
                SavePuzzlueStateSingleton.getInstance().setBitmapurl(this.mImagelist.get(0).getOriginalData());
                SavePuzzlueStateSingleton.getInstance().setBitmapWidth(this.mImagelist.get(0).getWidth());
                SavePuzzlueStateSingleton.getInstance().setBitmapHeight(this.mImagelist.get(0).getHeight());
                ActivityStackManager.getInstance().finishToActivity(PuzzlueActivity.class, true);
                return;
            }
            if (SavePuzzlueStateSingleton.getInstance().getImageList() != null && this.selectedlist.size() == this.mPhtotList.size()) {
                Intent intent8 = new Intent(this, (Class<?>) PuzzlueActivity.class);
                Bundle bundle8 = new Bundle();
                bundle8.putSerializable(RtspHeaders.Values.URL, SavePuzzlueStateSingleton.getInstance().getImageList());
                bundle8.putSerializable("listUrl", SavePuzzlueStateSingleton.getInstance().getImageList());
                intent8.putExtra("diff", "0");
                intent8.putExtra("classType", this.mClass);
                intent8.putExtra("puzzlenum", this.mPuzzleNumber);
                intent8.putExtra("themeId", this.themeId);
                intent8.putExtras(bundle8);
                startActivityForResult(intent8, 0);
                return;
            }
            Intent intent9 = new Intent(this, (Class<?>) PuzzlueActivity.class);
            Bundle bundle9 = new Bundle();
            bundle9.putSerializable(RtspHeaders.Values.URL, (Serializable) this.mImagelist);
            bundle9.putSerializable("listUrl", (Serializable) this.mImagelist);
            intent9.putExtra("diff", "0");
            intent9.putExtra("classType", this.mClass);
            intent9.putExtra("puzzlenum", this.mPuzzleNumber);
            intent9.putExtra("themeId", this.themeId);
            intent9.putExtras(bundle9);
            startActivityForResult(intent9, 0);
            return;
        }
        if (FunctionConstant.NormalPrint.equals(this.mClass)) {
            Intent intent10 = new Intent(this, (Class<?>) PrintPreViewActivity.class);
            Bundle bundle10 = new Bundle();
            bundle10.putSerializable("list", (Serializable) this.mImagelist);
            bundle10.putSerializable("integerlist", (Serializable) this.IntegerList);
            List<String> list = this.DateList;
            if (list != null) {
                bundle10.putSerializable("datelist", (Serializable) list);
            }
            intent10.putExtras(bundle10);
            intent10.putExtra("classType", this.mClass);
            intent10.putExtra(SDAlbumDetail.print_type_key, this.print_type);
            startActivity(intent10);
            return;
        }
        Intent intent11 = new Intent(this, (Class<?>) PrintPreViewActivity.class);
        Bundle bundle11 = new Bundle();
        bundle11.putSerializable("list", (Serializable) this.mImagelist);
        bundle11.putSerializable("integerlist", (Serializable) this.IntegerList);
        List<String> list2 = this.DateList;
        if (list2 != null) {
            bundle11.putSerializable("datelist", (Serializable) list2);
        }
        intent11.putExtras(bundle11);
        intent11.putExtra("classType", this.mClass);
        intent11.putExtra(SDAlbumDetail.print_type_key, this.print_type);
        startActivity(intent11);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean imageMeiji() {
        for (int i = 0; i < this.mImagelist.size(); i++) {
            String originalData = this.mImagelist.get(i).getOriginalData();
            if (originalData == null || (originalData != null && originalData.equals(""))) {
                ToastUtil.showToast(this, getResources().getString(R.string.toast60));
                return false;
            }
            String meijiImage = ImagePrepress.meijiImage(this, originalData);
            if (meijiImage != null && !meijiImage.equals("")) {
                this.mImagelist.get(i).setOriginalData(meijiImage);
            } else {
                Log.e(this.TAG, meijiImage + ", meiji failed，file size=" + this.mImagelist.get(i).getWidth() + "x" + this.mImagelist.get(i).getHeight());
                return false;
            }
        }
        return true;
    }

    private int getCopies() {
        int i = 0;
        for (int i2 = 0; i2 < this.IntegerList.size(); i2++) {
            i += this.IntegerList.get(i2).intValue();
        }
        return i;
    }

    public void mBackClick(View view) {
        if (LocalImageHelper.getInstance() != null && LocalImageHelper.getInstance().getCheckedItems() != null) {
            LocalImageHelper.getInstance().getCheckedItems().clear();
        }
        if (SDImageHelper.getInstance() != null && SDImageHelper.getInstance().getCheckedItems() != null) {
            SDImageHelper.getInstance().getCheckedItems().clear();
        }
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

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        Log.d("bing", "onActivityResult");
        if (i2 == -1 && intent != null && i == 0) {
            this.mImagelist = (List) intent.getSerializableExtra("list");
            int size = this.selectedlist.size();
            if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
                ArrayList<LocalFile> imageList = SavePuzzlueStateSingleton.getInstance().getImageList();
                for (int i3 = 0; i3 < size; i3++) {
                    if (imageList != null) {
                        LocalFile localFile = this.mImagelist.get(i3);
                        String originalData = this.mPhtotList.get(this.selectedlist.get(i3).intValue()).getOriginalData();
                        for (int i4 = 0; i4 < imageList.size(); i4++) {
                            if (imageList.get(i4).getOriginalData().equals(originalData)) {
                                imageList.set(i4, localFile);
                            }
                        }
                    }
                    this.mPhtotList.set(this.selectedlist.get(i3).intValue(), this.mImagelist.get(i3));
                }
            } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
                ArrayList<LocalFile> imageList2 = SavePreviewStateSingleton.getInstance().getImageList();
                for (int i5 = 0; i5 < size; i5++) {
                    if (imageList2 != null) {
                        LocalFile localFile2 = this.mImagelist.get(i5);
                        String originalData2 = this.mPhtotList.get(this.selectedlist.get(i5).intValue()).getOriginalData();
                        for (int i6 = 0; i6 < imageList2.size(); i6++) {
                            if (imageList2.get(i6).getOriginalData().equals(originalData2)) {
                                imageList2.set(i6, localFile2);
                            }
                        }
                    }
                    this.mPhtotList.set(this.selectedlist.get(i5).intValue(), this.mImagelist.get(i5));
                }
            } else {
                for (int i7 = 0; i7 < size; i7++) {
                    this.mPhtotList.set(this.selectedlist.get(i7).intValue(), this.mImagelist.get(i7));
                }
            }
            this.photoAdapter.setData(this.mPhtotList);
        }
    }

    public void addSelected(int i) {
        List<Integer> list = this.Intergerlist;
        if (list != null && list.size() > 0) {
            this.copies += this.Intergerlist.get(i).intValue();
            this.binding.printCopies.setText(String.valueOf(this.copies));
        }
        this.selectedlist.add(Integer.valueOf(i));
        if (this.Intergerlist.size() == this.selectedlist.size()) {
            this.binding.selectAll.setSelected(true);
        }
        resetAddandReduceButton();
    }

    public void removeSelected(Integer num) {
        this.selectedlist.remove(num);
        this.binding.selectAll.setSelected(false);
        List<Integer> list = this.Intergerlist;
        if (list != null && list.size() > 0) {
            this.copies -= this.Intergerlist.get(num.intValue()).intValue();
            this.binding.printCopies.setText(String.valueOf(this.copies));
        }
        resetAddandReduceButton();
    }

    private void resetAddandReduceButton() {
        if (this.selectedlist.size() == 1) {
            int i = this.copies;
            if (i == 20) {
                this.binding.add.setImageResource(R.mipmap.edit_add_gray);
                this.binding.reduce.setImageResource(R.mipmap.reduce);
                return;
            } else if (i == 1) {
                this.binding.add.setImageResource(R.mipmap.edit_add);
                this.binding.reduce.setImageResource(R.mipmap.reduce_gray);
                return;
            } else if (i == 0) {
                this.binding.add.setImageResource(R.mipmap.edit_add_gray);
                this.binding.reduce.setImageResource(R.mipmap.reduce_gray);
                return;
            } else {
                this.binding.add.setImageResource(R.mipmap.edit_add);
                this.binding.reduce.setImageResource(R.mipmap.reduce);
                return;
            }
        }
        this.binding.add.setImageResource(R.mipmap.edit_add_gray);
        this.binding.reduce.setImageResource(R.mipmap.reduce_gray);
    }

    public boolean isItemSelected(int i) {
        return this.selectedlist.contains(Integer.valueOf(i));
    }

    /* loaded from: classes.dex */
    private class MeijiOnChangedListen implements CompoundButton.OnCheckedChangeListener {
        private MeijiOnChangedListen() {
        }

        @Override // android.widget.CompoundButton.OnCheckedChangeListener
        public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
            UndeterminedPhotosActivity undeterminedPhotosActivity = UndeterminedPhotosActivity.this;
            undeterminedPhotosActivity.setI2Button(undeterminedPhotosActivity.mClass, z);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    private boolean getOriginalImage() {
        MyProgressUtil.showProgress(this);
        this.mImagelist.clear();
        this.originalJob.clear();
        this.phPrinterManager.stopCommand();
        LocalImageHelper.getInstance().setResultOk(true);
        while (this.selectJob.size() > 0 && this.selectJob.get(0).getPhotoPath() != null && !this.selectJob.get(0).getPhotoPath().equals("")) {
            this.originalJob.add(this.selectJob.get(0));
            this.selectJob.remove(0);
        }
        if (this.selectJob.size() > 0) {
            this.phPrinterManager.restart();
            this.phPrinterManager.getOriginalImage(this.selectJob.get(0));
        } else {
            originalJobToFile(this.originalJob);
            this.phPrinterManager.stopCommand();
            preJobToPrint();
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void originalJobToFile(List<Job> list) {
        if (list == null) {
            return;
        }
        for (Job job : list) {
            if (job.getPhotoPath() != null && (job.getPhotoPath() == null || !job.getPhotoPath().equals(""))) {
                LocalFile localFile = new LocalFile();
                localFile.setOriginalData(job.getPhotoPath());
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(job.getPhotoPath(), options);
                localFile.setWidth(options.outWidth);
                localFile.setHeight(options.outHeight);
                localFile.setOrientation(0);
                this.mImagelist.add(localFile);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class PrintCallBack implements ICommand.IAlbum {
        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onCheckSdCardPlugged(Job job, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onCleanDone() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onEjectPaperJamDone() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onErrorResponse(ICommand.Error error, String str) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IList
        public void onFetchImageRatio(float f) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IAlbum
        public void onGetAlbumIdListFinished(ArrayList<Job> arrayList) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IAlbum
        public void onGetAlbumInfoFinished(Job job) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetInfoResult(BasicCommand.InfoType infoType, String str) {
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
        public void onRecoveryFinished(Job job) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onSendPhotoFinished(int i, ICommand.Error error) {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IBasic
        public void onShowWaitingDialog(boolean z) {
        }

        private PrintCallBack() {
        }

        @Override // com.hiti.printerprotocol.printercommand.ICommand.IPrinter
        public void onGetOriginalImageFinished(Job job) {
            Log.d(UndeterminedPhotosActivity.this.TAG, "get original image finished ");
            ((Job) UndeterminedPhotosActivity.this.selectJob.get(0)).setPhotoPath(job.getPhotoPath());
            ((Job) UndeterminedPhotosActivity.this.selectJob.get(0)).setThumbnailPath(job.getThumbnailPath());
            UndeterminedPhotosActivity.this.originalJob.add(job);
            UndeterminedPhotosActivity.this.selectJob.remove(job);
            if (UndeterminedPhotosActivity.this.selectJob.size() > 0) {
                UndeterminedPhotosActivity.this.phPrinterManager.getOriginalImage((Job) UndeterminedPhotosActivity.this.selectJob.get(0));
                return;
            }
            UndeterminedPhotosActivity undeterminedPhotosActivity = UndeterminedPhotosActivity.this;
            undeterminedPhotosActivity.originalJobToFile(undeterminedPhotosActivity.originalJob);
            UndeterminedPhotosActivity.this.phPrinterManager.stopCommand();
            UndeterminedPhotosActivity.this.preJobToPrint();
        }
    }

    @Override // android.app.Activity, android.content.ComponentCallbacks2
    public void onTrimMemory(int i) {
        super.onTrimMemory(i);
    }

    private void toNextPage() {
        String str;
        String str2;
        String str3;
        this.mImagelist.clear();
        if (this.binding.meiji.isSelected()) {
            if (this.mClass.equals(FunctionConstant.NormalPrint)) {
                str3 = "normalprint";
            } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
                str3 = "identificationphotoprint";
            } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
                str3 = "templateprint";
            } else {
                str3 = this.mClass.equals(FunctionConstant.PuzzlePrint) ? "puzzleprint" : "quickprint";
            }
            SubmitMTAKVEvent(str3, "name", "富士修正");
        }
        if (this.binding.meiji.isSelected() && this.mClass.equals(FunctionConstant.QuickPrint) && (str2 = this.print_type) != null && str2.equals(SDAlbumDetail.print_type_value)) {
            this.selectJob.clear();
            Iterator<Integer> it = this.selectedlist.iterator();
            while (it.hasNext()) {
                this.selectJob.add(this.jobList.get(it.next().intValue()));
            }
            getOriginalImage();
            return;
        }
        if (!this.binding.meiji.isSelected() && this.mClass.equals(FunctionConstant.QuickPrint) && (str = this.print_type) != null && str.equals(SDAlbumDetail.print_type_value)) {
            this.selectJob.clear();
            Iterator<Integer> it2 = this.selectedlist.iterator();
            while (it2.hasNext()) {
                this.selectJob.add(this.jobList.get(it2.next().intValue()));
            }
            this.mImagelist.clear();
            for (Integer num : this.selectedlist) {
                LocalFile localFile = new LocalFile();
                localFile.setDate(this.mPhtotList.get(num.intValue()).getDate());
                localFile.setOrientation(this.mPhtotList.get(num.intValue()).getOrientation());
                localFile.setOriginalData(this.mPhtotList.get(num.intValue()).getOriginalData());
                localFile.setHeight(this.mPhtotList.get(num.intValue()).getHeight());
                localFile.setWidth(this.mPhtotList.get(num.intValue()).getWidth());
                localFile.setAction(this.mPhtotList.get(num.intValue()).getAction());
                this.mImagelist.add(localFile);
            }
            this.binding.undeterminedPhotosTop.topNext.setEnabled(true);
            MyProgressUtil.hideProgress();
            Intent intent = new Intent(this, (Class<?>) PrintPreViewActivity.class);
            Bundle bundle = new Bundle();
            bundle.putSerializable("joblist", new Gson().toJson(this.selectJob));
            bundle.putSerializable("list", (Serializable) this.mImagelist);
            bundle.putSerializable("integerlist", (Serializable) this.IntegerList);
            List<String> list = this.DateList;
            if (list != null) {
                bundle.putSerializable("datelist", (Serializable) list);
            }
            intent.putExtras(bundle);
            intent.putExtra("classType", this.mClass);
            intent.putExtra(SDAlbumDetail.print_type_key, this.print_type);
            startActivity(intent);
            return;
        }
        for (Integer num2 : this.selectedlist) {
            LocalFile localFile2 = new LocalFile();
            localFile2.setDate(this.mPhtotList.get(num2.intValue()).getDate());
            localFile2.setOrientation(this.mPhtotList.get(num2.intValue()).getOrientation());
            localFile2.setOriginalData(this.mPhtotList.get(num2.intValue()).getOriginalData());
            localFile2.setHeight(this.mPhtotList.get(num2.intValue()).getHeight());
            localFile2.setWidth(this.mPhtotList.get(num2.intValue()).getWidth());
            localFile2.setAction(this.mPhtotList.get(num2.intValue()).getAction());
            this.mImagelist.add(localFile2);
        }
        preJobToPrint();
    }
}
