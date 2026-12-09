package com.asdc.fushi.ui.majorfunction;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivityPrintBinding;
import com.asdc.fushi.opencv.OpencvConvert;
import com.asdc.fushi.print.hiti.ErrorCheck;
import com.asdc.fushi.print.hiti.ImagePrepress;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.asdc.fushi.ui.MainActivity;
import com.asdc.fushi.ui.adapter.PrintAdapter;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.sdcardprint.SDAlbumDetail;
import com.asdc.fushi.ui.setting.CleanModeActivity;
import com.asdc.fushi.ui.template.BitmapSingleton;
import com.asdc.fushi.utils.DataCleanManager;
import com.asdc.fushi.utils.DateUtil;
import com.asdc.fushi.utils.FileUtils;
import com.asdc.fushi.utils.ImageUtils;
import com.asdc.fushi.utils.ShareDataLocal;
import com.asdc.fushi.utils.SharedPreferencesUtils;
import com.asdc.fushi.utils.StringUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.hiti.printerprotocol.WirelessType;
import com.hiti.printerprotocol.printercommand.Job;
import com.hiti.printerprotocol.request.HitiPPR_PaperJamRun;
import com.hiti.printerprotocol.request.HitiPPR_PrinterCommand;
import com.hiti.printerprotocol.utility.IMobile;
import com.hiti.printerprotocol.utility.ISDcard;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;

/* loaded from: classes.dex */
public class PrintActivity extends BaseActivity implements View.OnClickListener, RadioGroup.OnCheckedChangeListener {
    public static String photoListKey = "photoListKey";
    private String ProductName;
    ActivityPrintBinding binding;
    private ArrayList<Integer> copiesList;
    private List joblist;
    private String jobstring;
    private ShareDataLocal local;
    PrintAdapter mAdapter;
    private String mClass;
    private ArrayList<String> mDateList;
    private List<LocalFile> mImageList;
    private ArrayList<String> mlist;
    PHPrinterManager phPrinterManager;
    PrintMobileCallbacks printIMobileCallback;
    PrintSDCallbacks printSDCallbacks;
    private String print_type;
    private Properties prop;
    int totalcopies;
    String TAG = "PrintActivity";
    int copies = 1;
    private boolean isText = false;
    private boolean isHOD = false;
    private boolean isAddDate = false;
    private boolean isPrinterPrepared = false;
    private final Object printLock = new Object();
    private int printedNum = 0;
    private boolean isPrinting = false;
    private boolean isSendingStatusUpdata = false;
    private int curPrintFinishedIndex = 0;
    private int mImageListCount = 0;
    List<byte[]> imageDataList = null;
    private Handler handler = new Handler() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.5
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            try {
                PrintActivity.this.printTemplateByteImage();
            } catch (Exception e) {
                Log.i("jia", e.getMessage().toString());
                PrintActivity printActivity = PrintActivity.this;
                ToastUtil.showToast(printActivity, printActivity.getString(R.string.image_processing_failure));
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().addFlags(128);
        this.binding = (ActivityPrintBinding) DataBindingUtil.setContentView(this, R.layout.activity_print);
        this.mImageList = (List) getIntent().getSerializableExtra("list");
        this.mDateList = getIntent().getStringArrayListExtra("datelist");
        this.copiesList = getIntent().getIntegerArrayListExtra("integerlist");
        String stringExtra = getIntent().getStringExtra("joblist");
        this.jobstring = stringExtra;
        if (stringExtra != null && !stringExtra.isEmpty()) {
            this.joblist = (List) new Gson().fromJson(this.jobstring, new TypeToken<List<Job>>() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.1
            }.getType());
        }
        this.mClass = getIntent().getStringExtra("classType");
        this.phPrinterManager = PHPrinterManager.getInstance(this);
        ShareDataLocal shareDataLocal = ShareDataLocal.getInstance(this);
        this.local = shareDataLocal;
        this.ProductName = shareDataLocal.getSerialNumber();
        this.print_type = getIntent().getStringExtra(SDAlbumDetail.print_type_key);
        getPathList();
        initView();
        this.prop = new Properties();
    }

    private void getPathList() {
        this.mlist = new ArrayList<>();
        Iterator<LocalFile> it = this.mImageList.iterator();
        while (it.hasNext()) {
            this.mlist.add(it.next().getOriginalData());
        }
    }

    private void setGridView() {
        int size = this.mlist.size();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        float f = displayMetrics.density;
        this.binding.printList.setLayoutParams(new LinearLayout.LayoutParams((int) (size * 104 * f), -1));
        this.binding.printList.setColumnWidth((int) (100 * f));
        this.binding.printList.setHorizontalSpacing(5);
        this.binding.printList.setStretchMode(0);
        this.binding.printList.setNumColumns(size);
        this.binding.printList.setAdapter((ListAdapter) this.mAdapter);
        this.binding.printState.setText(R.string.notprint);
    }

    private void initView() {
        this.totalcopies = 0;
        for (int i = 0; i < this.copiesList.size(); i++) {
            this.totalcopies += this.copiesList.get(i).intValue();
        }
        this.mImageListCount = this.mImageList.size();
        this.binding.print.setOnClickListener(this);
        this.binding.printTop.topRight.setOnClickListener(this);
        this.binding.add.setOnClickListener(this);
        this.binding.reduce.setOnClickListener(this);
        this.binding.photoSurface.setOnCheckedChangeListener(this);
        this.binding.fine.setOnClickListener(this);
        this.binding.normal.setOnClickListener(this);
        this.binding.fineQualityExplainImage.setOnClickListener(this);
        this.binding.printTop.topTitle.setText(R.string.print);
        this.binding.printTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PrintActivity.this.mBackClick(view);
            }
        });
        this.binding.printSheetsText.setText(String.valueOf(this.mImageListCount));
        this.binding.totalFiles.setText(String.valueOf(this.mImageListCount));
        this.binding.totalSheets.setText(String.valueOf(this.totalcopies));
        this.binding.sendSheets.setText("0/" + this.binding.totalSheets.getText().toString());
        setGridView();
        initShow();
        String str = this.print_type;
        if (str != null && str.equals(SDAlbumDetail.print_type_value)) {
            this.binding.addDateLayout.setVisibility(8);
        } else {
            this.binding.addDateButton.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    PrintActivity.this.binding.addDateButton.setSelected(!PrintActivity.this.binding.addDateButton.isSelected());
                    PrintActivity printActivity = PrintActivity.this;
                    printActivity.isAddDate = printActivity.binding.addDateButton.isSelected();
                }
            });
        }
    }

    private void initShow() {
        if (this.mClass.equals(FunctionConstant.QuickPrint)) {
            this.binding.scrollViewLayout.setVisibility(0);
            this.binding.scrollViewLayoutDivide.setVisibility(0);
            this.binding.printList.setVisibility(0);
            this.binding.quickPrintSettings.setVisibility(0);
        } else if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            this.binding.scrollViewLayout.setVisibility(0);
            this.binding.scrollViewLayoutDivide.setVisibility(0);
            this.binding.printList.setVisibility(0);
            this.binding.quickPrintSettings.setVisibility(8);
            this.binding.generalFiles.setVisibility(0);
        } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            this.binding.scrollViewLayout.setVisibility(8);
            this.binding.scrollViewLayoutDivide.setVisibility(8);
            this.binding.printList.setVisibility(0);
            this.binding.quickPrintSettings.setVisibility(0);
            this.binding.addDateLayout.setVisibility(8);
        } else {
            this.binding.scrollViewLayout.setVisibility(8);
            this.binding.scrollViewLayoutDivide.setVisibility(8);
            this.binding.printList.setVisibility(0);
            this.binding.quickPrintSettings.setVisibility(0);
            this.binding.addDateLayout.setVisibility(8);
        }
        this.mAdapter = new PrintAdapter(this, this.mlist, this.copiesList, this.mClass);
        String str = this.print_type;
        if (str != null && str.equals(SDAlbumDetail.print_type_value)) {
            this.mAdapter.isUriPath = false;
        }
        this.binding.printList.setAdapter((ListAdapter) this.mAdapter);
    }

    public void CancelSelect(int i) {
        if (i == 0 && this.mlist.size() == 1) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast73));
            return;
        }
        this.mImageList.remove(i);
        this.mlist.remove(i);
        this.copiesList.remove(i);
        initView();
        this.mAdapter.setData(this.mlist, this.copiesList);
        if (20 - this.totalcopies >= this.mImageListCount) {
            this.binding.add.setImageResource(R.mipmap.edit_add);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void resetViewEnable(boolean z) {
        this.isPrinting = z;
        if (z) {
            this.binding.smooth.setEnabled(false);
            this.binding.fine.setEnabled(false);
            this.binding.normal.setEnabled(false);
            this.binding.suede.setEnabled(false);
            this.binding.print.setEnabled(false);
            this.binding.add.setEnabled(false);
            this.binding.reduce.setEnabled(false);
            this.binding.addDateButton.setEnabled(false);
            this.binding.printList.setEnabled(false);
            this.binding.fineQualityExplainImage.setEnabled(false);
            this.mAdapter.setEdit(false);
            return;
        }
        this.binding.smooth.setEnabled(true);
        this.binding.fine.setEnabled(true);
        this.binding.normal.setEnabled(true);
        this.binding.suede.setEnabled(true);
        this.binding.print.setEnabled(true);
        this.binding.add.setEnabled(true);
        this.binding.reduce.setEnabled(true);
        this.binding.addDateButton.setEnabled(true);
        this.binding.printList.setEnabled(true);
        this.binding.fineQualityExplainImage.setEnabled(true);
        this.mAdapter.setEdit(true);
    }

    public void mBackClick(View view) {
        if (this.isPrinting) {
            ToastUtil.showToast(this, getString(R.string.printing));
        } else {
            finish();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteHistoryPicture() {
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.3
            @Override // java.lang.Runnable
            public void run() {
                DataCleanManager.clearAllCache(PrintActivity.this.getApplicationContext());
            }
        }).start();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        return i == 4 && this.isPrinting;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int i = 0;
        switch (view.getId()) {
            case R.id.add /* 2131296318 */:
                this.binding.reduce.setImageResource(R.mipmap.reduce);
                if ((this.copies + 1) * this.mlist.size() > 20) {
                    this.binding.add.setImageResource(R.mipmap.edit_add2);
                    ToastUtil.showToast(this, getResources().getString(R.string.toast16));
                    return;
                }
                this.copies++;
                this.binding.printCopiesText.setText(String.valueOf(this.copies));
                while (i < this.copiesList.size()) {
                    this.copiesList.set(i, Integer.valueOf(this.copies));
                    i++;
                }
                this.mAdapter.setData(this.mlist, this.copiesList);
                this.totalcopies = this.copies * this.mlist.size();
                this.binding.totalSheets.setText(String.valueOf(this.totalcopies));
                this.binding.sendSheets.setText("0/" + this.binding.totalSheets.getText().toString());
                if (this.mImageListCount + this.totalcopies > 20) {
                    this.binding.add.setImageResource(R.mipmap.edit_add2);
                    return;
                }
                return;
            case R.id.fine /* 2131296500 */:
                this.binding.normal.setChecked(false);
                this.binding.fine.setChecked(true);
                this.isHOD = true;
                return;
            case R.id.fine_quality_explain_image /* 2131296501 */:
                hodComplainDialog();
                return;
            case R.id.normal /* 2131296655 */:
                this.binding.fine.setChecked(false);
                this.binding.normal.setChecked(true);
                this.isHOD = false;
                return;
            case R.id.print /* 2131296698 */:
                this.prop.setProperty("printStartTime", DateUtil.getCurrentDateHourMinit());
                resetViewEnable(true);
                startPrint();
                return;
            case R.id.reduce /* 2131296736 */:
                this.binding.add.setImageResource(R.mipmap.edit_add);
                int i2 = this.copies;
                if (i2 - 1 != 0) {
                    this.copies = i2 - 1;
                } else {
                    this.binding.reduce.setImageResource(R.mipmap.reduce2);
                    ToastUtil.showToast(this, getResources().getString(R.string.toast17));
                }
                this.binding.printCopiesText.setText(String.valueOf(this.copies));
                while (i < this.copiesList.size()) {
                    this.copiesList.set(i, Integer.valueOf(this.copies));
                    i++;
                }
                this.mAdapter.setData(this.mlist, this.copiesList);
                this.totalcopies = this.copies * this.mlist.size();
                this.binding.totalSheets.setText(String.valueOf(this.totalcopies));
                this.binding.sendSheets.setText("0/" + this.binding.totalSheets.getText().toString());
                return;
            case R.id.top_right /* 2131296873 */:
                printCancleDialog();
                return;
            default:
                return;
        }
    }

    private void hodComplainDialog() {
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
        textView.setText(R.string.fine_quality_complain);
        dialog.setContentView(inflate);
        if (!isFinishing()) {
            dialog.show();
        }
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
            attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
            attributes.height = -2;
            dialog.getWindow().setAttributes(attributes);
        }
    }

    @Override // android.widget.RadioGroup.OnCheckedChangeListener
    public void onCheckedChanged(RadioGroup radioGroup, int i) {
        switch (i) {
            case R.id.fine /* 2131296500 */:
                this.isHOD = true;
                return;
            case R.id.normal /* 2131296655 */:
                this.isHOD = false;
                return;
            case R.id.smooth /* 2131296779 */:
                this.isText = false;
                return;
            case R.id.suede /* 2131296814 */:
                this.isText = true;
                return;
            default:
                return;
        }
    }

    private void startPrint() {
        List list;
        String str;
        this.printedNum = 0;
        this.isSendingStatusUpdata = false;
        this.totalcopies = 0;
        for (int i = 0; i < this.copiesList.size(); i++) {
            this.totalcopies += this.copiesList.get(i).intValue();
        }
        this.mImageListCount = this.mImageList.size();
        this.binding.totalSheets.setText(String.valueOf(this.totalcopies));
        this.binding.sendSheets.setText(this.printedNum + "/" + this.binding.totalSheets.getText().toString());
        this.binding.printSheetsText.setText(String.valueOf(this.mImageListCount));
        this.binding.totalFiles.setText(String.valueOf(this.mImageListCount));
        if (this.mlist.size() == 0 || StringUtil.isEmpty(this.mlist.toString())) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast8));
            resetViewEnable(false);
            return;
        }
        this.phPrinterManager.stopCommand();
        this.phPrinterManager.restart();
        String str2 = this.mClass;
        if (str2 != null && str2.equals(FunctionConstant.QuickPrint) && (list = this.joblist) != null && list.size() > 0 && (str = this.print_type) != null && str.equals(SDAlbumDetail.print_type_value)) {
            ArrayList<String> arrayList = this.mlist;
            if (arrayList == null || arrayList.size() <= 0) {
                return;
            }
            startPrintPhotoFromSD(this.mlist);
            return;
        }
        String str3 = this.mClass;
        if (str3 != null && str3.equals(FunctionConstant.TemplatePrint)) {
            if (BitmapSingleton.getInstance().isExistNull()) {
                Toast.makeText(this, R.string.toast57, 1).show();
                resetViewEnable(false);
                return;
            } else {
                this.handler.sendEmptyMessage(0);
                return;
            }
        }
        generateByteImage();
        synchronized (this.printLock) {
            startPrintPhotoFromMobleByByte();
            this.isPrinterPrepared = true;
            this.printLock.notify();
        }
    }

    private void startPrintPhotoFromSD(ArrayList<String> arrayList) {
        this.printSDCallbacks = new PrintSDCallbacks();
        ArrayList<Job> selectedJobs = getSelectedJobs(arrayList);
        if (selectedJobs == null) {
            resetViewEnable(false);
        } else {
            if (selectedJobs.size() == 1) {
                this.phPrinterManager.printPhotoFromSDCard(selectedJobs.get(0), 1, this.isText, this.isHOD, this.printSDCallbacks);
                return;
            }
            ArrayList<Integer> arrayList2 = new ArrayList<>();
            arrayList2.addAll(this.copiesList);
            this.phPrinterManager.printPhotoFromSDCard(selectedJobs, arrayList2, this.isText, this.isHOD, this.printSDCallbacks);
        }
    }

    private ArrayList<Job> getSelectedJobs(ArrayList<String> arrayList) {
        String photoPath;
        ArrayList<Job> arrayList2 = new ArrayList<>();
        Iterator<Job> it = SDAlbumDetail.thumbList.iterator();
        while (it.hasNext()) {
            Job next = it.next();
            Iterator<String> it2 = arrayList.iterator();
            while (it2.hasNext()) {
                String next2 = it2.next();
                if (next.getThumbnailPath() != null) {
                    photoPath = next.getThumbnailPath();
                } else {
                    photoPath = next.getPhotoPath();
                }
                if (photoPath != null && photoPath.equals(next2)) {
                    arrayList2.add(next);
                }
            }
        }
        return arrayList2;
    }

    private void startPrintPhotoFromMoble(ArrayList<String> arrayList) {
        Log.i(this.TAG, "printing......");
        PrintMobileCallbacks printMobileCallbacks = new PrintMobileCallbacks();
        if (arrayList != null && arrayList.size() == 1) {
            String realFilePath = getRealFilePath(this, Uri.parse(arrayList.get(0)));
            if (!new File(realFilePath).exists()) {
                Toast.makeText(this, "failed,no picture", 0).show();
                resetViewEnable(false);
                return;
            } else {
                if (this.phPrinterManager.printPhotoFromMobile(realFilePath, this.copiesList.get(0).intValue(), this.isText, this.isHOD, printMobileCallbacks)) {
                    return;
                }
                Toast.makeText(this, "print failed", 0).show();
                resetViewEnable(false);
                return;
            }
        }
        if (arrayList != null && arrayList.size() > 1) {
            ArrayList<String> arrayList2 = new ArrayList<>();
            for (int i = 0; i < arrayList.size(); i++) {
                arrayList2.add(getRealFilePath(this, Uri.parse(arrayList.get(i))));
            }
            this.phPrinterManager.printPhotoFromMobile(arrayList2, this.copiesList, this.isText, this.isHOD, printMobileCallbacks);
            return;
        }
        Toast.makeText(this, "you must seclec picture firstly", 0).show();
        resetViewEnable(false);
    }

    private void startPrintPhotoFromMobleByByte() {
        Log.i(this.TAG, "printing......");
        ArrayList<String> arrayList = this.mlist;
        if (arrayList != null && arrayList.size() > 0) {
            PrintMobileCallbacks printMobileCallbacks = new PrintMobileCallbacks();
            byte[] creatStandardImage = ImagePrepress.creatStandardImage(this, this.mImageList.get(0).getOriginalData(), this.mImageList.get(0).getDate(), this.isAddDate, this.mImageList.get(0).getAction());
            if (creatStandardImage == null) {
                Toast.makeText(this, R.string.toast31, 0).show();
                resetViewEnable(false);
                return;
            } else {
                this.phPrinterManager.printPhotoFromMobileByByte(creatStandardImage, this.copiesList.get(0).intValue(), this.isText, this.isHOD, printMobileCallbacks);
                return;
            }
        }
        Toast.makeText(this, R.string.toast33, 0).show();
        resetViewEnable(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void printTemplateByteImage() {
        Bitmap combineTwoBitmap;
        int size = BitmapSingleton.getInstance().getBitmapList().size();
        if (this.imageDataList == null) {
            this.imageDataList = new ArrayList();
            int i = 0;
            Bitmap bitmap = null;
            while (i < size) {
                Bitmap uniformScaleForAll = OpencvConvert.uniformScaleForAll(BitmapSingleton.getInstance().getBitmap(i), 1212.0f, 1818.0f);
                if (uniformScaleForAll.getWidth() > uniformScaleForAll.getHeight()) {
                    combineTwoBitmap = ImageUtils.combineTwoBitmap(1818, 1280, (1818 - uniformScaleForAll.getWidth()) / 2, (1280 - uniformScaleForAll.getHeight()) / 2, uniformScaleForAll);
                } else {
                    combineTwoBitmap = ImageUtils.combineTwoBitmap(1280, 1818, (1280 - uniformScaleForAll.getWidth()) / 2, (1818 - uniformScaleForAll.getHeight()) / 2, uniformScaleForAll);
                }
                if (uniformScaleForAll != null && !uniformScaleForAll.isRecycled()) {
                    uniformScaleForAll.recycle();
                }
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                combineTwoBitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream);
                byte[] byteArray = byteArrayOutputStream.toByteArray();
                if (byteArray == null || byteArray.length < 1) {
                    runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.6
                        @Override // java.lang.Runnable
                        public void run() {
                            Toast.makeText(PrintActivity.this, R.string.toast57, 1).show();
                            PrintActivity.this.resetViewEnable(false);
                        }
                    });
                    return;
                } else {
                    this.imageDataList.add(byteArray);
                    i++;
                    bitmap = combineTwoBitmap;
                }
            }
            if (bitmap != null && !bitmap.isRecycled()) {
                bitmap.recycle();
            }
        }
        this.phPrinterManager.printPhotoFromMobileByByte(this.imageDataList, this.copies, this.isText, this.isHOD, new PrintMobileCallbacks());
    }

    private void generateByteImage() {
        new Thread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.7
            @Override // java.lang.Runnable
            public void run() {
                Looper.prepare();
                synchronized (PrintActivity.this.printLock) {
                    if (!PrintActivity.this.isPrinterPrepared) {
                        try {
                            PrintActivity.this.printLock.wait();
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                            try {
                                Thread.sleep(300L);
                            } catch (InterruptedException e2) {
                                e2.printStackTrace();
                            }
                        }
                    }
                    for (int i = 1; i < PrintActivity.this.mImageListCount; i++) {
                        PrintActivity printActivity = PrintActivity.this;
                        PrintActivity.this.phPrinterManager.addPhotoToPrintSend(ImagePrepress.creatStandardImage(printActivity, ((LocalFile) printActivity.mImageList.get(i)).getOriginalData(), ((LocalFile) PrintActivity.this.mImageList.get(i)).getDate(), PrintActivity.this.isAddDate, ((LocalFile) PrintActivity.this.mImageList.get(i)).getAction()), ((Integer) PrintActivity.this.copiesList.get(i)).intValue());
                    }
                    PrintActivity.this.isPrinterPrepared = false;
                }
                Looper.loop();
            }
        }).start();
    }

    public static String getRealFilePath(Context context, Uri uri) {
        Cursor query;
        int columnIndex;
        String str = null;
        if (uri == null) {
            return null;
        }
        String scheme = uri.getScheme();
        if (scheme == null) {
            return uri.getPath();
        }
        if ("file".equals(scheme)) {
            return uri.getPath();
        }
        if (!"content".equals(scheme) || (query = context.getContentResolver().query(uri, new String[]{"_data"}, null, null, null)) == null) {
            return null;
        }
        if (query.moveToFirst() && (columnIndex = query.getColumnIndex("_data")) > -1) {
            str = query.getString(columnIndex);
        }
        query.close();
        return str;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startAnimation() {
        this.binding.progressLayout.setVisibility(0);
        this.binding.progressBar.startAnimation(AnimationUtils.loadAnimation(this, R.anim.rotate_loading));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cancleAnimation() {
        this.binding.progressBar.clearAnimation();
        this.binding.progressLayout.setVisibility(8);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class PrintSDCallbacks implements ISDcard {
        private PrintSDCallbacks() {
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public String setProductID(Context context) {
            return WirelessType.TYPE_P462;
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void StartCheckPrintInfo() {
            PrintActivity.this.startAnimation();
            PrintActivity.this.binding.printState.setText(R.string.startcheck);
            Log.i(PrintActivity.this.TAG, "ISDcard StartCheckPrintInfo");
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void EndCheckPrintInfo(String str, String str2) {
            PrintActivity.this.binding.printState.setText(R.string.endcheck);
            Log.i(PrintActivity.this.TAG, "ISDcard EndCheckPrintInfo,s: " + str + ",s1:" + str2);
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void PrintDone(int i, int i2, int i3) {
            PrintActivity.this.printedNum = 0;
            Log.i(PrintActivity.this.TAG, "ISDcard PrintDone,i:" + i + ",i1: " + i2 + ", i2: " + i3);
            PrintActivity.this.binding.printState.setText(R.string.print_completed);
            PrintActivity.this.cancleAnimation();
            PrintActivity.this.resetViewEnable(false);
            PrintActivity.this.printDoneDialog(i3 > 120);
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void OnPrintingStatusChange(String str) {
            Log.i(PrintActivity.this.TAG, "ISDcard OnPrintingStatusChange:" + str);
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void OnPrintingCountChange(String str, int i) {
            if (str.equals("next")) {
                if (PrintActivity.this.mClass != null && PrintActivity.this.mClass.equals(FunctionConstant.TemplatePrint) && PrintActivity.this.imageDataList != null && PrintActivity.this.imageDataList.size() > 0) {
                    PrintActivity.this.imageDataList.remove(0);
                }
                PrintActivity.this.mImageList.remove(0);
                PrintActivity.this.copiesList.remove(0);
                PrintActivity.this.mlist.remove(0);
                PrintActivity.this.mAdapter.setData(PrintActivity.this.mlist, PrintActivity.this.copiesList);
            }
            if (str.equals("plus")) {
                int intValue = ((Integer) PrintActivity.this.copiesList.get(PrintActivity.this.curPrintFinishedIndex)).intValue() - 1;
                PrintActivity.this.copiesList.set(PrintActivity.this.curPrintFinishedIndex, Integer.valueOf(intValue));
                if (intValue == 0) {
                    if (PrintActivity.this.mClass != null && PrintActivity.this.mClass.equals(FunctionConstant.TemplatePrint) && PrintActivity.this.imageDataList != null && PrintActivity.this.imageDataList.size() > 0) {
                        PrintActivity.this.imageDataList.remove(0);
                    }
                    PrintActivity.this.mImageList.remove(0);
                    PrintActivity.this.copiesList.remove(0);
                    PrintActivity.this.mlist.remove(0);
                    PrintActivity.this.mAdapter.setData(PrintActivity.this.mlist, PrintActivity.this.copiesList);
                }
            }
            Log.i(PrintActivity.this.TAG, "ISDcard OnPrintingCountChange,s: " + str + " i:" + i);
            PrintActivity.this.binding.sendSheets.setText(i + "/" + PrintActivity.this.binding.totalSheets.getText().toString());
            PrintActivity.this.photonum(i);
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void OnPrintSendedNum(String str) {
            PrintActivity.this.binding.printState.setText(R.string.printing);
            Log.i(PrintActivity.this.TAG, "ISDcard OnPrintSendedNum,s: " + str);
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void SizeNoMatch(String str) {
            PrintActivity.this.resetViewEnable(false);
            Log.i(PrintActivity.this.TAG, "ISDcard SizeNoMatch,s: " + str);
            PrintActivity.this.binding.printState.setText(str);
            PrintActivity.this.binding.print.setEnabled(true);
            PrintActivity.this.resetViewEnable(false);
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void ErrorOccurDuetoPrinter(String str) {
            String message = ErrorCheck.getMessage(PrintActivity.this, str);
            PrintActivity.this.resetViewEnable(false);
            PrintActivity.this.cancleAnimation();
            PrintActivity.this.binding.printState.setText(message);
            Toast.makeText(PrintActivity.this, message, 1).show();
            PrintActivity.this.phPrinterManager.recovery();
            Log.i(PrintActivity.this.TAG, "ISDcard ErrorOccurDuetoPrinter,s: " + message);
            if (HitiPPR_PaperJamRun.IsPaperJamErrorType(message)) {
                PrintActivity printActivity = PrintActivity.this;
                printActivity.jamPaperProcess(printActivity);
            } else if (PrintActivity.this.getString(R.string.ERROR_PRINTER_CONNECT).equals(message)) {
                PrintActivity.this.phPrinterManager.isConnecting = false;
                PrintActivity.this.phPrinterManager.stopCommand();
                PrintActivity.this.resetViewEnable(false);
            }
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void ErrorOccur(String str) {
            String message = ErrorCheck.getMessage(PrintActivity.this, str);
            PrintActivity.this.resetViewEnable(false);
            PrintActivity.this.cancleAnimation();
            Log.i(PrintActivity.this.TAG, "ISDcard ErrorOccur,s: " + message);
            PrintActivity.this.binding.printState.setText(message);
            PrintActivity.this.phPrinterManager.recovery();
            if (HitiPPR_PaperJamRun.IsPaperJamErrorType(message)) {
                PrintActivity printActivity = PrintActivity.this;
                printActivity.jamPaperProcess(printActivity);
            } else {
                PrintActivity.this.phPrinterManager.recovery();
            }
            if (PrintActivity.this.getString(R.string.ERROR_PRINTER_CONNECT).equals(message)) {
                PrintActivity.this.phPrinterManager.isConnecting = false;
                PrintActivity.this.phPrinterManager.stopCommand();
                PrintActivity.this.resetViewEnable(false);
            }
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void RecoveryDone() {
            Log.i(PrintActivity.this.TAG, "ISDcard RecoveryDone");
            PrintActivity.this.binding.printState.setText(R.string.ready);
            PrintActivity.this.binding.print.setEnabled(true);
            PrintActivity.this.resetViewEnable(false);
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void ErrorTimeOut(String str) {
            Log.i(PrintActivity.this.TAG, "ISDcard ErrorTimeOut " + str);
            PrintActivity.this.cancleAnimation();
            PrintActivity.this.binding.printState.setText(str);
            PrintActivity.this.resetViewEnable(false);
        }

        @Override // com.hiti.printerprotocol.utility.ISDcard
        public void PaperJamDone() {
            Log.i(PrintActivity.this.TAG, "ISDcard PaperJamDone");
            PrintActivity.this.binding.printState.setText(R.string.jamPaper_done);
            PrintActivity.this.cancleAnimation();
            PrintActivity.this.phPrinterManager.recovery();
            PrintActivity.this.resetViewEnable(false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class PrintMobileCallbacks implements IMobile {
        private PrintMobileCallbacks() {
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void StartCheckPrintInfo() {
            PrintActivity.this.startAnimation();
            PrintActivity.this.binding.printState.setText(R.string.startcheck);
            Log.i(PrintActivity.this.TAG, "IMobile StartCheckPrintInfo");
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void EndCheckPrintInfo(String str, String str2) {
            PrintActivity.this.binding.printState.setText(R.string.endcheck);
            Log.i(PrintActivity.this.TAG, "IMobile EndCheckPrintInfo,s: " + str + ",s1:" + str2);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void MediaSizeNotMatch(String str) {
            PrintActivity.this.binding.printState.setText(str);
            PrintActivity.this.binding.print.setEnabled(true);
            PrintActivity.this.resetViewEnable(false);
            Log.i(PrintActivity.this.TAG, "IMobile MediaSizeNotMatch,s: " + str);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void IsPrinterBusy(String str) {
            PrintActivity.this.binding.printState.setText(R.string.printing);
            Log.i(PrintActivity.this.TAG, "IMobile IsPrinterBusy,s: " + str);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void noPhoto() {
            Log.i(PrintActivity.this.TAG, "IMobile no photo!");
            PrintActivity.this.resetViewEnable(false);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void SendingPhoto(String str) {
            Log.i(PrintActivity.this.TAG, "IMobile SendingPhoto,s: " + str);
            if (!PrintActivity.this.isSendingStatusUpdata) {
                PrintActivity.this.binding.printState.setText(R.string.sending);
                PrintActivity.this.isSendingStatusUpdata = true;
            }
            Log.i(PrintActivity.this.TAG, "IMobile SendingPhoto,s: " + str);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void SendingPhotoDone(int i) {
            Log.i(PrintActivity.this.TAG, "IMobile SendingPhotoDone,i:" + i);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void PrintDone(int i, int i2, int i3) {
            PrintActivity.this.printedNum = 0;
            Log.i(PrintActivity.this.TAG, "IMobile PrintDone,i:" + i + ",i1: " + i2 + ", i2: " + i3);
            PrintActivity.this.binding.printState.setText(R.string.print_completed);
            PrintActivity.this.cancleAnimation();
            PrintActivity.this.resetViewEnable(false);
            PrintActivity.this.printDoneDialog(i3 > 120);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void ChangeCopies(String str, int i) {
            if (str.equals("next")) {
                if (PrintActivity.this.mClass != null && PrintActivity.this.mClass.equals(FunctionConstant.TemplatePrint) && PrintActivity.this.imageDataList != null && PrintActivity.this.imageDataList.size() > 0) {
                    PrintActivity.this.imageDataList.remove(0);
                }
                if (PrintActivity.this.mImageList != null && PrintActivity.this.mImageList.size() > 0) {
                    PrintActivity.this.mImageList.remove(0);
                    PrintActivity.this.copiesList.remove(0);
                    PrintActivity.this.mlist.remove(0);
                }
                PrintActivity.this.mAdapter.setData(PrintActivity.this.mlist, PrintActivity.this.copiesList);
            }
            if (str.equals("plus")) {
                int intValue = ((Integer) PrintActivity.this.copiesList.get(PrintActivity.this.curPrintFinishedIndex)).intValue() - 1;
                PrintActivity.this.copiesList.set(PrintActivity.this.curPrintFinishedIndex, Integer.valueOf(intValue));
                if (intValue == 0) {
                    if (PrintActivity.this.mClass != null && PrintActivity.this.mClass.equals(FunctionConstant.TemplatePrint) && PrintActivity.this.imageDataList != null && PrintActivity.this.imageDataList.size() > 0) {
                        PrintActivity.this.imageDataList.remove(0);
                    }
                    if (PrintActivity.this.mImageList != null && PrintActivity.this.mImageList.size() > 0) {
                        PrintActivity.this.mImageList.remove(0);
                        PrintActivity.this.copiesList.remove(0);
                        PrintActivity.this.mlist.remove(0);
                    }
                    PrintActivity.this.mAdapter.setData(PrintActivity.this.mlist, PrintActivity.this.copiesList);
                }
            }
            PrintActivity.this.binding.sendSheets.setText(i + "/" + PrintActivity.this.binding.totalSheets.getText().toString());
            PrintActivity.this.photonum(i);
            Log.i(PrintActivity.this.TAG, "IMobile ChangeCopies,s:" + str + " ,i:  " + i);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void RecoveryDone() {
            Log.i(PrintActivity.this.TAG, "IMobile RecoveryDone ");
            PrintActivity.this.binding.printState.setText(R.string.ready);
            PrintActivity.this.resetViewEnable(false);
            PrintActivity.this.binding.print.setEnabled(true);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void ErrorOccur(String str) {
            PrintActivity.this.cancleAnimation();
            String message = ErrorCheck.getMessage(PrintActivity.this, str);
            PrintActivity.this.binding.printState.setText(message);
            if (HitiPPR_PaperJamRun.IsPaperJamErrorType(message)) {
                PrintActivity printActivity = PrintActivity.this;
                printActivity.jamPaperProcess(printActivity);
            } else {
                PrintActivity.this.phPrinterManager.recovery();
                PrintActivity.this.resetViewEnable(false);
            }
            Log.i(PrintActivity.this.TAG, "IMobile ErrorOccur,s:" + message);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void ErrorOccurDueToPrinter(String str) {
            PrintActivity.this.cancleAnimation();
            String message = ErrorCheck.getMessage(PrintActivity.this, str);
            PrintActivity.this.binding.printState.setText(message);
            if (HitiPPR_PaperJamRun.IsPaperJamErrorType(message)) {
                PrintActivity printActivity = PrintActivity.this;
                printActivity.jamPaperProcess(printActivity);
            } else {
                PrintActivity.this.phPrinterManager.recovery();
                PrintActivity.this.resetViewEnable(false);
            }
            Log.i(PrintActivity.this.TAG, "IMobile ErrorOccurDueToPrinter,s:" + message);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void ErrorTimeOut(String str) {
            PrintActivity.this.cancleAnimation();
            String message = ErrorCheck.getMessage(PrintActivity.this, str);
            PrintActivity.this.resetViewEnable(false);
            PrintActivity.this.binding.printState.setText(message);
            PrintActivity.this.binding.print.setEnabled(true);
            Log.i(PrintActivity.this.TAG, "IMobile ErrorTimeOut,s:" + message);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void PhotoLawQty(String str, int i, HitiPPR_PrinterCommand hitiPPR_PrinterCommand) {
            Log.i(PrintActivity.this.TAG, "IMobile PhotoLawQty,s:" + str + ",i:" + i);
        }

        @Override // com.hiti.printerprotocol.utility.IMobile
        public void PaperJamDone() {
            Log.i(PrintActivity.this.TAG, "IMobile PaperJamDone");
            PrintActivity.this.binding.printState.setText(R.string.jamPaper_done);
            PrintActivity.this.cancleAnimation();
            PrintActivity.this.resetViewEnable(false);
            PrintActivity.this.phPrinterManager.recovery();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void jamPaperProcess(Context context) {
        Log.d(this.TAG, "jamPaperProcess RUN");
        if (isFinishing()) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage(R.string.PAPER_JAM_MESSAGE);
        builder.setCancelable(false);
        builder.setPositiveButton(R.string.jamPaper_auto, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.8
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.dismiss();
                PrintActivity.this.runOnUiThread(new Runnable() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.8.1
                    @Override // java.lang.Runnable
                    public void run() {
                        PrintActivity.this.startAnimation();
                        PrintActivity.this.binding.printState.setText(R.string.jamPaper_doing);
                        PrintActivity.this.resetViewEnable(false);
                        PrintActivity.this.binding.print.setEnabled(false);
                        PrintActivity.this.phPrinterManager.jamPaperPrecess();
                    }
                });
            }
        }).create();
        builder.show();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void printDoneDialog(final boolean z) {
        String str;
        String str2;
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        Button button3 = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        button2.setVisibility(8);
        button.setVisibility(8);
        button3.setVisibility(0);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        textView.setText(R.string.print_completed);
        if (!isFinishing() && !isDestroyed()) {
            dialog.show();
        }
        if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            str = "normalprint";
        } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            str = "identificationphotoprint";
        } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            str = "templateprint";
        } else {
            str = this.mClass.equals(FunctionConstant.PuzzlePrint) ? "puzzleprint" : "quickprint";
        }
        if (this.isText) {
            SubmitMTAKVEvent(str, "name", "绒面");
        } else {
            SubmitMTAKVEvent(str, "name", "光面");
        }
        if (this.isHOD) {
            SubmitMTAKVEvent(str, "name", "HOD");
        } else {
            SubmitMTAKVEvent(str, "name", "标准");
        }
        if (this.isAddDate) {
            SubmitMTAKVEvent(str, "name", "添加日期");
        }
        this.prop.setProperty("printEndTime", DateUtil.getCurrentDateHourMinit());
        this.prop.setProperty("printName", this.ProductName);
        this.prop.setProperty("printCount", this.binding.totalSheets.getText().toString() + "张");
        if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            str2 = "一般打印";
        } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            str2 = "证件照打印";
        } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            str2 = "模板打印";
        } else {
            str2 = this.mClass.equals(FunctionConstant.PuzzlePrint) ? "拼图打印" : "快速打印";
        }
        this.prop.setProperty("printType", str2);
        StringUtil.isEmpty(this.ProductName);
        button3.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.9
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                PrintActivity.this.deleteHistoryPicture();
                if (z) {
                    PrintActivity.this.cleanDialog();
                    return;
                }
                Intent intent = new Intent(PrintActivity.this, (Class<?>) MainActivity.class);
                intent.addFlags(268435456);
                PrintActivity.this.startActivity(intent);
                PrintActivity.this.finish();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.10
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
            attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
            attributes.height = -2;
            dialog.getWindow().setAttributes(attributes);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void cleanDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_dialog_edit_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        Button button3 = (Button) inflate.findViewById(R.id.dialog_print_comfirm);
        button2.setVisibility(0);
        button2.setText(R.string.print_done_toclean_no);
        button.setVisibility(0);
        button.setText(R.string.print_done_toclean_yes);
        button3.setVisibility(8);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        textView.setText(R.string.print_done_toclean);
        if (!isFinishing()) {
            dialog.show();
        }
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                PrintActivity.this.startActivity(new Intent(PrintActivity.this, (Class<?>) CleanModeActivity.class));
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                Intent intent = new Intent(PrintActivity.this, (Class<?>) MainActivity.class);
                intent.addFlags(268435456);
                PrintActivity.this.startActivity(intent);
                PrintActivity.this.finish();
            }
        });
        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
            attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
            attributes.height = -2;
            dialog.getWindow().setAttributes(attributes);
        }
    }

    private void savepicture() {
        String filePath = AppFileManager.getFilePath(this);
        if (this.mImageList != null) {
            for (int i = 0; i < this.mImageList.size(); i++) {
                FileUtils.copyFile(this.mImageList.get(i).getOriginalData(), filePath);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void photonum(int i) {
        int printedPhotosNumber = this.local.getPrintedPhotosNumber() + i;
        ShareDataLocal.getInstance(this).setPrintedPhotosNumber(printedPhotosNumber);
        if (printedPhotosNumber >= 60) {
            this.local.setPrintedPhotosNumber(0);
        }
        if (60 - printedPhotosNumber > 10 || !this.local.getColorBandRemine()) {
            return;
        }
        ToastUtil.showToast(this, getResources().getString(R.string.ribbon_reminding_Zero));
    }

    private void isSave() {
        SharedPreferencesUtils sharedPreferencesUtils = new SharedPreferencesUtils(this, "issavepicture");
        if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            if (this.binding.isSavePictureButton.isChecked()) {
                sharedPreferencesUtils.put("NormalPrint", 1);
                return;
            } else {
                sharedPreferencesUtils.put("NormalPrint", 0);
                return;
            }
        }
        if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            if (this.binding.isSavePictureButton.isChecked()) {
                sharedPreferencesUtils.put("IdcardPrint", 1);
                return;
            } else {
                sharedPreferencesUtils.put("IdcardPrint", 0);
                return;
            }
        }
        if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
            if (this.binding.isSavePictureButton.isChecked()) {
                sharedPreferencesUtils.put("PuzzlePrint", 1);
                return;
            } else {
                sharedPreferencesUtils.put("PuzzlePrint", 0);
                return;
            }
        }
        if (this.mClass.equals(FunctionConstant.QuickPrint)) {
            if (this.binding.isSavePictureButton.isChecked()) {
                sharedPreferencesUtils.put("QuickPrint", 1);
                return;
            } else {
                sharedPreferencesUtils.put("QuickPrint", 0);
                return;
            }
        }
        if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            if (this.binding.isSavePictureButton.isChecked()) {
                sharedPreferencesUtils.put("TemplatePrint", 0);
            } else {
                sharedPreferencesUtils.put("TemplatePrint", 0);
            }
        }
    }

    private Boolean getIsSavePictureButton() {
        int intValue;
        SharedPreferencesUtils sharedPreferencesUtils = new SharedPreferencesUtils(this, "issavepicture");
        if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            intValue = ((Integer) sharedPreferencesUtils.getSharedPreference("NormalPrint", 0)).intValue();
        } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            intValue = ((Integer) sharedPreferencesUtils.getSharedPreference("IdcardPrint", 0)).intValue();
        } else if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
            intValue = ((Integer) sharedPreferencesUtils.getSharedPreference("PuzzlePrint", 0)).intValue();
        } else if (this.mClass.equals(FunctionConstant.QuickPrint)) {
            intValue = ((Integer) sharedPreferencesUtils.getSharedPreference("QuickPrint", 0)).intValue();
        } else {
            intValue = this.mClass.equals(FunctionConstant.TemplatePrint) ? ((Integer) sharedPreferencesUtils.getSharedPreference("TemplatePrint", 0)).intValue() : 0;
        }
        if (intValue == 0) {
            return false;
        }
        return true;
    }

    private void printCancleDialog() {
        final Dialog dialog = new Dialog(this, R.style.custom_alertDialog);
        View inflate = LayoutInflater.from(this).inflate(R.layout.activity_print_dialog_layout, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.dialog_title);
        Button button = (Button) inflate.findViewById(R.id.dialog_comfirm);
        Button button2 = (Button) inflate.findViewById(R.id.dialog_cancle);
        ImageView imageView = (ImageView) inflate.findViewById(R.id.dialog_close);
        textView.setText(getString(R.string.print_cancle));
        button.setText(getString(R.string.print_cancle_pageup));
        button2.setText(getString(R.string.print_cancle_homepage));
        dialog.setCanceledOnTouchOutside(false);
        dialog.setContentView(inflate);
        if (!isFinishing()) {
            dialog.show();
        }
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.13
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        button.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.14
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                PrintActivity.this.stopPrinterCommand();
                dialog.dismiss();
                PrintActivity.this.finish();
            }
        });
        button2.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.majorfunction.PrintActivity.15
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                PrintActivity.this.stopPrinterCommand();
                dialog.dismiss();
                Intent intent = new Intent(PrintActivity.this, (Class<?>) MainActivity.class);
                intent.addFlags(268435456);
                PrintActivity.this.startActivity(intent);
                PrintActivity.this.finish();
            }
        });
        if (dialog.getWindow() != null) {
            WindowManager.LayoutParams attributes = dialog.getWindow().getAttributes();
            attributes.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.7d);
            attributes.height = -2;
            dialog.getWindow().setAttributes(attributes);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopPrinterCommand() {
        this.phPrinterManager.stopPrint();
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

    public void getWifiName() {
        this.ProductName = ((WifiManager) getApplicationContext().getSystemService("wifi")).getConnectionInfo().getSSID();
    }
}
