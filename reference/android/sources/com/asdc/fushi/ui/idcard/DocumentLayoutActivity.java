package com.asdc.fushi.ui.idcard;

import android.content.Intent;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import androidx.databinding.DataBindingUtil;
import androidx.exifinterface.media.ExifInterface;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.databinding.ActivityDocumentLayoutBinding;
import com.asdc.fushi.print.hannto.PSPrinterManager;
import com.asdc.fushi.ui.adapter.DocumentItemAdapter;
import com.asdc.fushi.ui.adapter.IdcardTypeAdapter;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.utils.CommonDialog;
import com.asdc.fushi.utils.MyProgressUtil;
import com.asdc.fushi.utils.StringUtil;
import com.asdc.fushi.utils.ToastUtil;
import com.asdc.fushi.widget.spinner.AbstractSpinerAdapter;
import com.asdc.fushi.widget.spinner.SpinerPopWindow;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class DocumentLayoutActivity extends BaseActivity implements View.OnClickListener, AbstractSpinerAdapter.IOnItemSelectListener {
    private List<LocalFile> ImageList;
    private List<String> List1;
    private List<String> List2;
    ActivityDocumentLayoutBinding binding;
    private CommonDialog dialoglist;
    private boolean isHalfSize = false;
    private IdcardTypeAdapter mAdapter;
    private String mClass;
    String mDoucmentType;
    private DocumentItemAdapter mItemAdapter;
    private List<String> mList;
    private SpinerPopWindow mSpinerPopWindow;
    String window;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityDocumentLayoutBinding) DataBindingUtil.setContentView(this, R.layout.activity_document_layout);
        if (PSPrinterManager.getInstance() != null) {
            this.isHalfSize = PSPrinterManager.getInstance().isPaperSizeHalf();
        }
        this.mClass = getIntent().getStringExtra("classType");
        this.ImageList = (List) getIntent().getExtras().getSerializable("list");
        if (PSPrinterManager.getInstance() != null) {
            this.isHalfSize = PSPrinterManager.getInstance().isPaperSizeHalf();
        }
        setGridView();
    }

    private void initData() {
        this.mItemAdapter = new DocumentItemAdapter(this, this.ImageList);
        this.binding.selectedPictures.setAdapter((ListAdapter) this.mItemAdapter);
    }

    private void setGridView() {
        int size = this.ImageList.size();
        DisplayMetrics displayMetrics = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(displayMetrics);
        float f = displayMetrics.density;
        this.binding.selectedPictures.setLayoutParams(new LinearLayout.LayoutParams((int) (size * 104 * f), -1));
        this.binding.selectedPictures.setColumnWidth((int) (100 * f));
        this.binding.selectedPictures.setHorizontalSpacing(5);
        this.binding.selectedPictures.setStretchMode(0);
        this.binding.selectedPictures.setNumColumns(size);
        ArrayList arrayList = new ArrayList();
        Iterator<LocalFile> it = this.ImageList.iterator();
        while (it.hasNext()) {
            LocalFile next = it.next();
            if (StringUtil.isEmpty(next.getOriginalData())) {
                ToastUtil.showToast(this, getResources().getString(R.string.toast60));
                return;
            } else if (arrayList.contains(next.getOriginalData())) {
                it.remove();
            } else {
                arrayList.add(next.getOriginalData());
            }
        }
        initData();
        initView();
    }

    private void initView() {
        this.binding.documentTopLayout.topTitle.setText(R.string.idCard_pai);
        this.binding.documentTopLayout.topNext.setVisibility(0);
        this.binding.documentTopLayout.topNext.setOnClickListener(this);
        this.binding.documentTopLayout.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.idcard.DocumentLayoutActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                DocumentLayoutActivity.this.mBackClick(view);
            }
        });
        this.binding.formatSelection1.setOnClickListener(this);
        this.binding.formatSelection2.setOnClickListener(this);
        this.binding.btPreview.setOnClickListener(this);
        this.binding.btPrint.setOnClickListener(this);
        this.mList = new ArrayList();
        this.List1 = new ArrayList();
        this.List2 = new ArrayList();
        if (this.isHalfSize) {
            this.List1.add(getResources().getString(R.string.template1));
            this.List1.add(getResources().getString(R.string.template2));
            this.List1.add(getResources().getString(R.string.template3));
            this.List2.add(getResources().getString(R.string.template3545));
            return;
        }
        this.List1.add(getResources().getString(R.string.template1));
        this.List1.add(getResources().getString(R.string.template2));
        this.List1.add(getResources().getString(R.string.template3));
        this.List1.add(getResources().getString(R.string.template4));
        this.List1.add(getResources().getString(R.string.template5));
        this.List1.add(getResources().getString(R.string.template6));
        this.List1.add(getResources().getString(R.string.template7));
        this.List1.add(getResources().getString(R.string.template8));
        this.List2.add(getResources().getString(R.string.template5151));
        this.List2.add(getResources().getString(R.string.template3545));
        this.List2.add(getResources().getString(R.string.template3139));
    }

    private void initSpinnerDailog() {
        IdcardTypeAdapter idcardTypeAdapter = new IdcardTypeAdapter(this);
        this.mAdapter = idcardTypeAdapter;
        idcardTypeAdapter.setData(this.mList);
        CommonDialog commonDialog = new CommonDialog(this);
        this.dialoglist = commonDialog;
        commonDialog.setAdapter(this.mAdapter);
        this.mAdapter.setOnTypeClickListener(new IdcardTypeAdapter.OnTypeClickListener() { // from class: com.asdc.fushi.ui.idcard.DocumentLayoutActivity.1
            @Override // com.asdc.fushi.ui.adapter.IdcardTypeAdapter.OnTypeClickListener
            public void onItemClick(int i) {
                DocumentLayoutActivity.this.chooseItem(i);
                DocumentLayoutActivity.this.dialoglist.dismiss();
            }
        });
        this.dialoglist.setOnDialogCloseListener(new CommonDialog.OnDialogCloseListener() { // from class: com.asdc.fushi.ui.idcard.DocumentLayoutActivity.2
            @Override // com.asdc.fushi.utils.CommonDialog.OnDialogCloseListener
            public void onDialogClose() {
                DocumentLayoutActivity.this.dialoglist.dismiss();
            }
        });
        this.dialoglist.show();
    }

    private void initSpinnerPopWindow() {
        SpinerPopWindow spinerPopWindow = new SpinerPopWindow(this);
        this.mSpinerPopWindow = spinerPopWindow;
        spinerPopWindow.setItemListener(this);
        this.mSpinerPopWindow.refreshData(this.mList, 0);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int i;
        Intent intent;
        int i2;
        int i3;
        switch (view.getId()) {
            case R.id.format_selection_1 /* 2131296507 */:
                this.mList = this.List1;
                initSpinnerPopWindow();
                this.mSpinerPopWindow.setWidth(this.binding.formatSelection1.getWidth());
                this.mSpinerPopWindow.showAsDropDown(this.binding.formatSelection1);
                this.window = "format1";
                return;
            case R.id.format_selection_2 /* 2131296508 */:
                this.mList = this.List2;
                initSpinnerPopWindow();
                this.mSpinerPopWindow.setWidth(this.binding.formatSelection2.getWidth());
                this.mSpinerPopWindow.showAsDropDown(this.binding.formatSelection2);
                this.window = "format2";
                return;
            case R.id.top_next /* 2131296872 */:
                if (this.ImageList.size() == 0) {
                    ToastUtil.showToast(this, getString(R.string.NO_SEL_PHOTO));
                    return;
                }
                if (MyProgressUtil.isShowing()) {
                    return;
                }
                MyProgressUtil.showProgress(this);
                String trim = this.binding.formatSelection1.getText().toString().trim();
                String trim2 = this.binding.formatSelection2.getText().toString().trim();
                if (StringUtil.isEmpty(trim) || trim.equals(getResources().getString(R.string.printing_plate))) {
                    ToastUtil.showToast(this, getResources().getString(R.string.toast10));
                    MyProgressUtil.hideProgress();
                    return;
                }
                if (StringUtil.isEmpty(trim)) {
                    i = 0;
                } else {
                    if (this.isHalfSize) {
                        if (trim.equals(getResources().getString(R.string.template1)) && StringUtil.isEmpty(trim2)) {
                            ToastUtil.showToast(this, getResources().getString(R.string.toast11));
                            MyProgressUtil.hideProgress();
                            return;
                        }
                        if (trim.equals(getResources().getString(R.string.template1)) && trim2.equals(getResources().getString(R.string.template003545))) {
                            this.mDoucmentType = ExifInterface.GPS_MEASUREMENT_2D;
                        } else if (trim.equals(getResources().getString(R.string.template2)) || trim.equals("25mm×35mm")) {
                            this.mDoucmentType = "4";
                            i3 = 2535;
                            i2 = 4;
                        } else {
                            if (trim.equals(getResources().getString(R.string.template3)) || trim.equals("35mm×45mm")) {
                                this.mDoucmentType = ExifInterface.GPS_MEASUREMENT_2D;
                            }
                            i3 = 0;
                            i2 = 0;
                        }
                        i3 = 3545;
                        i2 = 2;
                    } else {
                        if (trim.equals(getResources().getString(R.string.template1)) && StringUtil.isEmpty(trim2)) {
                            ToastUtil.showToast(this, getResources().getString(R.string.toast11));
                            MyProgressUtil.hideProgress();
                            return;
                        }
                        if (trim.equals(getResources().getString(R.string.template1)) && trim2.equals(getResources().getString(R.string.template18))) {
                            this.mDoucmentType = ExifInterface.GPS_MEASUREMENT_2D;
                        } else if (trim.equals(getResources().getString(R.string.template1)) && trim2.equals(getResources().getString(R.string.template0051))) {
                            this.mDoucmentType = ExifInterface.GPS_MEASUREMENT_2D;
                        } else {
                            i2 = 6;
                            if (trim.equals(getResources().getString(R.string.template1)) && trim2.equals(getResources().getString(R.string.template003545))) {
                                this.mDoucmentType = "6";
                            } else if (trim.equals(getResources().getString(R.string.template1)) && trim2.equals(getResources().getString(R.string.template004545))) {
                                this.mDoucmentType = "6";
                                i3 = 4545;
                            } else if (trim.equals(getResources().getString(R.string.template1)) && trim2.equals(getResources().getString(R.string.template003139))) {
                                this.mDoucmentType = "9";
                                i3 = 3139;
                                i2 = 9;
                            } else if (trim.equals(getResources().getString(R.string.template1)) && trim2.equals(getResources().getString(R.string.template004050))) {
                                this.mDoucmentType = "4";
                                i3 = 4050;
                                i2 = 4;
                            } else if (trim.equals(getResources().getString(R.string.template7)) || trim.equals("40mm×60mm")) {
                                this.mDoucmentType = ExifInterface.GPS_MEASUREMENT_3D;
                                i3 = 5335;
                                i2 = 3;
                            } else if (trim.equals(getResources().getString(R.string.template4)) || trim.equals(getResources().getString(R.string.template5)) || trim.equals("33mm×48mm")) {
                                this.mDoucmentType = "6";
                                i3 = 3348;
                            } else if (trim.equals(getResources().getString(R.string.template2)) || trim.equals(getResources().getString(R.string.template6)) || trim.equals("25mm×35mm")) {
                                this.mDoucmentType = "12";
                                i2 = 12;
                                i3 = 2535;
                            } else if (trim.equals(getResources().getString(R.string.template3)) || trim.equals(getResources().getString(R.string.template8)) || trim.equals("35mm×45mm")) {
                                this.mDoucmentType = "6";
                            } else {
                                if (trim.equals(getResources().getString(R.string.template9))) {
                                    this.mDoucmentType = "0";
                                }
                                i3 = 0;
                                i2 = 0;
                            }
                            i3 = 3545;
                        }
                        i3 = 5151;
                        i2 = 2;
                    }
                    if (this.ImageList.size() > i2) {
                        ToastUtil.showToast(this, getResources().getString(R.string.printlayout_photonumbers_judge));
                        MyProgressUtil.hideProgress();
                        return;
                    }
                    i = i3;
                }
                if (this.isHalfSize) {
                    intent = new Intent(this, (Class<?>) HalfLayoutPreviewActivity.class);
                } else {
                    intent = new Intent(this, (Class<?>) LayoutPreviewActivity.class);
                }
                Bundle bundle = new Bundle();
                bundle.putSerializable("list", (Serializable) this.ImageList);
                intent.putExtra("diff", this.mDoucmentType);
                intent.putExtra("printType", i);
                intent.putExtra("classType", this.mClass);
                intent.putExtras(bundle);
                startActivity(intent);
                finish();
                return;
            default:
                return;
        }
    }

    @Override // com.asdc.fushi.widget.spinner.AbstractSpinerAdapter.IOnItemSelectListener
    public void onItemClick(int i) {
        chooseItem(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void chooseItem(int i) {
        if (this.window.equals("format1")) {
            this.binding.formatSelection1.setText(this.mList.get(i).split(";")[0]);
            if (i == 0) {
                this.binding.formatSelection2.setVisibility(0);
                this.binding.formatSelection3.setVisibility(8);
            } else if (i == 8) {
                this.binding.formatSelection2.setVisibility(8);
                this.binding.formatSelection3.setVisibility(8);
            } else {
                this.binding.formatSelection2.setVisibility(8);
                this.binding.formatSelection3.setVisibility(8);
            }
            switch (i) {
                case 1:
                    SubmitMTAKVEvent("identificationphotoprint", "name", "一寸");
                    break;
                case 2:
                    SubmitMTAKVEvent("identificationphotoprint", "name", "二寸");
                    break;
                case 3:
                    SubmitMTAKVEvent("identificationphotoprint", "name", "身份证");
                    break;
                case 4:
                    SubmitMTAKVEvent("identificationphotoprint", "name", "护照");
                    break;
                case 5:
                    SubmitMTAKVEvent("identificationphotoprint", "name", "驾驶证");
                    break;
                case 6:
                    SubmitMTAKVEvent("identificationphotoprint", "name", "结婚证");
                    break;
                case 7:
                    SubmitMTAKVEvent("identificationphotoprint", "name", "ICAO");
                    break;
            }
        }
        if (this.window.equals("format2")) {
            this.binding.formatSelection2.setText(this.mList.get(i).split(";")[0]);
            if (i == 0) {
                SubmitMTAKVEvent("identificationphotoprint", "name", "美国、印尼签证");
                return;
            }
            if (i == 1) {
                SubmitMTAKVEvent("identificationphotoprint", "name", "加拿大、澳大利亚、新西兰、泰国、新加坡、马来西亚、印度、申根、韩国签证");
            } else if (i == 2) {
                SubmitMTAKVEvent("identificationphotoprint", "name", "日本签证");
            } else {
                if (i != 3) {
                    return;
                }
                SubmitMTAKVEvent("identificationphotoprint", "name", "墨西哥签证");
            }
        }
    }

    public void mBackClick(View view) {
        finish();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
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

    public void CancelSelect(int i) {
        if (i == 0 && this.ImageList.size() == 1) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast73));
        } else {
            this.ImageList.remove(i);
            this.mItemAdapter.setData(this.ImageList);
        }
    }
}
