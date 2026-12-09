package com.asdc.fushi.ui.albumtime;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListAdapter;
import androidx.databinding.DataBindingUtil;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.databinding.ActivityFileListDetailsBinding;
import com.asdc.fushi.ui.adapter.SameTimePhotoAdapter;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity;
import com.asdc.fushi.utils.ToastUtil;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class FileListDetailsActivity extends BaseActivity implements View.OnClickListener {
    public static List<LocalFile> selectFileList;
    private List<String> DateList;
    private ActivityFileListDetailsBinding binding;
    private Boolean isreplace = false;
    private List<LocalFile> list;
    private SameTimePhotoAdapter mAdapter;
    private String mClass;
    private List<String> mList;
    private int mPuzzlenumber;
    private List<Integer> selectedlist;
    private int themeId;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityFileListDetailsBinding) DataBindingUtil.setContentView(this, R.layout.activity_file_list_details);
        this.mClass = getIntent().getStringExtra("classType");
        this.mPuzzlenumber = getIntent().getIntExtra("puzzlenum", 0);
        this.themeId = getIntent().getIntExtra("themeId", 0);
        this.isreplace = Boolean.valueOf(getIntent().getBooleanExtra("isreplace", false));
        initTitle();
        initView();
    }

    private void initTitle() {
        this.binding.fileListDetailsTop.topTitle.setText(R.string.mobile_album);
        this.binding.fileListDetailsTop.topNext.setVisibility(0);
        this.binding.fileListDetailsTop.topNext.setOnClickListener(this);
        this.binding.fileListDetailsTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.albumtime.FileListDetailsActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FileListDetailsActivity.this.mBackClick(view);
            }
        });
    }

    private void initView() {
        this.list = new ArrayList();
        this.selectedlist = new ArrayList();
        selectFileList = new ArrayList();
        this.DateList = new ArrayList();
        this.list = (List) getIntent().getSerializableExtra("datefilelist");
        SameTimePhotoAdapter sameTimePhotoAdapter = new SameTimePhotoAdapter(this, this.list, this.mClass);
        this.mAdapter = sameTimePhotoAdapter;
        sameTimePhotoAdapter.setPuzzleNum(this.mPuzzlenumber);
        this.binding.fileListDetails.setAdapter((ListAdapter) this.mAdapter);
        LocalImageHelper.getInstance().setResultOk(false);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() != R.id.top_next) {
            return;
        }
        if (selectFileList.size() == 0) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast8));
            return;
        }
        LocalImageHelper.getInstance().setResultOk(true);
        Intent intent = new Intent(this, (Class<?>) UndeterminedPhotosActivity.class);
        intent.putExtra("classType", this.mClass);
        intent.putExtra("imageType", "fileData");
        if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
            intent.putExtra("puzzlenum", this.mPuzzlenumber);
            intent.putExtra("themeId", this.themeId);
        }
        intent.putExtra("list", (Serializable) selectFileList);
        intent.putStringArrayListExtra("date", (ArrayList) this.DateList);
        if (!this.mClass.equals(FunctionConstant.IdcardPrint) && !this.mClass.equals(FunctionConstant.PuzzlePrint)) {
            intent.addFlags(67108864);
        }
        intent.putExtra("isreplace", this.isreplace);
        startActivity(intent);
        finish();
    }

    public void mBackClick(View view) {
        finish();
    }

    public void addSelected(int i) {
        if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            this.selectedlist.clear();
        }
        this.selectedlist.add(Integer.valueOf(i));
        SyncPictureSelection();
    }

    public void removeSelected(Integer num) {
        this.selectedlist.remove(num);
        SyncPictureSelection();
    }

    public void SyncPictureSelection() {
        selectFileList = new ArrayList();
        for (int i = 0; i < this.selectedlist.size(); i++) {
            selectFileList.add(this.list.get(this.selectedlist.get(i).intValue()));
            this.DateList.add(this.list.get(this.selectedlist.get(i).intValue()).getDate());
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
}
