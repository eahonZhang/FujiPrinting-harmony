package com.asdc.fushi.ui.sdcardprint;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.media.ExifInterface;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.asdc.fushi.R;
import com.asdc.fushi.base.BaseActivity;
import com.asdc.fushi.contans.AppFileManager;
import com.asdc.fushi.contans.FunctionConstant;
import com.asdc.fushi.print.hiti.PHPrinterManager;
import com.asdc.fushi.ui.album.LocalFile;
import com.asdc.fushi.ui.album.LocalImageHelper;
import com.asdc.fushi.ui.sdcardprint.SDImageHelper;
import com.asdc.fushi.utils.StringUtil;
import com.bumptech.glide.Glide;
import com.hiti.printerprotocol.printercommand.Job;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;

/* loaded from: classes.dex */
public class SDAlbumActivity extends BaseActivity implements View.OnClickListener {
    public static String picfFoloder;
    private String TAG = "SDAlbumActivity";
    LinearLayout camera_sd;
    private FolderAdapter folderAdapter;
    List<String> folderNames;
    SDImageHelper helper;
    String mClass;
    private int mPuzzleNumber;
    ProgressBar progress;
    RecyclerView recyclerView;
    private int themeId;
    TextView title;
    LinearLayout top_list_layout;

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getWindow().addFlags(128);
        setContentView(R.layout.activity_local_album);
        this.mClass = getIntent().getStringExtra("classType");
        this.mPuzzleNumber = getIntent().getIntExtra("puzzlenum", 0);
        this.themeId = getIntent().getIntExtra("themeId", 0);
        picfFoloder = AppFileManager.getInstance().getBaseFilePath(this) + "/fushiPicture/";
        if (!PHPrinterManager.getInstance(this).isConnecting) {
            Toast.makeText(this, R.string.printer_connection_state_off, 0).show();
            finish();
        }
        initViews();
    }

    private void initViews() {
        this.recyclerView = (RecyclerView) findViewById(R.id.local_album_list);
        TextView textView = (TextView) findViewById(R.id.top_title);
        this.title = textView;
        textView.setText(R.string.sd_album);
        LinearLayout linearLayout = (LinearLayout) findViewById(R.id.top_list_layout);
        this.top_list_layout = linearLayout;
        linearLayout.setVisibility(4);
        LinearLayout linearLayout2 = (LinearLayout) findViewById(R.id.camera_sd);
        this.camera_sd = linearLayout2;
        linearLayout2.setVisibility(8);
        this.progress = (ProgressBar) findViewById(R.id.progress_bar);
        this.helper = SDImageHelper.getInstance();
        this.progress.startAnimation(AnimationUtils.loadAnimation(this, R.anim.rotate_loading));
        this.helper.startGetSDAlbumCheck(this, new SDImageCallback(), "startGetSDAlbum");
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int id2 = view.getId();
        if (id2 == R.id.top_file_list) {
            Log.e(this.TAG, "test");
        } else {
            if (id2 != R.id.top_time_list) {
                return;
            }
            startActivityForResult(new Intent("android.intent.action.PICK", MediaStore.Images.Media.EXTERNAL_CONTENT_URI), 1);
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.asdc.fushi.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        PHPrinterManager.getInstance(this).stopCommand();
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class SDImageCallback implements SDImageHelper.SDImageRecCallback {
        private SDImageCallback() {
        }

        @Override // com.asdc.fushi.ui.sdcardprint.SDImageHelper.SDImageRecCallback
        public void onSDImageRecCompleted() {
            SDAlbumActivity.this.initAdapter();
            SDAlbumActivity.this.progress.clearAnimation();
            ((View) SDAlbumActivity.this.progress.getParent()).setVisibility(8);
            SDAlbumActivity.this.recyclerView.setVisibility(0);
        }

        @Override // com.asdc.fushi.ui.sdcardprint.SDImageHelper.SDImageRecCallback
        public void onSDimageUpdate() {
            SDAlbumActivity.this.folderAdapter.notifyDataSetChanged();
        }
    }

    public void mBackClick(View view) {
        PHPrinterManager.getInstance(this).stopCommand();
        finish();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        if (i != 4) {
            return false;
        }
        PHPrinterManager.getInstance(this).stopCommand();
        finish();
        return false;
    }

    public void initAdapter() {
        FolderAdapter folderAdapter = new FolderAdapter(this, SDImageHelper.folderJobMap);
        this.folderAdapter = folderAdapter;
        this.recyclerView.setAdapter(folderAdapter);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 == -1 && i == 1) {
            String cameraImgPath = LocalImageHelper.getInstance().getCameraImgPath();
            if (StringUtil.isEmpty(cameraImgPath)) {
                Toast.makeText(this, getResources().getString(R.string.toast40), 0).show();
                return;
            }
            if (new File(cameraImgPath).exists()) {
                LocalFile localFile = new LocalFile();
                localFile.setOriginalData(cameraImgPath);
                localFile.setOrientation(getBitmapDegree(cameraImgPath));
                LocalImageHelper.getInstance().getCheckedItems().add(localFile);
                LocalImageHelper.getInstance().setResultOk(true);
                new Handler().postDelayed(new Runnable() { // from class: com.asdc.fushi.ui.sdcardprint.SDAlbumActivity.1
                    @Override // java.lang.Runnable
                    public void run() {
                        SDAlbumActivity.this.finish();
                    }
                }, 1000L);
                return;
            }
            Toast.makeText(this, R.string.toast40, 0).show();
        }
    }

    private int getBitmapDegree(String str) {
        try {
            int attributeInt = new ExifInterface(str).getAttributeInt(androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION, 1);
            if (attributeInt == 3) {
                return 180;
            }
            if (attributeInt != 6) {
                return attributeInt != 8 ? 0 : 270;
            }
            return 90;
        } catch (IOException e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: classes.dex */
    public class FolderAdapter extends RecyclerView.Adapter<ViewHolder> {
        Context context;
        Map<String, Job> folders;

        FolderAdapter(Context context, Map<String, Job> map) {
            this.folders = map;
            this.context = context;
            SDAlbumActivity.this.folderNames = new ArrayList();
            for (Map.Entry<String, Job> entry : map.entrySet()) {
                String key = entry.getKey();
                entry.getValue();
                SDAlbumActivity.this.folderNames.add(key);
            }
            Collections.sort(SDAlbumActivity.this.folderNames, new Comparator<String>() { // from class: com.asdc.fushi.ui.sdcardprint.SDAlbumActivity.FolderAdapter.1
                @Override // java.util.Comparator
                public int compare(String str, String str2) {
                    Date ablumJobDate = SDAlbumActivity.this.getAblumJobDate(SDImageHelper.folderJobMap.get(str));
                    Date ablumJobDate2 = SDAlbumActivity.this.getAblumJobDate(SDImageHelper.folderJobMap.get(str2));
                    if (ablumJobDate == null && ablumJobDate2 == null) {
                        return 0;
                    }
                    if (ablumJobDate == null) {
                        return 1;
                    }
                    if (ablumJobDate2 == null) {
                        return -1;
                    }
                    return ablumJobDate2.compareTo(ablumJobDate);
                }
            });
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return this.folders.size();
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
            return new ViewHolder(LayoutInflater.from(this.context).inflate(R.layout.item_albumfoler, viewGroup, false));
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(ViewHolder viewHolder, final int i) {
            viewHolder.textView.setText(SDAlbumActivity.this.folderNames.get(i));
            Glide.with((FragmentActivity) SDAlbumActivity.this).load(Integer.valueOf(R.drawable.folder_image)).centerInside().placeholder(R.drawable.img_def).error(R.drawable.img_error).into(viewHolder.imageView);
            viewHolder.layoutView.setOnClickListener(new View.OnClickListener() { // from class: com.asdc.fushi.ui.sdcardprint.SDAlbumActivity.FolderAdapter.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Intent intent = new Intent(SDAlbumActivity.this, (Class<?>) SDAlbumDetail.class);
                    intent.putExtra("classType", SDAlbumActivity.this.mClass);
                    intent.putExtra("puzzlenum", SDAlbumActivity.this.mPuzzleNumber);
                    intent.putExtra("themeId", SDAlbumActivity.this.themeId);
                    intent.putExtra(FunctionConstant.LOCAL_FOLDER_NAME, SDAlbumActivity.this.folderNames.get(i));
                    intent.setFlags(33554432);
                    SDAlbumActivity.this.startActivity(intent);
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

    /* JADX INFO: Access modifiers changed from: private */
    public Date getAblumJobDate(Job job) {
        int[] iArr;
        if (job == null || (iArr = job.AlbumDate) == null || iArr.length != 6) {
            return null;
        }
        Calendar calendar = Calendar.getInstance();
        calendar.set(iArr[0], iArr[1], iArr[2], iArr[3], iArr[4], iArr[5]);
        return calendar.getTime();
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
