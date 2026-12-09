package com.asdc.fushi.ui.album;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.contans.PhotoMessage;
import com.asdc.fushi.ui.adapter.AlbumDetailAdapter;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.ui.majorfunction.UndeterminedPhotosActivity;
import com.asdc.fushi.utils.ToastUtil;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* loaded from: classes.dex */
public class LocalAlbumDetailActivity extends BaseActivity implements View.OnClickListener {
    private AlbumFolder albumFolder;
    private List<LocalFile> checkedItems;
    private AlbumDetailAdapter detailAdapter;
    private String folder;
    private List<LocalFile> folderDatas;
    private GridView gridView;
    private String mClasss;
    private LinearLayout mProgress;
    private ImageView mProgressBar;
    private int mPuzzlenumber;
    private int themeId;
    private int pageSize = 50;
    private int currentPage = 0;
    private int scrolledX = 0;
    private int scrolledY = 0;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.local_album_detail);
        EventBus.getDefault().register(this);
        this.mClasss = getIntent().getStringExtra("classType");
        AlbumFolder albumFolder = (AlbumFolder) getIntent().getSerializableExtra(FunctionConstant.LOCAL_FOLDER_NAME);
        this.albumFolder = albumFolder;
        if (albumFolder == null) {
            finish();
        }
        this.folder = this.albumFolder.getFolderName();
        this.mPuzzlenumber = getIntent().getIntExtra("puzzlenum", 0);
        this.themeId = getIntent().getIntExtra("themeId", 0);
        if (LocalImageHelper.getInstance() == null) {
            finish();
        } else {
            initView();
        }
    }

    private void initView() {
        findViewById(R.id.top_next).setVisibility(0);
        findViewById(R.id.top_next).setOnClickListener(this);
        findViewById(R.id.top_left).setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.album.LocalAlbumDetailActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LocalAlbumDetailActivity.this.mBackClick(view);
            }
        });
        this.gridView = (GridView) findViewById(R.id.album_detail_gridview);
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.pic_progress);
        this.mProgress = linearLayout;
        linearLayout.setVisibility(0);
        Animation loadAnimation = AnimationUtils.loadAnimation(this, R.anim.rotate_loading);
        ImageView imageView = (ImageView) findViewById(R.id.progress_bar);
        this.mProgressBar = imageView;
        imageView.startAnimation(loadAnimation);
        this.folderDatas = new ArrayList();
        AlbumDetailAdapter albumDetailAdapter = new AlbumDetailAdapter(this, this.folderDatas);
        this.detailAdapter = albumDetailAdapter;
        albumDetailAdapter.setmDiff(this.mClasss);
        this.detailAdapter.setPuzzleNum(this.mPuzzlenumber);
        this.gridView.setAdapter((ListAdapter) this.detailAdapter);
        List<LocalFile> checkedItems = LocalImageHelper.getInstance().getCheckedItems();
        this.checkedItems = checkedItems;
        checkedItems.clear();
        LocalImageHelper.getInstance().initAlbumImage(this.albumFolder);
    }

    /* renamed from: com.asdc.fushi.ui.album.LocalAlbumDetailActivity$1, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$asdc$fushi$contans$PhotoMessage;

        static {
            int[] iArr = new int[PhotoMessage.values().length];
            $SwitchMap$com$asdc$fushi$contans$PhotoMessage = iArr;
            try {
                iArr[PhotoMessage.SUCCESS.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$asdc$fushi$contans$PhotoMessage[PhotoMessage.CLOSE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    public void onEventMainThread(PhotoMessage photoMessage) {
        Log.i("bing", "LocalAlbumDetailActivity onEventMainThread: " + photoMessage.toString());
        int i = AnonymousClass1.$SwitchMap$com$asdc$fushi$contans$PhotoMessage[photoMessage.ordinal()];
        if (i == 1 || i == 2) {
            this.mProgress.setVisibility(8);
            refreshImageData();
        }
    }

    private void refreshImageData() {
        if (this.albumFolder.getBucketId() == null) {
            ArrayList arrayList = new ArrayList();
            this.folderDatas = arrayList;
            arrayList.addAll(LocalImageHelper.getInstance().getLocalFileList());
        } else {
            this.folderDatas = new ArrayList();
            List<LocalFile> folder = LocalImageHelper.getInstance().getFolder(this.folder);
            if (folder != null) {
                this.folderDatas.addAll(folder);
            }
        }
        try {
            Collections.sort(this.folderDatas, new LocalImageHelper.LocalFileDateCompartor());
        } catch (Exception e) {
            Log.d("refreshImageData", "Collections.sort exception:" + e.getMessage());
        }
        LocalImageHelper.getInstance().setResultOk(false);
        List<LocalFile> list = this.folderDatas;
        if (list != null) {
            this.detailAdapter.setData(list);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        if (view.getId() != R.id.top_next) {
            return;
        }
        LocalImageHelper.getInstance().setResultOk(true);
        if (LocalImageHelper.getInstance().getCheckedItems().size() == 0) {
            ToastUtil.showToast(this, getResources().getString(R.string.toast8));
            return;
        }
        Intent intent = new Intent(this, (Class<?>) UndeterminedPhotosActivity.class);
        intent.putExtra("classType", this.mClasss);
        if (this.mClasss.equals(FunctionConstant.PuzzlePrint)) {
            intent.putExtra("puzzlenum", this.mPuzzlenumber);
            intent.putExtra("themeId", this.themeId);
        }
        if (!this.mClasss.equals(FunctionConstant.IdcardPrint) && !this.mClasss.equals(FunctionConstant.PuzzlePrint)) {
            intent.addFlags(67108864);
        }
        startActivity(intent);
        finish();
    }

    public void mBackClick(View view) {
        List<LocalFile> list = this.checkedItems;
        if (list != null) {
            list.clear();
        }
        LocalImageHelper.getInstance().getCheckedItems().clear();
        finish();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (keyEvent.getAction() != 0 || i != 4) {
            return false;
        }
        List<LocalFile> list = this.checkedItems;
        if (list != null) {
            list.clear();
        }
        LocalImageHelper.getInstance().getCheckedItems().clear();
        finish();
        return false;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        super.onPause();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    public List<LocalFile> getCheckedItems() {
        return this.checkedItems;
    }
}
