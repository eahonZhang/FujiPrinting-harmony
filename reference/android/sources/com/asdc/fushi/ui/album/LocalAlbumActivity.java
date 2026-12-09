package com.asdc.fushi.ui.album;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.contans.PhotoMessage;
import com.asdc.fushi.databinding.ActivityLocalAlbumBinding;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.asdc.fushi.ui.albumtime.FileListActivity;
import com.asdc.fushi.ui.majorfunction.PhotoPreviewActivity;
import com.asdc.fushi.ui.sdcardprint.SDAlbumActivity;
import com.asdc.fushi.utils.AppPermissionToast;
import com.asdc.fushi.utils.DateUtil;
import com.asdc.fushi.utils.MyProgressUtil;
import com.bumptech.glide.Glide;
import com.hjq.permissions.OnPermissionCallback;
import com.hjq.permissions.XXPermissions;
import com.hjq.permissions.permission.PermissionLists;
import com.hjq.permissions.permission.PermissionNames;
import com.hjq.permissions.permission.base.IPermission;
import de.greenrobot.event.EventBus;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class LocalAlbumActivity extends BaseActivity implements View.OnClickListener {
    private static final int MY_PERMISSIONS_REQUEST_MORE = 0;
    private static final int REQUEST_CODE_SETTING = 100;
    private static final String TAG = "LocalAlbumActivity";
    private FolderAdapter adapter;
    private ActivityLocalAlbumBinding binding;
    private LocalImageHelper helper;
    private String mClass;
    private List<String> mFolderNames;
    private List<String> mImagelist;
    private int mPuzzlenumber;
    private AlertDialog permissionAlertDialog;
    private String photoPath;
    private int themeId;
    private final String DIRIMG = FileListActivity.DIRIMG;
    private final int MY_PERMISSIONS_REQUEST_CAMERA = 1;
    private Boolean isreplace = false;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.binding = (ActivityLocalAlbumBinding) DataBindingUtil.setContentView(this, R.layout.activity_local_album);
        EventBus.getDefault().register(this);
        this.mClass = getIntent().getStringExtra("classType");
        this.mPuzzlenumber = getIntent().getIntExtra("puzzlenum", 0);
        this.themeId = getIntent().getIntExtra("themeId", 0);
        this.isreplace = Boolean.valueOf(getIntent().getBooleanExtra("isreplace", false));
        initPermissions();
        initView();
    }

    private void initPermissions() {
        if (!XXPermissions.isGrantedPermission(this, PermissionLists.getReadMediaImagesPermission()) || !XXPermissions.isGrantedPermission(this, PermissionLists.getWriteExternalStoragePermission())) {
            XXPermissions.with(this).permission(PermissionLists.getReadMediaImagesPermission()).permission(PermissionLists.getWriteExternalStoragePermission()).request(new OnPermissionCallback() { // from class: com.asdc.fushi.ui.album.LocalAlbumActivity.1
                @Override // com.hjq.permissions.OnPermissionCallback
                public void onResult(List<IPermission> list, List<IPermission> list2) {
                    boolean isEmpty = list2.isEmpty();
                    AppPermissionToast.getInstance().hideToast();
                    if (!isEmpty) {
                        LocalAlbumActivity localAlbumActivity = LocalAlbumActivity.this;
                        localAlbumActivity.showSettingDialog(localAlbumActivity);
                    } else {
                        LocalImageHelper.getInstance(LocalAlbumActivity.this).initAlbums();
                    }
                }
            });
        } else {
            LocalImageHelper.getInstance(this).initAlbums();
        }
    }

    public void showSettingDialog(Context context) {
        AlertDialog alertDialog = this.permissionAlertDialog;
        if (alertDialog != null && alertDialog.isShowing()) {
            this.permissionAlertDialog.cancel();
        }
        AlertDialog create = new AlertDialog.Builder(context).setCancelable(false).setTitle(R.string.permission_title_permission_failed).setMessage(R.string.permission_message_permission_failed).setPositiveButton(R.string.permission_setting, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.album.LocalAlbumActivity.3
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
                intent.setData(Uri.parse("package:" + LocalAlbumActivity.this.getPackageName()));
                LocalAlbumActivity.this.startActivityForResult(intent, 100);
            }
        }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.asdc.fushi.ui.album.LocalAlbumActivity.2
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
            }
        }).create();
        this.permissionAlertDialog = create;
        create.show();
    }

    private void initView() {
        this.binding.topTimeList.setClickable(false);
        this.binding.topTimeList.setEnabled(false);
        this.mImagelist = new ArrayList();
        this.binding.localAlbumTop.topTitle.setText(R.string.mobile_album);
        this.binding.localAlbumTop.topLeft.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.album.LocalAlbumActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LocalAlbumActivity.this.mBackClick(view);
            }
        });
        if (this.isreplace.booleanValue()) {
            this.binding.memoryCardLayout.setVisibility(8);
        }
        if (FunctionConstant.currentPrinter != 1) {
            this.binding.memoryCardLayout.setVisibility(8);
        }
        this.binding.camera.setOnClickListener(this);
        this.binding.memoryCard.setOnClickListener(this);
        this.binding.topTimeList.setOnClickListener(this);
        this.helper = LocalImageHelper.getInstance(getApplicationContext());
        LocalImageHelper.init(getApplicationContext());
        this.mFolderNames = new ArrayList();
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        this.binding.localAlbumList.setLayoutManager(linearLayoutManager);
        linearLayoutManager.setSmoothScrollbarEnabled(true);
        this.binding.localAlbumList.setHasFixedSize(true);
        this.adapter = new FolderAdapter(this);
        this.binding.localAlbumList.setAdapter(this.adapter);
        this.binding.localAlbumList.setVisibility(0);
        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(this, linearLayoutManager.getOrientation());
        dividerItemDecoration.setDrawable(ContextCompat.getDrawable(this, R.drawable.recyclerview_divider));
        this.binding.localAlbumList.addItemDecoration(dividerItemDecoration);
        MyProgressUtil.showProgress(this);
    }

    /* renamed from: com.asdc.fushi.ui.album.LocalAlbumActivity$4, reason: invalid class name */
    /* loaded from: classes.dex */
    static /* synthetic */ class AnonymousClass4 {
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
        Log.i("bing", "LocalAlbumActivity onEventMainThread: " + photoMessage.toString());
        int i = AnonymousClass4.$SwitchMap$com$asdc$fushi$contans$PhotoMessage[photoMessage.ordinal()];
        if (i == 1) {
            MyProgressUtil.hideProgress();
            this.binding.localAlbumList.stopScroll();
            ArrayList arrayList = new ArrayList();
            arrayList.addAll(this.helper.getAlbumsList());
            this.adapter.setNewData(arrayList);
            return;
        }
        if (i != 2) {
            return;
        }
        MyProgressUtil.hideProgress();
        this.adapter.setAllData(this.helper.getAlbumsList());
        this.binding.picProgress.setVisibility(8);
        this.binding.topTimeList.setClickable(true);
        this.binding.topTimeList.setEnabled(true);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        super.onResume();
        if (LocalImageHelper.getInstance(this).isRunning) {
            return;
        }
        this.binding.picProgress.setVisibility(8);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id2 = view.getId();
        if (id2 == R.id.camera) {
            if (FunctionConstant.PuzzlePrint.equals(this.mClass)) {
                SubmitMTAKVEvent("puzzleprint", "name", "相机拍照");
            } else if (FunctionConstant.TemplatePrint.equals(this.mClass)) {
                SubmitMTAKVEvent("templateprint", "name", "相机拍照");
            } else if (FunctionConstant.IdcardPrint.equals(this.mClass)) {
                SubmitMTAKVEvent("identificationphotoprint", "name", "相机拍照");
            } else if (FunctionConstant.NormalPrint.equals(this.mClass)) {
                SubmitMTAKVEvent("normalprint", "name", "相机拍照");
            } else if (FunctionConstant.QuickPrint.equals(this.mClass)) {
                SubmitMTAKVEvent("quickprint", "name", "相机拍照");
            }
            if (ContextCompat.checkSelfPermission(this, PermissionNames.CAMERA) != 0) {
                AppPermissionToast.getInstance().showToast(this, getResources().getString(R.string.permission_camera_tip));
                ActivityCompat.requestPermissions(this, new String[]{PermissionNames.CAMERA}, 1);
                return;
            } else {
                takePho();
                return;
            }
        }
        if (id2 != R.id.memory_card) {
            if (id2 != R.id.top_time_list) {
                return;
            }
            Intent intent = new Intent(this, (Class<?>) FileListActivity.class);
            intent.putExtra("classType", this.mClass);
            intent.putExtra("puzzlenum", this.mPuzzlenumber);
            intent.putExtra("themeId", this.themeId);
            intent.putExtra("isreplace", this.isreplace);
            startActivity(intent);
            finish();
            return;
        }
        if (this.mClass.equals(FunctionConstant.PuzzlePrint)) {
            SubmitMTAKVEvent("puzzleprint", "name", "打印机记忆卡");
        } else if (this.mClass.equals(FunctionConstant.TemplatePrint)) {
            SubmitMTAKVEvent("templateprint", "name", "打印机记忆卡");
        } else if (this.mClass.equals(FunctionConstant.IdcardPrint)) {
            SubmitMTAKVEvent("identificationphotoprint", "name", "打印机记忆卡");
        } else if (this.mClass.equals(FunctionConstant.NormalPrint)) {
            SubmitMTAKVEvent("normalprint", "name", "打印机记忆卡");
        } else if (this.mClass.equals(FunctionConstant.QuickPrint)) {
            SubmitMTAKVEvent("quickprint", "name", "打印机记忆卡");
        }
        if (!PHPrinterManager.getInstance(this).isConnecting) {
            Toast.makeText(this, R.string.printer_connection_state_off, 0).show();
            return;
        }
        Intent intent2 = new Intent(this, (Class<?>) SDAlbumActivity.class);
        intent2.putExtra("classType", this.mClass);
        intent2.putExtra("puzzlenum", this.mPuzzlenumber);
        intent2.putExtra("themeId", this.themeId);
        intent2.putExtra("isreplace", this.isreplace);
        startActivity(intent2);
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        AppPermissionToast.getInstance().hideToast();
        if (i == 1 && iArr != null && iArr.length > 0 && iArr[0] == 0) {
            takePho();
        }
        if (i == 0 && iArr.length > 0 && iArr[0] == 0) {
            Log.d(TAG, "PERMISSION_GRANTED: CAMERA, WRITE_EXTERNAL_STORAGE, READ_EXTERNAL_STORAGE, READ_PHONE_STATE");
        }
    }

    private void takePho() {
        File file = new File(AppFileManager.getInstance().getBaseFilePath(this) + FileListActivity.DIRIMG);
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

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == 16 && i2 == -1 && !TextUtils.isEmpty(this.photoPath)) {
            if (!new File(this.photoPath).exists()) {
                return;
            }
            this.photoPath = "file://" + this.photoPath;
            Intent intent2 = new Intent(this, (Class<?>) PhotoPreviewActivity.class);
            intent2.putExtra("photoPath", this.photoPath);
            intent2.putExtra("classType", this.mClass);
            intent2.putExtra("puzzlenum", this.mPuzzlenumber);
            intent2.putExtra("themeId", this.themeId);
            intent2.putExtra("isreplace", this.isreplace);
            startActivity(intent2);
        }
        if (i == 100) {
            Log.d(TAG, "The user comes back from the settings page.");
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
    }

    /* loaded from: classes.dex */
    public class FolderAdapter extends RecyclerView.Adapter<ViewHolder> {
        List<AlbumFolder> albumsList = new ArrayList();
        Context context;

        public FolderAdapter(Context context) {
            this.context = context;
        }

        public void setNewData(List<AlbumFolder> list) {
            if (list.size() > 0) {
                this.albumsList.clear();
                List<AlbumFolder> list2 = this.albumsList;
                if (list2 != null) {
                    list2.addAll(list);
                }
                notifyDataSetChanged();
            }
        }

        public void setAllData(List<AlbumFolder> list) {
            this.albumsList = list;
            notifyDataSetChanged();
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            List<AlbumFolder> list = this.albumsList;
            if (list != null) {
                return list.size();
            }
            return 0;
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            return new ViewHolder(LayoutInflater.from(this.context).inflate(R.layout.item_albumfoler, viewGroup, false));
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(ViewHolder viewHolder, int i) {
            List<AlbumFolder> list = this.albumsList;
            if (list == null || list.isEmpty() || i < 0 || i >= this.albumsList.size()) {
                return;
            }
            final AlbumFolder albumFolder = this.albumsList.get(i);
            viewHolder.textView.setText(albumFolder.getFolderName() + "(" + albumFolder.getCount() + ")");
            if (albumFolder.getThumbnail() != null) {
                Glide.with(this.context).load(new File(albumFolder.getThumbnail())).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(viewHolder.imageView);
            }
            viewHolder.layoutView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.album.LocalAlbumActivity.FolderAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Intent intent = new Intent(LocalAlbumActivity.this, (Class<?>) LocalAlbumDetailActivity.class);
                    intent.putExtra("classType", LocalAlbumActivity.this.mClass);
                    intent.putExtra("puzzlenum", LocalAlbumActivity.this.mPuzzlenumber);
                    intent.putExtra("themeId", LocalAlbumActivity.this.themeId);
                    intent.putExtra("isreplace", LocalAlbumActivity.this.isreplace);
                    intent.putExtra(FunctionConstant.LOCAL_FOLDER_NAME, albumFolder);
                    intent.setFlags(33554432);
                    LocalAlbumActivity.this.startActivity(intent);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: classes.dex */
        public class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;
            View layoutView;
            TextView textView;

            public ViewHolder(View view) {
                super(view);
                this.layoutView = view.findViewById(R.id.layout_folder);
                this.imageView = (ImageView) view.findViewById(R.id.imageView);
                this.textView = (TextView) view.findViewById(R.id.textview);
            }
        }
    }

    public void mBackClick(View view) {
        finish();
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
}
