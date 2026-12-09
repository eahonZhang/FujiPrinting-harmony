package com.asdc.fushi.ui.albumtime;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.animation.AnimationUtils;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.contans.PhotoMessage;
import com.asdc.fushi.databinding.ActivityFileListBinding;
import com.asdc.fushi.ui.adapter.PhotoDateListAdapter;
import com.asdc.fushi.ui.album.LocalAlbumActivity;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.ui.majorfunction.PhotoPreviewActivity;
import com.asdc.fushi.ui.sdcardprint.SDAlbumActivity;
import com.asdc.fushi.utils.AppPermissionToast;
import com.asdc.fushi.utils.DateUtil;
import com.hjq.permissions.permission.PermissionNames;
import de.greenrobot.event.EventBus;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* loaded from: classes.dex */
public class FileListActivity extends BaseActivity implements View.OnClickListener {
    public static final String DIRIMG = ".fushiapp/IMG";
    private ActivityFileListBinding binding;
    private List<String> datekeys;
    private String mClass;
    private int mPuzzlenumber;
    private String photoPath;
    private PhotoDateListAdapter photolistadapter;
    public List<LocalFile> selectFileList;
    private int themeId;
    private int pageSize = 5;
    private int currentPage = 0;
    private int scrolledX = 0;
    private int scrolledY = 0;
    private final int MY_PERMISSIONS_REQUEST_CAMERA = 1;
    private Boolean isreplace = false;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityFileListBinding) DataBindingUtil.setContentView(this, R.layout.activity_file_list);
        EventBus.getDefault().register(this);
        this.mClass = getIntent().getStringExtra("classType");
        this.mPuzzlenumber = getIntent().getIntExtra("puzzlenum", 0);
        this.themeId = getIntent().getIntExtra("themeId", 0);
        this.isreplace = Boolean.valueOf(getIntent().getBooleanExtra("isreplace", false));
        initTop();
        initView();
    }

    private void initView() {
        if (this.isreplace.booleanValue()) {
            this.binding.memoryCardLayout.setVisibility(8);
        }
        if (FunctionConstant.currentPrinter != 1) {
            this.binding.memoryCardLayout.setVisibility(8);
        }
        this.binding.progressBar.startAnimation(AnimationUtils.loadAnimation(this, R.anim.rotate_loading));
        this.selectFileList = new ArrayList();
        this.binding.fileList.setLayoutManager(new LinearLayoutManager(this));
        this.binding.fileList.setHasFixedSize(false);
        this.datekeys = new ArrayList();
        this.photolistadapter = new PhotoDateListAdapter(this, this.datekeys, LocalImageHelper.getInstance().getDateFileMap());
        this.binding.fileList.setAdapter(this.photolistadapter);
        LocalImageHelper.getInstance().initDateImage();
    }

    /* renamed from: com.asdc.fushi.ui.albumtime.FileListActivity$1, reason: invalid class name */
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
        Log.i("bing", "FileListActivity onEventMainThread: " + photoMessage.toString());
        int i = AnonymousClass1.$SwitchMap$com$asdc$fushi$contans$PhotoMessage[photoMessage.ordinal()];
        if (i == 1 || i == 2) {
            refreshImageData();
        }
    }

    private void refreshImageData() {
        this.datekeys = LocalImageHelper.getInstance().getDateKeys();
        if (isDestroyed() || isFinishing()) {
            return;
        }
        try {
            Collections.sort(this.datekeys, new LocalImageHelper.DateCompartor());
        } catch (Exception e) {
            Log.d("LocalImageHelper", "Collections.sort exception: " + e.getMessage());
        }
        this.photolistadapter.setDateKeys(this.datekeys, LocalImageHelper.getInstance().getDateFileMap());
        this.binding.progressBar.clearAnimation();
        ((View) this.binding.progressBar.getParent()).setVisibility(8);
    }

    private void initTop() {
        this.binding.fileListTopTitle.topTitle.setText(R.string.mobile_album);
        this.binding.fileListTopTitle.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.albumtime.FileListActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FileListActivity.this.mBackClick(view);
            }
        });
        this.binding.camera.setOnClickListener(this);
        this.binding.memoryCard.setOnClickListener(this);
        this.binding.topFileList.setOnClickListener(this);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id2 = view.getId();
        if (id2 == R.id.camera) {
            if (ContextCompat.checkSelfPermission(this, PermissionNames.CAMERA) != 0) {
                AppPermissionToast.getInstance().showToast(this, getResources().getString(R.string.permission_camera_tip));
                ActivityCompat.requestPermissions(this, new String[]{PermissionNames.CAMERA}, 1);
                return;
            } else {
                takePho();
                return;
            }
        }
        if (id2 == R.id.memory_card) {
            Intent intent = new Intent(this, (Class<?>) SDAlbumActivity.class);
            intent.putExtra("classType", this.mClass);
            intent.putExtra("puzzlenum", this.mPuzzlenumber);
            intent.putExtra("themeId", this.themeId);
            startActivity(intent);
            finish();
            return;
        }
        if (id2 != R.id.top_file_list) {
            return;
        }
        Intent intent2 = new Intent(this, (Class<?>) LocalAlbumActivity.class);
        intent2.putExtra("classType", this.mClass);
        intent2.putExtra("puzzlenum", this.mPuzzlenumber);
        intent2.putExtra("themeId", this.themeId);
        intent2.putExtra("isreplace", this.isreplace);
        startActivity(intent2);
        finish();
    }

    public void mBackClick(View view) {
        finish();
    }

    public String getmClass() {
        return this.mClass;
    }

    public int getmPuzzlenumber() {
        return this.mPuzzlenumber;
    }

    public int getThemeId() {
        return this.themeId;
    }

    public boolean getIsreplace() {
        return this.isreplace.booleanValue();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 1 && iArr[0] == 0) {
            takePho();
        }
    }

    private void takePho() {
        File file = new File(AppFileManager.getInstance().getBaseFilePath(this) + DIRIMG);
        if (!file.exists()) {
            file.mkdirs();
        }
        Intent intent = new Intent();
        intent.setAction("android.media.action.IMAGE_CAPTURE");
        String currentDateTimeString = DateUtil.getCurrentDateTimeString();
        this.photoPath = file + "/IMG" + currentDateTimeString + ".jpg";
        StringBuilder sb = new StringBuilder("/IMG");
        sb.append(currentDateTimeString);
        sb.append(".jpg");
        intent.putExtra("output", FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", new File(file, sb.toString())));
        startActivityForResult(intent, 16);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == 16 && i2 == -1 && !TextUtils.isEmpty(this.photoPath) && new File(this.photoPath).exists()) {
            this.photoPath = "file://" + this.photoPath;
            Intent intent2 = new Intent(this, (Class<?>) PhotoPreviewActivity.class);
            intent2.putExtra("classType", this.mClass);
            intent2.putExtra("photoPath", this.photoPath);
            intent2.putExtra("puzzlenum", this.mPuzzlenumber);
            intent2.putExtra("themeId", this.themeId);
            intent2.putExtra("isreplace", this.isreplace);
            startActivity(intent2);
        }
    }

    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
    }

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
}
